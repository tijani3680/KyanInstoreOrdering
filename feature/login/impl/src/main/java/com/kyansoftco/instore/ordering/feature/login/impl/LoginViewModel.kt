package com.kyansoftco.instore.ordering.feature.login.impl

import android.os.Build
import android.os.Build.VERSION
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.domain.interactor.LoginInteractor
import com.kyansoftco.instore.ordering.core.model.LoginCredentials
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.getCurrentIsoDateTime
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import com.kyansoftco.instore.ordering.feature.login.impl.LoginAction.LoadData
import com.kyansoftco.instore.ordering.feature.login.impl.LoginAction.LoginWithServerConfig
import com.kyansoftco.instore.ordering.feature.login.impl.LoginEffect.NavigateAfterSuccess
import com.kyansoftco.instore.ordering.feature.login.impl.LoginEffect.ShowError
import com.kyansoftco.instore.ordering.feature.login.impl.LoginMutation.SetLoading
import com.kyansoftco.instore.ordering.feature.login.impl.LoginMutation.SetServerInfo
import com.kyansoftco.instore.ordering.feature.login.impl.LoginMutation.SetUserData
import com.kyansoftco.instore.ordering.feature.login.impl.LoginState.Init
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import java.net.URI
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val loginInteractor: LoginInteractor,
) : BaseViewModel<LoginState, LoginAction, LoginEffect, LoginMutation>() {

    override fun initialState(): LoginState = Init(deviceName = getDeviceInfo())

    override fun handleAction(
        action: LoginAction,
        currentState: LoginState,
    ): Flow<LoginMutation> = flow {
        when (action) {
            LoadData -> {
                userDataRepository.getUserData().collect { userData ->

                    userDataRepository.getUserProfile().firstOrNull()?.let { userProfile ->
                        emit(
                            SetUserData(
                                username = userProfile.username,
                                deviceId = userProfile.deviceId,
                            ),
                        )
                    }

                    val serverBaseUrl = userData.serverBaseUrl ?: return@collect

                    if (!serverBaseUrl.isNullByBlank()) {
                        val parsedInfo = parseUrlInfo(serverBaseUrl)
                        emit(
                            SetServerInfo(
                                parsedInfo.host,
                                parsedInfo.port,
                                parsedInfo.isHttps,
                            ),
                        )
                    }
                }
            }

            is LoginWithServerConfig -> {
                changeState(SetLoading(true))

                val baseUrl = with(action) { host.plus(":$port/") }
                userDataRepository.saveServerBaseUrl(baseUrl)

                val userData = userDataRepository.getUserData().firstOrNull()

                val credentials = LoginCredentials(
                    username = action.username,
                    password = action.password,
                    deviceId = action.deviceId,
                    deviceName = getDeviceInfo(),
                    deviceSession = userData?.deviceSession?.ifEmpty { null },
                    localDateTime = getCurrentIsoDateTime(),
                )

                loginInteractor(credentials)
                    .onSuccess {
                        changeState(SetLoading(false))
                        emitEffect(NavigateAfterSuccess)
                    }
                    .onFailure { error -> handleFailure(error) }
            }
        }
    }

    private fun handleFailure(error: Throwable) {
        changeState(SetLoading(false))
        val appException = error as? AppException ?: Unknown(error)
        emitEffect(ShowError(appException.toUiText()))
    }

    private fun parseUrlInfo(url: String): ParsedServerUrl {
        return try {
            val formattedUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
                "http://$url"
            } else {
                url
            }

            val uri = URI(formattedUrl)
            val isHttps = uri.scheme?.equals("https", ignoreCase = true) == true
            val host = uri.host ?: ""
            val port = if (uri.port != -1) {
                uri.port.toString()
            } else if (isHttps) {
                "443"
            } else {
                "80"
            }

            ParsedServerUrl(host = host, port = port, isHttps = isHttps)
        } catch (e: Exception) {
            ParsedServerUrl(host = "", port = "", isHttps = false)
        }
    }

    private fun String?.isNullByBlank(): Boolean = this.isNullOrEmpty() || this.isBlank()

    private data class ParsedServerUrl(
        val host: String,
        val port: String,
        val isHttps: Boolean,
    )

    private fun getDeviceInfo(): String {
        val manufacturer = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL
        val androidVersion = VERSION.RELEASE
        return if (model.lowercase()
                .startsWith(manufacturer)
        ) {
            "$model, ($androidVersion)"
        } else {
            "$manufacturer, $model, ($androidVersion)"
        }
    }
}

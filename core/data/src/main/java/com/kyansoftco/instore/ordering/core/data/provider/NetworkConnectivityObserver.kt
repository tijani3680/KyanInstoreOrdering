package com.kyansoftco.instore.ordering.core.data.provider

import android.content.Context
import android.net.ConnectivityManager
import android.net.ConnectivityManager.NetworkCallback
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest.Builder
import androidx.core.content.getSystemService
import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.domain.api.OnlineStatusProvider
import com.kyansoftco.instore.ordering.core.network.AuthNetworkDataSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transformLatest
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

/**
 * Reports whether the app is really online.
 *
 * Two layers:
 * 1. Device level: is any network with the INTERNET capability present (Wi-Fi, cellular, ethernet)?
 *    If not, we are offline immediately and no health check runs.
 * 2. Server level: while a network is present, the Kian server health check is called right away
 *    and then every [HEALTH_CHECK_INTERVAL]. Success means online, failure means offline.
 *
 * When the device-level network disappears, the polling loop (and any in-flight request) is
 * cancelled; when a network appears again, polling restarts with an immediate check.
 *
 * No transport type is requested on purpose: an empty transport filter matches all of them.
 *
 * If you need "internet really works" instead of "connected to a network" (e.g. to reject
 * Wi-Fi behind a captive portal), set [REQUIRE_VALIDATED_INTERNET] to true. Be careful: this
 * app talks to a server on the local network, and a Wi-Fi without upstream internet would then
 * be reported offline even though the local server is reachable.
 */
internal class NetworkConnectivityObserver @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val authNetworkDataSource: AuthNetworkDataSource,
) : OnlineStatusProvider {

    /** Device-level signal only: true when any network with INTERNET capability exists. */
    private val hasNetwork: Flow<Boolean> = callbackFlow {
        val connectivityManager = context.getSystemService<ConnectivityManager>()
        if (connectivityManager == null) {
            trySend(false)
            close()
            return@callbackFlow
        }

        // Sent BEFORE registering, so it can never overwrite a newer value coming from the callback.
        trySend(connectivityManager.isCurrentlyConnected())

        val lock = Any()
        val networks = mutableSetOf<Network>()

        val callback = object : NetworkCallback() {
            override fun onAvailable(network: Network) {
                synchronized(lock) { networks += network }
                trySend(true)
            }

            override fun onLost(network: Network) {
                val stillConnected = synchronized(lock) {
                    networks -= network
                    networks.isNotEmpty()
                }
                trySend(stillConnected)
            }
        }

        val request = Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .apply {
                if (REQUIRE_VALIDATED_INTERNET) {
                    addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                }
            }
            .build()
        connectivityManager.registerNetworkCallback(request, callback)

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    override val isOnline: Flow<Boolean> = hasNetwork
        .transformLatest { networkPresent ->
            if (!networkPresent) {
                emit(false)
            } else {
                // transformLatest cancels this loop as soon as hasNetwork emits again
                // (e.g. Wi-Fi / mobile data turned off).
                while (true) {
                    emit(authNetworkDataSource.isServerReachable())
                    delay(HEALTH_CHECK_INTERVAL)
                }
            }
        }
        .distinctUntilChanged()
        .conflate()
        .flowOn(ioDispatcher)

    private fun ConnectivityManager.isCurrentlyConnected(): Boolean {
        val capabilities = getNetworkCapabilities(activeNetwork) ?: return false
        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = true
        return hasInternet && isValidated
    }

    private companion object {
        const val REQUIRE_VALIDATED_INTERNET = false
        val HEALTH_CHECK_INTERVAL = 10.minutes
    }
}

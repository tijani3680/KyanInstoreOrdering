package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.mappers.asNavArgs
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.BackClicked
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.Continue
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.CreateCustomer
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.CreateCustomerClicked
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.DismissCreateCustomerDialog
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.DismissNotFoundDialog
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.Init
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.SearchCustomerByNationalId
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.ToggleCustomerSelection
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerEffect.NavigateToOrderCart
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerEffect.NavigateToProfile
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerEffect.ShowError
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerMutation.HideCreateCustomerDialog
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerMutation.SetCreatingCustomer
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerMutation.SetCustomerNotFound
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerMutation.SetOperatorProfileName
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerMutation.SetSearchResult
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerMutation.SetSearching
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerMutation.ShowCreateCustomerDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerState.Init as InitState

private const val MOCK_DELAY_MS = 600L
private const val MOCK_FOUND_NATIONAL_ID = "6440015915"

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository,
) : BaseViewModel<CustomerState, CustomerAction, CustomerEffect, CustomerMutation>() {

    override fun initialState(): CustomerState = InitState()

    override fun handleAction(
        action: CustomerAction,
        currentState: CustomerState,
    ): Flow<CustomerMutation> = flow {
        val state = currentState as? InitState ?: return@flow

        when (action) {
            Init -> loadOperatorProfile()

            BackClicked -> emitEffect(NavigateToProfile)

            is SearchCustomerByNationalId -> {
                emit(SetSearching(true))
                delay(MOCK_DELAY_MS.milliseconds)
                if (action.nationalId == MOCK_FOUND_NATIONAL_ID) {
                    emit(
                        SetSearchResult(
                            CustomerInfo(
                                firstName = "علی",
                                lastName = "رضایی",
                                phoneNumber = "09121234567",
                                nationalId = MOCK_FOUND_NATIONAL_ID,
                            ),
                        ),
                    )
                } else {
                    emit(SetCustomerNotFound(action.nationalId))
                }
            }

            ToggleCustomerSelection -> emit(CustomerMutation.ToggleCustomerSelection)

            CreateCustomerClicked -> {
                emit(ShowCreateCustomerDialog(initialNationalId = state.notFoundNationalId.orEmpty()))
            }

            DismissCreateCustomerDialog -> emit(HideCreateCustomerDialog)

            DismissNotFoundDialog -> emit(CustomerMutation.DismissNotFoundDialog)

            is CreateCustomer -> {
                emit(SetCreatingCustomer(true))
                delay(MOCK_DELAY_MS.milliseconds)
                emit(SetSearchResult(action.customerInfo))
                emit(HideCreateCustomerDialog)
                emitEffect(NavigateToOrderCart(action.customerInfo))
            }

            Continue -> {
                if (state.customerInfo != null && state.isCustomerSelected) {
                    emitEffect(NavigateToOrderCart(state.customerInfo))
                }
            }
        }
    }

    private suspend fun loadOperatorProfile() {
        val userName = userDataRepository.getUserProfile().firstOrNull()?.username.orEmpty()
        changeState(SetOperatorProfileName(operatorUserName = userName))
    }

    private fun emitError(error: Throwable) {
        emitEffect(ShowError(error.toUiMessage()))
    }

    private fun Throwable.toUiMessage(): String =
        (this as? AppException ?: Unknown(this)).toUiText()
}

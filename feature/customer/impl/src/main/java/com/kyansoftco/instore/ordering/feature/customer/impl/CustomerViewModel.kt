package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.domain.api.CustomerRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel.SearchType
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
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.SearchCustomer
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.SelectCustomer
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerState.Init as InitState

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val customerRepository: CustomerRepository,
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

            is SearchCustomer -> {
                changeState(SetSearching(true))
                customerRepository.searchCustomer(action.searchCustomerModel).fold(
                    onSuccess = { customers ->
                        if (customers.isNotEmpty()) {
                            changeState(SetSearchResult(customers))
                        } else {
                            changeState(
                                SetCustomerNotFound(
                                    query = action.searchCustomerModel.searchText,
                                    searchType = action.searchCustomerModel.searchType,
                                ),
                            )
                        }
                    },
                    onFailure = { error ->
                        changeState(SetSearching(false))
                        emitError(error)
                    },
                )
            }

            is SelectCustomer -> changeState(CustomerMutation.SelectCustomer(action.customer))

            CreateCustomerClicked -> {
                val query = state.notFoundQuery.orEmpty()
                val isPhone = state.notFoundSearchType == SearchType.PHONE_NUMBER
                changeState(
                    ShowCreateCustomerDialog(
                        initialNationalId = if (isPhone) "" else query,
                        initialPhoneNumber = if (isPhone) query else "",
                    ),
                )
            }

            DismissCreateCustomerDialog -> changeState(HideCreateCustomerDialog)

            DismissNotFoundDialog -> changeState(CustomerMutation.DismissNotFoundDialog)

            is CreateCustomer -> {
                changeState(SetCreatingCustomer(true))
                customerRepository.createCustomer(action.customerInfo).fold(
                    onSuccess = { customerId ->
                        val customer = action.customerInfo.copy(customerId = customerId)
                        changeState(SetSearchResult(listOf(customer)))
                        changeState(CustomerMutation.SelectCustomer(customer))
                        changeState(HideCreateCustomerDialog)
                        emitEffect(NavigateToOrderCart(customer))
                    },
                    onFailure = { error ->
                        changeState(SetCreatingCustomer(false))
                        emitError(error)
                    },
                )
            }

            Continue -> {
                state.selectedCustomer?.let { selected ->
                    emitEffect(NavigateToOrderCart(selected))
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

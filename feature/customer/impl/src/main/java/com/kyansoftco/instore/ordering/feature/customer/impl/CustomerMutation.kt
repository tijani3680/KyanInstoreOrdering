package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerState.Init

sealed interface CustomerMutation : Mutation<CustomerState> {
    data class SetOperatorProfileName(val operatorUserName: String) : CustomerMutation
    data class SetSearching(val isSearching: Boolean) : CustomerMutation
    data class SetCreatingCustomer(val isCreatingCustomer: Boolean) : CustomerMutation
    data class SetSearchResult(val customerInfo: CustomerInfo) : CustomerMutation
    data class SetCustomerNotFound(val nationalId: String) : CustomerMutation
    data object ToggleCustomerSelection : CustomerMutation
    data class ShowCreateCustomerDialog(val initialNationalId: String = "") : CustomerMutation
    data object HideCreateCustomerDialog : CustomerMutation
    data object DismissNotFoundDialog : CustomerMutation

    override fun reduce(state: CustomerState): CustomerState = when (state) {
        is Init -> when (this) {
            is SetOperatorProfileName -> state.copy(operatorUserName = operatorUserName)

            is SetSearching -> state.copy(isSearching = isSearching)

            is SetCreatingCustomer -> state.copy(isCreatingCustomer = isCreatingCustomer)

            is SetSearchResult -> state.copy(
                isSearching = false,
                customerInfo = customerInfo,
                isCustomerSelected = true,
                notFoundNationalId = null,
            )

            is SetCustomerNotFound -> state.copy(
                isSearching = false,
                customerInfo = null,
                isCustomerSelected = false,
                notFoundNationalId = nationalId,
            )

            is ToggleCustomerSelection -> state.copy(
                isCustomerSelected = !state.isCustomerSelected,
            )

            is ShowCreateCustomerDialog -> state.copy(
                showCreateCustomerDialog = true,
                notFoundNationalId = null,
                createCustomerInitialNationalId = initialNationalId,
            )

            is HideCreateCustomerDialog -> state.copy(
                showCreateCustomerDialog = false,
                isCreatingCustomer = false,
            )

            is DismissNotFoundDialog -> state.copy(
                notFoundNationalId = null,
            )
        }
    }
}

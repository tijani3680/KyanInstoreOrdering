package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel.SearchType
import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerState.Init

sealed interface CustomerMutation : Mutation<CustomerState> {
    data class SetOperatorProfileName(val operatorUserName: String) : CustomerMutation
    data class SetSearching(val isSearching: Boolean) : CustomerMutation
    data class SetCreatingCustomer(val isCreatingCustomer: Boolean) : CustomerMutation
    data class SetSearchResult(val customerInfos: List<CustomerInfo>) : CustomerMutation
    data class SelectCustomer(val customer: CustomerInfo) : CustomerMutation
    data class SetCustomerNotFound(
        val query: String,
        val searchType: SearchType,
    ) : CustomerMutation
    data class ShowCreateCustomerDialog(
        val initialNationalId: String = "",
        val initialPhoneNumber: String = "",
    ) : CustomerMutation
    data object HideCreateCustomerDialog : CustomerMutation
    data object DismissNotFoundDialog : CustomerMutation

    override fun reduce(state: CustomerState): CustomerState = when (state) {
        is Init -> when (this) {
            is SetOperatorProfileName -> state.copy(operatorUserName = operatorUserName)

            is SetSearching -> state.copy(isSearching = isSearching)

            is SetCreatingCustomer -> state.copy(isCreatingCustomer = isCreatingCustomer)

            is SetSearchResult -> state.copy(
                isSearching = false,
                customerInfos = customerInfos,
                selectedCustomer = customerInfos.singleOrNull(),
                notFoundQuery = null,
                notFoundSearchType = null,
            )

            is SelectCustomer -> state.copy(
                selectedCustomer = if (state.selectedCustomer == customer) null else customer,
            )

            is SetCustomerNotFound -> state.copy(
                isSearching = false,
                customerInfos = emptyList(),
                selectedCustomer = null,
                notFoundQuery = query,
                notFoundSearchType = searchType,
            )

            is ShowCreateCustomerDialog -> state.copy(
                showCreateCustomerDialog = true,
                notFoundQuery = null,
                notFoundSearchType = null,
                createCustomerInitialNationalId = initialNationalId,
                createCustomerInitialPhoneNumber = initialPhoneNumber,
            )

            is HideCreateCustomerDialog -> state.copy(
                showCreateCustomerDialog = false,
                isCreatingCustomer = false,
            )

            is DismissNotFoundDialog -> state.copy(
                notFoundQuery = null,
                notFoundSearchType = null,
            )
        }
    }
}

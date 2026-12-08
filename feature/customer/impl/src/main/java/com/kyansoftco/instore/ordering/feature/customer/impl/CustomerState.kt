package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel.SearchType
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface CustomerState : State {
    data class Init(
        val isSearching: Boolean = false,
        val isCreatingCustomer: Boolean = false,
        val operatorUserName: String = "",
        val customerInfos: List<CustomerInfo> = emptyList(),
        val selectedCustomer: CustomerInfo? = null,
        val notFoundQuery: String? = null,
        val notFoundSearchType: SearchType? = null,
        val showCreateCustomerDialog: Boolean = false,
        val createCustomerInitialNationalId: String = "",
        val createCustomerInitialPhoneNumber: String = "",
    ) : CustomerState
}

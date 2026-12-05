package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface CustomerState : State {
    data class Init(
        val isSearching: Boolean = false,
        val isCreatingCustomer: Boolean = false,
        val operatorUserName: String = "",
        val customerInfo: CustomerInfo? = null,
        val isCustomerSelected: Boolean = false,
        val notFoundNationalId: String? = null,
        val showCreateCustomerDialog: Boolean = false,
        val createCustomerInitialNationalId: String = "",
    ) : CustomerState
}

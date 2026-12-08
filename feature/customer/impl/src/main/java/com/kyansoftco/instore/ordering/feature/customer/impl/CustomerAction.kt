package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel
import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface CustomerAction : Action<CustomerState> {
    data object Init : CustomerAction
    data object BackClicked : CustomerAction
    data object CreateCustomerClicked : CustomerAction
    data object DismissCreateCustomerDialog : CustomerAction
    data object DismissNotFoundDialog : CustomerAction
    data class SelectCustomer(val customer: CustomerInfo) : CustomerAction
    data class CreateCustomer(val customerInfo: CustomerInfo) : CustomerAction
    data class SearchCustomer(val searchCustomerModel: SearchCustomerModel) : CustomerAction
    data object Continue : CustomerAction
}

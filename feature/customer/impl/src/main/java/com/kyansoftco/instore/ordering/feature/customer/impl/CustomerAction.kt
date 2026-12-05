package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface CustomerAction : Action<CustomerState> {
    data object Init : CustomerAction
    data object BackClicked : CustomerAction
    data object CreateCustomerClicked : CustomerAction
    data object DismissCreateCustomerDialog : CustomerAction
    data object DismissNotFoundDialog : CustomerAction
    data object ToggleCustomerSelection : CustomerAction
    data class CreateCustomer(val customerInfo: CustomerInfo) : CustomerAction
    data class SearchCustomerByNationalId(val nationalId: String) : CustomerAction
    data object Continue : CustomerAction
}

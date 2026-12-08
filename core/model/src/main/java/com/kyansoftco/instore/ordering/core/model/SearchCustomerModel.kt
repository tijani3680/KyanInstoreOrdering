package com.kyansoftco.instore.ordering.core.model

data class SearchCustomerModel(
    val searchText: String,
    val searchType: SearchType,
) {
    enum class SearchType(val value: Int) {
        CUSTOMER_ID(0),
        MEMBER_ID(1),
        NATIONAL_SECURITY_CODE(2),
        FULL_NAME(3),
        PHONE_NUMBER(4),
    }
}

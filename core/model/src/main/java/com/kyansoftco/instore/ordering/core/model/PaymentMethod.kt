package com.kyansoftco.instore.ordering.core.model

data class PaymentMethod(
    val id: String,
    val tenderId: Long?,
    val category: PaymentMethodCategory,
    val terminalType: PaymentTerminalType,
    val title: String,
    val subtitle: String,
    val isEnabled: Boolean = true,
)

enum class PaymentMethodCategory(val displayName: String) {
    POS_TERMINAL(displayName = "کارتخوان"),
    WALLET(displayName = "کیف پول دیجیتال"),
    ONLINE_QR(displayName = "پرداخت آنلاین"),
}

enum class PaymentTerminalType {
    SAMAN_POS, // Linux tcp ip
    SAMAN_SMART_POS, // پوز جدید اندرویدی SmartPOS (PAX A920)
    BEH_PARDAKHT_MELLAT_SMART_POS, // پوز جدید اندرویدی به پرداخت ملت
    UNKNOWN,
}

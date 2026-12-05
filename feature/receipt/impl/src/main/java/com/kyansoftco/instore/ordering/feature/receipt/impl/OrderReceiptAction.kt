package com.kyansoftco.instore.ordering.feature.receipt.impl

import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface OrderReceiptAction : Action<OrderReceiptState>

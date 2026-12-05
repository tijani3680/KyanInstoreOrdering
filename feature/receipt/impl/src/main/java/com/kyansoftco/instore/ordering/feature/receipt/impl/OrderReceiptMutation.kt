package com.kyansoftco.instore.ordering.feature.receipt.impl

import com.kyansoftco.instore.ordering.core.ui.base.Mutation

sealed interface OrderReceiptMutation : Mutation<OrderReceiptState>

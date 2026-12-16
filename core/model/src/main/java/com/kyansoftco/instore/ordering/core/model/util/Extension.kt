package com.kyansoftco.instore.ordering.core.model.util

import java.math.BigDecimal
import java.math.RoundingMode

const val MONEY_SCALE: Int = 0

/** گرد کردن مبلغ پولی با HALF_UP. روی مقدار/موجودی استفاده نشود. */
fun BigDecimal.roundMoney(): BigDecimal = setScale(MONEY_SCALE, RoundingMode.HALF_UP)

package com.kyansoftco.kiosk.ordering.core.model.util

import java.math.BigDecimal
import java.math.RoundingMode

object TaxCalculator {

    private val HUNDRED = BigDecimal(100)

    /**
     * Calculates the combined tax + charge amount for [grossAmount].
     *
     * This is an exact port of the server formula (including its intermediate
     * rounding of the effective percent in the INCLUSIVE case), so results match
     * the server output.
     *
     * - [taxIncludedInSale] = false → effective percent = tax% + charge%
     * - [taxIncludedInSale] = true  → effective percent = p / (1 + p/100), rounded HALF_UP to 10 digits
     *
     * The combined amount is truncated (RoundingMode.DOWN) to a whole number, then
     * split into charge (HALF_UP to [localCurrencyDecimalDigits]) and tax (the rest).
     */
    fun getOverallTaxAmount(
        grossAmount: BigDecimal,
        taxIncludedInSale: Boolean,
        localCurrencyDecimalDigits: Int,
        taxPercent: BigDecimal,
        chargePercent: BigDecimal,
    ): BigDecimal {
        require(localCurrencyDecimalDigits >= 0) {
            "localCurrencyDecimalDigits must be >= 0"
        }

        val overallTaxPercent = taxPercent.add(chargePercent)

        if (overallTaxPercent.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO
        }

        if (grossAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO
        }

        val effectiveOverallTaxPercent = if (taxIncludedInSale) {
            overallTaxPercent.divide(
                BigDecimal.ONE.add(overallTaxPercent.divide(HUNDRED)),
                10,
                RoundingMode.HALF_UP,
            )
        } else {
            overallTaxPercent
        }

        val calculatedTaxAndCharge = effectiveOverallTaxPercent
            .multiply(grossAmount)
            .divide(HUNDRED)
            .setScale(0, RoundingMode.DOWN)

        val chargeAmount = if (taxIncludedInSale) {
            chargePercent
                .multiply(grossAmount.subtract(calculatedTaxAndCharge))
                .divide(HUNDRED)
        } else {
            chargePercent
                .multiply(grossAmount)
                .divide(HUNDRED)
        }

        val charge = calculatedTaxAndCharge.min(chargeAmount)
            .setScale(localCurrencyDecimalDigits, RoundingMode.HALF_UP)

        val tax = calculatedTaxAndCharge.subtract(charge)

        return tax.add(charge)
    }
}

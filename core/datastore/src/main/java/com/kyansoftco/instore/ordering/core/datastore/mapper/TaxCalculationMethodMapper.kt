package com.kyansoftco.instore.ordering.core.datastore.mapper

import com.kyansoftco.instore.ordering.core.datastore.TaxCalculationMethodProto
import com.kyansoftco.instore.ordering.core.model.TaxCalculationMethod

fun TaxCalculationMethod.asProto(): TaxCalculationMethodProto {
    return when (this) {
        TaxCalculationMethod.INCLUSIVE -> TaxCalculationMethodProto.TAX_CALCULATION_METHOD_INCLUSIVE
        TaxCalculationMethod.EXCLUSIVE -> TaxCalculationMethodProto.TAX_CALCULATION_METHOD_EXCLUSIVE
    }
}

fun TaxCalculationMethodProto.asExternalModel(): TaxCalculationMethod {
    return when (this) {
        TaxCalculationMethodProto.TAX_CALCULATION_METHOD_EXCLUSIVE -> TaxCalculationMethod.EXCLUSIVE

        TaxCalculationMethodProto.TAX_CALCULATION_METHOD_INCLUSIVE,
        TaxCalculationMethodProto.UNRECOGNIZED,
        -> TaxCalculationMethod.INCLUSIVE
    }
}

package com.example.autotax.models

import java.io.Serializable

data class TaxResult(
    val customsFee: Double,
    val exciseTax: Double,
    val recycleFee: Double,
    val vat: Double,
    val customsDuty: Double,
    val totalTax: Double,
    val totalWithCarCost: Double
) : Serializable

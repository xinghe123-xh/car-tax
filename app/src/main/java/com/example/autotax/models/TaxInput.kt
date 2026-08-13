package com.example.autotax.models

data class TaxInput(
    val userType: UserType,
    val ageGroup: AgeGroup,
    val engineType: EngineType,
    val power: Double,
    val powerUnit: PowerUnit,
    val displacement: Int,
    val carCost: Double,
    val currency: Currency
)

enum class UserType { PERSONAL, RESALE, LEGAL }
enum class AgeGroup { WITHIN_3, BETWEEN_3_5, BETWEEN_5_7, OVER_7 }
enum class EngineType { PETROL, DIESEL, ELECTRIC, HYBRID, RANGE_EXTENDER }
enum class PowerUnit { KW, HP }
enum class Currency { RUB, USD, EUR, CNY }

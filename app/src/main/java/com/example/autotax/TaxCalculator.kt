package com.example.autotax

import com.example.autotax.models.*

object TaxCalculator {
    // ---------- 报关费（卢布） ----------
    fun calcCustomsFee(carCostRub: Double): Double = when {
        carCostRub <= 200_000 -> 775.0
        carCostRub <= 450_000 -> 1550.0
        carCostRub <= 1_200_000 -> 3100.0
        carCostRub <= 2_700_000 -> 8530.0
        carCostRub <= 4_200_000 -> 12000.0
        carCostRub <= 5_500_000 -> 15500.0
        carCostRub <= 7_000_000 -> 20000.0
        carCostRub <= 8_000_000 -> 23000.0
        carCostRub <= 9_000_000 -> 25000.0
        carCostRub <= 10_000_000 -> 27000.0
        else -> 30000.0
    }

    // ---------- 报废处理费 ----------
    fun calcRecycleFee(age: AgeGroup, engine: EngineType, displacement: Int): Double {
        val baseRate = 20000.0
        val coeff = when {
            engine == EngineType.ELECTRIC -> if (age == AgeGroup.WITHIN_3) 1.63 else 6.1
            displacement <= 1000 -> if (age == AgeGroup.WITHIN_3) 2.41 else 6.15
            displacement <= 2000 -> if (age == AgeGroup.WITHIN_3) 8.92 else 15.69
            displacement <= 3000 -> if (age == AgeGroup.WITHIN_3) 14.08 else 24.01
            displacement <= 3500 -> if (age == AgeGroup.WITHIN_3) 12.98 else 28.5
            else -> if (age == AgeGroup.WITHIN_3) 22.25 else 35.01
        }
        return baseRate * coeff
    }

    // 个人自用优惠（固定费用）
    fun applyPersonalDiscount(age: AgeGroup, displacement: Int, powerHP: Double, userType: UserType): Double? {
        if (userType == UserType.PERSONAL && displacement <= 3000 && powerHP <= 160) {
            return if (age == AgeGroup.WITHIN_3) 3400.0 else 5200.0
        }
        return null
    }

    // ---------- 消费税 ----------
    fun calcExciseTax(powerHP: Double, engineType: EngineType): Double {
        if (engineType == EngineType.ELECTRIC) return 0.0
        return when {
            powerHP <= 90 -> 0.0
            powerHP <= 150 -> 55.0 * powerHP
            powerHP <= 200 -> 53.0 * powerHP
            powerHP <= 300 -> 869.0 * powerHP
            powerHP <= 400 -> 1482.0 * powerHP
            powerHP <= 500 -> 1534.0 * powerHP
            else -> 1584.0 * powerHP
        }
    }

    // ---------- 增值税（仅车龄≤3年征收） ----------
    fun calcVat(carCostRub: Double, excise: Double, duty: Double, age: AgeGroup): Double {
        return if (age == AgeGroup.WITHIN_3) (carCostRub + excise + duty) * 0.20 else 0.0
    }

    // ---------- 关税（核心修正） ----------
    fun calcCustomsDuty(input: TaxInput, carCostRub: Double, eurRate: Double): Double {
        val age = input.ageGroup
        val disp = input.displacement
        val engine = input.engineType
        val user = input.userType

        // ---- 自然人（个人自用） ----
        if (user == UserType.PERSONAL) {
            val priceEur = carCostRub / eurRate
            if (age == AgeGroup.WITHIN_3) {
                val percentRate = when {
                    priceEur <= 8500 -> 0.54
                    priceEur <= 16700 -> 0.48
                    priceEur <= 42300 -> 0.48
                    priceEur <= 84500 -> 0.48
                    priceEur <= 169000 -> 0.48
                    else -> 0.50
                }
                val perCmRate = when {
                    priceEur <= 8500 -> 2.5
                    priceEur <= 16700 -> 3.5
                    priceEur <= 42300 -> 5.5
                    priceEur <= 84500 -> 7.5
                    priceEur <= 169000 -> 15.0
                    else -> 20.0
                }
                val byPercent = carCostRub * percentRate
                val byCm = disp * perCmRate * eurRate
                return maxOf(byPercent, byCm)
            } else {
                // 超过3年：区分3-5年和5年以上
                val rate = when {
                    age == AgeGroup.BETWEEN_3_5 -> when {
                        disp <= 1000 -> 1.5
                        disp <= 1500 -> 1.7
                        disp <= 1800 -> 2.5
                        disp <= 2300 -> 2.7
                        disp <= 3000 -> 3.0
                        else -> 3.6
                    }
                    else -> { // 5-7年 或 7年以上 使用5年以上费率
                        when {
                            disp <= 1000 -> 3.0
                            disp <= 1500 -> 3.2
                            disp <= 1800 -> 3.5
                            disp <= 2300 -> 4.8
                            disp <= 3000 -> 5.0
                            else -> 5.7
                        }
                    }
                }
                return disp * rate * eurRate
            }
        }

        // ---- 法人 或 个人转售 ----
        // 3年以内：百分比
        if (age == AgeGroup.WITHIN_3) {
            val rate = when (engine) {
                EngineType.PETROL -> when {
                    disp <= 1000 -> 0.15
                    disp <= 1500 -> 0.15
                    disp <= 1800 -> 0.15
                    disp <= 2300 -> 0.15
                    disp <= 3000 -> 0.155
                    else -> 0.125
                }
                EngineType.DIESEL -> 0.15
                else -> 0.15
            }
            return carCostRub * rate
        }

        // 3-5年 或 5-7年：百分比 + 每cm³取大值
        if (age == AgeGroup.BETWEEN_3_5 || age == AgeGroup.BETWEEN_5_7) {
            val percent = when {
                // 5-7年汽油且排量≤1000 特殊：0%
                age == AgeGroup.BETWEEN_5_7 && engine == EngineType.PETROL && disp <= 1000 -> 0.0
                else -> 0.20
            }
            val minPerCm = when (engine) {
                EngineType.PETROL -> when {
                    disp <= 1000 -> 0.36
                    disp <= 1500 -> 0.4
                    disp <= 1800 -> 0.36
                    disp <= 2300 -> 0.44
                    disp <= 3000 -> 0.44
                    else -> 0.8
                }
                EngineType.DIESEL -> when {
                    disp <= 1500 -> 0.32
                    disp <= 2500 -> 0.4
                    else -> 0.8
                }
                else -> 0.36
            }
            val byPercent = carCostRub * percent
            val byCm = disp * minPerCm * eurRate
            return maxOf(byPercent, byCm)
        }

        // 7年以上：只按每cm³
        if (age == AgeGroup.OVER_7) {
            val rate = when (engine) {
                EngineType.PETROL -> when {
                    disp <= 1000 -> 1.4
                    disp <= 1500 -> 1.5
                    disp <= 1800 -> 1.6
                    disp <= 2300 -> 2.2
                    disp <= 3000 -> 2.2
                    else -> 3.2
                }
                EngineType.DIESEL -> when {
                    disp <= 1500 -> 1.5
                    disp <= 2500 -> 2.2
                    else -> 3.2
                }
                else -> 1.5
            }
            return disp * rate * eurRate
        }
        return 0.0
    }

    // ---------- 总计算入口 ----------
    fun calculate(input: TaxInput, rates: Map<String, Double>): TaxResult {
        val rubRate = when (input.currency) {
            Currency.RUB -> 1.0
            Currency.USD -> rates["USD"] ?: 1.0
            Currency.EUR -> rates["EUR"] ?: 1.0
            Currency.CNY -> rates["CNY"] ?: 1.0
        }
        val carCostRub = input.carCost * rubRate
        val powerHP = if (input.powerUnit == PowerUnit.KW) input.power * 1.35962 else input.power
        val eurRate = rates["EUR"] ?: 1.0

        val duty = calcCustomsDuty(input, carCostRub, eurRate)
        val excise = calcExciseTax(powerHP, input.engineType)
        var recycle = calcRecycleFee(input.ageGroup, input.engineType, input.displacement)
        applyPersonalDiscount(input.ageGroup, input.displacement, powerHP, input.userType)?.let {
            recycle = it
        }
        val vat = calcVat(carCostRub, excise, duty, input.ageGroup)
        val customsFee = calcCustomsFee(carCostRub)

        val totalTax = customsFee + excise + recycle + vat + duty
        val totalWithCost = totalTax + carCostRub

        return TaxResult(customsFee, excise, recycle, vat, duty, totalTax, totalWithCost)
    }
}

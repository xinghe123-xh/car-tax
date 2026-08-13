package com.example.autotax

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.autotax.databinding.ActivityMainBinding
import com.example.autotax.models.*
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var rates = mapOf<String, Double>()
    private val powerUnitMap = mapOf(0 to PowerUnit.KW, 1 to PowerUnit.HP)
    private val currencyMap = mapOf(0 to Currency.RUB, 1 to Currency.USD, 2 to Currency.EUR, 3 to Currency.CNY)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 加载汇率
        lifecycleScope.launch {
            rates = CurrencyFetcher.fetchRates()
            updateRateDisplay()
        }

        binding.calcButton.setOnClickListener {
            val input = collectInput()
            if (input != null) {
                val result = TaxCalculator.calculate(input, rates)
                val intent = Intent(this, ResultActivity::class.java).apply {
                    putExtra("result", result)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "请完整填写所有选项并确保数值有效", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun collectInput(): TaxInput? {
        // 用户类型
        val userType = when (binding.userTypeGroup.checkedRadioButtonId) {
            R.id.personal -> UserType.PERSONAL
            R.id.resale -> UserType.RESALE
            R.id.legal -> UserType.LEGAL
            else -> return null
        }
        // 年龄
        val age = when (binding.ageGroup.checkedRadioButtonId) {
            R.id.age3 -> AgeGroup.WITHIN_3
            R.id.age35 -> AgeGroup.BETWEEN_3_5
            R.id.age57 -> AgeGroup.BETWEEN_5_7
            R.id.age7 -> AgeGroup.OVER_7
            else -> return null
        }
        // 发动机
        val engine = when (binding.engineGroup.checkedRadioButtonId) {
            R.id.enginePetrol -> EngineType.PETROL
            R.id.engineDiesel -> EngineType.DIESEL
            R.id.engineElectric -> EngineType.ELECTRIC
            R.id.engineHybrid -> EngineType.HYBRID
            R.id.engineRange -> EngineType.RANGE_EXTENDER
            else -> return null
        }
        // 功率
        val powerStr = binding.powerInput.text.toString()
        if (powerStr.isEmpty()) return null
        val power = powerStr.toDoubleOrNull() ?: return null
        val powerUnit = powerUnitMap[binding.powerUnitSpinner.selectedItemPosition] ?: return null
        // 排量
        val dispStr = binding.displacementInput.text.toString()
        if (dispStr.isEmpty()) return null
        val displacement = dispStr.toIntOrNull() ?: return null
        if (displacement <= 0) return null
        // 成本
        val costStr = binding.costInput.text.toString()
        if (costStr.isEmpty()) return null
        val cost = costStr.toDoubleOrNull() ?: return null
        val currency = currencyMap[binding.currencySpinner.selectedItemPosition] ?: return null

        return TaxInput(userType, age, engine, power, powerUnit, displacement, cost, currency)
    }

    private fun updateRateDisplay() {
        val text = """
            美元兑卢布: ${rates["USD"]?.let { String.format("%.2f", it) } ?: "--"}
            欧元兑卢布: ${rates["EUR"]?.let { String.format("%.2f", it) } ?: "--"}
            人民币兑卢布: ${rates["CNY"]?.let { String.format("%.2f", it) } ?: "--"}
        """.trimIndent()
        binding.rateDisplay.text = text
    }
}
}

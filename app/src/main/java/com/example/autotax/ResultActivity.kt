package com.example.autotax

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.autotax.models.TaxResult

class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val result = intent.getSerializableExtra("result") as? TaxResult
        if (result == null) {
            Toast.makeText(this, "数据错误", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<TextView>(R.id.resultCustomsFee).text = "1. 海关手续费: ${String.format("%.2f", result.customsFee)} 卢布"
        findViewById<TextView>(R.id.resultExcise).text = "2. 消费税: ${String.format("%.2f", result.exciseTax)} 卢布"
        findViewById<TextView>(R.id.resultRecycle).text = "3. 报废处理费: ${String.format("%.2f", result.recycleFee)} 卢布"
        findViewById<TextView>(R.id.resultVat).text = "4. 增值税: ${String.format("%.2f", result.vat)} 卢布"
        findViewById<TextView>(R.id.resultDuty).text = "5. 海关关税: ${String.format("%.2f", result.customsDuty)} 卢布"
        findViewById<TextView>(R.id.resultTotalTax).text = "税费合计: ${String.format("%.2f", result.totalTax)} 卢布"
        findViewById<TextView>(R.id.resultTotalWithCost).text = "税费+汽车成本: ${String.format("%.2f", result.totalWithCarCost)} 卢布"
    }
}

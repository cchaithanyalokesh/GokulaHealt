package com.example.golkulahealth

import android.graphics.Color
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MilkChartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_milk_chart)

        val tvTotal = findViewById<TextView>(R.id.tvTotalMilkAll)
        val container = findViewById<LinearLayout>(R.id.milkRecordsContainer)
        val db = AppDatabase.getDatabase(this)

        CoroutineScope(Dispatchers.IO).launch {
            val records = db.appDao().getAllMilkRecords()
            val total = records.sumOf { it.totalMilk.toDouble() }
            runOnUiThread {
                tvTotal.text = "Total Milk: ${total}L"
                container.removeAllViews()
                if (records.isEmpty()) {
                    val tv = TextView(this@MilkChartActivity)
                    tv.text = "No milk records found!\nAdd records in Milk Diary."
                    tv.textSize = 14f
                    tv.setTextColor(Color.parseColor("#888888"))
                    tv.setPadding(16, 32, 16, 32)
                    container.addView(tv)
                    return@runOnUiThread
                }
                for (r in records.reversed()) {
                    val tv = TextView(this@MilkChartActivity)
                    tv.text = "🥛 ${r.cattleName}\n📅 ${r.date}\n" +
                            "🌅 Morning: ${r.morningMilk}L  " +
                            "🌙 Evening: ${r.eveningMilk}L\n" +
                            "✅ Total: ${r.totalMilk}L"
                    tv.textSize = 14f
                    tv.setTextColor(Color.WHITE)
                    tv.setPadding(16, 12, 16, 12)
                    tv.setBackgroundColor(Color.parseColor("#2C2C2C"))
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                    params.setMargins(0, 0, 0, 12)
                    tv.layoutParams = params
                    container.addView(tv)
                }
            }
        }
    }
}
package com.example.golkulahealth

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MilkDiaryActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var container: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_milk_diary)

        val etCattle = findViewById<EditText>(R.id.etMilkCattleName)
        val etDate = findViewById<EditText>(R.id.etDate)
        val etMorning = findViewById<EditText>(R.id.etMorningMilk)
        val etEvening = findViewById<EditText>(R.id.etEveningMilk)
        val tvTotal = findViewById<TextView>(R.id.tvTotalMilk)
        val btnSave = findViewById<Button>(R.id.btnSaveMilk)
        container = findViewById(R.id.savedMilkContainer)
        db = AppDatabase.getDatabase(this)

        fun updateTotal() {
            val m = etMorning.text.toString().toFloatOrNull() ?: 0f
            val e = etEvening.text.toString().toFloatOrNull() ?: 0f
            tvTotal.text = "Total: ${m + e} litres"
        }

        etMorning.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = updateTotal()
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        etEvening.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = updateTotal()
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        loadRecords()

        btnSave.setOnClickListener {
            val cattle = etCattle.text.toString().trim()
            val date = etDate.text.toString().trim()
            val morning = etMorning.text.toString().trim()
            val evening = etEvening.text.toString().trim()
            if (cattle.isEmpty() || date.isEmpty() ||
                morning.isEmpty() || evening.isEmpty()) {
                Toast.makeText(this,
                    "Please fill all fields!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val m = morning.toFloat()
            val e = evening.toFloat()
            val total = m + e
            CoroutineScope(Dispatchers.IO).launch {
                db.appDao().insertMilkRecord(
                    MilkRecord(cattleName=cattle, date=date,
                        morningMilk=m, eveningMilk=e,
                        totalMilk=total))
                runOnUiThread {
                    Toast.makeText(this@MilkDiaryActivity,
                        "✅ Milk saved! Total: ${total}L",
                        Toast.LENGTH_SHORT).show()
                    etCattle.text.clear()
                    etDate.text.clear()
                    etMorning.text.clear()
                    etEvening.text.clear()
                    tvTotal.text = "Total: 0.0 litres"
                    loadRecords()
                }
            }
        }
    }

    private fun loadRecords() {
        CoroutineScope(Dispatchers.IO).launch {
            val list = db.appDao().getAllMilkRecords()
            runOnUiThread {
                container.removeAllViews()
                if (list.isEmpty()) {
                    val tv = TextView(this@MilkDiaryActivity)
                    tv.text = "No milk records yet!"
                    tv.setTextColor(Color.parseColor("#888888"))
                    tv.setPadding(16, 16, 16, 16)
                    container.addView(tv)
                    return@runOnUiThread
                }
                for (r in list.reversed()) {
                    val row = LinearLayout(this@MilkDiaryActivity)
                    row.orientation = LinearLayout.HORIZONTAL
                    val rp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                    rp.setMargins(0, 0, 0, 8)
                    row.layoutParams = rp
                    row.setBackgroundColor(Color.parseColor("#2C2C2C"))
                    row.setPadding(16, 12, 16, 12)

                    val tv = TextView(this@MilkDiaryActivity)
                    tv.text = "🥛 ${r.cattleName} | ${r.date}\nTotal: ${r.totalMilk}L"
                    tv.textSize = 13f
                    tv.setTextColor(Color.WHITE)
                    val tp = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    tv.layoutParams = tp

                    val btn = Button(this@MilkDiaryActivity)
                    btn.text = "❌"
                    btn.textSize = 11f
                    btn.setBackgroundColor(Color.parseColor("#FF4444"))
                    btn.setTextColor(Color.WHITE)
                    btn.setPadding(8, 4, 8, 4)
                    btn.setOnClickListener {
                        CoroutineScope(Dispatchers.IO).launch {
                            db.appDao().deleteMilkRecord(r)
                            runOnUiThread {
                                Toast.makeText(this@MilkDiaryActivity,
                                    "Deleted!", Toast.LENGTH_SHORT).show()
                                loadRecords()
                            }
                        }
                    }
                    row.addView(tv)
                    row.addView(btn)
                    container.addView(row)
                }
            }
        }
    }
}
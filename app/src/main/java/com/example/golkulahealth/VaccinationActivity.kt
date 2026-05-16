package com.example.golkulahealth

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class VaccinationActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var container: LinearLayout
    private var selectedVaccine = "FMD Vaccine"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vaccination)

        createNotificationChannel()

        val etCattle = findViewById<EditText>(R.id.etVacCattleName)
        val spinnerVaccine = findViewById<Spinner>(R.id.spinnerVaccine)
        val spinnerDayGiven = findViewById<Spinner>(R.id.spinnerDayGiven)
        val spinnerMonthGiven = findViewById<Spinner>(R.id.spinnerMonthGiven)
        val spinnerYearGiven = findViewById<Spinner>(R.id.spinnerYearGiven)
        val spinnerDayDue = findViewById<Spinner>(R.id.spinnerDayDue)
        val spinnerMonthDue = findViewById<Spinner>(R.id.spinnerMonthDue)
        val spinnerYearDue = findViewById<Spinner>(R.id.spinnerYearDue)
        val btnSave = findViewById<Button>(R.id.btnSaveVaccination)
        container = findViewById(R.id.savedVaccinationContainer)
        db = AppDatabase.getDatabase(this)

        // Vaccine list
        val vaccines = listOf(
            "FMD Vaccine",
            "Brucellosis Vaccine",
            "HS Vaccine",
            "BQ Vaccine",
            "Anthrax Vaccine",
            "PPR Vaccine",
            "Theileriosis Vaccine",
            "Rabies Vaccine",
            "IBR Vaccine",
            "Leptospirosis Vaccine",
            "Deworming",
            "Tick Treatment",
            "Vitamin Supplement",
            "Calcium Supplement",
            "Other"
        )

        val months = listOf(
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
        )

        val days = (1..31).map { it.toString() }
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear..currentYear + 5).map { it.toString() }

        // Setup vaccine spinner
        setupSpinner(spinnerVaccine, vaccines) { selectedVaccine = it }

        // Setup date spinners
        setupSpinner(spinnerDayGiven, days) {}
        setupSpinner(spinnerMonthGiven, months) {}
        setupSpinner(spinnerYearGiven, years) {}
        setupSpinner(spinnerDayDue, days) {}
        setupSpinner(spinnerMonthDue, months) {}
        setupSpinner(spinnerYearDue, years) {}

        // Set current date as default
        val cal = Calendar.getInstance()
        spinnerDayGiven.setSelection(cal.get(Calendar.DAY_OF_MONTH) - 1)
        spinnerMonthGiven.setSelection(cal.get(Calendar.MONTH))
        spinnerDayDue.setSelection(cal.get(Calendar.DAY_OF_MONTH) - 1)
        spinnerMonthDue.setSelection(cal.get(Calendar.MONTH))

        loadVaccinations()

        btnSave.setOnClickListener {
            val cattle = etCattle.text.toString().trim()

            if (cattle.isEmpty()) {
                Toast.makeText(this,
                    "Please enter cattle name!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dayGiven = spinnerDayGiven.selectedItem.toString()
            val monthGiven = spinnerMonthGiven.selectedItemPosition + 1
            val yearGiven = spinnerYearGiven.selectedItem.toString()
            val dateGiven = "$dayGiven/${monthGiven}/$yearGiven"

            val dayDue = spinnerDayDue.selectedItem.toString()
            val monthDue = spinnerMonthDue.selectedItemPosition + 1
            val yearDue = spinnerYearDue.selectedItem.toString()
            val nextDue = "$dayDue/${monthDue}/$yearDue"

            CoroutineScope(Dispatchers.IO).launch {
                db.appDao().insertVaccination(
                    Vaccination(
                        cattleName = cattle,
                        vaccineName = selectedVaccine,
                        dateGiven = dateGiven,
                        nextDue = nextDue
                    )
                )
                runOnUiThread {
                    Toast.makeText(
                        this@VaccinationActivity,
                        "Vaccination saved! Due: $nextDue",
                        Toast.LENGTH_LONG
                    ).show()
                    scheduleNotification(cattle, selectedVaccine, nextDue)
                    etCattle.text.clear()
                    spinnerVaccine.setSelection(0)
                    loadVaccinations()
                }
            }
        }
    }

    private fun setupSpinner(
        spinner: Spinner,
        items: List<String>,
        onSelected: (String) -> Unit
    ) {
        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            items
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val view = super.getView(position, convertView, parent)
                (view as TextView).setTextColor(Color.WHITE)
                view.setBackgroundColor(Color.parseColor("#2C2C2C"))
                view.textSize = 13f
                return view
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val view = super.getDropDownView(
                    position, convertView, parent)
                (view as TextView).setTextColor(Color.WHITE)
                view.setBackgroundColor(Color.parseColor("#2C2C2C"))
                view.setPadding(16, 16, 16, 16)
                view.textSize = 13f
                return view
            }
        }

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    onSelected(items[position])
                    (view as? TextView)?.setTextColor(Color.WHITE)
                }
                override fun onNothingSelected(
                    parent: AdapterView<*>?) {}
            }
    }

    private fun loadVaccinations() {
        CoroutineScope(Dispatchers.IO).launch {
            val list = db.appDao().getAllVaccinations()
            runOnUiThread {
                container.removeAllViews()
                if (list.isEmpty()) {
                    val tv = TextView(this@VaccinationActivity)
                    tv.text = "No vaccinations recorded yet!"
                    tv.setTextColor(Color.parseColor("#888888"))
                    tv.setPadding(16, 16, 16, 16)
                    container.addView(tv)
                    return@runOnUiThread
                }
                for (v in list) {
                    val row = LinearLayout(this@VaccinationActivity)
                    row.orientation = LinearLayout.HORIZONTAL
                    val rp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    rp.setMargins(0, 0, 0, 8)
                    row.layoutParams = rp
                    row.setBackgroundColor(Color.parseColor("#2C2C2C"))
                    row.setPadding(16, 12, 16, 12)

                    val tv = TextView(this@VaccinationActivity)
                    tv.text = "💉 ${v.cattleName}\n" +
                            "Vaccine: ${v.vaccineName}\n" +
                            "Given: ${v.dateGiven} | Next: ${v.nextDue}"
                    tv.textSize = 13f
                    tv.setTextColor(Color.WHITE)
                    val tp = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                    tv.layoutParams = tp

                    val btn = Button(this@VaccinationActivity)
                    btn.text = "DEL"
                    btn.textSize = 11f
                    btn.setBackgroundColor(Color.parseColor("#FF4444"))
                    btn.setTextColor(Color.WHITE)
                    btn.setPadding(8, 4, 8, 4)
                    btn.setOnClickListener {
                        CoroutineScope(Dispatchers.IO).launch {
                            db.appDao().deleteVaccination(v)
                            runOnUiThread {
                                Toast.makeText(
                                    this@VaccinationActivity,
                                    "Deleted!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                loadVaccinations()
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

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "vaccination_channel",
                "Vaccination Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(
                NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun scheduleNotification(
        cattle: String,
        vaccine: String,
        dueDate: String
    ) {
        try {
            val parts = dueDate.split("/")
            if (parts.size != 3) return

            val cal = Calendar.getInstance()
            cal.set(
                parts[2].toInt(),
                parts[1].toInt() - 1,
                parts[0].toInt(),
                9, 0, 0
            )

            val intent = Intent(
                this, VaccinationReceiver::class.java
            ).apply {
                putExtra("cattle", cattle)
                putExtra("vaccine", vaccine)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                this,
                System.currentTimeMillis().toInt(),
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager = getSystemService(
                Context.ALARM_SERVICE) as AlarmManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        cal.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        cal.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
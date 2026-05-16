package com.example.golkulahealth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnCattleProfile).setOnClickListener {
            startActivity(Intent(this, CattleProfileActivity::class.java))
        }
        findViewById<Button>(R.id.btnMilkDiary).setOnClickListener {
            startActivity(Intent(this, MilkDiaryActivity::class.java))
        }
        findViewById<Button>(R.id.btnVaccination).setOnClickListener {
            startActivity(Intent(this, VaccinationActivity::class.java))
        }
        findViewById<Button>(R.id.btnHealthTips).setOnClickListener {
            startActivity(Intent(this, AIHealthTipsActivity::class.java))
        }
        findViewById<Button>(R.id.btnMilkChart).setOnClickListener {
            startActivity(Intent(this, MilkChartActivity::class.java))
        }
    }
}
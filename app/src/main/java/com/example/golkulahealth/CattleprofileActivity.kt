package com.example.golkulahealth

import android.graphics.Color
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

class CattleProfileActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var container: LinearLayout
    private var selectedBreed = "Holstein Friesian"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cattle_profile)

        val etName = findViewById<EditText>(R.id.etCattleName)
        val etAge = findViewById<EditText>(R.id.etAge)
        val etTagId = findViewById<EditText>(R.id.etTagId)
        val btnSave = findViewById<Button>(R.id.btnSaveCattle)
        val spinnerBreed = findViewById<Spinner>(R.id.spinnerBreed)
        container = findViewById(R.id.savedProfilesContainer)
        db = AppDatabase.getDatabase(this)

        // Breed list
        val breeds = listOf(
            "Holstein Friesian",
            "Jersey",
            "Gir",
            "Sahiwal",
            "Red Sindhi",
            "Murrah Buffalo",
            "Surti Buffalo",
            "Mehsana Buffalo",
            "Tharparkar",
            "Hariana",
            "Kankrej",
            "Deoni",
            "Ongole",
            "Crossbred HF",
            "Crossbred Jersey",
            "Other"
        )

        val breedAdapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            breeds
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                (view as TextView).setTextColor(Color.WHITE)
                view.setBackgroundColor(Color.parseColor("#2C2C2C"))
                view.textSize = 14f
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                (view as TextView).setTextColor(Color.WHITE)
                view.setBackgroundColor(Color.parseColor("#2C2C2C"))
                view.setPadding(16, 16, 16, 16)
                view.textSize = 14f
                return view
            }
        }

        breedAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item)
        spinnerBreed.adapter = breedAdapter

        spinnerBreed.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?,
                                            view: View?, position: Int, id: Long) {
                    selectedBreed = breeds[position]
                    (view as? TextView)?.setTextColor(Color.WHITE)
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        loadProfiles()

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val age = etAge.text.toString().trim()
            val tagId = etTagId.text.toString().trim()

            if (name.isEmpty() || age.isEmpty() || tagId.isEmpty()) {
                Toast.makeText(this,
                    "Please fill all fields!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                db.appDao().insertCattle(
                    Cattle(
                        name = name,
                        breed = selectedBreed,
                        age = age,
                        tagId = tagId
                    )
                )
                runOnUiThread {
                    Toast.makeText(
                        this@CattleProfileActivity,
                        "Cattle profile saved!",
                        Toast.LENGTH_SHORT
                    ).show()
                    etName.text.clear()
                    etAge.text.clear()
                    etTagId.text.clear()
                    spinnerBreed.setSelection(0)
                    loadProfiles()
                }
            }
        }
    }

    private fun loadProfiles() {
        CoroutineScope(Dispatchers.IO).launch {
            val list = db.appDao().getAllCattle()
            runOnUiThread {
                container.removeAllViews()
                if (list.isEmpty()) {
                    val tv = TextView(this@CattleProfileActivity)
                    tv.text = "No cattle registered yet!"
                    tv.setTextColor(Color.parseColor("#888888"))
                    tv.setPadding(16, 16, 16, 16)
                    container.addView(tv)
                    return@runOnUiThread
                }
                for (c in list) {
                    val row = LinearLayout(this@CattleProfileActivity)
                    row.orientation = LinearLayout.HORIZONTAL
                    val rp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    rp.setMargins(0, 0, 0, 8)
                    row.layoutParams = rp
                    row.setBackgroundColor(Color.parseColor("#2C2C2C"))
                    row.setPadding(16, 12, 16, 12)

                    val tv = TextView(this@CattleProfileActivity)
                    tv.text = "🐮 ${c.name}\n" +
                            "Breed: ${c.breed}\n" +
                            "Age: ${c.age} yrs | Tag: ${c.tagId}"
                    tv.textSize = 13f
                    tv.setTextColor(Color.WHITE)
                    val tp = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                    tv.layoutParams = tp

                    val btn = Button(this@CattleProfileActivity)
                    btn.text = "DEL"
                    btn.textSize = 11f
                    btn.setBackgroundColor(Color.parseColor("#FF4444"))
                    btn.setTextColor(Color.WHITE)
                    btn.setPadding(8, 4, 8, 4)
                    btn.setOnClickListener {
                        CoroutineScope(Dispatchers.IO).launch {
                            db.appDao().deleteCattle(c)
                            runOnUiThread {
                                Toast.makeText(
                                    this@CattleProfileActivity,
                                    "Deleted!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                loadProfiles()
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
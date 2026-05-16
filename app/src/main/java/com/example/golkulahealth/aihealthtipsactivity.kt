package com.example.golkulahealth

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AIHealthTipsActivity : AppCompatActivity() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_health_tips)

        val etSymptoms = findViewById<EditText>(R.id.etSymptoms)
        val btnGetTips = findViewById<Button>(R.id.btnGetTips)
        val tvResult = findViewById<TextView>(R.id.tvAIResult)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        btnGetTips.setOnClickListener {
            val symptoms = etSymptoms.text.toString().trim()
            if (symptoms.isEmpty()) {
                Toast.makeText(this,
                    "Please describe symptoms!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            progressBar.visibility = View.VISIBLE
            tvResult.text = "Getting AI health tips..."
            btnGetTips.isEnabled = false

            CoroutineScope(Dispatchers.IO).launch {
                val result = getAIResponse(symptoms)
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    btnGetTips.isEnabled = true
                    tvResult.text = result
                }
            }
        }
    }

    private fun getAIResponse(symptoms: String): String {
        return try {
            val apiKey = getString(R.string.gemini_api_key)
            val prompt = "You are a veterinary health assistant " +
                    "for dairy cattle farmers in India. " +
                    "Symptoms: $symptoms\n\n" +
                    "Give:\n1. Likely condition\n" +
                    "2. Immediate steps\n3. Home remedies\n" +
                    "4. When to call vet\n5. Prevention tips"

            val textPart = JSONObject().put("text", prompt)
            val partsArray = JSONArray().put(textPart)
            val contentObject = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObject)
            val requestBody = JSONObject().put("contents", contentsArray)

            val url = "https://generativelanguage.googleapis.com/" +
                    "v1beta/models/gemini-1.5-flash-latest:" +
                    "generateContent?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .post(requestBody.toString()
                    .toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""

            if (body.contains("\"error\"")) {
                return getSmartOfflineTips(symptoms)
            }

            val json = JSONObject(body)
            json.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

        } catch (e: Exception) {
            getSmartOfflineTips(symptoms)
        }
    }

    private fun getSmartOfflineTips(symptoms: String): String {
        val s = symptoms.lowercase()
        return when {
            s.contains("fever") || s.contains("temperature") ||
                    s.contains("hot") ->
                "🌡️ Fever\n\n1. Cool shaded area\n" +
                        "2. Fresh cold water\n3. Wet cloth on forehead\n" +
                        "4. Monitor every 4 hours\n5. Reduce activity\n\n" +
                        "⚠️ Call vet if over 104°F!"

            s.contains("milk") || s.contains("production") ->
                "🥛 Low Milk\n\n1. Check feed quality\n" +
                        "2. 50-60L water daily\n3. Check for mastitis\n" +
                        "4. Regular milking schedule\n5. Mineral supplements\n\n" +
                        "⚠️ Sudden drop = call vet!"

            s.contains("cough") || s.contains("breath") ->
                "🫁 Respiratory\n\n1. Ventilated area\n" +
                        "2. Check nasal discharge\n3. Keep warm and dry\n" +
                        "4. Isolate from others\n\n" +
                        "⚠️ Difficulty breathing = vet immediately!"

            s.contains("diarrhea") || s.contains("loose") ->
                "💊 Diarrhea\n\n1. Rehydration solution\n" +
                        "2. Clean water always\n3. Isolate animal\n" +
                        "4. Check feed for spoilage\n\n" +
                        "⚠️ Over 24hrs = call vet!"

            s.contains("lame") || s.contains("leg") ||
                    s.contains("limp") ->
                "🦵 Lameness\n\n1. Check hooves for injury\n" +
                        "2. Clean affected leg\n3. Soft bedding\n" +
                        "4. Limit movement\n5. Apply antiseptic\n\n" +
                        "⚠️ Cannot walk = vet immediately!"

            s.contains("eat") || s.contains("appetite") ->
                "🌾 Loss of Appetite\n\n1. Check mouth for injuries\n" +
                        "2. Check feed for mold\n3. Fresh green fodder\n" +
                        "4. Check water quality\n\n" +
                        "⚠️ 2+ days not eating = call vet!"

            s.contains("skin") || s.contains("wound") ||
                    s.contains("injury") ->
                "🩹 Skin/Wound\n\n1. Clean the wound\n" +
                        "2. Apply antiseptic\n3. Keep dry and clean\n" +
                        "4. Prevent flies\n5. Check for ticks\n\n" +
                        "⚠️ Deep wounds need vet!"

            s.contains("pregnant") || s.contains("calving") ->
                "🐄 Pregnancy\n\n1. Clean quiet space\n" +
                        "2. Proper nutrition\n3. Monitor closely\n" +
                        "4. Fresh water available\n5. Clean bedding\n\n" +
                        "⚠️ Difficult delivery = vet immediately!"

            else ->
                "🐮 General Health Tips\n\n" +
                        "1. Fresh clean water always\n" +
                        "2. Balanced nutritious feed\n" +
                        "3. Clean dry shelter\n" +
                        "4. Follow vaccination schedule\n" +
                        "5. Daily health checks\n" +
                        "6. Regular deworming\n\n" +
                        "⚠️ Consult vet for diagnosis!\n\n" +
                        "💡 Try describing specific symptoms\n" +
                        "like fever, cough, not eating etc."
        }
    }
}
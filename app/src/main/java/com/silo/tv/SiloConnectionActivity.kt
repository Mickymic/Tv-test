package com.silo.tv

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors

class SiloConnectionActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var urlInput: EditText
    private lateinit var keyInput: EditText
    private lateinit var profileInput: EditText
    private lateinit var result: TextView
    private val store by lazy { SiloConfigStore(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 15, 22)
        window.navigationBarColor = Color.rgb(12, 15, 22)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 28, 36, 28)
            setBackgroundColor(Color.rgb(12, 15, 22))
        }
        page.addView(text("Connect to Silo", 26f, true))
        page.addView(text("Enter your Silo API key on this device. It is encrypted locally and is not stored in GitHub or ChatGPT.", 15f, false))
        urlInput = field("Server URL").apply { setText(store.baseUrl()) }
        keyInput = field("Silo API key").apply { inputType = 129 }
        profileInput = field("Profile ID (optional for profile listing)").apply { setText(store.profileId()) }
        page.addView(urlInput); page.addView(keyInput); page.addView(profileInput)
        page.addView(Button(this).apply {
            text = "Save connection"
            setOnClickListener {
                val url = urlInput.text.toString().trim()
                val key = keyInput.text.toString().trim().ifBlank { store.apiKey() }
                if (!url.startsWith("https://") || key.isBlank()) {
                    Toast.makeText(this@SiloConnectionActivity, "Enter the HTTPS server address and API key.", Toast.LENGTH_LONG).show()
                } else {
                    store.save(url, key, profileInput.text.toString())
                    keyInput.setText("")
                    result.text = "Saved on this device. Select Test connection."
                }
            }
        })
        page.addView(Button(this).apply {
            text = "Test connection and load profiles"
            setOnClickListener { testConnection() }
        })
        result = text("Not connected yet.", 15f, false).apply { setPadding(0, 20, 0, 0) }
        page.addView(result)
        setContentView(ScrollView(this).apply { addView(page) })
    }

    private fun testConnection() {
        val key = keyInput.text.toString().trim().ifBlank { store.apiKey() }
        val url = urlInput.text.toString().trim().ifBlank { store.baseUrl() }
        val profile = profileInput.text.toString().trim()
        if (key.isBlank() || !url.startsWith("https://")) {
            result.text = "Enter and save your HTTPS server URL and API key first."
            return
        }
        store.save(url, key, profile)
        keyInput.setText("")
        result.text = "Contacting Silo API v2…"
        worker.execute {
            try {
                val api = SiloApiClient(url, key, profile)
                val profiles = api.profiles()
                val libraries = api.libraries()
                val message = "Connected successfully.\n\nProfiles:\n" + profiles.toString(2).take(4500) +
                    "\n\nLibraries:\n" + libraries.toString(2).take(4500)
                runOnUiThread { result.text = message }
            } catch (e: Exception) {
                runOnUiThread { result.text = "Connection failed: " + (e.message ?: "Unknown error") }
            }
        }
    }

    private fun field(label: String) = EditText(this).apply {
        hint = label
        setHintTextColor(Color.LTGRAY); setTextColor(Color.WHITE); textSize = 16f
        isSingleLine = true; setPadding(14, 10, 14, 10)
        setBackgroundColor(Color.rgb(31, 39, 52))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 }
        isFocusable = true
    }
    private fun text(value: String, size: Float, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(Color.WHITE); gravity = Gravity.START
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        setPadding(0, 8, 0, 8)
    }
    override fun onDestroy() { worker.shutdownNow(); super.onDestroy() }
}

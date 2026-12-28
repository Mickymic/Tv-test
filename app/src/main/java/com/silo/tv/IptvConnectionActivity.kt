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
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class IptvConnectionActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var serverInput: EditText
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var result: TextView
    private val prefs by lazy { getSharedPreferences("iptv_connection", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 15, 22)
        window.navigationBarColor = Color.rgb(12, 15, 22)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 28, 36, 28)
            setBackgroundColor(Color.rgb(12, 15, 22))
        }
        page.addView(label("Connect IPTV", 26f, true))
        page.addView(label("Enter the subscription login supplied by your IPTV provider. Credentials are saved on this device only.", 15f, false))
        serverInput = field("Server URL").apply { setText(prefs.getString("server", "https://mutiny.watch")) }
        usernameInput = field("IPTV username").apply { setText(prefs.getString("username", "")) }
        passwordInput = field("IPTV password").apply { inputType = 129 }
        page.addView(serverInput); page.addView(usernameInput); page.addView(passwordInput)
        page.addView(Button(this).apply {
            text = "Test IPTV login"
            setOnClickListener { testLogin() }
        })
        result = label("Not connected yet.", 15f, false).apply { setPadding(0, 20, 0, 0) }
        page.addView(result)
        setContentView(ScrollView(this).apply { addView(page) })
    }

    private fun testLogin() {
        val server = serverInput.text.toString().trim().trimEnd('/')
        val username = usernameInput.text.toString().trim()
        val password = passwordInput.text.toString()
        if (!(server.startsWith("https://") || server.startsWith("http://")) || username.isBlank() || password.isBlank()) {
            result.text = "Enter the full server URL, username and password."
            return
        }
        result.text = "Checking IPTV account…"
        worker.execute {
            try {
                val query = "username=" + URLEncoder.encode(username, "UTF-8") +
                    "&password=" + URLEncoder.encode(password, "UTF-8")
                val connection = URL("$server/player_api.php?$query").openConnection() as HttpURLConnection
                connection.connectTimeout = 12000
                connection.readTimeout = 15000
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                connection.disconnect()
                if (status !in 200..299) throw IllegalStateException("Provider returned HTTP $status. Check the server address.")
                val json = JSONObject(body)
                val account = json.optJSONObject("user_info")
                if (account == null || account.optInt("auth", 0) != 1) throw IllegalStateException("The provider did not accept this login. Check the server URL and credentials.")
                prefs.edit().putString("server", server).putString("username", username)
                    .putString("password", password).apply()
                runOnUiThread {
                    passwordInput.setText("")
                    result.text = "IPTV login accepted.\nStatus: " + account.optString("status", "Active") +
                        "\nExpires: " + account.optString("exp_date", "Not supplied") +
                        "\nAllowed connections: " + account.optString("max_connections", "Not supplied")
                }
            } catch (e: Exception) {
                runOnUiThread { result.text = "IPTV connection failed: " + (e.message ?: "Unknown error") }
            }
        }
    }

    private fun field(hintText: String) = EditText(this).apply {
        hint = hintText; setHintTextColor(Color.LTGRAY); setTextColor(Color.WHITE); textSize = 16f
        isSingleLine = true; setPadding(14, 10, 14, 10); setBackgroundColor(Color.rgb(31, 39, 52))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 }
        isFocusable = true
    }
    private fun label(value: String, size: Float, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(Color.WHITE); gravity = Gravity.START
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        setPadding(0, 8, 0, 8)
    }
    override fun onDestroy() { worker.shutdownNow(); super.onDestroy() }
}

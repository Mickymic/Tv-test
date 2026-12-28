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
import java.util.concurrent.Executors

class SiloConnectionActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var urlInput: EditText
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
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
        page.addView(text("Sign in to Silo", 26f, true))
        page.addView(text("Use your normal Silo username and password. Your session tokens are encrypted on this Fire TV.", 15f, false))
        urlInput = field("Silo server URL").apply { setText(store.baseUrl()) }
        usernameInput = field("Silo username")
        passwordInput = field("Silo password").apply { inputType = 129 }
        profileInput = field("Profile ID (optional)").apply { setText(store.profileId()) }
        page.addView(urlInput); page.addView(usernameInput); page.addView(passwordInput); page.addView(profileInput)
        page.addView(Button(this).apply {
            text = "Sign in and connect"
            setOnClickListener { signIn() }
        })
        result = text("Not connected yet.", 15f, false).apply { setPadding(0, 20, 0, 0) }
        page.addView(result)
        setContentView(ScrollView(this).apply { addView(page) })
    }

    private fun signIn() {
        val url = urlInput.text.toString().trim()
        val username = usernameInput.text.toString().trim()
        val password = passwordInput.text.toString()
        val profile = profileInput.text.toString().trim()
        if (!url.startsWith("https://") || username.isBlank() || password.isBlank()) {
            result.text = "Enter the HTTPS server address, username and password."
            return
        }
        result.text = "Signing in to Silo…"
        worker.execute {
            try {
                val api = SiloApiClient(url)
                val tokens = api.login(username, password)
                val access = tokens.getString("access_token")
                val refresh = tokens.optString("refresh_token")
                store.saveSession(url, access, refresh, profile)
                val authenticated = SiloApiClient(url, access, profile)
                val profiles = authenticated.profiles()
                val libraries = authenticated.libraries()
                runOnUiThread {
                    passwordInput.setText("")
                    result.text = "Signed in successfully.\n\nProfiles:\n" + profiles.toString(2).take(2500) +
                        "\n\nLibraries:\n" + libraries.toString(2).take(2500)
                }
            } catch (e: Exception) {
                runOnUiThread { result.text = "Sign-in failed: " + (e.message ?: "Unknown error") }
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

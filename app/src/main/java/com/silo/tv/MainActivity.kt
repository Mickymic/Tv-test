package com.silo.tv

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val pageBackground = Color.rgb(12, 15, 22)
    private val surface = Color.rgb(25, 31, 43)
    private val accent = Color.rgb(67, 126, 226)
    private val textPrimary = Color.rgb(245, 247, 250)
    private val textMuted = Color.rgb(164, 174, 190)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = pageBackground
        window.navigationBarColor = pageBackground
        setContentView(buildHomeScreen())
    }

    private fun buildHomeScreen(): View {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(pageBackground)
            setPadding(dp(42), dp(26), dp(42), dp(30))
        }

        page.addView(label("SILO", 28f, textPrimary, true))
        page.addView(label("Your entertainment, together.", 15f, textMuted, false).apply {
            setPadding(0, dp(2), 0, dp(22))
        })

        val featured = TextView(this).apply {
            text = "FEATURED ON SILO\n\nYour next favourite starts here.\nConnect your Silo account to discover films and series."
            textSize = 21f
            setTextColor(textPrimary)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(28), dp(22), dp(28), dp(22))
            setBackgroundColor(surface)
            minHeight = dp(190)
        }
        page.addView(featured, matchWidth())

        addSection(page, "Continue Watching", listOf("Connect Silo to load your progress", "Silo connection settings"))
        addSection(page, "Recently Added", listOf("New films", "New series", "Browse library"))
        addSection(page, "Coming Soon", listOf("Upcoming on Silo"))
        addSection(page, "Live TV", listOf("Connect IPTV", "Open TiviMate", "Channel shortcuts"))
        addSection(page, "My Apps", listOf("TiviMate", "Netflix", "Prime Video", "YouTube"))

        return ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(page)
        }
    }

    private fun addSection(parent: LinearLayout, title: String, items: List<String>) {
        parent.addView(label(title, 19f, textPrimary, true).apply {
            setPadding(0, dp(22), 0, dp(10))
        })
        val row = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
        }
        val cards = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        items.forEach { item ->
            val card = TextView(this).apply {
                text = item
                textSize = 15f
                setTextColor(textPrimary)
                gravity = Gravity.CENTER
                setPadding(dp(18), dp(14), dp(18), dp(14))
                setBackgroundColor(surface)
                isFocusable = true
                isFocusableInTouchMode = true
                setOnFocusChangeListener { view, hasFocus ->
                    view.setBackgroundColor(if (hasFocus) accent else surface)
                }
                setOnClickListener { onCardSelected(item) }
            }
            cards.addView(card, LinearLayout.LayoutParams(dp(220), dp(92)).apply {
                marginEnd = dp(12)
            })
        }
        row.addView(cards)
        parent.addView(row, matchWidth())
    }

    private fun onCardSelected(item: String) {
        if (item.contains("Connect Silo", ignoreCase = true) || item == "Silo connection settings") {
            startActivity(Intent(this, SiloConnectionActivity::class.java))
            return
        }
        if (item == "Connect IPTV") {
            startActivity(Intent(this, IptvConnectionActivity::class.java))
            return
        }
        if (item == "Open TiviMate" || item == "TiviMate") {
            val launch = packageManager.getLaunchIntentForPackage("ar.tvplayer.tv")
            if (launch != null) startActivity(launch)
            else Toast.makeText(this, "TiviMate is not installed.", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "$item will be available when Silo integration is connected.", Toast.LENGTH_SHORT).show()
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

    private fun matchWidth() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

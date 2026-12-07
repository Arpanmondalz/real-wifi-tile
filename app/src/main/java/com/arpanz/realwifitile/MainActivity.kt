package com.arpanz.realwifitile

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.Icon
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        setTheme(
            if (isDark) android.R.style.Theme_DeviceDefault_NoActionBar
            else android.R.style.Theme_DeviceDefault_Light_NoActionBar
        )
        super.onCreate(savedInstanceState)

        val bgColor = if (isDark) Color.parseColor("#121212") else Color.parseColor("#F6F7F9")
        val cardColor = if (isDark) Color.parseColor("#1E1E1E") else Color.WHITE
        val textPrimary = if (isDark) Color.parseColor("#F1F1F1") else Color.parseColor("#1A1C1E")
        val textSecondary = if (isDark) Color.parseColor("#A8A8A8") else Color.parseColor("#5C636A")
        val accentColor = Color.parseColor("#1A73E8")

        val root = ScrollView(this).apply {
            setBackgroundColor(bgColor)
            fitsSystemWindows = true
            isFillViewport = true
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(48), dp(24), dp(32))
        }

        val iconBadge = ImageView(this).apply {
            setImageResource(R.drawable.ic_wifi_tile)
            setColorFilter(accentColor)
            background = roundedBox(
                color = if (isDark) Color.parseColor("#1A2D45") else Color.parseColor("#E8F0FE"),
                radiusDp = 20
            )
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
        }

        val title = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textPrimary)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply {
                topMargin = dp(20)
            }
        }

        val subtitle = TextView(this).apply {
            text = "A lightweight Quick Settings tile that toggles your Wi-Fi radio directly with one tap."
            textSize = 15f
            setTextColor(textSecondary)
            gravity = Gravity.CENTER
            setLineSpacing(dp(4).toFloat(), 1f)
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = dp(8)
            }
        }

        val addTileButton = Button(this).apply {
            text = "Add Quick Settings Tile"
            isAllCaps = false
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = roundedBox(accentColor, radiusDp = 28)
            stateListAnimator = null
            setPadding(dp(24), dp(14), dp(24), dp(14))
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = dp(28)
            }
            setOnClickListener { requestAddTile() }
        }

        val testButton = Button(this).apply {
            text = "Test Wi-Fi Toggle"
            isAllCaps = false
            textSize = 14f
            setTextColor(accentColor)
            background = roundedBox(Color.TRANSPARENT, radiusDp = 28, strokeColor = accentColor)
            stateListAnimator = null
            setPadding(dp(24), dp(12), dp(24), dp(12))
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = dp(12)
            }
            setOnClickListener { testWifiToggle() }
        }

        val guideCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBox(cardColor, radiusDp = 16)
            setPadding(dp(20), dp(20), dp(20), dp(20))
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = dp(28)
            }
        }

        val guideHeading = TextView(this).apply {
            text = "Manual setup"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textPrimary)
        }

        val guideSteps = TextView(this).apply {
            text = "1. Swipe down twice from the top of your screen.\n" +
                    "2. Tap the pencil (Edit) icon.\n" +
                    "3. Drag the \"Real WiFi\" tile into your active Quick Settings.\n" +
                    "4. Tap it anytime to turn Wi-Fi completely on or off."
            textSize = 14f
            setTextColor(textSecondary)
            setLineSpacing(dp(6).toFloat(), 1f)
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = dp(10)
            }
        }

        guideCard.addView(guideHeading)
        guideCard.addView(guideSteps)

        container.addView(iconBadge)
        container.addView(title)
        container.addView(subtitle)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            container.addView(addTileButton)
        }
        container.addView(guideCard)
        root.addView(container)

        setContentView(root)
    }

    private fun requestAddTile() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = getSystemService(StatusBarManager::class.java)
            statusBarManager?.requestAddTileService(
                ComponentName(this, WifiTileService::class.java),
                getString(R.string.app_name),
                Icon.createWithResource(this, R.drawable.ic_wifi_tile),
                mainExecutor
            ) { resultCode ->
                val message = when (resultCode) {
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ->
                        "Tile added to Quick Settings!"
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
                        "Tile is already in your Quick Settings."
                    else ->
                        "Not added. You can add it using the manual steps below."
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun testWifiToggle() {
        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val shouldEnable = !wifiManager.isWifiEnabled
        @Suppress("DEPRECATION")
        val ok = wifiManager.setWifiEnabled(shouldEnable)
        val message = when {
            !ok -> "Toggle blocked by the system."
            shouldEnable -> "Turning Wi-Fi on..."
            else -> "Turning Wi-Fi off..."
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun roundedBox(
        color: Int,
        radiusDp: Int,
        strokeColor: Int? = null
    ): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
        if (strokeColor != null) {
            setStroke(dp(1), strokeColor)
        }
    }
}
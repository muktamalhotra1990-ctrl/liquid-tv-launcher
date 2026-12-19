package com.example.liquidtv

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var clockView: TextView

    private val ticker = object : Runnable {
        override fun run() {
            if (::clockView.isInitialized) {
                clockView.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#0B1020"), Color.parseColor("#1D2B53"), Color.parseColor("#090D16"))
            )
        }

        val glassCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(56, 48, 56, 48)
            background = GradientDrawable().apply {
                cornerRadius = 48f
                setColor(Color.argb(65, 255, 255, 255))
                setStroke(3, Color.argb(110, 255, 255, 255))
            }
        }

        clockView = TextView(this).apply {
            textSize = 46f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val title = TextView(this).apply {
            text = "Liquid TV"
            textSize = 22f
            setTextColor(Color.parseColor("#D8E6FF"))
            setPadding(0, 8, 0, 28)
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        row.addView(makeTile("Wi-Fi") { startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) })
        row.addView(makeTile("Display") { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) })
        row.addView(makeTile("Settings") { startActivity(Intent(Settings.ACTION_SETTINGS)) })

        glassCard.addView(clockView)
        glassCard.addView(title)
        glassCard.addView(row)
        root.addView(glassCard)
        setContentView(root)
    }

    private fun makeTile(label: String, onClick: () -> Unit): Button = Button(this).apply {
        text = label
        textSize = 18f
        setTextColor(Color.WHITE)
        setPadding(36, 24, 36, 24)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(14, 0, 14, 0) }
        layoutParams = params

        background = GradientDrawable().apply {
            cornerRadius = 28f
            setColor(Color.argb(55, 255, 255, 255))
            setStroke(2, Color.argb(120, 255, 255, 255))
        }

        setOnFocusChangeListener { v, hasFocus ->
            val scale = if (hasFocus) 1.12f else 1.0f
            v.animate().scaleX(scale).scaleY(scale).setDuration(140).start()
        }
        setOnClickListener { onClick() }
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }
}

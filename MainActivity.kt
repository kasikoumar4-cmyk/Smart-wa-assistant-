package com.smartwa.assistant

import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.format.DateUtils
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var list: LinearLayout
    private val green = 0xFF123C35.toInt()
    private val pale = 0xFFEAF5F0.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 10)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::list.isInitialized) refreshMessages()
    }

    private fun buildScreen() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 16)
            setBackgroundColor(0xFFF7FAF8.toInt())
        }
        val header = TextView(this).apply {
            text = "Smart WA Assistant\nYour personal message companion"
            textSize = 24f; setTextColor(green); setPadding(0, 12, 0, 20)
        }
        root.addView(header)
        val access = Button(this).apply {
            text = "Enable WhatsApp notification access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
        root.addView(access, match())
        val hint = TextView(this).apply {
            text = "Allow Smart WA Assistant in Android's Notification access settings. Only WhatsApp notifications are collected."
            textSize = 13f; setTextColor(0xFF53645B.toInt()); setPadding(4, 8, 4, 14)
        }
        root.addView(hint)
        val stats = TextView(this).apply {
            textSize = 16f; setTextColor(green); setPadding(14, 14, 14, 14)
            setBackgroundColor(pale)
        }
        root.addView(stats, match())
        root.addView(TextView(this).apply {
            text = "Recent messages"; textSize = 20f; setTextColor(green)
            setPadding(0, 20, 0, 8)
        })
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(list) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val footer = TextView(this).apply {
            text = "Starter version • Replies are not sent automatically"
            textSize = 12f; gravity = Gravity.CENTER; setTextColor(0xFF60736A.toInt())
            setPadding(0, 12, 0, 4)
        }
        root.addView(footer)
        setContentView(root)
        refreshMessages(stats)
    }

    private fun refreshMessages(stats: TextView? = null) {
        if (!::list.isInitialized) return
        val messages = MessageStore.all(this)
        stats?.text = "${messages.size} stored messages  •  ${messages.count { !it.replied }} awaiting reply"
        list.removeAllViews()
        if (messages.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "No messages yet. Once notification access is enabled, new WhatsApp notifications will appear here."
                textSize = 15f; setTextColor(0xFF52635A.toInt()); setPadding(12, 16, 12, 16)
            })
        }
        messages.forEach { message ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(14, 12, 14, 12)
                setBackgroundColor(0xFFFFFFFF.toInt())
            }
            card.addView(TextView(this).apply {
                text = message.sender; textSize = 16f; setTextColor(green)
            })
            card.addView(TextView(this).apply {
                text = message.text; textSize = 15f; setTextColor(0xFF26352E.toInt())
                setPadding(0, 6, 0, 6)
            })
            card.addView(TextView(this).apply {
                text = DateUtils.getRelativeTimeSpanString(message.receivedAt)
                textSize = 11f; setTextColor(0xFF77877E.toInt())
            })
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val reply = Button(this).apply {
                text = "Open WhatsApp"
                setOnClickListener {
                    val launch = packageManager.getLaunchIntentForPackage("com.whatsapp")
                    if (launch != null) startActivity(launch)
                    else Toast.makeText(this@MainActivity, "WhatsApp is not installed.", Toast.LENGTH_SHORT).show()
                }
            }
            row.addView(reply, LinearLayout.LayoutParams(0, -2, 1f))
            card.addView(row)
            val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = 10
            list.addView(card, lp)
        }
    }

    private fun match() = LinearLayout.LayoutParams(-1, -2)
}

package com.example.shortsblocker

import android.content.Intent
import android.provider.Settings
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var countText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        countText = findViewById(R.id.countText)
        val sw = findViewById<SwitchMaterial>(R.id.blockSwitch)
        val btn = findViewById<Button>(R.id.openSettingsBtn)

        val prefs = getSharedPreferences(Prefs.NAME, MODE_PRIVATE)
        sw.isChecked = prefs.getBoolean(Prefs.ENABLED, true)
        sw.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(Prefs.ENABLED, checked).apply()
        }
        btn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        statusText.setText(if (isServiceEnabled()) R.string.status_on else R.string.status_off)
        val count = getSharedPreferences(Prefs.NAME, MODE_PRIVATE).getInt(Prefs.COUNT, 0)
        countText.text = getString(R.string.blocked_count, count)
    }

    private fun isServiceEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains("$packageName/${ShortsBlockerService::class.java.name}")
    }
}

object Prefs {
    const val NAME = "shorts_blocker"
    const val ENABLED = "enabled"
    const val COUNT = "count"
}

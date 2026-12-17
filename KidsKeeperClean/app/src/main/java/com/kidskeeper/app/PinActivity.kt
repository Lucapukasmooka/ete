package com.kidskeeper.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PinActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pin)

        val action = intent.getStringExtra("action") ?: ""

        findViewById<Button>(R.id.btnSubmitPin).setOnClickListener {
            val entered = findViewById<EditText>(R.id.etPin).text.toString().trim()
            if (entered == Prefs.getPin(this)) {
                when (action) {
                    "stop" -> {
                        Prefs.stopLock(this)
                        stopService(Intent(this, LockForegroundService::class.java))
                        Toast.makeText(this, "Lock stopped", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    "settings" -> {
                        startActivity(Intent(this, SettingsActivity::class.java))
                        finish()
                    }
                    else -> finish()
                }
            } else {
                val err = findViewById<TextView>(R.id.tvPinError)
                err.visibility = View.VISIBLE
                err.text = "Incorrect PIN"
            }
        }
    }
}

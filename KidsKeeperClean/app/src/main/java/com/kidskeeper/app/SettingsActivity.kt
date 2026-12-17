package com.kidskeeper.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<Button>(R.id.btnChangePin).setOnClickListener {
            val current = findViewById<EditText>(R.id.etCurrentPin).text.toString().trim()
            val newPin = findViewById<EditText>(R.id.etNewPin).text.toString().trim()

            if (current != Prefs.getPin(this)) {
                Toast.makeText(this, "Current PIN incorrect", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPin.length < 4) {
                Toast.makeText(this, "New PIN must be at least 4 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Prefs.setPin(this, newPin)
            Toast.makeText(this, "PIN changed", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}

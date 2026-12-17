package com.kidskeeper.app

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private val updater = object : Runnable {
        override fun run() {
            updateUI()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnEnableAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Find KidsKeeper and turn it ON", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnEnableAdmin).setOnClickListener {
            val comp = ComponentName(this, KidsDeviceAdminReceiver::class.java)
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, comp)
                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Makes the app harder to uninstall.")
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnStartLock).setOnClickListener { startLock() }

        findViewById<Button>(R.id.btnStopLock).setOnClickListener {
            startActivity(Intent(this, PinActivity::class.java).putExtra("action", "stop"))
        }

        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, PinActivity::class.java).putExtra("action", "settings"))
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(updater)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updater)
    }

    private fun updateUI() {
        val active = Prefs.isLockActive(this)
        findViewById<TextView>(R.id.tvStatus).text = if (active) "Status: ACTIVE" else "Status: Inactive"

        if (active) {
            val rem = Prefs.getRemaining(this)
            val h = TimeUnit.MILLISECONDS.toHours(rem)
            val m = TimeUnit.MILLISECONDS.toMinutes(rem) % 60
            val s = TimeUnit.MILLISECONDS.toSeconds(rem) % 60
            findViewById<TextView>(R.id.tvRemaining).text = "Time left: %02d:%02d:%02d".format(h, m, s)
        } else {
            findViewById<TextView>(R.id.tvRemaining).text = ""
        }

        val accEnabled = isAccessibilityEnabled()
        findViewById<TextView>(R.id.tvAccessibilityStatus).text =
            if (accEnabled) "Accessibility: Enabled" else "Accessibility: Not enabled"

        val adminEnabled = isAdminEnabled()
        findViewById<TextView>(R.id.tvAdminStatus).text =
            if (adminEnabled) "Device Admin: Enabled" else "Device Admin: Not enabled"
    }

    private fun startLock() {
        if (!isAccessibilityEnabled()) {
            Toast.makeText(this, "Enable Accessibility first", Toast.LENGTH_LONG).show()
            return
        }

        val hours = findViewById<EditText>(R.id.etHours).text.toString().toIntOrNull() ?: 0
        val mins = findViewById<EditText>(R.id.etMinutes).text.toString().toIntOrNull() ?: 0
        if (hours == 0 && mins == 0) {
            Toast.makeText(this, "Set a duration > 0", Toast.LENGTH_SHORT).show()
            return
        }

        val duration = TimeUnit.HOURS.toMillis(hours.toLong()) + TimeUnit.MINUTES.toMillis(mins.toLong())
        Prefs.startLock(this, duration)

        startForegroundService(Intent(this, LockForegroundService::class.java))

        try {
            val i = packageManager.getLaunchIntentForPackage("com.sec.android.app.kidshome")
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(i)
            }
        } catch (_: Exception) {}

        Toast.makeText(this, "Lock started", Toast.LENGTH_SHORT).show()
        updateUI()
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabled.contains(ComponentName(this, KidsAccessibilityService::class.java).flattenToString())
    }

    private fun isAdminEnabled(): Boolean {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return dpm.isAdminActive(ComponentName(this, KidsDeviceAdminReceiver::class.java))
    }
}

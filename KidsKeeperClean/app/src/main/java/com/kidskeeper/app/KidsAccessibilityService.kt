package com.kidskeeper.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class KidsAccessibilityService : AccessibilityService() {

    companion object {
        private const val KIDS_PKG = "com.sec.android.app.kidshome"
        private val LAUNCHERS = setOf(
            "com.sec.android.app.launcher",
            "com.samsung.android.launcher",
            "com.android.launcher",
            "com.android.launcher3"
        )
    }

    private var lastLaunch = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !Prefs.isLockActive(this)) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return
        if (pkg == KIDS_PKG) return

        if (LAUNCHERS.contains(pkg)) {
            forceKids()
        }
    }

    private fun forceKids() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastLaunch < 2500) return
        lastLaunch = now

        try {
            val intent = packageManager.getLaunchIntentForPackage(KIDS_PKG)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(intent)
                Log.d("KidsKeeper", "Re-opened Samsung Kids")
            }
        } catch (e: Exception) {
            Log.e("KidsKeeper", "Launch failed", e)
        }
    }

    override fun onInterrupt() {}
}

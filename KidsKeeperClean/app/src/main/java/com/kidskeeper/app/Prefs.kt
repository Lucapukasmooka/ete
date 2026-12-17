package com.kidskeeper.app

import android.content.Context

object Prefs {
    private const val PREFS = "kids_keeper_prefs"

    fun getPin(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("pin", "1234") ?: "1234"

    fun setPin(ctx: Context, pin: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("pin", pin).apply()
    }

    fun isLockActive(ctx: Context): Boolean {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val end = prefs.getLong("end_time", 0L)
        return prefs.getBoolean("active", false) && System.currentTimeMillis() < end
    }

    fun startLock(ctx: Context, durationMs: Long) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("active", true)
            .putLong("end_time", System.currentTimeMillis() + durationMs)
            .apply()
    }

    fun stopLock(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("active", false)
            .putLong("end_time", 0L)
            .apply()
    }

    fun getRemaining(ctx: Context): Long {
        val end = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong("end_time", 0L)
        return (end - System.currentTimeMillis()).coerceAtLeast(0L)
    }
}

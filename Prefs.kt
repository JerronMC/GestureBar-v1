package com.jerron.gesturebar

import android.content.Context

object Prefs {
    val def = mapOf<String, Any>(
        "show" to true, "hideLand" to false,
        "useColor" to true, "cr" to 255, "cg" to 255, "cb" to 255, "ca" to 235,
        "outline" to false, "or" to 0, "og" to 0, "ob" to 0, "ow" to 2,
        "len" to 150, "thick" to 6, "area" to 30, "radius" to 100,
        "x" to 0, "y" to 8,
        "haptic" to true, "pressFx" to true, "sens" to 36,
        "animOn" to true, "anim" to 5, "dur" to 700
    )

    private fun sp(c: Context) = c.getSharedPreferences("gesture_bar", Context.MODE_PRIVATE)

    fun i(c: Context, k: String): Int = sp(c).getInt(k, def[k] as Int)
    fun b(c: Context, k: String): Boolean = sp(c).getBoolean(k, def[k] as Boolean)
    fun put(c: Context, k: String, v: Int) = sp(c).edit().putInt(k, v).apply()
    fun put(c: Context, k: String, v: Boolean) = sp(c).edit().putBoolean(k, v).apply()
    fun reset(c: Context) = sp(c).edit().clear().apply()
}

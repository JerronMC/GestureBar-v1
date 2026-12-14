package com.jerron.gesturebar

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class GestureService : AccessibilityService() {

    companion object {
        var instance: GestureService? = null
    }

    private var wm: WindowManager? = null
    private var view: GestureView? = null

    private val unlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            if (Prefs.b(c, "animOn")) test()
        }
    }

    override fun onServiceConnected() {
        instance = this
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val f = IntentFilter(Intent.ACTION_USER_PRESENT)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(unlockReceiver, f, RECEIVER_NOT_EXPORTED)
        else registerReceiver(unlockReceiver, f)
        refresh()
    }

    fun refresh() {
        view?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        view = null
        val c = this
        val land = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (!Prefs.b(c, "show") || (land && Prefs.b(c, "hideLand"))) return
        val d = resources.displayMetrics.density
        val ow = if (Prefs.b(c, "outline")) Prefs.i(c, "ow") else 0
        val hDp = maxOf(Prefs.i(c, "area"), Prefs.i(c, "thick") + 2 * ow + 8)
        val wDp = Prefs.i(c, "len") + 2 * ow + 40
        val lp = WindowManager.LayoutParams(
            (wDp * d).toInt(), (hDp * d).toInt(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        lp.x = (Prefs.i(c, "x") * d).toInt()
        lp.y = (Prefs.i(c, "y") * d).toInt()
        val v = GestureView(c) { performGlobalAction(it) }
        try {
            wm?.addView(v, lp)
            view = v
        } catch (_: Exception) {}
    }

    fun test() {
        view?.let { Anims.play(it, Prefs.i(this, "anim"), Prefs.i(this, "dur")) }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refresh()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        view?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        view = null
        try { unregisterReceiver(unlockReceiver) } catch (_: Exception) {}
        instance = null
        super.onDestroy()
    }
}

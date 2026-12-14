package com.jerron.gesturebar

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

class GestureView(ctx: Context, private val act: (Int) -> Unit) : View(ctx) {
    private val d = ctx.resources.displayMetrics.density
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private var sx = 0f
    private var sy = 0f
    private var zone = 1
    private var fired = false

    override fun onDraw(cv: Canvas) {
        val c = context
        val len = Prefs.i(c, "len") * d
        val th = Prefs.i(c, "thick") * d
        fill.color = if (Prefs.b(c, "useColor"))
            Color.argb(Prefs.i(c, "ca"), Prefs.i(c, "cr"), Prefs.i(c, "cg"), Prefs.i(c, "cb"))
        else Color.argb(235, 255, 255, 255)
        val cx = width / 2f
        val cy = height / 2f
        rect.set(cx - len / 2f, cy - th / 2f, cx + len / 2f, cy + th / 2f)
        val r = Prefs.i(c, "radius") / 100f * th / 2f
        cv.drawRoundRect(rect, r, r, fill)
        if (Prefs.b(c, "outline")) {
            val ow = Prefs.i(c, "ow") * d
            line.strokeWidth = ow
            line.color = Color.rgb(Prefs.i(c, "or"), Prefs.i(c, "og"), Prefs.i(c, "ob"))
            rect.inset(-ow / 2f, -ow / 2f)
            cv.drawRoundRect(rect, r + ow / 2f, r + ow / 2f, line)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val c = context
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                sx = e.x
                sy = e.y
                fired = false
                val len = Prefs.i(c, "len") * d
                val rel = (e.x - (width - len) / 2f) / len
                zone = (rel * 3).toInt().coerceIn(0, 2)
                if (Prefs.b(c, "pressFx")) animate().scaleX(1.08f).scaleY(1.5f).setDuration(90).start()
            }
            MotionEvent.ACTION_MOVE -> if (!fired) {
                val th = Prefs.i(c, "sens") * d
                val dx = sx - e.x
                val dy = sy - e.y
                val a = when {
                    zone == 1 && dy > th && dy > abs(dx) -> AccessibilityService.GLOBAL_ACTION_HOME
                    zone == 0 && dy > th && dy > abs(dx) -> AccessibilityService.GLOBAL_ACTION_RECENTS
                    zone == 2 && dx > th && dx > abs(dy) -> AccessibilityService.GLOBAL_ACTION_BACK
                    else -> -1
                }
                if (a != -1) {
                    fired = true
                    if (Prefs.b(c, "haptic")) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    act(a)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (Prefs.b(c, "pressFx")) animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            }
        }
        return true
    }
}

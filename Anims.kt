package com.jerron.gesturebar

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.TimeInterpolator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.BounceInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

object Anims {
    val names = listOf(
        "Fade In", "Slide Up", "Drop Down", "Grow", "Pop",
        "Bounce", "Stretch", "Pulse", "Wobble", "Spin",
        "Flip", "Blink", "Shake", "Rubber Band", "Swing In"
    )

    fun reset(v: View) {
        v.alpha = 1f
        v.translationX = 0f
        v.translationY = 0f
        v.scaleX = 1f
        v.scaleY = 1f
        v.rotation = 0f
        v.rotationX = 0f
        v.rotationY = 0f
    }

    fun play(v: View, id: Int, dur: Int) {
        v.animate().cancel()
        reset(v)
        v.pivotX = v.width / 2f
        v.pivotY = v.height / 2f
        val d = v.resources.displayMetrics.density
        fun o(p: String, vararg f: Float) = ObjectAnimator.ofFloat(v, p, *f)
        var ip: TimeInterpolator = AccelerateDecelerateInterpolator()

        val list: List<Animator> = when (id) {
            1 -> listOf(o("alpha", 0f, 1f))
            2 -> { ip = DecelerateInterpolator(); listOf(o("translationY", 120 * d, 0f), o("alpha", 0f, 1f)) }
            3 -> { ip = DecelerateInterpolator(); listOf(o("translationY", -300 * d, 0f)) }
            4 -> listOf(o("scaleX", 0f, 1f), o("scaleY", 0f, 1f))
            5 -> { ip = OvershootInterpolator(2.5f); listOf(o("scaleX", 0f, 1f), o("scaleY", 0f, 1f)) }
            6 -> { ip = BounceInterpolator(); listOf(o("translationY", -300 * d, 0f)) }
            7 -> listOf(o("scaleX", 0f, 1f), o("alpha", 0f, 1f))
            8 -> listOf(o("scaleX", 1f, 1.5f, 1f, 1.5f, 1f), o("scaleY", 1f, 2.5f, 1f, 2.5f, 1f))
            9 -> listOf(o("rotation", 0f, -14f, 12f, -9f, 6f, -3f, 0f))
            10 -> listOf(o("rotation", -360f, 0f), o("scaleX", 0f, 1f), o("scaleY", 0f, 1f))
            11 -> { v.cameraDistance = 8000 * d; listOf(o("rotationX", 90f, 0f), o("alpha", 0f, 1f)) }
            12 -> listOf(o("alpha", 0f, 1f, 0f, 1f, 0f, 1f))
            13 -> listOf(o("translationX", 0f, -40 * d, 40 * d, -30 * d, 30 * d, -15 * d, 15 * d, 0f))
            14 -> listOf(o("scaleX", 1f, 1.5f, 0.8f, 1.25f, 0.95f, 1f), o("scaleY", 1f, 0.5f, 1.4f, 0.8f, 1.1f, 1f))
            15 -> { ip = OvershootInterpolator(1.8f); listOf(o("translationX", -300 * d, 0f), o("alpha", 0f, 1f)) }
            else -> listOf(o("alpha", 0f, 1f))
        }

        val set = AnimatorSet()
        set.playTogether(list)
        set.duration = dur.toLong()
        set.interpolator = ip
        set.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(a: Animator) { reset(v) }
        })
        set.start()
    }
}

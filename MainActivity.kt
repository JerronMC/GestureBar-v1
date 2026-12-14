package com.jerron.gesturebar

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var root: LinearLayout
    private val swatches = ArrayList<() -> Unit>()

    private fun px(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        window.statusBarColor = Color.parseColor("#4F46E5")
        val sv = ScrollView(this)
        sv.setBackgroundColor(Color.parseColor("#F3F4FA"))
        root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(px(14), px(14), px(14), px(40))
        sv.addView(root)
        setContentView(sv)
        build()
    }

    override fun onResume() {
        super.onResume()
        val on = enabled()
        status.text = if (on) "● Service is ON" else "● Service is OFF - enable it below"
        status.setTextColor(Color.parseColor(if (on) "#16A34A" else "#DC2626"))
        GestureService.instance?.refresh()
    }

    private fun enabled(): Boolean {
        val s = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return s.contains("$packageName/")
    }

    // ---------- UI helpers ----------
    private fun tv(t: String, sz: Float = 14f, bold: Boolean = false, col: String = "#222222"): TextView {
        val v = TextView(this)
        v.text = t
        v.textSize = sz
        v.setTextColor(Color.parseColor(col))
        if (bold) v.typeface = Typeface.DEFAULT_BOLD
        v.setPadding(0, px(4), 0, px(4))
        return v
    }

    private fun card(title: String): LinearLayout {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.setPadding(px(16), px(14), px(16), px(14))
        val bg = GradientDrawable()
        bg.setColor(Color.WHITE)
        bg.cornerRadius = px(18).toFloat()
        l.background = bg
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = px(12)
        root.addView(l, lp)
        l.addView(tv(title, 16f, true, "#4F46E5"))
        return l
    }

    private fun btn(t: String, f: () -> Unit): Button {
        val b = Button(this)
        b.text = t
        b.isAllCaps = false
        b.setOnClickListener { f() }
        return b
    }

    private fun sw(c: LinearLayout, label: String, k: String) {
        val s = Switch(this)
        s.text = label
        s.textSize = 15f
        s.isChecked = Prefs.b(this, k)
        s.setPadding(0, px(6), 0, px(6))
        s.setOnCheckedChangeListener { _, v ->
            Prefs.put(this, k, v)
            GestureService.instance?.refresh()
        }
        c.addView(s)
    }

    private fun sb(c: LinearLayout, label: String, k: String, mn: Int, mx: Int, unit: String = "") {
        val t = tv("", 14f)
        val cur = Prefs.i(this, k)
        t.text = "$label: $cur$unit"
        val s = SeekBar(this)
        s.max = mx - mn
        s.progress = cur - mn
        s.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(b: SeekBar?, p: Int, user: Boolean) {
                val v = p + mn
                t.text = "$label: $v$unit"
                Prefs.put(this@MainActivity, k, v)
                swatches.forEach { it() }
                if (user) GestureService.instance?.refresh()
            }
            override fun onStartTrackingTouch(b: SeekBar?) {}
            override fun onStopTrackingTouch(b: SeekBar?) {}
        })
        c.addView(t)
        c.addView(s)
    }

    private fun swatch(c: LinearLayout, r: String, g: String, b: String) {
        val v = View(this)
        val lp = LinearLayout.LayoutParams(-1, px(28))
        lp.topMargin = px(6)
        c.addView(v, lp)
        val f = {
            val bg = GradientDrawable()
            bg.setColor(Color.rgb(Prefs.i(this, r), Prefs.i(this, g), Prefs.i(this, b)))
            bg.cornerRadius = px(14).toFloat()
            bg.setStroke(px(1), Color.LTGRAY)
            v.background = bg
        }
        swatches.add(f)
        f()
    }

    private fun tile(top: String, mid: String, bottom: String, col: String): LinearLayout {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.gravity = Gravity.CENTER
        l.setPadding(px(6), px(12), px(6), px(12))
        val bg = GradientDrawable()
        bg.setColor(Color.parseColor(col))
        bg.cornerRadius = px(14).toFloat()
        l.background = bg
        for ((i, s) in listOf(top, mid, bottom).withIndex()) {
            val t = tv(s, if (i == 2) 16f else 12f, i != 1, "#FFFFFF")
            t.gravity = Gravity.CENTER
            l.addView(t)
        }
        return l
    }

    // ---------- Screen ----------
    private fun build() {
        val h = LinearLayout(this)
        h.gravity = Gravity.CENTER_VERTICAL
        val ic = ImageView(this)
        ic.setImageResource(R.mipmap.ic_launcher)
        h.addView(ic, LinearLayout.LayoutParams(px(60), px(60)))
        val ht = LinearLayout(this)
        ht.orientation = LinearLayout.VERTICAL
        ht.setPadding(px(12), 0, 0, 0)
        ht.addView(tv("Gesture Bar", 26f, true, "#1E1B4B"))
        ht.addView(tv("Gesture navigation for third-party launchers", 13f, false, "#555555"))
        h.addView(ht)
        root.addView(h)

        val c0 = card("Service")
        status = tv("", 14f, true)
        c0.addView(status)
        c0.addView(btn("Enable in Accessibility settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })

        val g = card("Gesture guide")
        val row = LinearLayout(this)
        val l1 = LinearLayout.LayoutParams(0, -2, 1f)
        l1.marginEnd = px(6)
        val l2 = LinearLayout.LayoutParams(0, -2, 1f)
        l2.marginEnd = px(6)
        val l3 = LinearLayout.LayoutParams(0, -2, 1f)
        row.addView(tile("LEFT", "swipe up ↑", "Recents", "#2563EB"), l1)
        row.addView(tile("MIDDLE", "swipe up ↑", "Home", "#7C3AED"), l2)
        row.addView(tile("RIGHT", "swipe left ←", "Back", "#DB2777"), l3)
        g.addView(row)
        g.addView(tv(
            "• The bar is split into 3 zones: left, middle, right.\n" +
            "• Middle zone + swipe up = leave the app (Home).\n" +
            "• Left zone + swipe up = Recent apps.\n" +
            "• Right zone + swipe left = Back.\n" +
            "• Every change below applies live.\n" +
            "• If your phone still shows its 3 buttons, hide them in system settings if it lets you.",
            13f, false, "#444444"))

        val a = card("Color")
        sw(a, "Show gesture bar", "show")
        sw(a, "Hide in landscape", "hideLand")
        sw(a, "Enable color", "useColor")
        sb(a, "Red", "cr", 0, 255)
        sb(a, "Green", "cg", 0, 255)
        sb(a, "Blue", "cb", 0, 255)
        sb(a, "Opacity", "ca", 30, 255)
        swatch(a, "cr", "cg", "cb")

        val o = card("Outline")
        sw(o, "Enable outline", "outline")
        sb(o, "Outline width", "ow", 1, 10, " dp")
        sb(o, "Outline red", "or", 0, 255)
        sb(o, "Outline green", "og", 0, 255)
        sb(o, "Outline blue", "ob", 0, 255)
        swatch(o, "or", "og", "ob")

        val p = card("Size, shape and position")
        sb(p, "Length", "len", 40, 400, " dp")
        sb(p, "Width (thickness)", "thick", 2, 40, " dp")
        sb(p, "Height (touch area)", "area", 16, 90, " dp")
        sb(p, "Corner radius (100 = pill)", "radius", 0, 100)
        sb(p, "Horizontal position", "x", -300, 300, " dp")
        sb(p, "Bottom position", "y", 0, 300, " dp")

        val m = card("Behavior")
        sw(m, "Vibrate on gesture", "haptic")
        sw(m, "Press effect", "pressFx")
        sb(m, "Swipe distance needed", "sens", 10, 150, " dp")

        val an = card("Unlock animation")
        sw(an, "Play animation when the phone is unlocked", "animOn")
        val sp = Spinner(this)
        sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            Anims.names.mapIndexed { i, n -> "${i + 1}. $n" })
        sp.setSelection(Prefs.i(this, "anim") - 1)
        sp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                Prefs.put(this@MainActivity, "anim", pos + 1)
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        an.addView(sp)
        sb(an, "Duration", "dur", 200, 2500, " ms")
        an.addView(btn("Test animation") {
            val svc = GestureService.instance
            if (svc == null) Toast.makeText(this, "Enable the service first", Toast.LENGTH_SHORT).show()
            else svc.test()
        })

        val ab = card("About")
        ab.addView(tv("Gesture Bar v1.0\nContributors: Jerron, Claude", 14f))
        ab.addView(btn("Reset all settings") {
            Prefs.reset(this)
            GestureService.instance?.refresh()
            recreate()
        })
    }
}

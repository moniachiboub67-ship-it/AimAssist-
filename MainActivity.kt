package com.aimassistpro

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowInsets
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("aimassist", MODE_PRIVATE) }
    private var selectedColor = Color.GREEN
    private var selectedShape = "cross"
    private lateinit var sizeText: TextView
    private lateinit var alphaText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15/16 edge-to-edge: keep controls clear of status/navigation bars.
        if (Build.VERSION.SDK_INT >= 35) {
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        }
        selectedColor = prefs.getInt("color", Color.GREEN)
        selectedShape = prefs.getString("shape", "cross") ?: "cross"
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 22)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setBackgroundColor(Color.rgb(9, 12, 16))
        }
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(android.view.WindowInsets.Type.systemBars())
                view.setPadding(dp(22) + bars.left, dp(26) + bars.top, dp(22) + bars.right, dp(22) + bars.bottom)
                insets
            }
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content.addView(text("AIMASSIST PRO", 27f, Color.rgb(163, 230, 53), true))
        content.addView(text("استوديو مؤشر التصويب", 17f, Color.WHITE, true).apply { setPadding(0, 4, 0, 18) })
        val preview = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(20, 27, 35)); minimumHeight = dp(170)
        }
        val cross = CrosshairView(this).apply { color = selectedColor; shape = selectedShape }
        preview.addView(cross, FrameLayout.LayoutParams(dp(100), dp(100), Gravity.CENTER))
        content.addView(preview, LinearLayout.LayoutParams(-1, dp(170)).apply { bottomMargin = dp(18) })

        content.addView(text("الشكل", 16f, Color.WHITE, true))
        val shapes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("cross" to "＋", "dot" to "●", "circle" to "◎", "x" to "×").forEach { (key, label) ->
            val b = Button(this).apply { text = label; textSize = 22f; setTextColor(Color.WHITE); setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(39, 49, 61))) }
            b.setOnClickListener { selectedShape = key; cross.shape = key; cross.invalidate(); prefs.edit().putString("shape", key).apply() }
            shapes.addView(b, LinearLayout.LayoutParams(0, dp(54), 1f).apply { setMargins(3, 8, 3, 12) })
        }
        content.addView(shapes)

        content.addView(text("اللون", 16f, Color.WHITE, true))
        val colors = listOf(Color.GREEN, Color.RED, Color.CYAN, Color.YELLOW, Color.WHITE, Color.MAGENTA)
        val colorRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        colors.forEach { c ->
            val b = View(this).apply { setBackgroundColor(c) }
            b.setOnClickListener { selectedColor = c; cross.color = c; cross.invalidate(); prefs.edit().putInt("color", c).apply() }
            colorRow.addView(b, LinearLayout.LayoutParams(0, dp(35), 1f).apply { setMargins(5, 10, 5, 14) })
        }
        content.addView(colorRow)

        sizeText = text("الحجم: ${prefs.getInt("size", 34)}", 14f, Color.LTGRAY)
        content.addView(sizeText)
        val size = SeekBar(this).apply { max = 80; progress = prefs.getInt("size", 34) }
        size.setOnSeekBarChangeListener(listener { v -> sizeText.text = "الحجم: $v"; prefs.edit().putInt("size", v).apply(); cross.stroke = (v / 12f).coerceAtLeast(2f); cross.invalidate() })
        content.addView(size)

        alphaText = text("الشفافية: ${prefs.getInt("alpha", 100)}%", 14f, Color.LTGRAY)
        content.addView(alphaText)
        val alpha = SeekBar(this).apply { max = 100; progress = prefs.getInt("alpha", 100) }
        alpha.setOnSeekBarChangeListener(listener { v -> alphaText.text = "الشفافية: $v%"; prefs.edit().putInt("alpha", v).apply(); cross.alphaValue = v / 100f; cross.invalidate() })
        content.addView(alpha)

        val save = Button(this).apply { text = "حفظ الإعدادات"; setOnClickListener { prefs.edit().putInt("color", selectedColor).putString("shape", selectedShape).apply(); Toast.makeText(this@MainActivity, "تم حفظ الإعدادات", Toast.LENGTH_SHORT).show() } }
        content.addView(save, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(18) })
        val start = Button(this).apply { text = "تفعيل المؤشر العائم"; setOnClickListener { enableOverlay() } }
        content.addView(start, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(8) })
        val stop = Button(this).apply { text = "إيقاف المؤشر"; setOnClickListener { stopService(Intent(this@MainActivity, CrosshairOverlayService::class.java)) } }
        content.addView(stop, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(6) })
        content.addView(text("ملاحظة: قد لا تسمح بعض الألعاب أو التطبيقات بعرض الطبقات العائمة. استخدم الميزة وفق قواعد اللعبة.", 12f, Color.GRAY).apply { setPadding(0, 18, 0, 8) })
        setContentView(root)
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            Toast.makeText(this, "فعّل إذن الظهور فوق التطبيقات ثم ارجع واضغط تفعيل", Toast.LENGTH_LONG).show()
            return
        }
        val i = Intent(this, CrosshairOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        Toast.makeText(this, "تم تفعيل المؤشر", Toast.LENGTH_SHORT).show()
    }

    private fun text(s: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun listener(onChange: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { onChange(progress) }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }
}

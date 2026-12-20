package pk.lockbizz.helper

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView

/** One screen, one big button. The screen is built in code so there is nothing else to keep in step. */
class MainActivity : Activity() {
    private val teal = Color.parseColor("#0F766E")
    private val ink = Color.parseColor("#0F172A")
    private val muted = Color.parseColor("#64748B")
    private val green = Color.parseColor("#15803D")
    private val red = Color.parseColor("#B91C1C")

    private val main = Handler(Looper.getMainLooper())
    private var urdu = true
    private var busy = false
    private var nastaliq: Typeface? = null

    private lateinit var root: LinearLayout
    private lateinit var status: LinearLayout
    private lateinit var ip: EditText
    private lateinit var button: TextView
    private var buttonText: Tx = Texts.button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        urdu = getSharedPreferences("helper", Context.MODE_PRIVATE).getBoolean("urdu", true)
        nastaliq = try { Typeface.createFromAsset(assets, "nastaliq.ttf") } catch (e: Exception) { null }
        window.statusBarColor = teal
        build()
    }

    private fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    private fun box(color: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
        if (stroke != null) setStroke(dp(1), stroke)
    }

    private fun label(t: Tx, size: Float, color: Int, bold: Boolean = false): TextView = TextView(this).apply {
        text = t.get(urdu)
        setTextColor(color)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        // Urdu uses the same Noto Nastaliq face as the lock screen and needs taller lines.
        if (urdu && nastaliq != null) { typeface = nastaliq; setLineSpacing(0f, 1.25f) } else if (bold) typeface = Typeface.DEFAULT_BOLD
        textDirection = if (urdu) View.TEXT_DIRECTION_RTL else View.TEXT_DIRECTION_LTR
        gravity = Gravity.START
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(8) }
    }

    /** Plain left-to-right text for addresses and the TV's own messages. */
    private fun raw(s: String, size: Float, color: Int): TextView = TextView(this).apply {
        text = s; setTextColor(color); setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        typeface = Typeface.MONOSPACE; textDirection = View.TEXT_DIRECTION_LTR; setTextIsSelectable(true)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(8) }
    }

    private fun bigButton(t: Tx, onTap: () -> Unit): TextView = label(t, 18f, Color.WHITE, true).apply {
        gravity = Gravity.CENTER
        background = box(green, 14)
        setPadding(dp(16), dp(18), dp(16), dp(18))
        isClickable = true; isFocusable = true
        setOnClickListener { onTap() }
    }

    private fun build() {
        val typed = if (::ip.isInitialized) ip.text.toString() else ""
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(28))
            layoutDirection = if (urdu) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        }
        root.addView(label(Texts.language, 14f, teal, true).apply {
            gravity = Gravity.END
            setOnClickListener {
                if (busy) return@setOnClickListener
                urdu = !urdu
                getSharedPreferences("helper", Context.MODE_PRIVATE).edit().putBoolean("urdu", urdu).apply()
                build()
            }
        })
        root.addView(label(Texts.title, 24f, ink, true))
        root.addView(label(Texts.intro, 15f, muted))

        val steps = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = box(Color.WHITE, 14, Color.parseColor("#E2E8F0"))
            setPadding(dp(14), dp(14), dp(14), dp(6))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6); bottomMargin = dp(14) }
        }
        listOf(Texts.step1, Texts.step2, Texts.step3).forEachIndexed { i, t ->
            steps.addView(label(Tx("${i + 1}. ${t.en}", "${i + 1}۔ ${t.ur}"), 15f, ink))
        }
        root.addView(steps)

        status = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(status)

        button = bigButton(buttonText) { start(null) }
        root.addView(button)

        root.addView(label(Texts.ipLabel, 13f, muted).apply { (layoutParams as LinearLayout.LayoutParams).topMargin = dp(18) })
        ip = EditText(this).apply {
            setText(typed)
            hint = "192.168.1.25"
            inputType = InputType.TYPE_CLASS_PHONE
            textDirection = View.TEXT_DIRECTION_LTR
            setTextColor(ink)
            background = box(Color.WHITE, 10, Color.parseColor("#CBD5E1"))
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        root.addView(ip)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F8FAFC"))
            isFillViewport = true
            addView(root)
        })
    }

    private fun card(color: Int, tint: Int, fill: LinearLayout.() -> Unit) {
        status.removeAllViews()
        status.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = box(tint, 12, color)
            setPadding(dp(14), dp(14), dp(14), dp(6))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(14) }
            fill()
        })
    }

    private fun setButton(t: Tx) { buttonText = t; button.text = t.get(urdu) }

    private fun showStage(stage: Stage, percent: Int?) {
        val t = when (stage) {
            Stage.FIND -> Texts.find
            Stage.APPROVE -> Texts.approve
            Stage.DOWNLOAD -> Texts.download
            Stage.INSTALL -> Texts.install
            Stage.PROTECT -> Texts.protect
        }
        card(teal, Color.parseColor("#F0FDFA")) {
            addView(ProgressBar(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(dp(28), dp(28)).apply { bottomMargin = dp(8) }
            })
            addView(label(t, 16f, ink))
            if (percent != null && stage == Stage.DOWNLOAD) addView(raw("$percent%", 16f, teal))
        }
    }

    private fun problem(t: Tx, detail: String? = null) = card(red, Color.parseColor("#FEF2F2")) {
        addView(label(t, 16f, red))
        if (!detail.isNullOrBlank()) addView(raw(detail, 12f, red))
    }

    private fun start(chosen: String?) {
        if (busy) return
        var host = chosen
        if (host == null && ip.text.toString().isNotBlank()) {
            host = TvSetup.cleanIp(ip.text.toString())
            if (host == null) { problem(Texts.badIp); return }
        }
        busy = true
        button.alpha = 0.5f
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        showStage(if (host == null) Stage.FIND else Stage.APPROVE, null)
        val installer = TvInstaller(filesDir, cacheDir)
        Thread {
            val out = try {
                installer.run(host) { s, p -> main.post { if (busy) showStage(s, p) } }
            } catch (e: Throwable) {
                Outcome.Error(e.toString().take(600))
            }
            main.post { show(out) }
        }.start()
    }

    private fun show(out: Outcome) {
        busy = false
        button.alpha = 1f
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setButton(Texts.again)
        when (out) {
            is Outcome.NotFound -> problem(Texts.notFound)
            is Outcome.Several -> card(teal, Color.parseColor("#F0FDFA")) {
                addView(label(Texts.several, 16f, ink))
                out.hosts.forEach { h ->
                    addView(raw(h, 18f, teal).apply {
                        setTextIsSelectable(false)
                        background = box(Color.WHITE, 10, teal)
                        setPadding(dp(12), dp(12), dp(12), dp(12))
                        setOnClickListener { start(h) }
                    })
                }
            }
            is Outcome.Unreachable -> problem(Texts.unreachable, out.host)
            is Outcome.NotApproved -> problem(Texts.notApproved)
            is Outcome.NoAppFile -> problem(
                when (out.reason) { "no_link" -> Texts.noLink; "checksum" -> Texts.wrongFile; else -> Texts.downloadFailed }
            )
            is Outcome.InstallFailed -> problem(Texts.installFailed, out.detail)
            is Outcome.Error -> problem(Texts.error, out.detail)
            is Outcome.Done -> {
                val good = TvSetup.ok(out.result)
                if (good) setButton(Texts.another)
                card(if (good) green else red, Color.parseColor(if (good) "#F0FDF4" else "#FEF2F2")) {
                    val c = if (good) green else red
                    if (out.tvName.isNotEmpty()) addView(raw("${Texts.tv.get(false)} ${out.tvName}", 13f, muted))
                    if (out.installed) addView(label(Texts.installed, 15f, c))
                    addView(label(Texts.result(out.result), 17f, c, true))
                    if (out.result == TvResult.FAILED && out.detail.isNotEmpty()) addView(raw(out.detail, 12f, red))
                    if (good) addView(label(Texts.next, 15f, ink))
                }
            }
        }
    }
}

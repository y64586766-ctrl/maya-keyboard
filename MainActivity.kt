package com.maya.keyboard

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val navy = Color.rgb(5, 11, 29)
    private val cyan = Color.rgb(0, 216, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(18), dp(22), dp(24))
            setBackgroundColor(navy)
        }
        val scroll = ScrollView(this).apply { addView(page) }
        setContentView(scroll)

        val logo = ImageView(this).apply {
            setImageDrawable(android.graphics.drawable.Drawable.createFromStream(assets.open("maya_keyboard_logo.png"), null))
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "MAYA KEYBOARD logo"
        }
        page.addView(logo, LinearLayout.LayoutParams(dp(220), dp(220)).apply { bottomMargin = dp(10) })

        page.addView(TextView(this).apply {
            text = "MAYA KEYBOARD"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }, fullWidth())

        page.addView(TextView(this).apply {
            text = "አማርኛ • ENGLISH • EMOJI • 100+ THEMES"
            textSize = 13f
            setTextColor(cyan)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(22))
        }, fullWidth())

        addAction(page, "①  Enable MAYA KEYBOARD", "Android Settings ውስጥ keyboard-ን ለማብራት") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        addAction(page, "②  Choose MAYA KEYBOARD", "የሚጠቀምበትን keyboard ለመምረጥ") {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
        addAction(page, "③  Open themes and customize", "100+ themes፣ key font size እና key height") {
            AlertDialog.Builder(this)
                .setTitle("MAYA KEYBOARD themes")
                .setMessage("Keyboard-ን ከመረጥክ በኋላ በማንኛውም የጽሑፍ ቦታ ጫን። ከላይ ያለውን 🎨 ቁልፍ በመጫን Nature, Cars, Football እና Extra themes መቀየር ትችላለህ።")
                .setPositiveButton("OK", null)
                .show()
        }

        page.addView(TextView(this).apply {
            text = "PRIVATE BY DESIGN\nMAYA KEYBOARD የInternet permission አይጠይቅም። ይህ የመጀመሪያ source build ነው፤ በስልክ ላይ ከመጫንህ በፊት keyboard permission በAndroid Settings እንደሚፈቅድ ተመልከት።"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(24), dp(8), dp(8))
        }, fullWidth())
    }

    private fun addAction(parent: LinearLayout, title: String, subtitle: String, action: () -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = GradientDrawable().apply {
                setColor(Color.rgb(13, 27, 52))
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), Color.rgb(0, 125, 190))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
        card.addView(TextView(this).apply {
            text = title
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        card.addView(TextView(this).apply {
            text = subtitle
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(5), 0, 0)
        })
        parent.addView(card, fullWidth().apply { bottomMargin = dp(12) })
    }

    private fun fullWidth() = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

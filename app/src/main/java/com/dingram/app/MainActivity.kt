package com.dingram.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(createScreen())
        } catch (error: Exception) {
            Toast.makeText(this, "Не удалось открыть Dingram: ${error.javaClass.simpleName}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun createScreen(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(Color.rgb(17, 18, 26))
        }
        val logo = TextView(this).apply {
            text = "D"
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = shape(0xFF6C63FF.toInt(), 18)
            setPadding(dp(24), dp(12), dp(24), dp(12))
        }
        val title = TextView(this).apply {
            text = "Dingram"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, dp(16), 0, dp(4))
        }
        val subtitle = TextView(this).apply {
            text = "Общение без лишнего."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(0xFF9A9BA8.toInt())
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
            background = shape(0xFF1B1D29.toInt(), 20)
        }
        val heading = TextView(this).apply {
            text = "Добро пожаловать"
            textSize = 21f
            setTextColor(Color.WHITE)
        }
        val description = TextView(this).apply {
            text = "Введи номер телефона, чтобы начать."
            textSize = 14f
            setTextColor(0xFF9A9BA8.toInt())
            setPadding(0, dp(8), 0, dp(16))
        }
        val phone = EditText(this).apply {
            hint = "+49 000 000000"
            inputType = InputType.TYPE_CLASS_PHONE
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(0xFF77798A.toInt())
            backgroundTintList = android.content.res.ColorStateList.valueOf(0xFF6C63FF.toInt())
        }
        val button = Button(this).apply {
            text = "Продолжить"
            isAllCaps = false
            setOnClickListener {
                if (phone.text.toString().isBlank()) {
                    phone.error = "Введи номер телефона"
                } else {
                    Toast.makeText(this@MainActivity, "Подключение Telegram появится в следующем обновлении.", Toast.LENGTH_LONG).show()
                }
            }
        }
        panel.addView(heading)
        panel.addView(description)
        panel.addView(phone, LinearLayout.LayoutParams(-1, dp(54)))
        panel.addView(button, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(14) })
        root.addView(logo)
        root.addView(title)
        root.addView(subtitle)
        root.addView(panel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(30) })
        val note = TextView(this).apply {
            text = "Первая версия интерфейса. Авторизация и чаты будут подключены отдельно."
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(0xFF77798A.toInt())
            setPadding(dp(8), dp(16), dp(8), 0)
        }
        root.addView(note)
        return root
    }

    private fun shape(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

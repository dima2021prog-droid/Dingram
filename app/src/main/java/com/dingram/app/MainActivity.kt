package com.dingram.app

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.text.InputType
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildScreen())
    }

    private fun buildScreen(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(26), dp(24), dp(26), dp(24))
            setBackgroundColor(0xFF11121A.toInt())
        }

        val logo = TextView(this).apply {
            text = "D"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF6C63FF.toInt())
            setPadding(dp(22), dp(12), dp(22), dp(12))
        }

        val title = TextView(this).apply {
            text = "Dingram"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, dp(18), 0, dp(5))
        }

        val subtitle = TextView(this).apply {
            text = "Общение без лишнего."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(0xFF9A9BA8.toInt())
        }

        val card = MaterialCardView(this).apply {
            radius = dp(22).toFloat()
            cardElevation = 0f
            setCardBackgroundColor(0xFF1B1D29.toInt())
            strokeWidth = dp(1)
            strokeColor = 0xFF2A2C3B.toInt()
        }

        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
        }

        val heading = TextView(this).apply {
            text = "Добро пожаловать"
            textSize = 21f
            setTextColor(0xFFFFFFFF.toInt())
        }

        val description = TextView(this).apply {
            text = "Введи номер телефона, чтобы начать."
            textSize = 14f
            setTextColor(0xFF9A9BA8.toInt())
            setPadding(0, dp(8), 0, dp(20))
        }

        val phoneLayout = TextInputLayout(this).apply {
            hint = "Номер телефона"
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxStrokeColor(0xFF6C63FF.toInt())
        }

        val phoneInput = TextInputEditText(phoneLayout.context).apply {
            inputType = InputType.TYPE_CLASS_PHONE
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF77798A.toInt())
            hint = "+49 000 000000"
        }
        phoneLayout.addView(phoneInput, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        val button = MaterialButton(this).apply {
            text = "Продолжить"
            isAllCaps = false
            cornerRadius = dp(14)
            setBackgroundColor(0xFF6C63FF.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener {
                val phone = phoneInput.text?.toString()?.trim().orEmpty()
                if (phone.isBlank()) {
                    phoneLayout.error = "Введи номер телефона"
                } else {
                    phoneLayout.error = null
                    Toast.makeText(
                        this@MainActivity,
                        "Вход через Telegram подключим на следующем этапе.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        val note = TextView(this).apply {
            text = "Это первая версия интерфейса. Авторизация и чаты появятся после подключения Telegram."
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(0xFF77798A.toInt())
            setPadding(dp(8), dp(18), dp(8), 0)
        }

        form.addView(heading)
        form.addView(description)
        form.addView(phoneLayout)
        form.addView(button, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
        ).apply { topMargin = dp(18) })
        card.addView(form)

        root.addView(logo)
        root.addView(title)
        root.addView(subtitle)
        root.addView(card, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(34) })
        root.addView(note)
        return root
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

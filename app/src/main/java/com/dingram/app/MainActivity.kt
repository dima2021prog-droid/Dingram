package com.dingram.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var root: LinearLayout

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 9, 14)
        window.navigationBarColor = Color.rgb(7, 9, 14)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(7, 9, 14))
            setPadding(dp(10), dp(8), dp(10), dp(7))
        }

        root.addView(buildHeader(), LinearLayout.LayoutParams(-1, dp(58)))

        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(12, 15, 22))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(false)
            settings.userAgentString = settings.userAgentString
            webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        Toast.makeText(this@MainActivity, "Не удалось загрузить Telegram. Проверь интернет.", Toast.LENGTH_LONG).show()
                    }
                }
            }
            webChromeClient = WebChromeClient()
        }
        val webParams = LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(9)
            bottomMargin = dp(9)
        }
        root.addView(webView, webParams)
        root.addView(buildDock(), LinearLayout.LayoutParams(-1, dp(66)))

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        setContentView(root)

        if (savedInstanceState == null) {
            webView.loadUrl(TELEGRAM_URL)
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun buildHeader(): View {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), 0, dp(8), 0)
            background = glassBackground(0xE8171D29.toInt(), 22)
        }

        val mark = TextView(this).apply {
            text = "D"
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF42B9FF.toInt(), 0xFF2475E8.toInt())
            ).apply { cornerRadius = dp(13).toFloat() }
        }
        header.addView(mark, LinearLayout.LayoutParams(dp(39), dp(39)))

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }
        brand.addView(TextView(this).apply {
            text = "Dingram"
            textSize = 17f
            setTextColor(0xFFF4F7FC.toInt())
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            includeFontPadding = false
        })
        brand.addView(TextView(this).apply {
            text = "YOUR SPACE. YOUR MESSAGES."
            textSize = 8f
            letterSpacing = 0.12f
            setTextColor(0xFF8492A8.toInt())
            includeFontPadding = false
            setPadding(0, dp(3), 0, 0)
        })
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val menu = TextView(this).apply {
            text = "•••"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(0xFFE4ECF8.toInt())
            background = roundedBackground(0x242E9FFF, 15, 0x335DADFF)
            isClickable = true
            isFocusable = true
            setOnClickListener { showAppMenu(it) }
        }
        header.addView(menu, LinearLayout.LayoutParams(dp(42), dp(42)))
        return header
    }

    private fun buildDock(): View {
        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(7), dp(5), dp(7), dp(5))
            background = glassBackground(0xE8171D29.toInt(), 22)
        }
        dock.addView(dockAction("‹", "НАЗАД") {
            if (webView.canGoBack()) webView.goBack()
        }, LinearLayout.LayoutParams(0, -1, 1f))
        dock.addView(dockAction("↻", "ОБНОВИТЬ") {
            webView.reload()
        }, LinearLayout.LayoutParams(0, -1, 1f))
        dock.addView(dockAction("⌂", "В НАЧАЛО") {
            webView.loadUrl(TELEGRAM_URL)
        }, LinearLayout.LayoutParams(0, -1, 1f))
        return dock
    }

    private fun dockAction(symbol: String, caption: String, action: () -> Unit): View {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            background = roundedBackground(0x00000000, 15, 0x00000000)
            setOnClickListener { action() }
        }
        item.addView(TextView(this).apply {
            text = symbol
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(0xFF65B8FF.toInt())
            includeFontPadding = false
        })
        item.addView(TextView(this).apply {
            text = caption
            textSize = 8f
            letterSpacing = 0.08f
            gravity = Gravity.CENTER
            setTextColor(0xFF9AA8BB.toInt())
            includeFontPadding = false
            setPadding(0, dp(2), 0, 0)
        })
        return item
    }

    private fun showAppMenu(anchor: View) {
        PopupMenu(this, anchor).apply {
            menu.add("Перезагрузить Telegram").setOnMenuItemClickListener {
                webView.reload()
                true
            }
            menu.add("Открыть Telegram Web").setOnMenuItemClickListener {
                webView.loadUrl(TELEGRAM_URL)
                true
            }
            menu.add("О Dingram").setOnMenuItemClickListener {
                Toast.makeText(this@MainActivity, "Dingram 1.2.0 • Telegram Web", Toast.LENGTH_LONG).show()
                true
            }
            show()
        }
    }

    private fun glassBackground(fill: Int, radius: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), 0x2EFFFFFF)
    }

    private fun roundedBackground(fill: Int, radius: Int, stroke: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val TELEGRAM_URL = "https://web.telegram.org/k/"
    }
}

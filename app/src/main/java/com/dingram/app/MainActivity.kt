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

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(dp(14), dp(8), dp(14), dp(8))
        }

        root.addView(buildHeader(), LinearLayout.LayoutParams(-1, dp(82)))

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(false)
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

        root.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(7)
            bottomMargin = dp(9)
        })
        root.addView(buildDock(), LinearLayout.LayoutParams(-1, dp(66)))

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        setContentView(root)

        if (savedInstanceState == null) webView.loadUrl(TELEGRAM_URL)
        else webView.restoreState(savedInstanceState)
    }

    private fun buildHeader(): View {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "Dingram"
            textSize = 29f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            includeFontPadding = false
        }
        row.addView(title, LinearLayout.LayoutParams(0, -2, 1f))

        val settings = TextView(this).apply {
            text = "⚙"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = outlineBackground(Color.BLACK, 50)
            isClickable = true
            isFocusable = true
            setOnClickListener { showAppMenu(it) }
        }
        row.addView(settings, LinearLayout.LayoutParams(dp(46), dp(46)))

        val sub = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(7), 0, 0)
        }
        sub.addView(TextView(this).apply {
            text = "⠿"
            textSize = 16f
            setTextColor(Color.WHITE)
            includeFontPadding = false
        })
        sub.addView(TextView(this).apply {
            text = "ЛИЧНОЕ ПРОСТРАНСТВО  ·  MESSENGER"
            textSize = 9f
            letterSpacing = 0.18f
            setTextColor(0xFFBDBDBD.toInt())
            includeFontPadding = false
            setPadding(dp(7), 0, 0, 0)
        })

        wrap.addView(row)
        wrap.addView(sub)
        return wrap
    }

    private fun buildDock(): View {
        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(5), dp(5), dp(5))
            background = outlineBackground(Color.BLACK, 40)
        }

        dock.addView(navItem("Чаты", true) {
            webView.loadUrl(TELEGRAM_URL)
        }, LinearLayout.LayoutParams(0, -1, 1f))
        dock.addView(navItem("Назад", false) {
            if (webView.canGoBack()) webView.goBack()
        }, LinearLayout.LayoutParams(0, -1, 1f))
        dock.addView(navItem("Обновить", false) {
            webView.reload()
        }, LinearLayout.LayoutParams(0, -1, 1f))
        dock.addView(navItem("•••", false) {
            showAppMenu(dock)
        }, LinearLayout.LayoutParams(0, -1, 0.8f))
        return dock
    }

    private fun navItem(label: String, selected: Boolean, action: () -> Unit): View {
        return TextView(this).apply {
            text = label
            textSize = if (selected) 14f else 13f
            gravity = Gravity.CENTER
            setTextColor(if (selected) Color.BLACK else Color.WHITE)
            typeface = if (selected) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL)
            background = if (selected) pillBackground(Color.WHITE) else pillBackground(Color.TRANSPARENT)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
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
                Toast.makeText(this@MainActivity, "Dingram 1.2.1 • Telegram Web", Toast.LENGTH_LONG).show()
                true
            }
            show()
        }
    }

    private fun outlineBackground(fill: Int, radius: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), Color.WHITE)
    }

    private fun pillBackground(fill: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(35).toFloat()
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

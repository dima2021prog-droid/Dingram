package com.dingram.app

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.Window
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private val prefs by lazy { getSharedPreferences("dingram_appearance", MODE_PRIVATE) }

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
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    applyWebAppearance()
                }
                override fun onReceivedError(view: WebView?, request: android.webkit.WebResourceRequest?, error: android.webkit.WebResourceError?) {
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
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = outlineBackground(Color.BLACK, 50)
            isClickable = true
            isFocusable = true
            setOnClickListener { showSettingsDialog() }
        }
        row.addView(settings, LinearLayout.LayoutParams(dp(50), dp(50)))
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
            background = outlineBackground(Color.BLACK, prefs.getInt("dockRadius", 40))
        }
        dock.addView(navItem("Чаты", true) { webView.loadUrl(TELEGRAM_URL) }, LinearLayout.LayoutParams(0, -1, 1f))
        dock.addView(navItem("Назад", false) { if (webView.canGoBack()) webView.goBack() }, LinearLayout.LayoutParams(0, -1, 1f))
        dock.addView(navItem("Обновить", false) { webView.reload() }, LinearLayout.LayoutParams(0, -1, 1f))
        dock.addView(navItem("•••", false) { showSettingsDialog() }, LinearLayout.LayoutParams(0, -1, 0.8f))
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

    private fun showSettingsDialog() {
        val dialog = Dialog(this)
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(22))
            background = outlineBackground(Color.BLACK, 28)
        }
        panel.addView(titleText("Настройки", 28f))
        panel.addView(bodyText("DINGRAM  ·  ЛИЧНОЕ ПРОСТРАНСТВО"))
        panel.addView(actionRow("Настроить интерфейс", "Цвета, скругления, размеры и детали") {
            dialog.dismiss()
            showAppearanceDialog()
        })
        panel.addView(actionRow("Перезагрузить Telegram", "Обновить содержимое") {
            dialog.dismiss()
            webView.reload()
        })
        panel.addView(actionRow("Открыть Telegram Web", "Перейти на главный экран") {
            dialog.dismiss()
            webView.loadUrl(TELEGRAM_URL)
        })
        panel.addView(actionRow("О Dingram", "Версия 1.3 · Telegram Web") {
            Toast.makeText(this, "Dingram 1.3", Toast.LENGTH_SHORT).show()
        })
        panel.addView(closeButton { dialog.dismiss() })
        showDialog(dialog, panel, 0.92f, 0.78f)
    }

    private fun showAppearanceDialog() {
        val dialog = Dialog(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = outlineBackground(Color.BLACK, 28)
        }
        content.addView(titleText("Настроить интерфейс", 25f))
        content.addView(bodyText("Внешний вид сохраняется на устройстве и применяется к Telegram Web."))

        val scroll = ScrollView(this)
        val controls = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(controls)
        controls.addView(sectionLabel("ФОРМА И СКРУГЛЕНИЯ"))
        addSlider(controls, "Скругление карточек", "cardRadius", 8, 32, 22, " px")
        addSlider(controls, "Скругление сообщений", "bubbleRadius", 4, 30, 20, " px")
        addSlider(controls, "Скругление меню", "menuRadius", 4, 30, 18, " px")
        addSlider(controls, "Скругление нижней панели", "dockRadius", 18, 48, 40, " px")

        controls.addView(sectionLabel("РАЗМЕРЫ И ПЛОТНОСТЬ"))
        addSlider(controls, "Размер текста", "fontScale", 85, 125, 100, "%")
        addSlider(controls, "Размер заголовков", "headingScale", 85, 130, 105, "%")
        addSlider(controls, "Отступы между элементами", "spacing", 6, 22, 12, " px")
        addSlider(controls, "Толщина контуров", "borderWidth", 1, 3, 1, " px")

        controls.addView(sectionLabel("ЦВЕТА"))
        controls.addView(bodyText("Фон остаётся чёрным, можно менять оттенок текста и контуров."))
        val colors = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        addColorChoice(colors, "Белый", "#FFFFFF")
        addColorChoice(colors, "Серебро", "#D0D0D0")
        addColorChoice(colors, "Серый", "#A0A0A0")
        controls.addView(colors)

        controls.addView(sectionLabel("ДОПОЛНИТЕЛЬНО"))
        addSwitch(controls, "Компактный режим", "compactMode", false)
        addSwitch(controls, "Тонкие декоративные детали", "detailsMode", true)
        addSwitch(controls, "Контрастные границы", "highContrast", true)

        content.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        content.addView(closeButton { dialog.dismiss(); applyWebAppearance() }.apply { text = "Готово" })
        showDialog(dialog, content, 0.96f, 0.92f)
    }

    private fun addSlider(parent: LinearLayout, label: String, key: String, min: Int, max: Int, fallback: Int, suffix: String) {
        val current = prefs.getInt(key, fallback)
        val heading = TextView(this).apply {
            text = "$label  ·  $current$suffix"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, dp(10), 0, 0)
        }
        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = current.coerceIn(min, max) - min
            progressTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                val v = min + value
                heading.text = "$label  ·  $v$suffix"
                if (fromUser) {
                    prefs.edit().putInt(key, v).apply()
                    applyWebAppearance()
                }
            }
            override fun onStartTrackingTouch(bar: SeekBar?) {}
            override fun onStopTrackingTouch(bar: SeekBar?) {}
        })
        parent.addView(heading)
        parent.addView(seek)
    }

    private fun addColorChoice(parent: LinearLayout, label: String, color: String) {
        val selected = prefs.getString("textColor", "#FFFFFF") == color
        val button = TextView(this).apply {
            text = label
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(if (selected) Color.BLACK else Color.WHITE)
            background = pillBackground(if (selected) Color.WHITE else Color.TRANSPARENT)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setOnClickListener {
                prefs.edit().putString("textColor", color).apply()
                applyWebAppearance()
                Toast.makeText(this@MainActivity, "Цвет применён", Toast.LENGTH_SHORT).show()
            }
        }
        parent.addView(button, LinearLayout.LayoutParams(0, dp(42), 1f).apply { setMargins(dp(3), dp(8), dp(3), dp(8)) })
    }

    private fun addSwitch(parent: LinearLayout, label: String, key: String, fallback: Boolean) {
        val toggle = Switch(this).apply {
            text = label
            textSize = 14f
            setTextColor(Color.WHITE)
            isChecked = prefs.getBoolean(key, fallback)
            buttonTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(key, checked).apply()
                applyWebAppearance()
            }
        }
        parent.addView(toggle)
    }

    private fun applyWebAppearance() {
        if (!::webView.isInitialized) return
        val textColor = prefs.getString("textColor", "#FFFFFF") ?: "#FFFFFF"
        val radius = prefs.getInt("cardRadius", 22)
        val bubble = prefs.getInt("bubbleRadius", 20)
        val menu = prefs.getInt("menuRadius", 18)
        val font = prefs.getInt("fontScale", 100)
        val heading = prefs.getInt("headingScale", 105)
        val border = prefs.getInt("borderWidth", 1)
        val compactCss = if (prefs.getBoolean("compactMode", false)) ".chatlist-chat { min-height: 3.7rem !important; margin-block: 2px !important; } .chatlist { gap: 1px !important; }" else ""
        val detailsCss = if (prefs.getBoolean("detailsMode", true)) ".chatlist-chat, .chat-input-wrapper, .btn-menu, .popup, .modal-dialog { outline: 1px solid rgba(255,255,255,.16) !important; outline-offset: 1px !important; }" else ""
        val contrastCss = if (!prefs.getBoolean("highContrast", true)) ".chatlist-chat, .chat-input-wrapper, .btn-menu, .popup, .modal-dialog { border-color: rgba(255,255,255,.38) !important; }" else ""
        val headingCss = if (heading != 100) ".sidebar-header__title, .dialog-title, .modal-title { font-size: calc(1em * $heading / 100) !important; }" else ""

        val css = """
            :root {
              color-scheme: dark !important;
              --background-color: #000000 !important;
              --surface-color: #000000 !important;
              --surface-hover-color: #171717 !important;
              --primary-text-color: $textColor !important;
              --secondary-text-color: $textColor !important;
              --border-color: rgba(255,255,255,.78) !important;
              --input-search-border-color: rgba(255,255,255,.78) !important;
              --primary-color: #FFFFFF !important;
              --message-out-background-color: #111111 !important;
              --message-in-background-color: #050505 !important;
              --dingram-radius: \${radius}px;
              --dingram-bubble-radius: \${bubble}px;
              --dingram-menu-radius: \${menu}px;
              --dingram-border: \${border}px;
            }
            html { font-size: calc(16px * $font / 100) !important; background:#000 !important; }
            html, body, #page-chats, .whole, #main-columns,
            #column-left, #column-center, #column-right, .main-column,
            .sidebar, .sidebar-content, .sidebar-slider-item, .chatlist-container,
            #chatlist-container, .chatlist, .tabs-container, .tabs-tab {
              background: #000000 !important; color: $textColor !important;
            }
            .sidebar-header, .main-search-sidebar-header {
              background:#000 !important; color:$textColor !important;
              border-bottom:\${border}px solid rgba(255,255,255,.55) !important;
            }
            .sidebar-header__title, .sidebar-header__subtitle,
            .dialog-title, .dialog-subtitle, .dialog-title-details {
              color:$textColor !important;
            }
            .chatlist { padding-inline:5px !important; }
            .chatlist-chat {
              background:#000 !important; color:$textColor !important;
              border:\${border}px solid rgba(255,255,255,.68) !important;
              border-radius:\${radius}px !important;
              margin:5px 3px !important; padding-inline:10px !important;
              box-sizing:border-box !important;
            }
            .chatlist-chat.menu-open, .chatlist-chat.is-forum-open,
            .chatlist-chat.is-dragover, .chatlist-chat:hover { background:#151515 !important; }
            .chatlist-chat .dialog-title, .chatlist-chat .dialog-subtitle,
            .chatlist-chat .dialog-title-details { color:$textColor !important; }
            #column-center { border-inline:\${border}px solid rgba(255,255,255,.45) !important; }
            .chat-input, .chat-input-container, .chat-input-wrapper,
            .input-message-container {
              background:#000 !important; color:$textColor !important;
              border-radius:\${radius}px !important;
            }
            .chat-input-wrapper {
              border:\${border}px solid rgba(255,255,255,.82) !important;
              box-shadow:none !important;
            }
            .input-field-input, .input-search-input, input, textarea,
            [contenteditable="true"] {
              background:#050505 !important; color:$textColor !important;
              border-color:rgba(255,255,255,.75) !important;
              border-radius:\${menu}px !important; caret-color:#fff !important;
            }
            input::placeholder, textarea::placeholder { color:rgba(255,255,255,.58) !important; }
            .bubble, .message, .message-content, .bubble-content {
              border-radius:\${bubble}px !important; color:$textColor !important;
            }
            .popup, .popup-container, .popup-content, .popup-body,
            .btn-menu, .btn-menu-items, .btn-menu-item, .contextmenu,
            .menu, .modal, .modal-dialog {
              background:#050505 !important; color:$textColor !important;
              border:\${border}px solid rgba(255,255,255,.82) !important;
              border-radius:\${menu}px !important;
              box-shadow:0 12px 40px rgba(0,0,0,.72) !important;
            }
            .btn-menu-item, .btn-menu-item-text, .popup .row-title,
            .popup .row-subtitle, .modal .modal-title, .modal .modal-body {
              color:$textColor !important;
            }
            .btn-menu-item:hover, .btn-menu-item.hover { background:#202020 !important; }
            .btn, .btn-icon, .btn-circle, .checkbox-box-border, .radio-box {
              border-color:rgba(255,255,255,.8) !important;
            }
            .btn-primary, .btn-send { color:#000 !important; background:#fff !important; }
            .btn-primary svg, .btn-send svg { color:#000 !important; }
            $detailsCss
            $compactCss
            $contrastCss
            $headingCss
            ::-webkit-scrollbar { width:5px !important; height:5px !important; }
            ::-webkit-scrollbar-thumb { background:#777 !important; border-radius:8px !important; }
            ::-webkit-scrollbar-track { background:#000 !important; }
        """.trimIndent()
        val safeCss = css.replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ")
        val js = """
            (function() {
              var css = '$safeCss';
              function install() {
                if (!document.head || !document.documentElement) return;
                var style = document.getElementById('dingram-custom-style');
                if (!style) {
                  style = document.createElement('style');
                  style.id = 'dingram-custom-style';
                  document.head.appendChild(style);
                }
                if (style.textContent !== css) style.textContent = css;
              }
              install();
              if (!window.__dingramThemeObserver) {
                window.__dingramThemeObserver = new MutationObserver(function() {
                  if (!document.getElementById('dingram-custom-style')) install();
                });
                window.__dingramThemeObserver.observe(document.documentElement, {childList:true, subtree:true});
              }
            })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }
    private fun actionRow(title: String, subtitle: String, action: () -> Unit): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = outlineBackground(Color.BLACK, 18)
            setOnClickListener { action() }
        }
        box.addView(titleText(title, 17f))
        box.addView(bodyText(subtitle))
        return box.also { (it.layoutParams as? LinearLayout.LayoutParams)?.bottomMargin = dp(10) }
    }

    private fun titleText(value: String, size: Float) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(Color.WHITE)
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setPadding(0, 0, 0, dp(8))
    }

    private fun bodyText(value: String) = TextView(this).apply {
        text = value
        textSize = 11f
        letterSpacing = 0.12f
        setTextColor(0xFFBDBDBD.toInt())
        setPadding(0, 0, 0, dp(14))
    }

    private fun sectionLabel(value: String) = TextView(this).apply {
        text = value
        textSize = 11f
        letterSpacing = 0.16f
        setTextColor(0xFFBDBDBD.toInt())
        setPadding(0, dp(18), 0, dp(4))
    }

    private fun closeButton(action: () -> Unit) = Button(this).apply {
        text = "Закрыть"
        setTextColor(Color.BLACK)
        background = pillBackground(Color.WHITE)
        setOnClickListener { action() }
    }

    private fun showDialog(dialog: Dialog, view: View, width: Float, height: Float) {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * width).toInt(), (resources.displayMetrics.heightPixels * height).toInt())
        dialog.show()
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * width).toInt(), (resources.displayMetrics.heightPixels * height).toInt())
    }

    private fun outlineBackground(fill: Int, radius: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(prefs.getInt("borderWidth", 1)), Color.WHITE)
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

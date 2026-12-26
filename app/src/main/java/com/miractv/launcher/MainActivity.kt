package com.miractv.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import kotlin.math.abs

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var lastAxisX = 0f
    private var lastAxisY = 0f
    private var lastAxisAt = 0L
    private val mainHandler = Handler(Looper.getMainLooper())
    private var channelTimeout: Runnable? = null

    private val officialHosts = setOf(
        "trt1.com.tr", "atv.com.tr", "showtv.com.tr", "kanald.com.tr",
        "startv.com.tr", "nowtv.com.tr", "tv8.com.tr", "trthaber.com",
        "ahaber.com.tr", "ntv.com.tr", "cnnturk.com", "haberturk.com",
        "trtspor.com.tr", "trtbelgesel.com.tr", "trtcocuk.com", "kontv.com.tr"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyImmersiveMode()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.databaseEnabled = true
        web.settings.allowFileAccess = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.setSupportMultipleWindows(false)
        web.settings.loadWithOverviewMode = true
        web.settings.useWideViewPort = true
        web.settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                return uri.scheme != "https" && uri.scheme != "http"
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                channelTimeout?.let { mainHandler.removeCallbacks(it) }
                channelTimeout = null
                if (url?.startsWith("file:///android_asset/index.html") == true) {
                    web.addJavascriptInterface(TvBridge(), "AndroidTV")
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: android.webkit.WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true && request.url.host != null) {
                    returnToLauncher("Kanal sayfası yüklenemedi. İnternet veya yayıncı erişimi kontrol edilmeli.")
                }
            }

            override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: android.webkit.WebResourceResponse?
            ) {
                super.onReceivedHttpError(view, request, errorResponse)
                if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 400) {
                    returnToLauncher("Yayıncı sayfayı açmadı (HTTP ${errorResponse?.statusCode}).")
                }
            }
        }
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(TvBridge(), "AndroidTV")
        web.setBackgroundColor(Color.BLACK)
        web.isFocusable = true
        web.isFocusableInTouchMode = true
        web.loadUrl("file:///android_asset/index.html")
        setContentView(web)
        web.requestFocus()
    }

    private fun applyImmersiveMode() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveMode()
    }

    inner class TvBridge {
        @JavascriptInterface
        fun launchApp(packageName: String) {
            runOnUiThread {
                try {
                    val intent = packageManager.getLaunchIntentForPackage(packageName)
                    if (intent != null) startActivity(intent)
                    else Toast.makeText(this@MainActivity, "Bu uygulama telefonda yüklü değil.", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Uygulama açılamadı.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        @JavascriptInterface
        fun showAllApps() {
            runOnUiThread {
                try {
                    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    val activities = packageManager.queryIntentActivities(launcherIntent, 0)
                        .filter { it.activityInfo.packageName != packageName }
                        .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
                    if (activities.isEmpty()) {
                        Toast.makeText(this@MainActivity, "Açılabilir uygulama bulunamadı.", Toast.LENGTH_SHORT).show()
                        return@runOnUiThread
                    }
                    val labels = activities.map { it.loadLabel(packageManager).toString() }.toTypedArray()
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Yüklü Uygulamalar")
                        .setItems(labels) { _, which ->
                            val pkg = activities[which].activityInfo.packageName
                            packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) }
                        }
                        .setNegativeButton("Kapat", null)
                        .show()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Uygulamalar listelenemedi.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        @JavascriptInterface
        fun openChannel(url: String) {
            runOnUiThread {
                try {
                    val uri = Uri.parse(url)
                    val host = uri.host?.lowercase() ?: ""
                    val allowed = officialHosts.any { host == it || host.endsWith(".$it") }
                    if (uri.scheme != "https" || !allowed) {
                        Toast.makeText(this@MainActivity, "Yalnızca listedeki resmî kanal sayfaları açılabilir.", Toast.LENGTH_LONG).show()
                        return@runOnUiThread
                    }
                    web.removeJavascriptInterface("AndroidTV")
                    web.loadUrl(uri.toString())
                    channelTimeout?.let { mainHandler.removeCallbacks(it) }
                    channelTimeout = Runnable {
                        if (web.url?.startsWith("file:///android_asset/index.html") != true) {
                            returnToLauncher("Kanal 20 saniyede yüklenemedi. Yayıncı sayfası cihazda desteklenmiyor olabilir.")
                        }
                    }
                    mainHandler.postDelayed(channelTimeout!!, 20_000L)
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Kanal sayfası açılamadı.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        @JavascriptInterface
        fun showMessage(message: String) {
            runOnUiThread {
                Toast.makeText(this@MainActivity, message.take(160), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun returnToLauncher(message: String) {
        runOnUiThread {
            channelTimeout?.let { mainHandler.removeCallbacks(it) }
            channelTimeout = null
            web.stopLoading()
            web.loadUrl("file:///android_asset/index.html")
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun sendKeyToPage(action: String) {
        web.evaluateJavascript("window.handleRemoteKey && window.handleRemoteKey('$action');", null)
    }

    private fun sendPointerMove(dx: Float, dy: Float) {
        val x = dx.coerceIn(-80f, 80f)
        val y = dy.coerceIn(-80f, 80f)
        web.evaluateJavascript("window.moveRemotePointer && window.moveRemotePointer($x,$y);", null)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_MOVE &&
            event.isFromSource(InputDevice.SOURCE_JOYSTICK)
        ) {
            val x = event.getAxisValue(MotionEvent.AXIS_X)
            val y = event.getAxisValue(MotionEvent.AXIS_Y)
            val now = event.eventTime
            val dt = if (lastAxisAt == 0L) 16L else (now - lastAxisAt).coerceIn(1L, 50L)
            lastAxisAt = now
            val dx = if (abs(x) > 0.18f) x * dt * 0.75f else 0f
            val dy = if (abs(y) > 0.18f) y * dt * 0.75f else 0f
            if (dx != 0f || dy != 0f) {
                sendPointerMove(dx, dy)
                lastAxisX = x
                lastAxisY = y
                return true
            }
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val launcherPage = ::web.isInitialized && web.url?.startsWith("file:///android_asset/index.html") == true
            val action = when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> "left"
                KeyEvent.KEYCODE_DPAD_RIGHT -> "right"
                KeyEvent.KEYCODE_DPAD_UP -> "up"
                KeyEvent.KEYCODE_DPAD_DOWN -> "down"
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_X -> "ok"
                KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_BUTTON_B -> "back"
                KeyEvent.KEYCODE_BUTTON_Y -> "home"
                KeyEvent.KEYCODE_BUTTON_START -> "options"
                KeyEvent.KEYCODE_BUTTON_SELECT -> "search"
                else -> null
            }
            if (action != null) {
                if (action == "back" && !launcherPage && web.canGoBack()) {
                    web.goBack()
                    return true
                }
                if (launcherPage) {
                    sendKeyToPage(action)
                    return true
                }
                if (action == "back") {
                    onBackPressed()
                    return true
                }
                if (action == "ok") {
                    val enter = KeyEvent(event.downTime, event.eventTime, event.action, KeyEvent.KEYCODE_DPAD_CENTER, event.repeatCount)
                    return web.dispatchKeyEvent(enter)
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack()
        else if (::web.isInitialized && web.url?.startsWith("file:///android_asset/index.html") == true) sendKeyToPage("back")
        else super.onBackPressed()
    }

    override fun onResume() {
        super.onResume()
        if (::web.isInitialized) web.onResume()
        applyImmersiveMode()
    }

    override fun onPause() {
        if (::web.isInitialized) web.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        channelTimeout?.let { mainHandler.removeCallbacks(it) }
        channelTimeout = null
        if (::web.isInitialized) {
            web.removeJavascriptInterface("AndroidTV")
            web.destroy()
        }
        super.onDestroy()
    }
}

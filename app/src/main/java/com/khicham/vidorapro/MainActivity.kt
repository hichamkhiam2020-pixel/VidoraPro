package com.khicham.vidorapro

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var webView: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(DownloadBridge(this), "AndroidBridge")
        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }
    class DownloadBridge(private val context: Context) {
        @JavascriptInterface fun downloadDirectVideo(rawUrl: String) {
            try {
                val uri = Uri.parse(rawUrl.trim())
                val scheme = uri.scheme?.lowercase()
                if (scheme != "https" && scheme != "http") {
                    toast("الرابط غير صالح. استعمل HTTP أو HTTPS."); return
                }
                val host = uri.host?.lowercase() ?: ""
                val blocked = listOf("youtube.com", "youtu.be", "instagram.com", "facebook.com", "fb.watch")
                if (blocked.any { host == it || host.endsWith(".$it") }) {
                    toast("استعمل وسائل التنزيل الرسمية للمنصة أو رابط فيديو مباشر تملك حق تنزيله."); return
                }
                val request = DownloadManager.Request(uri)
                    .setTitle("Vidora Pro video")
                    .setDescription("Downloading to Downloads")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "VidoraPro_${System.currentTimeMillis()}.mp4")
                    .setAllowedOverMetered(true)
                    .setAllowedOverRoaming(false)
                (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                toast("بدأ التحميل. ستجد الملف في مجلد Downloads.")
            } catch (_: Exception) { toast("تعذر بدء التحميل. تحقق من الرابط.") }
        }
        private fun toast(message: String) {
            android.os.Handler(context.mainLooper).post {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }
    }
}

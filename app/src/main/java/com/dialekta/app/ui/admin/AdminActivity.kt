package com.dialekta.app.ui.admin

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebChromeClient.FileChooserParams
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.dialekta.app.data.local.SessionManager
import com.dialekta.app.data.local.DialektaApp
import com.dialekta.app.data.local.AccesoDenegado
import android.webkit.JavascriptInterface
import org.json.JSONObject
import java.io.ByteArrayInputStream
import com.dialekta.app.ui.auth.AuthActivity

/** Sirve los recursos del APK y comunica el panel editorial con SQLite. */
class AdminActivity : AppCompatActivity() {
    private val raiz = Uri.parse("https://appassets.androidplatform.net/")
    private val inicio = Uri.withAppendedPath(raiz, "index.html")
    private val equipo = Uri.parse(raiz.toString() + "api/modules/equipo/equipo.html")
    private val salida = Uri.withAppendedPath(raiz, "sesion-finalizada.html")
    private lateinit var panel: WebView
    private var seleccion: ValueCallback<Array<Uri>>? = null
    private var errorDialog: AlertDialog? = null
    private val elegirArchivo = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val archivo = uri?.takeIf { it.scheme == "content" && it.authority != null &&
            packageManager.resolveContentProvider(it.authority!!, 0)?.applicationInfo?.uid != applicationInfo.uid }
        seleccion?.onReceiveValue(archivo?.let { arrayOf(it) })
        seleccion = null
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (SessionManager(this).obtenerUsuario().rol != "admin") {
            volverAlAcceso()
            return
        }
        panel = WebView(this)
        setContentView(panel)
        ViewCompat.setOnApplyWindowInsetsListener(panel) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        panel.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            userAgentString += " DialektaMovil/1"
        }
        panel.addJavascriptInterface(Operaciones(), "DialektaLocal")
        panel.settings.blockNetworkLoads = true
        panel.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                val uri = request.url
                fun missing() = WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(byteArrayOf()))
                if (uri.scheme != raiz.scheme || uri.encodedAuthority != raiz.encodedAuthority) return missing()
                val path = uri.path.orEmpty().removePrefix("/")
                if (path.split('/').any { it == ".." } || path.contains('\\')) return missing()
                if (path == "api/modules/media/media.php") {
                    val media = DialektaApp.store.medios.leer(uri.getQueryParameter("id").orEmpty()) ?: return missing()
                    return WebResourceResponse(media.first, null, ByteArrayInputStream(media.second))
                }
                val type = when (path.substringAfterLast('.')) {
                    "html" -> "text/html"; "js" -> "application/javascript"; "css" -> "text/css"
                    "png" -> "image/png"; "ttf" -> "font/ttf"; else -> return missing()
                }
                return try {
                    WebResourceResponse(type, if (type.startsWith("text") || path.endsWith(".js")) "UTF-8" else null,
                        assets.open("panel/$path"))
                } catch (_: java.io.IOException) { missing() }
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                if (url == salida.toString()) cerrarSesionLocal()
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (!request.isForMainFrame) return true
                val destino = request.url.buildUpon().clearQuery().fragment(null).build()
                if (destino == salida) cerrarSesionLocal()
                return destino != inicio && destino != equipo
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) mostrarError()
            }

            override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
                if (request.isForMainFrame) mostrarError()
            }
        }
        panel.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(view: WebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
                seleccion?.onReceiveValue(null)
                seleccion = callback
                val audio = params.acceptTypes.any { it.contains("audio", ignoreCase = true) }
                try {
                    val json = params.acceptTypes.any { it.contains("json") }
                    elegirArchivo.launch(if (json) arrayOf("application/json", "text/plain", "application/octet-stream") else if (audio) arrayOf("audio/*", "video/webm") else arrayOf("image/png", "image/jpeg", "image/webp"))
                } catch (_: android.content.ActivityNotFoundException) {
                    seleccion = null
                    callback.onReceiveValue(null)
                }
                return true
            }
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                panel.evaluateJavascript("typeof dialektaVolver === 'function' && dialektaVolver()") { handled ->
                    if (handled != "true" && !isFinishing) finish()
                }
            }
        })
        panel.loadUrl(inicio.toString())
    }

    private fun mostrarError() {
        if (isFinishing || isDestroyed || errorDialog?.isShowing == true) return
        errorDialog = AlertDialog.Builder(this)
            .setTitle("No se pudo abrir el panel")
            .setMessage("Vuelve a abrir el panel local de Dialekta.")
            .setPositiveButton("Reintentar") { _, _ -> panel.loadUrl(inicio.toString()) }
            .setNegativeButton("Volver al acceso") { _, _ -> cerrarSesionLocal() }
            .show()
    }

    private fun cerrarSesionLocal() {
        if (isFinishing) return
        SessionManager(this).cerrarSesion()
        volverAlAcceso()
    }

    private fun volverAlAcceso() {
        startActivity(Intent(this, AuthActivity::class.java).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        finish()
    }

    override fun onDestroy() {
        seleccion?.onReceiveValue(null)
        seleccion = null
        errorDialog?.dismiss()
        if (::panel.isInitialized) {
            (panel.parent as? ViewGroup)?.removeView(panel)
            panel.destroy()
        }
        super.onDestroy()
    }

    private class Operaciones {
        @JavascriptInterface
        fun ejecutar(action: String, payload: String, token: String): String {
            return try {
                val data = DialektaApp.store.accion(action, JSONObject(payload), token)
                JSONObject().put("status",200).put("data",data).toString()
            } catch(e: Exception) {
                val code = if(e is AccesoDenegado) 401 else 422
                JSONObject().put("status",code)
                    .put("data",JSONObject().put("error", e.message ?: "No se pudo completar la operación.")).toString()
            }
        }
    }
}

// Limpieza de WebView a vistas nativas

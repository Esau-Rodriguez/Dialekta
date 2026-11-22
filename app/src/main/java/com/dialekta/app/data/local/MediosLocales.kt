package com.dialekta.app.data.local

import android.content.Context
import android.util.Base64
import android.util.AtomicFile
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

class MediosLocales(private val ctx: Context) {
    private val carpeta = File(ctx.filesDir,"medios")
    private val iniciales by lazy {
        JSONObject(ctx.assets.open("medios/tipos.json").bufferedReader().use { it.readText() })
    }
    private val tipos = setOf("image/png","image/jpeg","image/webp","audio/mpeg","audio/wav","audio/x-wav","audio/ogg","audio/webm","audio/mp4","audio/x-m4a","video/webm","application/ogg")
    fun guardar(data: JSONObject): String {
        val mime=data.getString("mime").lowercase()
        require(mime in tipos) { "Formato de audio o imagen no admitido." }
        val bytes=Base64.decode(data.getString("body"),Base64.DEFAULT)
        require(bytes.size in 1..2097152) { "El archivo debe pesar hasta 2 MiB." }
        val id=MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        carpeta.mkdirs()
        val file=AtomicFile(File(carpeta,id))
        val out=file.startWrite()
        try { out.write(bytes);file.finishWrite(out) } catch(e:Exception) { file.failWrite(out);throw e }
        ctx.getSharedPreferences("tipos_medios",Context.MODE_PRIVATE).edit().putString(id,mime).commit()
        return "api/modules/media/media.php?id=$id"
    }
    fun leer(id: String): Pair<String,ByteArray>? {
        if(!id.matches(Regex("[a-f0-9]{64}")))return null
        val f=File(carpeta,id)
        val tipo=ctx.getSharedPreferences("tipos_medios",Context.MODE_PRIVATE).getString(id,null)
        if(tipo!=null && f.exists())return tipo to AtomicFile(f).readFully()
        if(!iniciales.has(id))return null
        return iniciales.getString(id) to ctx.assets.open("medios/$id").use { it.readBytes() }
    }
}

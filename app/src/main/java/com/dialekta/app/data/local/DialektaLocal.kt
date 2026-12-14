package com.dialekta.app.data.local

import android.app.Application
import android.content.Context
import android.content.ContentValues
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Patterns
import com.dialekta.app.data.remote.dto.CuentaDto
import com.dialekta.app.data.remote.dto.ModuloDto
import com.google.gson.Gson
import org.json.JSONArray
import org.json.JSONObject
import org.mindrot.jbcrypt.BCrypt
import java.util.UUID

class DialektaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        store = DialektaLocal(this)
        val pref = getSharedPreferences("version_local", MODE_PRIVATE)
        if (!pref.contains("inicializada")) {
            SessionManager(this).cerrarSesion()
            pref.edit().putBoolean("inicializada", true).commit()
        }
    }
    companion object { lateinit var store: DialektaLocal
        private set
    }
}

class AccesoDenegado : IllegalStateException("Inicia sesión como administrador.")
private const val DATE_SQL = "strftime('%Y-%m-%d %H:%M:%S','now')"

class DialektaLocal(private val ctx: Context) : SQLiteOpenHelper(ctx, "dialekta_local.db", null, 1) {
    val medios = MediosLocales(ctx)
    private val gson = Gson()
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE cuenta(id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, correo TEXT NOT NULL COLLATE NOCASE UNIQUE, clave TEXT NOT NULL, rol TEXT NOT NULL CHECK(rol IN ('admin','estudiante')), version INTEGER NOT NULL DEFAULT 1)")
        db.execSQL("CREATE TABLE acceso(unico INTEGER PRIMARY KEY CHECK(unico=1), cuenta INTEGER NOT NULL, version INTEGER NOT NULL, token TEXT NOT NULL)")
        db.execSQL("CREATE TABLE modulo(id INTEGER PRIMARY KEY AUTOINCREMENT, ficha TEXT NOT NULL, estado TEXT NOT NULL, version INTEGER NOT NULL, creado TEXT NOT NULL, actualizado TEXT NOT NULL)")
        fun asset(name: String) = ctx.assets.open(name).bufferedReader().use { it.readText() }
        val admin = JSONObject(asset("cuenta_inicial.json"))
        agregarCuenta(db, admin.getString("name"), admin.getString("email"), admin.getString("hash"), "admin")
        val rows = JSONArray(asset("catalogo.json"))
        for (i in 0 until rows.length()) {
            val m = rows.getJSONObject(i)
            db.execSQL("INSERT INTO modulo VALUES (?,?,?,?,?,?)", arrayOf(m.getInt("id"), m.toString(), m.getString("status"), m.getInt("version"), m.getString("created_at"), m.getString("updated_at")))
        }
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        error("Versión local desconocida: $oldVersion → $newVersion")
    }
    private fun <T> transaccion(block: (SQLiteDatabase) -> T): T {
        val db = writableDatabase
        db.beginTransaction()
        try { val result = block(db); db.setTransactionSuccessful(); return result }
        finally { db.endTransaction() }
    }
    private fun agregarCuenta(db: SQLiteDatabase, nombre: String, correo: String, hash: String, rol: String): Int {
        val values = ContentValues().apply {
            put("nombre",nombre); put("correo",correo); put("clave",hash); put("rol",rol)
        }
        return try { db.insertOrThrow("cuenta",null,values).toInt() }
        catch (_: SQLiteConstraintException) { throw IllegalArgumentException("Ese correo ya tiene una cuenta.") }
    }
    private fun validar(nombre: String, correo: String) {
        require(nombre.isNotBlank() && nombre.length <= 120 && correo.length <= 190 && Patterns.EMAIL_ADDRESS.matcher(correo).matches()) { "Escribe un nombre y un correo válido." }
    }
    private fun nuevaClave(password: String): String {
        require(password.length >= 8 && password.toByteArray().size <= 72 && !password.contains('\u0000')) { "Usa al menos 8 caracteres y hasta 72 bytes." }
        return BCrypt.hashpw(password, BCrypt.gensalt(11))
    }
    fun registrar(nombre: String, correo: String, password: String): CuentaDto {
        val name = nombre.trim(); val email = correo.trim()
        validar(name,email)
        val hash = nuevaClave(password)
        return transaccion { db ->
            val id = agregarCuenta(db,name,email,hash,"estudiante")
            abrirAcceso(db,id,1)
            CuentaDto(id,name,email,"estudiante")
        }
    }
    fun login(correo: String, password: String): CuentaDto = transaccion { db ->
        val mensaje = "Correo o contraseña incorrectos."
        require(password.toByteArray().size in 1..72 && !password.contains('\u0000')) { mensaje }
        db.rawQuery("SELECT id,nombre,correo,rol,clave,version FROM cuenta WHERE correo=?", arrayOf(correo.trim())).use { c ->
            require(c.moveToFirst() && BCrypt.checkpw(password,c.getString(4).replaceFirst("\$2y\$","\$2a\$"))) { mensaje }
            val account = CuentaDto(c.getInt(0),c.getString(1),c.getString(2),c.getString(3))
            abrirAcceso(db,account.id,c.getInt(5))
            account
        }
    }
    private fun abrirAcceso(db: SQLiteDatabase, id: Int, version: Int) {
        db.execSQL("INSERT OR REPLACE INTO acceso VALUES (1,?,?,?)",arrayOf<Any>(id,version,UUID.randomUUID().toString()))
    }

    fun editarPerfil(id: Int, nombre: String, correo: String, password: String) = transaccion { db ->
        validar(nombre,correo)
        val values=ContentValues().apply {
            put("nombre",nombre); put("correo",correo)
            if (password.isNotEmpty()) put("clave",nuevaClave(password))
        }
        val count=try {
            db.update("cuenta",values,"id=? AND rol='estudiante' AND id IN (SELECT a.cuenta FROM acceso a WHERE a.version=cuenta.version)",arrayOf(id.toString()))
        } catch (_: SQLiteConstraintException) { throw IllegalArgumentException("Ese correo ya tiene una cuenta.") }
        check(count==1) { "Vuelve a iniciar sesión para editar tu cuenta." }
    }

    fun eliminarTodosLosEstudiantes() = transaccion { db ->
        db.delete("acceso", "cuenta IN (SELECT id FROM cuenta WHERE rol = 'estudiante')", null)
        val eliminados = db.delete("cuenta", "rol = 'estudiante'", null)
        android.util.Log.d("DialektaLocal", "Se eliminaron $eliminados estudiantes.")
    }

    fun eliminarCuenta(id: Int) = transaccion { db ->
        db.delete("acceso", "cuenta=?", arrayOf(id.toString()))
        val eliminados = db.delete("cuenta", "id=? AND rol='estudiante'", arrayOf(id.toString()))
        check(eliminados == 1) { "No se pudo eliminar la cuenta." }
    }
    private fun filas(db: SQLiteDatabase, sql: String, args: Array<String>? = null): JSONArray {
        val result = JSONArray()
        db.rawQuery(sql,args).use { c ->
            while(c.moveToNext()) {
                val row = JSONObject()
                for (i in 0 until c.columnCount) {
                    if (c.getType(i)==android.database.Cursor.FIELD_TYPE_INTEGER) row.put(c.getColumnName(i),c.getLong(i))
                    else row.put(c.getColumnName(i),c.getString(i))
                }
                result.put(row)
            }
        }
        return result
    }
    private fun modulos(db: SQLiteDatabase, where: String="", args: Array<String>?=null): JSONArray {
        val rows = JSONArray()
        db.rawQuery("SELECT id,ficha,estado,version,creado,actualizado FROM modulo $where ORDER BY actualizado DESC,id",args).use { c ->
            while(c.moveToNext()) {
                val m=JSONObject(c.getString(1)).put("id",c.getInt(0)).put("status",c.getString(2)).put("version",c.getInt(3)).put("created_at",c.getString(4)).put("updated_at",c.getString(5))
                m.put("lesson_count", m.getJSONObject("data").optJSONArray("lessons")?.length() ?: 0)
                rows.put(m)
            }
        }
        return rows
    }
    fun publicados(id: Int? = null): List<ModuloDto> {
        val rows = if(id==null) modulos(readableDatabase,"WHERE estado='published'") else modulos(readableDatabase,"WHERE estado='published' AND id=?",arrayOf(id.toString()))
        return (0 until rows.length()).map { i ->
            val m=rows.getJSONObject(i); val data=m.getJSONObject("data")
            for ((key, fallback) in mapOf("reward" to 50,"passScore" to 70,"attempts" to 3,"time" to 10))
                data.put(key,data.optInt(key,fallback))
            val lessons=data.optJSONArray("lessons") ?: JSONArray()
            for (n in 0 until lessons.length()) {
                if(lessons.getJSONObject(n).optString("status","published")!="published")
                    lessons.put(n,JSONObject().put("status","draft").put("title","Lección en preparación"))
            }
            gson.fromJson(m.toString(),ModuloDto::class.java)
        }.sortedBy { it.id }
    }
    private fun guardarModulo(db: SQLiteDatabase, b: JSONObject): JSONObject {
        val estado=b.getString("status")
        require(estado in setOf("published","review","saved","draft") && b.optString("title").isNotBlank() && b.optString("description").isNotBlank() && b.optString("level").isNotBlank()) { "Completa título, descripción, nivel y estado." }
        b.getJSONObject("data")
        val id = if (b.has("id") && !b.isNull("id")) {
            val id=b.getInt("id")
            db.execSQL("UPDATE modulo SET ficha=?,estado=?,version=version+1,actualizado=$DATE_SQL WHERE id=? AND version=?",arrayOf(b.toString(),estado,id,b.getInt("version")))
            comprobarCambio(db); id
        } else {
            db.execSQL("INSERT INTO modulo(ficha,estado,version,creado,actualizado) VALUES (?,?,1,$DATE_SQL,$DATE_SQL)",arrayOf(b.toString(),estado))
            db.rawQuery("SELECT last_insert_rowid()",null).use { it.moveToFirst();it.getInt(0) }
        }
        return JSONObject().put("module",modulos(db,"WHERE id=?",arrayOf(id.toString())).getJSONObject(0))
    }
    private fun comprobarCambio(db: SQLiteDatabase) {
        db.rawQuery("SELECT changes()",null).use { it.moveToFirst();check(it.getInt(0)==1) { "El registro cambió. Actualiza la lista." } }
    }
    private fun guardarAdmin(db: SQLiteDatabase, b: JSONObject, actual: Int) {
        val nombre=b.getString("name").trim(); val email=b.getString("email").trim()
        validar(nombre,email)
        val pass=b.optString("password")
        if(!b.has("id")) { agregarCuenta(db,nombre,email,nuevaClave(pass),"admin");return }
        val id=b.getInt("id")
        val valores=ContentValues().apply {
            put("nombre",nombre);put("correo",email);put("version",b.getInt("version")+1)
            if(pass.isNotEmpty())put("clave",nuevaClave(pass))
        }
        val count=try { db.update("cuenta",valores,"id=? AND version=? AND rol='admin'",arrayOf(id.toString(),b.getString("version"))) }
        catch (_: SQLiteConstraintException) { throw IllegalArgumentException("Ese correo ya tiene una cuenta.") }
        check(count==1) { "La cuenta cambió. Actualiza la lista." }
        if(id==actual) db.execSQL("UPDATE acceso SET version=version+1 WHERE cuenta=?",arrayOf(id))
    }
    fun accion(accion: String, b: JSONObject, token: String): JSONObject = transaccion { db ->
        val sesion=filas(db,"SELECT c.id,c.nombre AS name,c.correo AS email,a.token FROM acceso a JOIN cuenta c ON c.id=a.cuenta AND c.version=a.version WHERE c.rol='admin'").optJSONObject(0)
        if(sesion==null || SessionManager(ctx).obtenerUsuario().let { it.rol!="admin" || it.id!=sesion.getInt("id") }) throw AccesoDenegado()
        val csrf=sesion.remove("token") as String
        val id=sesion.getInt("id")
        if(accion !in setOf("session","team","list","get") && csrf!=token) throw AccesoDenegado()
        val ok=JSONObject().put("ok",true)
        when(accion) {
            "session" -> JSONObject().put("user",sesion).put("csrf",csrf)
            "list" -> JSONObject().put("modules",modulos(db))
            "get" -> JSONObject().put("module",modulos(db,"WHERE id=?",arrayOf(b.getString("id"))).getJSONObject(0))
            "save" -> guardarModulo(db,b)
            "delete" -> { db.delete("modulo","id=? AND version=?", arrayOf(b.getString("id"),b.getString("version"))); comprobarCambio(db);ok }
            "team" -> JSONObject().put("admins",filas(db,"SELECT id,nombre AS name,correo AS email,version FROM cuenta WHERE rol='admin' ORDER BY nombre,id"))
            "saveAdmin" -> { guardarAdmin(db,b,id);ok }
            "deleteAdmin" -> {
                require(b.getInt("id")!=id) { "No puedes eliminar tu propia cuenta." }
                db.delete("cuenta","id=? AND version=? AND rol='admin'",arrayOf(b.getString("id"),b.getString("version")));comprobarCambio(db);ok
            }
            "importAccounts" -> {
                val rows=b.getJSONArray("accounts");require(rows.length()<=1000)
                var nuevos=0
                for(i in 0 until rows.length()) {
                    val u=rows.getJSONObject(i);val email=u.getString("email").trim();val name=u.getString("name").trim()
                    validar(name,email)
                    val hash=u.getString("hash");val role=u.getString("role")
                    require(role in setOf("admin","estudiante")) { "Rol inválido." }
                    require(hash.length==60 && hash.take(4) in setOf("\$2a\$","\$2y\$") && (hash.substring(4,6).toIntOrNull() ?: 0) in 4..14 && hash[6]=='$' && hash.drop(7).matches(Regex("[./a-zA-Z0-9]{53}"))) { "Hash de contraseña inválido." }
                    if(filas(db,"SELECT id FROM cuenta WHERE correo=?",arrayOf(email)).length()==0) {
                        agregarCuenta(db,name,email,hash,role);nuevos++
                    }
                }
                ok.put("added",nuevos)
            }
            "upload" -> JSONObject().put("url",medios.guardar(b))
            "logout" -> { db.delete("acceso",null,null);ok }
            else -> throw IllegalArgumentException("Operación desconocida.")
        }
    }
}

// Cifrado de credenciales

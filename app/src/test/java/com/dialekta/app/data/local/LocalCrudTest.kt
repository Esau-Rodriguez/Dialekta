package com.dialekta.app.data.local

import android.content.Context
import org.robolectric.RuntimeEnvironment
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[33])
class LocalCrudTest {
    private lateinit var ctx: Context
    private lateinit var store: DialektaLocal
    private lateinit var session: SessionManager
    private val email = "admin@dialekta.edu.mx"
    private fun admin():String {
        session.guardarUsuario(store.login(email,"DialektaAdmin2026!").perfil(0,1))
        return store.accion("session",JSONObject(),"").getString("csrf")
    }
    @Before fun setup() {
        ctx=RuntimeEnvironment.getApplication()
        store=DialektaLocal(ctx);session=SessionManager(ctx)
    }
    @Test fun catalogoPublicacionEdicionBajaYPersistencia() {
        assertEquals(23,store.publicados().size)
        assertEquals(168,store.publicados().sumOf { it.data.lessons.orEmpty().size })
        val token=admin()
        val payload=JSONObject().put("title","Nuevo").put("description","Contenido").put("level","A1").put("status","draft")
            .put("data",JSONObject().put("lessons",JSONArray()))
        val m=store.accion("save",payload,token).getJSONObject("module")
        val id=m.getInt("id")
        assertEquals(0,store.publicados(id).size)
        val updated=store.accion("save",m.put("status","published").put("title","Publicado"),token).getJSONObject("module")
        assertThrows(IllegalStateException::class.java) { store.accion("save",m,token) }
        store.close();store=DialektaLocal(ctx)
        assertEquals("Publicado",store.publicados(id).single().title)
        store.accion("delete",updated,token)
        assertTrue(store.publicados(id).isEmpty())
    }
    @Test fun soloAdminPuedeAdministrar() {
        val b=JSONObject().put("name","Editora").put("email","editora@example.test").put("password","Escuela2026")
        assertThrows(AccesoDenegado::class.java){store.accion("saveAdmin",b,"")}
        val u=store.registrar("Lector","lector@example.test","Palabras2026")
        session.guardarUsuario(u.perfil(0,1));assertEquals("estudiante",u.role)
        assertThrows(AccesoDenegado::class.java){store.accion("saveAdmin",b,"")}
        assertThrows(IllegalArgumentException::class.java){store.login(email,"incorrecta")}
        val token=admin()
        assertThrows(AccesoDenegado::class.java){store.accion("saveAdmin",b,"otro")}
        store.accion("saveAdmin",b,token)
        fun equipo()=store.accion("team",JSONObject(),token).getJSONArray("admins")
        val person=(0 until equipo().length()).map {equipo().getJSONObject(it)}.single {it.getString("email")=="editora@example.test"}
        store.accion("saveAdmin",person.put("name","Editora local"),token)
        val actualizado=(0 until equipo().length()).map {equipo().getJSONObject(it)}.single {it.getString("name")=="Editora local"}
        store.accion("deleteAdmin",actualizado,token)
        assertThrows(IllegalArgumentException::class.java){store.login("editora@example.test","Escuela2026")}
        store.accion("logout",JSONObject(),token)
        assertThrows(AccesoDenegado::class.java){store.accion("team",JSONObject(),token)}
    }
    @Test fun archivosLocalesYProteccionDeLaCuentaPropia() {
        val token=admin()
        val self=store.accion("team",JSONObject(),token).getJSONArray("admins").getJSONObject(0)
        assertThrows(IllegalArgumentException::class.java){store.accion("deleteAdmin",self,token)}
        val url=store.accion("upload",JSONObject().put("mime","audio/wav").put("body","QUJD"),token).getString("url")
        assertArrayEquals("ABC".toByteArray(),store.medios.leer(url.substringAfter("id="))!!.second)
        session.guardarUsuario(store.registrar("Otro","otro@example.test","Palabras2026").perfil(0,1))
        assertThrows(AccesoDenegado::class.java){store.accion("delete",JSONObject(),token)}
    }
    @Test fun importarCuentasRequiereAdminYConservaLaClave() {
        val hash=org.mindrot.jbcrypt.BCrypt.hashpw("DePrueba2026",org.mindrot.jbcrypt.BCrypt.gensalt(4))
        val row=JSONObject().put("name","Lector").put("role","estudiante").put("email","import@example.test").put("hash",hash)
        val payload=JSONObject().put("accounts",JSONArray().put(row))
        assertThrows(AccesoDenegado::class.java){store.accion("importAccounts",payload,"")}
        val token=admin()
        assertEquals(1,store.accion("importAccounts",payload,token).getInt("added"))
        assertEquals(0,store.accion("importAccounts",payload,token).getInt("added"))
        val lector=store.login("import@example.test","DePrueba2026")
        assertEquals("estudiante",lector.role)
        store.editarPerfil(lector.id,"Lector nuevo","nuevo@example.test","OtraClave2026")
        assertEquals("Lector nuevo",store.login("nuevo@example.test","OtraClave2026").name)
        assertThrows(AccesoDenegado::class.java){store.accion("team",JSONObject(),token)}
    }
}

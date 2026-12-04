package com.dialekta.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.dialekta.app.data.local.SessionManager
import com.dialekta.app.databinding.ActivityAuthBinding
import com.dialekta.app.ui.admin.AdminActivity
import com.dialekta.app.ui.main.MainActivity

class AuthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val session = SessionManager(this)
        if (session.isLoggedIn()) {
            val destino = if (session.obtenerUsuario().rol == "admin") AdminActivity::class.java else MainActivity::class.java
            startActivity(Intent(this, destino))
            finish()
            return
        }
        setContentView(ActivityAuthBinding.inflate(layoutInflater).root)
    }
}

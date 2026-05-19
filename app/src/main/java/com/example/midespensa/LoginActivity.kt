package com.example.midespensa

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Estas son las "presentaciones" de los elementos del diseño al código
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val etUsuario = findViewById<EditText>(R.id.etUsuario) // ESTA ES LA QUE TE FALTA

        btnLogin.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()

            if (usuario.lowercase() == "admin") {
                Toast.makeText(this, "Modo Administrador Activo", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, AdminActivity::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Acceso como usuario: $usuario", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
            finish()
        }
    }
}
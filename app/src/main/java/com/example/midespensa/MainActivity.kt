package com.example.midespensa

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Tu layout de login

        val etUsuario = findViewById<EditText>(R.id.etUsuario) // El campo de user_name
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)

        // 1. Buscamos el nuevo botón
        val btnIrARegistro = findViewById<Button>(R.id.btnIrARegistro)

        // 2. Le damos la orden de saltar a la pantalla de registro
        btnIrARegistro.setOnClickListener {
            val intent = Intent(this@MainActivity, RegistroActivity::class.java)
            startActivity(intent)
        }

        btnEntrar.setOnClickListener {
            val user = etUsuario.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (user.isNotEmpty() && pass.isNotEmpty()) {

                // --- 🚪 LA PUERTA SECRETA DEL ADMIN ---
                if (user == "admin" && pass == "admin123") {
                    Toast.makeText(this@MainActivity, "¡Modo Administrador activado!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@MainActivity, AdminActivity::class.java)
                    startActivity(intent)
                    return@setOnClickListener // Cortamos aquí para que no intente buscar en MySQL
                }
                // --------------------------------------

                val request = LoginRequest(user, pass)

                // Llamamos al servidor para los usuarios normales
                RetrofitClient.instance.login(request).enqueue(object : Callback<OwnerResponse> {
                    override fun onResponse(call: Call<OwnerResponse>, response: Response<OwnerResponse>) {
                        if (response.isSuccessful) {
                            val owner = response.body()

                            // Si el dueño tiene al menos una despensa, cogemos la primera
                            // ... dentro de onResponse, si el login fue exitoso:
                            if (owner != null && owner.pantries.isNotEmpty()) {
                                Toast.makeText(this@MainActivity, "¡Bienvenido ${owner.name}!", Toast.LENGTH_SHORT).show()

                                // 🚀 NUEVA RUTA: Saltamos al Selector y le pasamos la lista de despensas
                                val intent = Intent(this@MainActivity, SelectorDespensaActivity::class.java)
                                val listaDespensas = ArrayList(owner.pantries) // Metemos la lista en la maleta
                                intent.putExtra("LISTA_DESPENSAS", listaDespensas)

                                // AÑADE ESTA LÍNEA (Asumiendo que tu owner tiene un campo 'id'):
                                intent.putExtra("OWNER_ID", owner.id)
                                startActivity(intent)

                            } else {
                                Toast.makeText(this@MainActivity, "Usuario sin despensas", Toast.LENGTH_LONG).show()
                            }
// ...
                        } else {
                            Toast.makeText(this@MainActivity, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<OwnerResponse>, t: Throwable) {
                        Toast.makeText(this@MainActivity, "Error de conexión: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
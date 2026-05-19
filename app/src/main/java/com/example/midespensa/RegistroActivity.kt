package com.example.midespensa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegistroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        val etUsuario = findViewById<EditText>(R.id.etRegUsername)
        val etNombre = findViewById<EditText>(R.id.etRegNombre)
        val etApellido = findViewById<EditText>(R.id.etRegApellido)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val btnCrear = findViewById<Button>(R.id.btnCrearCuenta)

        btnCrear.setOnClickListener {
            val user = etUsuario.text.toString().trim()
            val nombre = etNombre.text.toString().trim()
            val apellido = etApellido.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (user.isNotEmpty() && nombre.isNotEmpty() && apellido.isNotEmpty() && pass.isNotEmpty()) {
                val request = RegisterRequest(user, nombre, apellido, pass)

                RetrofitClient.instance.register(request).enqueue(object : Callback<OwnerResponse> {
                    override fun onResponse(call: Call<OwnerResponse>, response: Response<OwnerResponse>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@RegistroActivity, "¡Cuenta creada! Ya puedes entrar.", Toast.LENGTH_LONG).show()
                            finish() // Cierra esta pantalla y vuelve al login
                        } else {
                            Toast.makeText(this@RegistroActivity, "Ese usuario ya existe", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<OwnerResponse>, t: Throwable) {
                        Toast.makeText(this@RegistroActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Toast.makeText(this, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
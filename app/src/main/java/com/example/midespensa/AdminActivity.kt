package com.example.midespensa

import android.content.Intent // ¡Importante para poder saltar de pantalla!
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminActivity : AppCompatActivity() {

    private lateinit var contenedor: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        contenedor = findViewById(R.id.contenedorUsuarios)

        // Nada más abrir la pantalla, pedimos la lista de usuarios
        cargarUsuarios()
    }

    private fun cargarUsuarios() {
        RetrofitClient.instance.getAllOwners().enqueue(object : Callback<List<OwnerResponse>> {
            override fun onResponse(call: Call<List<OwnerResponse>>, response: Response<List<OwnerResponse>>) {
                if (response.isSuccessful) {
                    val usuarios = response.body()
                    contenedor.removeAllViews() // Limpiamos por si acaso

                    usuarios?.forEach { usuario ->
                        crearBotonUsuario(usuario)
                    }
                }
            }

            override fun onFailure(call: Call<List<OwnerResponse>>, t: Throwable) {
                Toast.makeText(this@AdminActivity, "Error al cargar usuarios", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun crearBotonUsuario(usuario: OwnerResponse) {
        val boton = Button(this)
        // Mostramos el user_name y el nombre real
        boton.text = "👤 ${usuario.userName} (${usuario.name})"
        boton.textSize = 16f
        boton.setBackgroundColor(Color.parseColor("#424242")) // Gris un poco más claro
        boton.setTextColor(Color.WHITE)
        boton.isAllCaps = false

        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 150)
        params.setMargins(0, 0, 0, 20)
        boton.layoutParams = params

        // 🎯 NUEVO -> TOQUE NORMAL: Entrar a gestionar las despensas de ESTE usuario
        boton.setOnClickListener {
            val intent = Intent(this@AdminActivity, SelectorDespensaActivity::class.java)
            val listaDespensas = ArrayList(usuario.pantries) // Metemos sus despensas en la maleta
            intent.putExtra("LISTA_DESPENSAS", listaDespensas)
            intent.putExtra("OWNER_ID", usuario.id) // Pasamos su ID para poder crearle cosas en su nombre
            startActivity(intent)
        }

        // TOQUE LARGO -> Menú para borrar (Lo que ya funcionaba)
        boton.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle("🚨 PELIGRO 🚨")
                .setMessage("¿Seguro que quieres borrar al usuario '${usuario.userName}'? Se borrarán TODAS sus despensas y productos.")
                .setPositiveButton("Sí, Fulminar") { _, _ ->
                    borrarUsuario(usuario.id, boton)
                }
                .setNegativeButton("Cancelar", null)
                .show()
            true
        }

        contenedor.addView(boton)
    }

    private fun borrarUsuario(id: Int, boton: Button) {
        RetrofitClient.instance.deleteOwner(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    contenedor.removeView(boton) // Lo quitamos de la pantalla
                    Toast.makeText(this@AdminActivity, "Usuario borrado", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@AdminActivity, "Error al borrar", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
package com.example.midespensa

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SelectorDespensaActivity : AppCompatActivity() {

    private lateinit var contenedor: LinearLayout
    private var ownerId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_selector_despensa)

        contenedor = findViewById(R.id.contenedorDespensas)
        val btnNuevaDespensa = findViewById<Button>(R.id.btnNuevaDespensa)

        // Recogemos los datos que vienen del Login
        val listaDespensas = intent.getSerializableExtra("LISTA_DESPENSAS") as? ArrayList<PantryResponse>
        ownerId = intent.getIntExtra("OWNER_ID", -1)

        // Dibujamos las despensas que ya existen
        listaDespensas?.forEach { despensa ->
            crearBotonDespensa(despensa)
        }

        // ACCIÓN: Crear nueva despensa
        btnNuevaDespensa.setOnClickListener {
            mostrarDialogoNuevaDespensa()
        }
    }

    private fun mostrarDialogoNuevaDespensa() {
        val input = EditText(this)
        input.hint = "Ej: Despensa del pueblo"

        AlertDialog.Builder(this)
            .setTitle("Nueva Despensa")
            .setMessage("Escribe el nombre de la nueva despensa:")
            .setView(input)
            .setPositiveButton("Crear") { _, _ ->
                val nombre = input.text.toString().trim()
                if (nombre.isNotEmpty()) {
                    guardarDespensaEnServidor(nombre)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun guardarDespensaEnServidor(nombre: String) {
        if (ownerId == -1) return

        val request = PantryRequest(nombre)
        RetrofitClient.instance.createPantry(ownerId, request).enqueue(object : Callback<PantryResponse> {
            override fun onResponse(call: Call<PantryResponse>, response: Response<PantryResponse>) {
                if (response.isSuccessful) {
                    val nuevaDespensa = response.body()
                    if (nuevaDespensa != null) {
                        crearBotonDespensa(nuevaDespensa) // Dibuja el botón nuevo al instante
                        Toast.makeText(this@SelectorDespensaActivity, "Despensa creada", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<PantryResponse>, t: Throwable) {
                Toast.makeText(this@SelectorDespensaActivity, "Error al crear", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun crearBotonDespensa(despensa: PantryResponse) {
        val boton = Button(this)
        boton.text = despensa.name
        boton.textSize = 18f
        boton.setBackgroundColor(Color.WHITE)
        boton.setTextColor(Color.parseColor("#4CAF50"))

        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 150)
        params.setMargins(0, 0, 0, 30)
        boton.layoutParams = params

        // TOQUE NORMAL: Entrar a la despensa
        boton.setOnClickListener {
            val intent = Intent(this, DespensaActivity::class.java)
            intent.putExtra("PANTRY_ID", despensa.id)
            startActivity(intent)
        }

        // 🎯 NUEVO -> TOQUE LARGO: Menú de Editar / Borrar
        boton.setOnLongClickListener {
            val opciones = arrayOf("Editar Nombre", "Borrar Despensa")

            AlertDialog.Builder(this)
                .setTitle("Opciones para: ${despensa.name}")
                .setItems(opciones) { _, queOpcionEligio ->
                    if (queOpcionEligio == 0) {
                        // Eligió EDITAR
                        mostrarDialogoEditar(despensa.id, boton)
                    } else {
                        // Eligió BORRAR
                        confirmarBorrado(despensa.id, boton)
                    }
                }
                .show()
            true // Le decimos a Android que ya hemos gestionado el toque largo
        }

        contenedor.addView(boton)
    }

    // --- FUNCIONES AUXILIARES PARA EL TOQUE LARGO ---

    private fun mostrarDialogoEditar(pantryId: Int, boton: Button) {
        val input = EditText(this)
        input.setText(boton.text.toString()) // Ponemos el nombre actual para que lo modifique

        AlertDialog.Builder(this)
            .setTitle("Editar Despensa")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val nuevoNombre = input.text.toString().trim()
                if (nuevoNombre.isNotEmpty()) {
                    val request = PantryRequest(nuevoNombre)
                    RetrofitClient.instance.updatePantry(pantryId, request).enqueue(object : Callback<PantryResponse> {
                        override fun onResponse(call: Call<PantryResponse>, response: Response<PantryResponse>) {
                            if (response.isSuccessful) {
                                boton.text = nuevoNombre // ¡Actualizamos el botón en pantalla!
                                Toast.makeText(this@SelectorDespensaActivity, "Actualizado", Toast.LENGTH_SHORT).show()
                            }
                        }
                        override fun onFailure(call: Call<PantryResponse>, t: Throwable) {}
                    })
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarBorrado(pantryId: Int, boton: Button) {
        AlertDialog.Builder(this)
            .setTitle("¿Estás seguro?")
            .setMessage("Se borrará la despensa y TODOS los productos que tenga dentro.")
            .setPositiveButton("Sí, borrar") { _, _ ->
                RetrofitClient.instance.deletePantry(pantryId).enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {
                            contenedor.removeView(boton) // ¡Desaparece el botón mágicamente!
                            Toast.makeText(this@SelectorDespensaActivity, "Despensa borrada", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {}
                })
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
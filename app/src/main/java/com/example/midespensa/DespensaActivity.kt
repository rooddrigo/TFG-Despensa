package com.example.midespensa

import android.content.Intent // IMPORTANTE: Para compartir
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DespensaActivity : AppCompatActivity() {

    private lateinit var rvLista: RecyclerView
    private lateinit var adaptador: ProductoAdapter
    private var pantryId: Int = 1

    // 📦 CAJA PARA GUARDAR LOS PRODUCTOS Y PODER COMPARTIRLOS
    private var listaParaCompartir: List<ProductDTO> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_despensa2)

        pantryId = intent.getIntExtra("PANTRY_ID", 1)

        val etNuevo = findViewById<EditText>(R.id.etNuevoProducto)
        val btnAnadir = findViewById<Button>(R.id.btnAnadir)
        val btnVolver = findViewById<Button>(R.id.btnVolver)
        val btnCompartir = findViewById<Button>(R.id.btnCompartirCompra)
        rvLista = findViewById(R.id.rvListaProductos)

        rvLista.layoutManager = LinearLayoutManager(this)

        adaptador = ProductoAdapter(
            productos = emptyList(),
            alBorrarClick = { productoABorrar -> borrarProductoDeMySQL(productoABorrar) },
            alActualizarClick = { producto, nuevaCantidad -> actualizarCantidadEnMySQL(producto, nuevaCantidad) }
        )
        rvLista.adapter = adaptador

        cargarProductos()

        // --- 📲 LOGICA DE COMPARTIR ---
        // --- 📲 LÓGICA DE COMPARTIR TODO EL INVENTARIO ---
        btnCompartir.setOnClickListener {
            // 1. Verificamos que haya algo que compartir
            if (listaParaCompartir.isEmpty()) {
                Toast.makeText(this, "La despensa está vacía", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. Montamos el mensaje con TODOS los productos
            var mensaje = "🛒 *Inventario de mi Despensa:*\n\n"

            listaParaCompartir.forEach { producto ->
                // Le ponemos un icono distinto según si hay mucho o poco
                val icono = if (producto.quantity <= 1) "⚠️" else "✅"
                mensaje += "$icono ${producto.name}: ${producto.quantity} uds.\n"
            }

            mensaje += "\nGenerado por MiDespensa app"

            // 3. Lanzar el menú de compartir
            val intentCompartir = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, mensaje)
            }
            startActivity(Intent.createChooser(intentCompartir, "Compartir inventario por..."))
        }
// ... debajo del btnCompartir.setOnClickListener ...

        val etBuscador = findViewById<EditText>(R.id.etBuscador)

        etBuscador.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Le pedimos al adaptador que filtre con lo que hay escrito
                adaptador.filtrar(s.toString())
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        btnAnadir.setOnClickListener {
            val productoNombre = etNuevo.text.toString().trim()
            if (productoNombre.isNotEmpty()) {
                val nuevoProducto = ProductDTO(
                    name = productoNombre,
                    quantity = 1,
                    purchaseDate = "2026-05-10",
                    pantryId = pantryId
                )
                RetrofitClient.instance.addProduct(pantryId, nuevoProducto).enqueue(object : Callback<ProductDTO> {
                    override fun onResponse(call: Call<ProductDTO>, response: Response<ProductDTO>) {
                        if (response.isSuccessful) {
                            etNuevo.text.clear()
                            cargarProductos()
                        }
                    }
                    override fun onFailure(call: Call<ProductDTO>, t: Throwable) {
                        Toast.makeText(this@DespensaActivity, "Fallo de red", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }
// --- 🧹 LÓGICA DE DESLIZAR PARA BORRAR ---
        val itemTouchHelperCallback = object : androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(0, androidx.recyclerview.widget.ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: androidx.recyclerview.widget.RecyclerView,
                viewHolder: androidx.recyclerview.widget.RecyclerView.ViewHolder,
                target: androidx.recyclerview.widget.RecyclerView.ViewHolder
            ): Boolean {
                return false // No queremos mover arriba/abajo, solo deslizar
            }

            override fun onSwiped(viewHolder: androidx.recyclerview.widget.RecyclerView.ViewHolder, direction: Int) {
                // 1. Buscamos qué producto se ha deslizado
                val posicion = viewHolder.adapterPosition
                val producto = adaptador.obtenerProductoEnPosicion(posicion)

                // 2. Mostramos un aviso de confirmación (opcional, pero queda muy pro)
                androidx.appcompat.app.AlertDialog.Builder(this@DespensaActivity)
                    .setTitle("Borrar producto")
                    .setMessage("¿Seguro que quieres eliminar ${producto.name}?")
                    .setPositiveButton("Sí") { _, _ ->
                        borrarProductoDeMySQL(producto)
                    }
                    .setNegativeButton("Cancelar") { _, _ ->
                        // Si cancela, refrescamos para que el item vuelva a aparecer
                        adaptador.notifyItemChanged(posicion)
                    }
                    .show()
            }
        }

        // Conectamos el "escuchador de gestos" a tu lista de productos
        val itemTouchHelper = androidx.recyclerview.widget.ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(rvLista)
        btnVolver.setOnClickListener { finish() }
    }

    private fun cargarProductos() {
        RetrofitClient.instance.getProducts(pantryId).enqueue(object : Callback<List<ProductDTO>> {
            override fun onResponse(call: Call<List<ProductDTO>>, response: Response<List<ProductDTO>>) {
                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()

                    // 💾 ACTUALIZAMOS NUESTRA VARIABLE GLOBAL
                    listaParaCompartir = lista

                    adaptador.actualizarLista(lista)
                } else if (response.code() == 204) {
                    listaParaCompartir = emptyList()
                    adaptador.actualizarLista(emptyList())
                }
            }
            override fun onFailure(call: Call<List<ProductDTO>>, t: Throwable) {
                Toast.makeText(this@DespensaActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun borrarProductoDeMySQL(producto: ProductDTO) {
        val id = producto.id ?: return
        RetrofitClient.instance.deleteProduct(pantryId, id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@DespensaActivity, "Borrado", Toast.LENGTH_SHORT).show()
                    cargarProductos()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {}
        })
    }

    private fun actualizarCantidadEnMySQL(producto: ProductDTO, nuevaCantidad: Int) {
        val id = producto.id ?: return
        val productoActualizado = ProductDTO(
            id = id,
            name = producto.name,
            quantity = nuevaCantidad,
            purchaseDate = "2026-05-10",
            pantryId = pantryId
        )
        RetrofitClient.instance.updateProduct(pantryId, id, productoActualizado).enqueue(object : Callback<ProductDTO> {
            override fun onResponse(call: Call<ProductDTO>, response: Response<ProductDTO>) {
                if (response.isSuccessful) {
                    cargarProductos()
                }
            }
            override fun onFailure(call: Call<ProductDTO>, t: Throwable) {}
        })
    }
}
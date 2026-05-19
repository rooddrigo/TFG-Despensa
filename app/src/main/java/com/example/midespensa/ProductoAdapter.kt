package com.example.midespensa

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductoAdapter(
    private var productos: List<ProductDTO>,
    private val alBorrarClick: (ProductDTO) -> Unit,
    private val alActualizarClick: (ProductDTO, Int) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ViewHolder>() {

    private var listaOriginal: List<ProductDTO> = productos

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // --- AQUÍ USAMOS TUS IDS EXACTOS DEL XML ---
        val tvNombre: TextView = view.findViewById(R.id.tvNombreProducto)
        val etCantidad: EditText = view.findViewById(R.id.tvCantidad) // Es un EditText en tu XML
        val btnActualizar: ImageButton = view.findViewById(R.id.btnActualizarItem)
        val btnBorrar: ImageButton = view.findViewById(R.id.btnBorrarItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_producto, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val producto = productos[position]
        holder.tvNombre.text = producto.name
        holder.etCantidad.setText(producto.quantity.toString())

        // Semáforo de colores (usando el fondo del EditText o el texto)
        when {
            producto.quantity == 0 -> holder.etCantidad.setTextColor(Color.RED)
            producto.quantity <= 2 -> holder.etCantidad.setTextColor(Color.parseColor("#FFA500"))
            else -> holder.etCantidad.setTextColor(Color.parseColor("#4CAF50"))
        }

        // Acción de Actualizar (lee lo que el usuario haya escrito en el cuadrito)
        holder.btnActualizar.setOnClickListener {
            val nuevaCantidadStr = holder.etCantidad.text.toString()
            val nuevaCantidad = nuevaCantidadStr.toIntOrNull() ?: producto.quantity
            alActualizarClick(producto, nuevaCantidad)
        }

        // Acción de Borrar
        holder.btnBorrar.setOnClickListener {
            alBorrarClick(producto)
        }
    }

    override fun getItemCount(): Int = productos.size

    fun actualizarLista(nuevaLista: List<ProductDTO>) {
        this.productos = nuevaLista
        this.listaOriginal = nuevaLista
        notifyDataSetChanged()
    }

    fun filtrar(texto: String) {
        productos = if (texto.isEmpty()) {
            listaOriginal
        } else {
            listaOriginal.filter { it.name.lowercase().contains(texto.lowercase()) }
        }
        notifyDataSetChanged()
    }

    fun obtenerProductoEnPosicion(posicion: Int): ProductDTO {
        return productos[posicion]
    }
}
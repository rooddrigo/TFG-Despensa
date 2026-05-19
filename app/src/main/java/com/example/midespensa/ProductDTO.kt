package com.example.midespensa

data class ProductDTO(
    val id: Int? = null, // ¡NUEVO! Vital para poder borrarlo luego
    val name: String,
    val quantity: Int,
    val purchaseDate: String,
    val pantryId: Int
)
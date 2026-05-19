package com.example.midespensa

import java.io.Serializable
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // --- PRODUCTOS ---

    @POST("api/pantries/{pantryId}/products")
    fun addProduct(
        @Path("pantryId") pantryId: Int,
        @Body product: ProductDTO
    ): Call<ProductDTO>

    @GET("api/pantries/{pantryId}/products")
    fun getProducts(
        @Path("pantryId") pantryId: Int
    ): Call<List<ProductDTO>>

    @DELETE("api/pantries/{pantryId}/products/{productId}")
    fun deleteProduct(
        @Path("pantryId") pantryId: Int,
        @Path("productId") productId: Int
    ): Call<Void>

    @PUT("api/pantries/{pantryId}/products/{productId}")
    fun updateProduct(
        @Path("pantryId") pantryId: Int,
        @Path("productId") productId: Int,
        @Body product: ProductDTO
    ): Call<ProductDTO>


    // --- LOGIN (OWNERS) ---

    @POST("api/owners/login")
    fun login(@Body loginData: LoginRequest): Call<OwnerResponse>

    @POST("api/owners/register")
    fun register(@Body request: RegisterRequest): Call<OwnerResponse>

    @POST("api/pantries/owner/{ownerId}")
    fun createPantry(
        @Path("ownerId") ownerId: Int,
        @Body request: PantryRequest
    ): Call<PantryResponse>

    // Editar el nombre
    @PUT("api/pantries/{id}")
    fun updatePantry(@Path("id") id: Int, @Body request: PantryRequest): Call<PantryResponse>

    // Borrar la despensa
    @DELETE("api/pantries/{id}")
    fun deletePantry(@Path("id") id: Int): Call<Void>

    // Obtener todos los usuarios
    @GET("api/owners/all")
    fun getAllOwners(): Call<List<OwnerResponse>>

    // Borrar un usuario
    @DELETE("api/owners/{id}")
    fun deleteOwner(@Path("id") id: Int): Call<Void>
}

// --- CLASES DE APOYO PARA EL LOGIN ---
// Coinciden con tu estructura de SQL (user_name, id, etc.)

data class LoginRequest(
    val userName: String,
    val password: String
)

data class OwnerResponse(
    val id: Int,
    val userName: String,
    val name: String,
    val surname: String,
    val pantries: List<PantryResponse>
)

data class PantryResponse(
    val id: Int,
    val name: String
) : Serializable

data class RegisterRequest(
    val userName: String,
    val name: String,
    val surname: String,
    val password: String
)

data class PantryRequest(
    val name: String
)
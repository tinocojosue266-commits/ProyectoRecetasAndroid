
package com.example.proyectorecetas.data.remote

import com.example.proyectorecetas.data.model.Receta
import com.example.proyectorecetas.data.model.ImagenBase64Request
import com.example.proyectorecetas.data.model.ImagenBase64Response
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface RecetaApiService {

    // Obtener todas las recetas
    @GET("Recetas")
    suspend fun obtenerRecetas(): Response<List<Receta>>

    // Obtener una receta por ID
    @GET("Recetas/{id}")
    suspend fun obtenerRecetaPorId(
        @Path("id") id: Int
    ): Response<Receta>

    // Crear una receta
    @POST("Recetas")
    suspend fun crearReceta(
        @Body receta: Receta
    ): Response<Receta>

    // Actualizar una receta
    @PUT("Recetas/{id}")
    suspend fun actualizarReceta(
        @Path("id") id: Int,
        @Body receta: Receta
    ): Response<Receta>

    // Eliminar una receta
    @DELETE("Recetas/{id}")
    suspend fun eliminarReceta(
        @Path("id") id: Int
    ): Response<Unit>

    // Subir imagen en Base64
    @PUT("Recetas/{id}/imagen-base64")
    suspend fun subirImagenBase64(
        @Path("id") id: Int,
        @Body imagen: ImagenBase64Request
    ): Response<ImagenBase64Response>

    // Subir video mediante Multipart Form Data
    @Multipart
    @POST("Recetas/{id}/video")
    suspend fun subirVideo(
        @Path("id") id: Int,
        @Part archivo: MultipartBody.Part
    ): Response<Unit>
}

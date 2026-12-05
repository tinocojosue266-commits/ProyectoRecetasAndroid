
package com.example.proyectorecetas.data.remote

import com.example.proyectorecetas.data.model.Receta
import com.example.proyectorecetas.data.model.ImagenBase64Request
import com.example.proyectorecetas.data.model.ImagenBase64Response
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface RecetaApiService {

    // Obtener recetas con búsqueda y paginación
    @GET("Recetas")
    suspend fun obtenerRecetas(
        @Query("search") buscar: String? = null,
        @Query("ingrediente") ingrediente: String? = null,
        @Query("page") pagina: Int = 1,
        @Query("pageSize") tamanioPagina: Int = 20
    ): Response<List<Receta>>

    // Obtener una receta por ID
    @GET("Recetas/{id}")
    suspend fun obtenerRecetaPorId(
        @Path("id") id: Int
    ): Response<Receta>

    // Crear receta
    @POST("Recetas")
    suspend fun crearReceta(
        @Body receta: Receta
    ): Response<Receta>

    // Actualizar receta
    @PUT("Recetas/{id}")
    suspend fun actualizarReceta(
        @Path("id") id: Int,
        @Body receta: Receta
    ): Response<Receta>

    // Eliminar receta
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

    // Subir imagen mediante multipart/form-data
    @Multipart
    @PUT("Recetas/{id}/imagen")
    suspend fun subirImagen(
        @Path("id") id: Int,
        @Part archivo: MultipartBody.Part
    ): Response<ResponseBody>

    // Consultar imagen
    @GET("Recetas/{id}/imagen")
    suspend fun obtenerImagen(
        @Path("id") id: Int
    ): Response<ResponseBody>

    // Eliminar imagen
    @DELETE("Recetas/{id}/imagen")
    suspend fun eliminarImagen(
        @Path("id") id: Int
    ): Response<Unit>

    // Subir video mediante multipart/form-data
    @Multipart
    @PUT("Recetas/{id}/video")
    suspend fun subirVideo(
        @Path("id") id: Int,
        @Part archivo: MultipartBody.Part
    ): Response<ResponseBody>

    // Consultar video
    @GET("Recetas/{id}/video")
    suspend fun obtenerVideo(
        @Path("id") id: Int
    ): Response<ResponseBody>

    // Eliminar video
    @DELETE("Recetas/{id}/video")
    suspend fun eliminarVideo(
        @Path("id") id: Int
    ): Response<Unit>
}

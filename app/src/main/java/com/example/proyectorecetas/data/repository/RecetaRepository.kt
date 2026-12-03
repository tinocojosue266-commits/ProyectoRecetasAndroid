
package com.example.proyectorecetas.data.repository

import com.example.proyectorecetas.data.model.Receta
import com.example.proyectorecetas.data.model.ImagenBase64Request
import com.example.proyectorecetas.data.model.ImagenBase64Response
import com.example.proyectorecetas.data.remote.RetrofitClient
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.example.proyectorecetas.data.utils.VideoUploadUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RecetaRepository {

    private val api = RetrofitClient.recetaApi

    // Mensajes para errores HTTP
    private fun mensajeErrorHttp(
        codigo: Int,
        mensajeServidor: String?
    ): String {

        val mensajePersonalizado = when (codigo) {
            400 -> "Los datos enviados son inválidos. Revisa la información."
            404 -> "La receta solicitada no fue encontrada."
            409 -> "Existe un conflicto con la información. La receta puede estar duplicada."
            413 -> "La imagen supera el tamaño máximo permitido de 5 MB."
            415 -> "El formato de imagen no está permitido. Utiliza JPG, PNG o WebP."
            else -> "Error al comunicarse con el servidor. Código HTTP: $codigo."
        }

        return if (!mensajeServidor.isNullOrBlank()) {
            "$mensajePersonalizado\nDetalle: $mensajeServidor"
        } else {
            mensajePersonalizado
        }
    }

    // Obtener todas las recetas
    suspend fun obtenerRecetas(): Result<List<Receta>> {
        return try {
            val response = api.obtenerRecetas()

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            response.errorBody()?.string()
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "No se pudo conectar con la API. Verifica la conexión y vuelve a intentarlo."
                )
            )
        }
    }

    // Obtener una receta por ID
    suspend fun obtenerRecetaPorId(id: Int): Result<Receta> {
        return try {
            val response = api.obtenerRecetaPorId(id)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            response.errorBody()?.string()
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("No se pudo conectar con la API.")
            )
        }
    }

    // Crear receta
    suspend fun crearReceta(receta: Receta): Result<Receta> {
        return try {
            val response = api.crearReceta(receta)

            if (response.isSuccessful) {
                Result.success(response.body() ?: receta)
            } else {
                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            response.errorBody()?.string()
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("No se pudo conectar con la API al crear la receta.")
            )
        }
    }

    // Actualizar receta
    suspend fun actualizarReceta(
        id: Int,
        receta: Receta
    ): Result<Receta> {
        return try {
            val response = api.actualizarReceta(id, receta)

            if (response.isSuccessful) {
                Result.success(response.body() ?: receta)
            } else {
                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            response.errorBody()?.string()
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("No se pudo conectar con la API al actualizar la receta.")
            )
        }
    }

    // Eliminar receta
    suspend fun eliminarReceta(id: Int): Result<Boolean> {
        return try {
            val response = api.eliminarReceta(id)

            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            response.errorBody()?.string()
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("No se pudo conectar con la API al eliminar la receta.")
            )
        }
    }

    // Subir imagen mediante Base64
    suspend fun subirImagenBase64(
        id: Int,
        imagen: ImagenBase64Request
    ): Result<ImagenBase64Response> {

        return try {
            val response = api.subirImagenBase64(id, imagen)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            response.errorBody()?.string()
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "No se pudo subir la imagen. Verifica la conexión con la API."
                )
            )
        }
    }

    // Subir video de una receta con indicador de progreso
    suspend fun subirVideo(
        id: Int,
        context: Context,
        uri: Uri,
        onProgress: (Int) -> Unit
    ): Result<Unit> {

        var archivoTemporal: java.io.File? = null

        return try {

            val mainHandler = Handler(Looper.getMainLooper())

            // Preparar el video en segundo plano
            val video = withContext(Dispatchers.IO) {
                VideoUploadUtils.prepararVideo(
                    context,
                    uri
                ) { porcentaje ->
                    mainHandler.post {
                        onProgress(porcentaje)
                    }
                }
            }

            archivoTemporal = video.archivoTemporal

            // Enviar el video a la API
            val response = api.subirVideo(
                id,
                video.parte
            )

            if (response.isSuccessful) {

                onProgress(100)
                Result.success(Unit)

            } else {

                val mensaje = when (response.code()) {
                    400 -> "El video enviado no es válido."
                    404 -> "No se encontró la receta."
                    413 -> "El video supera el límite de 30 MB."
                    415 -> "El formato no está permitido. Utiliza MP4."
                    else -> "Error al subir el video. Código HTTP: ${response.code()}."
                }

                Result.failure(Exception(mensaje))
            }

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message ?: "No se pudo subir el video."
                )
            )

        } finally {
            archivoTemporal?.delete()
        }
    }



}

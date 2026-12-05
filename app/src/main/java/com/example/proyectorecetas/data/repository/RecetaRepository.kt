package com.example.proyectorecetas.data.repository

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.example.proyectorecetas.data.model.ImagenBase64Request
import com.example.proyectorecetas.data.model.ImagenBase64Response
import com.example.proyectorecetas.data.model.Receta
import com.example.proyectorecetas.data.remote.RetrofitClient
import com.example.proyectorecetas.data.utils.VideoUploadUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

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
            413 -> "El archivo supera el tamaño máximo permitido."
            415 -> "El formato del archivo no está permitido."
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
                    "No se pudo conectar con la API. Verifica la conexión y vuelve a intentarlo.",
                    e
                )
            )
        }
    }

    // Buscar recetas con paginación
    suspend fun buscarRecetas(
        buscar: String? = null,
        ingrediente: String? = null,
        pagina: Int = 1,
        tamanioPagina: Int = 10
    ): Result<List<Receta>> {
        return try {
            val response = api.obtenerRecetas(
                buscar = buscar,
                ingrediente = ingrediente,
                pagina = pagina,
                tamanioPagina = tamanioPagina
            )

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
                Exception("No se pudo buscar las recetas.", e)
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
                Exception("No se pudo conectar con la API.", e)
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
                Exception("No se pudo conectar con la API al crear la receta.", e)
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
                Exception("No se pudo conectar con la API al actualizar la receta.", e)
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
                Exception("No se pudo conectar con la API al eliminar la receta.", e)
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
                    "No se pudo subir la imagen. Verifica la conexión con la API.",
                    e
                )
            )
        }
    }

    // Subir imagen desde el selector de archivos del teléfono
    suspend fun subirImagen(
        id: Int,
        context: Context,
        uri: Uri
    ): Result<Unit> {
        return try {
            val resultado = withContext(Dispatchers.IO) {

                val extension = uri.lastPathSegment
                    ?.substringAfterLast('.', "")
                    ?.lowercase()

                val tipoMime = when (extension) {
                    "jpg", "jpeg" -> "image/jpeg"
                    "png" -> "image/png"
                    "webp" -> "image/webp"
                    else -> null
                }

                if (tipoMime == null) {
                    return@withContext Result.failure(
                        Exception("Selecciona una imagen JPG, PNG o WebP.")
                    )
                }

                val contenido = context.contentResolver
                    .openInputStream(uri)
                    ?.use { it.readBytes() }
                    ?: return@withContext Result.failure(
                        Exception("No se pudo leer la imagen seleccionada.")
                    )

                if (contenido.size > 5 * 1024 * 1024) {
                    return@withContext Result.failure(
                        Exception("La imagen supera el límite de 5 MB.")
                    )
                }

                val nombreArchivo = uri.lastPathSegment
                    ?.substringAfterLast('/')
                    ?.takeIf { it.isNotBlank() }
                    ?: "imagen.$extension"

                val requestBody = contenido.toRequestBody(
                    tipoMime.toMediaTypeOrNull()
                )

                val archivoPart = MultipartBody.Part.createFormData(
                    "archivo",
                    nombreArchivo,
                    requestBody
                )

                val response = api.subirImagen(id, archivoPart)

                if (response.isSuccessful) {
                    Result.success(Unit)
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
            }

            resultado
        } catch (e: Exception) {
            Result.failure(
                Exception("No se pudo subir la imagen.", e)
            )
        }
    }

    // Obtener imagen como bytes para mostrarla en Android
    suspend fun obtenerImagen(id: Int): Result<ByteArray> {
        return try {
            val response = api.obtenerImagen(id)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.bytes())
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
                Exception("No se pudo obtener la imagen.", e)
            )
        }
    }

    // Eliminar imagen
    suspend fun eliminarImagen(id: Int): Result<Boolean> {
        return try {
            val response = api.eliminarImagen(id)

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
                Exception("No se pudo eliminar la imagen.", e)
            )
        }
    }

    // Subir video con indicador de progreso
    suspend fun subirVideo(
        id: Int,
        context: Context,
        uri: Uri,
        onProgress: (Int) -> Unit
    ): Result<Unit> {

        var archivoTemporal: java.io.File? = null

        return try {
            val mainHandler = Handler(Looper.getMainLooper())

            // Preparar video en segundo plano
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

            // Enviar video a la API
            val response = api.subirVideo(
                id,
                video.parte
            )

            if (response.isSuccessful) {
                mainHandler.post {
                    onProgress(100)
                }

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
                    e.message ?: "No se pudo subir el video.",
                    e
                )
            )
        } finally {
            archivoTemporal?.delete()
        }
    }

    // Obtener video como bytes
    suspend fun obtenerVideo(id: Int): Result<ByteArray> {
        return try {
            val response = api.obtenerVideo(id)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.bytes())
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
                Exception("No se pudo obtener el video.", e)
            )
        }
    }

    // Eliminar video
    suspend fun eliminarVideo(id: Int): Result<Boolean> {
        return try {
            val response = api.eliminarVideo(id)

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
                Exception("No se pudo eliminar el video.", e)
            )
        }
    }
}
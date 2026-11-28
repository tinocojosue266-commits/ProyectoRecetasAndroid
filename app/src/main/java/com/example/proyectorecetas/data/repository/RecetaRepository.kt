package com.example.proyectorecetas.data.repository

import com.example.proyectorecetas.data.model.Receta
import com.example.proyectorecetas.data.remote.RetrofitClient

class RecetaRepository {

    private val api = RetrofitClient.recetaApi

    // Convierte códigos HTTP en mensajes claros para el usuario
    private fun mensajeErrorHttp(
        codigo: Int,
        mensajeServidor: String?
    ): String {

        val mensajePersonalizado = when (codigo) {

            400 -> "Los datos enviados son inválidos. " +
                    "Revisa los campos e intenta nuevamente."

            404 -> "La receta solicitada no fue encontrada."

            409 -> "Existe un conflicto con la información. " +
                    "Es posible que la receta ya exista."

            else -> "Ocurrió un error al comunicarse con el servidor. " +
                    "Código HTTP: $codigo."
        }

        return if (!mensajeServidor.isNullOrBlank()) {
            "$mensajePersonalizado\nDetalle: $mensajeServidor"
        } else {
            mensajePersonalizado
        }
    }

    // Obtiene todas las recetas
    suspend fun obtenerRecetas(): Result<List<Receta>> {

        return try {

            val response = api.obtenerRecetas()

            if (response.isSuccessful) {

                Result.success(response.body() ?: emptyList())

            } else {

                val detalleServidor =
                    response.errorBody()?.string()

                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            detalleServidor
                        )
                    )
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    "No se pudo conectar con la API. " +
                            "Verifica la conexión y vuelve a intentarlo."
                )
            )
        }
    }

    // Obtiene una receta por ID
    suspend fun obtenerRecetaPorId(id: Int): Result<Receta> {

        return try {

            val response = api.obtenerRecetaPorId(id)

            if (response.isSuccessful && response.body() != null) {

                Result.success(response.body()!!)

            } else {

                val detalleServidor =
                    response.errorBody()?.string()

                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            detalleServidor
                        )
                    )
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    "No se pudo conectar con la API. " +
                            "Verifica la conexión y vuelve a intentarlo."
                )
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

                val detalleServidor =
                    response.errorBody()?.string()

                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            detalleServidor
                        )
                    )
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    "No se pudo conectar con la API al crear la receta. " +
                            "Verifica la conexión."
                )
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

                val detalleServidor =
                    response.errorBody()?.string()

                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            detalleServidor
                        )
                    )
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    "No se pudo conectar con la API al actualizar la receta. " +
                            "Verifica la conexión."
                )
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

                val detalleServidor =
                    response.errorBody()?.string()

                Result.failure(
                    Exception(
                        mensajeErrorHttp(
                            response.code(),
                            detalleServidor
                        )
                    )
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    "No se pudo conectar con la API al eliminar la receta. " +
                            "Verifica la conexión."
                )
            )
        }
    }
}
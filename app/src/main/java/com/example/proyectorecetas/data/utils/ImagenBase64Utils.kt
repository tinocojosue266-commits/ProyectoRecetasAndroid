
package com.example.proyectorecetas.data.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.proyectorecetas.data.model.ImagenBase64Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImagenBase64Utils {

    suspend fun convertirImagen(
        context: Context,
        uri: Uri
    ): ImagenBase64Request = withContext(Dispatchers.IO) {

        val opciones = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "No se pudo leer la imagen." }
            BitmapFactory.decodeStream(input, null, opciones)
        }

        require(opciones.outWidth > 0 && opciones.outHeight > 0) {
            "La imagen seleccionada no es válida."
        }

        var muestra = 1

        while (
            max(opciones.outWidth, opciones.outHeight) / muestra > 1800
        ) {
            muestra *= 2
        }

        val bitmap = BitmapFactory.Options().apply {
            inSampleSize = muestra
        }.let { opcionesFinales ->
            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) {
                    "No se pudo abrir la imagen."
                }
                BitmapFactory.decodeStream(
                    input,
                    null,
                    opcionesFinales
                )
            }
        } ?: throw IllegalArgumentException(
            "No se pudo procesar la imagen."
        )

        var imagenActual = bitmap
        var calidad = 85
        val limiteBytes = 4 * 1024 * 1024
        var bytes: ByteArray

        while (true) {

            val salida = ByteArrayOutputStream()

            imagenActual.compress(
                Bitmap.CompressFormat.JPEG,
                calidad,
                salida
            )

            bytes = salida.toByteArray()
            salida.close()

            if (bytes.size <= limiteBytes) break

            if (calidad > 55) {
                calidad -= 10
            } else {
                val nuevoBitmap = Bitmap.createScaledBitmap(
                    imagenActual,
                    (imagenActual.width * 0.8).toInt(),
                    (imagenActual.height * 0.8).toInt(),
                    true
                )

                if (imagenActual !== bitmap) {
                    imagenActual.recycle()
                }

                imagenActual = nuevoBitmap
                calidad = 80
            }

            require(imagenActual.width > 100) {
                "No se pudo reducir la imagen al tamaño permitido."
            }
        }

        val base64 = Base64.encodeToString(
            bytes,
            Base64.NO_WRAP
        )

        if (imagenActual !== bitmap) {
            imagenActual.recycle()
        }

        bitmap.recycle()

        ImagenBase64Request(
            nombreArchivo = "imagen_${System.currentTimeMillis()}.jpg",
            imagenBase64 = base64
        )
    }
}

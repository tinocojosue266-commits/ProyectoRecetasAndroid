
package com.example.proyectorecetas.data.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import okio.Buffer
import okio.BufferedSink
import okio.ForwardingSink
import okio.buffer
import java.io.File
import java.io.IOException

data class VideoUploadData(
    val parte: MultipartBody.Part,
    val archivoTemporal: File
)

object VideoUploadUtils {

    private const val MAX_VIDEO_BYTES = 30L * 1024 * 1024

    fun prepararVideo(
        context: Context,
        uri: Uri,
        onProgress: (Int) -> Unit
    ): VideoUploadData {

        val resolver = context.contentResolver

        val nombreOriginal = resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(0)
            } else {
                null
            }
        }

        val mimeType = resolver.getType(uri) ?: "video/mp4"

        require(
            mimeType == "video/mp4" ||
                    nombreOriginal?.endsWith(".mp4", ignoreCase = true) == true
        ) {
            "El video debe estar en formato MP4."
        }

        val archivoTemporal = File.createTempFile(
            "video_receta_",
            ".mp4",
            context.cacheDir
        )

        try {
            val input = resolver.openInputStream(uri)
                ?: throw IOException("No se pudo abrir el video.")

            input.use { entrada ->
                archivoTemporal.outputStream().use { salida ->

                    val buffer = ByteArray(8192)
                    var total = 0L

                    while (true) {
                        val leidos = entrada.read(buffer)

                        if (leidos == -1) break

                        total += leidos

                        require(total <= MAX_VIDEO_BYTES) {
                            "El video supera el tamaño máximo de 30 MB."
                        }

                        salida.write(buffer, 0, leidos)
                    }
                }
            }

            val tipo = mimeType.toMediaTypeOrNull()

            val cuerpoOriginal = archivoTemporal.asRequestBody(tipo)

            val cuerpoConProgreso = ProgressRequestBody(
                cuerpoOriginal,
                onProgress
            )

            val nombreArchivo = nombreOriginal
                ?.takeIf { it.endsWith(".mp4", ignoreCase = true) }
                ?: "video_${System.currentTimeMillis()}.mp4"

            val parte = MultipartBody.Part.createFormData(
                "archivo",
                nombreArchivo,
                cuerpoConProgreso
            )

            return VideoUploadData(
                parte = parte,
                archivoTemporal = archivoTemporal
            )

        } catch (e: Exception) {
            archivoTemporal.delete()
            throw e
        }
    }
}

private class ProgressRequestBody(
    private val delegate: RequestBody,
    private val onProgress: (Int) -> Unit
) : RequestBody() {

    override fun contentType(): MediaType? {
        return delegate.contentType()
    }

    override fun contentLength(): Long {
        return delegate.contentLength()
    }

    override fun writeTo(sink: BufferedSink) {

        val totalBytes = contentLength()

        val countingSink = object : ForwardingSink(sink) {

            var bytesWritten = 0L

            override fun write(
                source: Buffer,
                byteCount: Long
            ) {
                super.write(source, byteCount)

                bytesWritten += byteCount

                if (totalBytes > 0) {
                    val porcentaje =
                        (bytesWritten * 100 / totalBytes)
                            .toInt()
                            .coerceIn(0, 100)

                    onProgress(porcentaje)
                }
            }
        }.buffer()

        delegate.writeTo(countingSink)
        countingSink.flush()
    }
}

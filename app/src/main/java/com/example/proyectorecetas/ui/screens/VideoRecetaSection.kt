
package com.example.proyectorecetas.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.proyectorecetas.BuildConfig
import com.example.proyectorecetas.data.repository.RecetaRepository
import kotlinx.coroutines.launch

@Composable
fun VideoRecetaSection(recetaId: Int) {

    val context = LocalContext.current
    val repository = remember { RecetaRepository() }
    val scope = rememberCoroutineScope()

    var subiendoVideo by remember {
        mutableStateOf(false)
    }

    var progresoVideo by remember {
        mutableIntStateOf(0)
    }

    var mensajeVideo by remember {
        mutableStateOf<String?>(null)
    }

    var videoSubido by remember(recetaId) {
        mutableStateOf(true)
    }

    // Selector de videos MP4
    val selectorVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {

            scope.launch {

                subiendoVideo = true
                progresoVideo = 0
                mensajeVideo = null

                try {

                    val resultado = repository.subirVideo(
                        id = recetaId,
                        context = context,
                        uri = uri,
                        onProgress = { porcentaje ->
                            progresoVideo = porcentaje
                        }
                    )

                    resultado.fold(
                        onSuccess = {
                            mensajeVideo = "Video guardado correctamente."
                            videoSubido = true
                        },
                        onFailure = { excepcion ->
                            mensajeVideo = excepcion.message
                                ?: "No se pudo subir el video."
                        }
                    )

                } catch (excepcion: Exception) {

                    mensajeVideo = excepcion.message
                        ?: "Ocurrió un error al subir el video."

                } finally {
                    subiendoVideo = false
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Video de la receta",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                selectorVideo.launch("video/mp4")
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !subiendoVideo
        ) {
            Text("Seleccionar y subir video")
        }

        if (subiendoVideo) {

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progresoVideo / 100f },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Subiendo video: $progresoVideo%")
        }

        if (mensajeVideo != null) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = mensajeVideo!!,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Reproductor de video desde la API
        if (videoSubido) {

            Spacer(modifier = Modifier.height(12.dp))

            val videoUrl =
                "${BuildConfig.BASE_URL}Recetas/$recetaId/video"

            val reproductor = remember(videoUrl) {
                ExoPlayer.Builder(context)
                    .build()
                    .apply {
                        setMediaItem(
                            MediaItem.fromUri(videoUrl)
                        )
                        prepare()
                        playWhenReady = false
                    }
            }

            DisposableEffect(reproductor) {
                onDispose {
                    reproductor.release()
                }
            }

            AndroidView(
                factory = { contexto ->
                    PlayerView(contexto).apply {
                        player = reproductor
                        useController = true
                    }
                },
                update = { vista ->
                    vista.player = reproductor
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }
    }
}

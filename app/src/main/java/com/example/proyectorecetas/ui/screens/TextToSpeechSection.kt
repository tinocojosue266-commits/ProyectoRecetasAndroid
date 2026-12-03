
package com.example.proyectorecetas.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun TextToSpeechSection(
    recetaId: Int,
    texto: String
) {

    val context = LocalContext.current

    val motorVoz = remember {
        mutableStateOf<TextToSpeech?>(null)
    }

    var vozDisponible by remember {
        mutableStateOf(false)
    }

    var velocidad by remember {
        mutableFloatStateOf(1.0f)
    }

    // Inicializar TextToSpeech en español
    DisposableEffect(context) {

        val motor = TextToSpeech(context) { estado ->

            val tts = motorVoz.value

            if (estado == TextToSpeech.SUCCESS && tts != null) {

                val resultado = tts.setLanguage(
                    Locale("es", "ES")
                )

                vozDisponible =
                    resultado >= TextToSpeech.LANG_AVAILABLE

                if (vozDisponible) {
                    tts.setSpeechRate(velocidad)
                }

            } else {
                vozDisponible = false
            }
        }

        motorVoz.value = motor

        onDispose {
            motor.stop()
            motor.shutdown()
            motorVoz.value = null
        }
    }

    // Actualizar velocidad de lectura
    LaunchedEffect(velocidad, vozDisponible) {
        if (vozDisponible) {
            motorVoz.value?.setSpeechRate(velocidad)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Escuchar receta",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Velocidad: ${
                String.format(Locale.US, "%.1f", velocidad)
            }x"
        )

        Slider(
            value = velocidad,
            onValueChange = {
                velocidad = it
            },
            valueRange = 0.5f..1.5f,
            steps = 3
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(
                onClick = {
                    motorVoz.value?.speak(
                        texto,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "receta_$recetaId"
                    )
                },
                modifier = Modifier.weight(1f),
                enabled = vozDisponible
            ) {
                Text("Escuchar")
            }

            OutlinedButton(
                onClick = {
                    motorVoz.value?.stop()
                },
                modifier = Modifier.weight(1f),
                enabled = vozDisponible
            ) {
                Text("Detener")
            }
        }

        if (!vozDisponible) {
            Text(
                text = "Preparando voz en español...",
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

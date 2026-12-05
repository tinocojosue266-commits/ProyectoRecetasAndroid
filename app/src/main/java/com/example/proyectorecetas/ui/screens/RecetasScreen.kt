package com.example.proyectorecetas.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.proyectorecetas.data.utils.ImagenBase64Utils
import com.example.proyectorecetas.data.catalogo.Categoria
import com.example.proyectorecetas.data.catalogo.CategoriaCatalogo
import com.example.proyectorecetas.data.model.Receta
import com.example.proyectorecetas.data.repository.RecetaRepository
import kotlinx.coroutines.launch
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.example.proyectorecetas.BuildConfig
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll




// Paleta visual de Recetario Catracho: crema, terracota, verde y maíz.
private val RecetarioColorScheme = lightColorScheme(
    primary = Color(0xFFA64B2A),          // Terracota
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF3D6C8),
    onPrimaryContainer = Color(0xFF4A2112),
    secondary = Color(0xFF4D6845),       // Verde
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE8D5),
    onSecondaryContainer = Color(0xFF20351C),
    tertiary = Color(0xFFD9A441),        // Maíz dorado
    onTertiary = Color(0xFF3D2C1E),
    background = Color(0xFFFFF8EF),       // Crema
    onBackground = Color(0xFF35271F),
    surface = Color(0xFFFFFBF6),
    onSurface = Color(0xFF35271F),
    surfaceVariant = Color(0xFFF0E4D8),
    onSurfaceVariant = Color(0xFF655348),
    outline = Color(0xFFB9A596),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun RecetasScreen() {
    MaterialTheme(colorScheme = RecetarioColorScheme) {

        val repository = remember { RecetaRepository() }
        val scope = rememberCoroutineScope()

        var recetas by remember { mutableStateOf<List<Receta>>(emptyList()) }
        var busqueda by remember { mutableStateOf("") }

        var cargando by remember { mutableStateOf(true) }
        var error by remember { mutableStateOf<String?>(null) }
        var mensaje by remember { mutableStateOf<String?>(null) }

        var recargar by remember { mutableIntStateOf(0) }

        var recetaSeleccionada by remember { mutableStateOf<Receta?>(null) }
        var mostrarFormulario by remember { mutableStateOf(false) }
        var recetaEditar by remember { mutableStateOf<Receta?>(null) }

        var mostrarDialogoEliminar by remember { mutableStateOf(false) }

        // Filtro de categorías
        var categoriaFiltro by remember {
            mutableStateOf<Categoria?>(null)
        }

        var desplegarFiltro by remember {
            mutableStateOf(false)
        }

        // Cargar recetas de la API
        LaunchedEffect(recargar) {

            cargando = true
            error = null

            val resultado = repository.obtenerRecetas()

            resultado.fold(
                onSuccess = { lista ->
                    recetas = lista
                    error = null
                },
                onFailure = { excepcion ->
                    recetas = emptyList()
                    error = excepcion.message
                        ?: "Error al cargar las recetas."
                }
            )

            cargando = false
        }

        // Formulario crear y editar
        if (mostrarFormulario) {

            FormularioRecetaScreen(
                receta = recetaEditar,
                categoriaInicial = recetaEditar?.categoriaId ?: 1,
                errorServidor = error,

                onCancelar = {
                    mostrarFormulario = false
                    recetaEditar = null
                    error = null
                },

                onGuardar = { receta, categoriaId ->

                    scope.launch {

                        error = null

                        if (recetaEditar == null) {

                            val resultado = repository.crearReceta(receta.copy(categoriaId = categoriaId))

                            resultado.fold(
                                onSuccess = { recetaCreada ->

                                    mensaje = "Receta creada correctamente."
                                    error = null

                                    mostrarFormulario = false
                                    recetaEditar = null
                                    recargar++
                                },

                                onFailure = {
                                    error = it.message
                                        ?: "No se pudo crear la receta."
                                }
                            )

                        } else {

                            val idReceta = recetaEditar!!.id

                            val resultado = repository.actualizarReceta(
                                idReceta,
                                receta.copy(categoriaId = categoriaId)
                            )

                            resultado.fold(
                                onSuccess = {

                                    mensaje = "Receta actualizada correctamente."
                                    error = null

                                    mostrarFormulario = false
                                    recetaEditar = null
                                    recetaSeleccionada = null
                                    recargar++
                                },

                                onFailure = {
                                    error = it.message
                                        ?: "No se pudo actualizar la receta."
                                }
                            )
                        }
                    }
                }
            )

        } else if (recetaSeleccionada != null) {

            // Pantalla de detalle

            DetalleRecetaScreen(
                receta = recetaSeleccionada!!,

                onVolver = {
                    recetaSeleccionada = null
                    mostrarDialogoEliminar = false
                },

                onEditar = {
                    error = null
                    recetaEditar = recetaSeleccionada
                    mostrarFormulario = true
                },

                onEliminar = {
                    mostrarDialogoEliminar = true
                }
            )

            // Diálogo de confirmación
            if (mostrarDialogoEliminar) {

                AlertDialog(
                    onDismissRequest = {
                        mostrarDialogoEliminar = false
                    },

                    title = {
                        Text("Confirmar eliminación")
                    },

                    text = {
                        Text(
                            "¿Deseas eliminar la receta " +
                                    "\"${recetaSeleccionada!!.nombre}\"?"
                        )
                    },

                    confirmButton = {
                        Button(
                            onClick = {

                                val receta = recetaSeleccionada!!

                                scope.launch {

                                    val resultado =
                                        repository.eliminarReceta(receta.id)

                                    resultado.fold(
                                        onSuccess = {

                                            mensaje =
                                                "Receta eliminada correctamente."
                                            error = null

                                            mostrarDialogoEliminar = false
                                            recetaSeleccionada = null
                                            recargar++
                                        },

                                        onFailure = {

                                            error = it.message
                                                ?: "No se pudo eliminar la receta."

                                            mostrarDialogoEliminar = false
                                        }
                                    )
                                }
                            }
                        ) {
                            Text("Eliminar")
                        }
                    },

                    dismissButton = {
                        TextButton(
                            onClick = {
                                mostrarDialogoEliminar = false
                            }
                        ) {
                            Text("Cancelar")
                        }
                    }
                )
            }

        } else {

            // Pantalla principal
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                Text(
                    text = "Recetas",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Buscar
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = {
                        busqueda = it
                    },
                    label = {
                        Text("Buscar receta")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Filtro por categoría
                Text(
                    text = "Filtrar por categoría",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    OutlinedButton(
                        onClick = {
                            desplegarFiltro = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            categoriaFiltro?.nombre ?: "Todas las categorías"
                        )
                    }

                    DropdownMenu(
                        expanded = desplegarFiltro,
                        onDismissRequest = {
                            desplegarFiltro = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("Todas las categorías")
                            },
                            onClick = {
                                categoriaFiltro = null
                                desplegarFiltro = false
                            }
                        )

                        CategoriaCatalogo.categorias.forEach { categoria ->

                            DropdownMenuItem(
                                text = {
                                    Text(categoria.nombre)
                                },
                                onClick = {
                                    categoriaFiltro = categoria
                                    desplegarFiltro = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Crear receta
                Button(
                    onClick = {
                        error = null
                        recetaEditar = null
                        mostrarFormulario = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Crear receta")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mensaje de éxito
                if (mensaje != null) {

                    Text(
                        text = mensaje!!,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Error y reintentar
                if (error != null) {

                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            error = null
                            recargar++
                        }
                    ) {
                        Text("Reintentar")
                    }
                }

                // Aplicar búsqueda y filtro
                val recetasFiltradas = recetas.filter { receta ->

                    val coincideNombre =
                        receta.nombre.contains(busqueda, ignoreCase = true)

                    val categoriaReceta = receta.categoriaId

                    val coincideCategoria =
                        categoriaFiltro == null ||
                                categoriaReceta == categoriaFiltro!!.id

                    coincideNombre && coincideCategoria
                }

                when {

                    cargando -> {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    error != null -> {
                        // El error y botón de reintentar están arriba
                    }

                    recetasFiltradas.isEmpty() -> {

                        Text(
                            text = if (
                                busqueda.isNotBlank() ||
                                categoriaFiltro != null
                            ) {
                                "No se encontraron recetas con esos filtros."
                            } else {
                                "No hay recetas disponibles."
                            }
                        )
                    }

                    else -> {

                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {

                            items(recetasFiltradas) { receta ->

                                val categoriaId = receta.categoriaId

                                val categoriaNombre =
                                    CategoriaCatalogo.categorias
                                        .find { it.id == categoriaId }
                                        ?.nombre ?: "Sin categoría"

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .clickable {
                                            recetaSeleccionada = receta
                                        }
                                ) {

                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        AsyncImage(
                                            model = "${BuildConfig.BASE_URL}Recetas/${receta.id}/imagen",
                                            contentDescription = "Fotografía de ${receta.nombre}",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(140.dp),
                                            contentScale = ContentScale.Crop
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = receta.nombre,
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(receta.descripcion)

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Categoría: $categoriaNombre",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelMedium
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Toca para ver detalles",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ======================================================
// PANTALLA DE DETALLE
// ======================================================

@Composable
fun DetalleRecetaScreen(
    receta: Receta,
    onVolver: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { RecetaRepository() }
    val scope = rememberCoroutineScope()

    var subiendoImagen by remember { mutableStateOf(false) }
    var mensajeImagen by remember { mutableStateOf<String?>(null) }
    var errorImagen by remember { mutableStateOf(false)
    }

    // Modo de cocina: divide las instrucciones en pasos y permite avanzar/retroceder.
    var modoCocina by remember { mutableStateOf(false) }
    val pasosCocina = remember(receta.instrucciones) {
        receta.instrucciones
            .split(Regex("\\r?\\n|(?<=[.!?])\\s+"))
            .map { it.trim().trim('-', '•', ' ') }
            .filter { it.isNotBlank() }
    }
    var pasoActual by remember(receta.id) { mutableIntStateOf(0) }
    // Una sola velocidad compartida entre el modo cocina y la lectura completa.
    var velocidadLectura by remember(receta.id) { mutableFloatStateOf(1.0f) }

    // Photo Picker: permite seleccionar una imagen sin solicitar permisos de galería.
    val selectorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                subiendoImagen = true
                mensajeImagen = null
                errorImagen = false

                try {
                    // Comprime la imagen y la convierte a Base64 sin saltos de línea.
                    val imagenRequest = ImagenBase64Utils.convertirImagen(
                        context = context,
                        uri = uri
                    )

                    // Envía la imagen al endpoint PUT de la API.
                    val resultado = repository.subirImagenBase64(
                        id = receta.id,
                        imagen = imagenRequest
                    )

                    resultado.fold(
                        onSuccess = { respuesta ->
                            mensajeImagen = respuesta.mensaje.ifBlank {
                                "Imagen subida correctamente."
                            }
                            errorImagen = false
                        },
                        onFailure = { excepcion ->
                            mensajeImagen = excepcion.message
                                ?: "No se pudo subir la imagen."
                            errorImagen = true
                        }
                    )
                } catch (e: Exception) {
                    mensajeImagen = e.message
                        ?: "No se pudo procesar la imagen seleccionada."
                    errorImagen = true
                } finally {
                    subiendoImagen = false
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Button(
            onClick = onVolver,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("← Volver")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = receta.nombre,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar fotografía obtenida desde la API
        AsyncImage(
            model = "${BuildConfig.BASE_URL}Recetas/${receta.id}/imagen",
            contentDescription = "Fotografía de ${receta.nombre}",
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))


        Text(
            text = "Descripción",
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = receta.descripcion)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Ingredientes",
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = receta.ingredientes)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Instrucciones",
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = receta.instrucciones)

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                modoCocina = !modoCocina
                pasoActual = 0
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (modoCocina) "Cerrar modo de cocina" else "Modo de cocina")
        }

        if (modoCocina) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Paso ${pasoActual + 1} de ${pasosCocina.size.coerceAtLeast(1)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = pasosCocina.getOrNull(pasoActual)
                            ?: "Agrega las instrucciones de preparación para usar el modo de cocina.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TextToSpeechSection(
                        recetaId = receta.id,
                        texto = pasosCocina.getOrNull(pasoActual) ?: "",
                        velocidad = velocidadLectura,
                        onVelocidadChange = { velocidadLectura = it }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (pasoActual > 0) pasoActual-- },
                            modifier = Modifier.weight(1f),
                            enabled = pasoActual > 0
                        ) { Text("Anterior") }
                        Button(
                            onClick = { if (pasoActual < pasosCocina.lastIndex) pasoActual++ },
                            modifier = Modifier.weight(1f),
                            enabled = pasoActual < pasosCocina.lastIndex
                        ) { Text("Siguiente") }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

// Lectura en voz alta de la receta
        TextToSpeechSection(
            recetaId = receta.id,
            texto = """
        ${receta.nombre}.
        Descripción: ${receta.descripcion}.
        Ingredientes: ${receta.ingredientes}.
        Instrucciones: ${receta.instrucciones}.
    """.trimIndent(),
            velocidad = velocidadLectura,
            onVelocidadChange = { velocidadLectura = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Spacer(modifier = Modifier.height(20.dp))

        // Seleccionar y subir fotografía en Base64.
        Button(
            onClick = {
                selectorImagen.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !subiendoImagen
        ) {
            Text("Seleccionar y subir fotografía")
        }

        if (subiendoImagen) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.width(12.dp))
                Text("Comprimiendo y subiendo fotografía...")
            }
        }

        if (mensajeImagen != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensajeImagen!!,
                color = if (errorImagen) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }

        // Sección para subir y reproducir videos
        Spacer(modifier = Modifier.height(16.dp))

        VideoRecetaSection(
            recetaId = receta.id
        )

        Spacer(modifier = Modifier.height(16.dp))


        Button(
            onClick = onEditar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Editar receta")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onEliminar,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Eliminar receta")
        }
    }
}


// ======================================================
// FORMULARIO CREAR Y EDITAR
// ======================================================

@Composable
fun FormularioRecetaScreen(
    receta: Receta?,
    categoriaInicial: Int,
    errorServidor: String?,
    onCancelar: () -> Unit,
    onGuardar: (Receta, Int) -> Unit
) {

    var nombre by remember {
        mutableStateOf(receta?.nombre ?: "")
    }

    var descripcion by remember {
        mutableStateOf(receta?.descripcion ?: "")
    }

    var ingredientes by remember {
        mutableStateOf(receta?.ingredientes ?: "")
    }

    var instrucciones by remember {
        mutableStateOf(receta?.instrucciones ?: "")
    }

    var categoriaSeleccionada by remember(receta?.id, categoriaInicial) {
        mutableStateOf(
            CategoriaCatalogo.categorias.find {
                it.id == categoriaInicial
            } ?: CategoriaCatalogo.categorias.first()
        )
    }

    var desplegarCategorias by remember {
        mutableStateOf(false)
    }

    var errorValidacion by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = if (receta == null) {
                "Crear receta"
            } else {
                "Editar receta"
            },
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Nombre
        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
                errorValidacion = null
            },
            label = {
                Text("Nombre")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Descripción
        OutlinedTextField(
            value = descripcion,
            onValueChange = {
                descripcion = it
                errorValidacion = null
            },
            label = {
                Text("Descripción")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Categoría / Spinner
        Text(
            text = "Categoría",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                onClick = {
                    desplegarCategorias = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(categoriaSeleccionada.nombre)
            }

            DropdownMenu(
                expanded = desplegarCategorias,
                onDismissRequest = {
                    desplegarCategorias = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                CategoriaCatalogo.categorias.forEach { categoria ->

                    DropdownMenuItem(
                        text = {
                            Text(categoria.nombre)
                        },
                        onClick = {
                            categoriaSeleccionada = categoria
                            desplegarCategorias = false
                            errorValidacion = null
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Ingredientes
        OutlinedTextField(
            value = ingredientes,
            onValueChange = {
                ingredientes = it
                errorValidacion = null
            },
            label = {
                Text("Ingredientes")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Instrucciones
        OutlinedTextField(
            value = instrucciones,
            onValueChange = {
                instrucciones = it
                errorValidacion = null
            },
            label = {
                Text("Instrucciones")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Error de validación local
        if (errorValidacion != null) {

            Text(
                text = errorValidacion!!,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Error devuelto por la API
        if (errorServidor != null) {

            Text(
                text = errorServidor,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Botones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {

            TextButton(
                onClick = onCancelar
            ) {
                Text("Cancelar")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {

                    if (
                        nombre.isBlank() ||
                        descripcion.isBlank() ||
                        ingredientes.isBlank() ||
                        instrucciones.isBlank()
                    ) {

                        errorValidacion =
                            "Todos los campos son obligatorios."

                    } else {

                        val nuevaReceta = Receta(
                            id = receta?.id ?: 0,
                            nombre = nombre.trim(),
                            descripcion = descripcion.trim(),
                            ingredientes = ingredientes.trim(),
                            instrucciones = instrucciones.trim(),
                            categoriaId = categoriaSeleccionada.id
                        )

                        onGuardar(
                            nuevaReceta,
                            categoriaSeleccionada.id
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        }
    }
}
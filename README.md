# ProyectoRecetasAndroid

Aplicación Android desarrollada con Kotlin y Jetpack Compose para consumir una API REST de recetas.

## Requisitos

- Android Studio con un emulador Android (por ejemplo, Pixel 8).
- API de Recetas ejecutándose en otra computadora con Visual Studio y .NET 10.
- Ambas computadoras conectadas a la misma red local.
- SQL Server y la base de datos configurada para la API.

## 1. Ejecutar la API

1. Abrir en Visual Studio la solución de la API de Recetas.
2. Verificar que el perfil HTTP de `Properties/launchSettings.json` tenga esta dirección de escucha:

   ```json
   {"applicationUrl": "http://0.0.0.0:5162"}
   ```

3. Seleccionar el perfil **http** en Visual Studio y ejecutar el proyecto de la API.
4. En la computadora que ejecuta Visual Studio, abrir CMD y ejecutar `ipconfig`.
5. Identificar la dirección IPv4 del adaptador de red conectado a la misma red que la computadora con Android Studio.
6. Permitir conexiones entrantes TCP por el puerto `5162` en el Firewall de Windows, si es necesario.
7. Desde la computadora de Android Studio, comprobar que Swagger responda en:

   ```text
   http://192.168.1.243:5162/swagger
   ```

## 2. Configurar la dirección de la API en Android

1. Abrir el proyecto `ProyectoRecetas` en Android Studio.
2. Abrir `app/build.gradle.kts` (Module: app).
3. En `buildConfigField` de `BASE_URL`, colocar la IPv4 actual de la computadora donde se ejecuta la API:

   ```kotlin
   buildConfigField(
    "String",
    "BASE_URL",
    "\"http://192.168.1.243:5162/api/\""
)
```
4. Mantener ambas computadoras conectadas a la misma red local. Si cambia la IPv4 de la computadora de la API, actualizar `BASE_URL` nuevamente.

## 3. Ejecutar la aplicación Android

1. Mantener la API ejecutándose en Visual Studio.
2. En Android Studio, seleccionar el emulador (por ejemplo, Pixel 8).
3. Seleccionar **Run** para instalar e iniciar la aplicación.
4. Usar la lista de recetas para buscar, filtrar, consultar, crear, actualizar y eliminar recetas.

## Funcionalidades de la aplicación

- Consumo de la API REST mediante Retrofit.
- Operaciones CRUD de recetas.
- Selección de fotografías mediante Photo Picker.
- Compresión de imágenes con `Bitmap.compress` y codificación Base64 con `Base64.NO_WRAP` para enviarlas a la API.
- Visualización de fotografías en la lista y en el detalle mediante Coil.
- Selección y envío de videos MP4 mediante `MultipartBody.Part`, con indicador de progreso.
- Reproducción de videos en el detalle mediante Media3 ExoPlayer.
- Lectura del nombre, descripción, ingredientes e instrucciones mediante TextToSpeech en español, con control de velocidad usando `setSpeechRate`.
- Mensajes para respuestas HTTP 413 (archivo demasiado grande) y 415 (formato no admitido).

## Pruebas recomendadas

1. Consultar la lista de recetas y abrir una receta por su ID.
2. Seleccionar una fotografía desde Photo Picker, subirla y comprobar que se visualiza tanto en la lista como en el detalle.
3. Seleccionar un video MP4, observar el progreso de subida y reproducirlo en el detalle.
4. Probar los controles **Escuchar**, **Detener** y la velocidad de lectura.
5. Comprobar los mensajes de error para respuestas HTTP 413 y 415.

## Entrega

- Enlace al repositorio de GitHub.
- Video demostrativo de máximo 3 minutos en el que se seleccione y suba una fotografía, se suba y reproduzca un video y se escuche el texto de la receta.

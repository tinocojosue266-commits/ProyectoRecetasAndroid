package com.example.proyectorecetas.data.model

data class ImagenBase64Request(
    val nombreArchivo: String,
    val imagenBase64: String
)

data class ImagenBase64Response(
    val mensaje: String,
    val imagen: String
)
package com.example.proyectorecetas.data.model

data class Receta(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val ingredientes: String,
    val instrucciones: String,
    val categoriaId: Int = 1
)
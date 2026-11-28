package com.example.proyectorecetas.data.catalogo

data class Categoria(
    val id: Int,
    val nombre: String
)

object CategoriaCatalogo {

    val categorias = listOf(
        Categoria(1, "Desayunos"),
        Categoria(2, "Almuerzos"),
        Categoria(3, "Cenas"),
        Categoria(4, "Postres"),
        Categoria(5, "Bebidas"),
        Categoria(6, "Snacks")
    )
}
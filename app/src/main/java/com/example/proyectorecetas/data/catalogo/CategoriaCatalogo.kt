package com.example.proyectorecetas.data.catalogo

data class Categoria(
    val id: Int,
    val nombre: String
)

object CategoriaCatalogo {
    // IDs y nombres corresponden a RecetarioCatracho_CopiaDb.
    val categorias = listOf(
        Categoria(1, "General"),
        Categoria(2, "Desayuno"),
        Categoria(3, "Almuerzo"),
        Categoria(4, "Cena"),
        Categoria(5, "Postre"),
        Categoria(6, "Bebida"),
        Categoria(7, "Antojito")
    )
}
package com.exemplo.minhaloja.data

import com.google.firebase.Timestamp

/** Modelo do registro salvo em usuarios/{uid}/favoritos/{id}. */
data class Favorito(
    val id: Int,
    val titulo: String,
    val preco: Double,
    val categoria: String,
    val salvoEm: Timestamp?
)

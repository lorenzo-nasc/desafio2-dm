package com.exemplo.minhaloja.data

/** Modelo dos dados recebidos de https://fakestoreapi.com/products. */
data class Produto(
    val id: Int,
    val title: String,
    val price: Double,
    val category: String
)

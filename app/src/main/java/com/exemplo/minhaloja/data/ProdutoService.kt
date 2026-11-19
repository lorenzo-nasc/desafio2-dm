package com.exemplo.minhaloja.data

import retrofit2.http.GET

interface ProdutoService {
    @GET("products")
    suspend fun listarProdutos(): List<Produto>
}

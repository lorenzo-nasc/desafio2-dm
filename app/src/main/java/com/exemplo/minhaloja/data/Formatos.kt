package com.exemplo.minhaloja.data

import java.text.NumberFormat
import java.util.Locale

object Formatos {
    // A Fake Store API apresenta preços em USD, não em reais.
    fun precoEmDolares(valor: Double): String =
        NumberFormat.getCurrencyInstance(Locale.US).format(valor)
}

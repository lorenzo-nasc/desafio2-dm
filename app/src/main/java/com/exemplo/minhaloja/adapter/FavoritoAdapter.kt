package com.exemplo.minhaloja.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.minhaloja.data.Favorito
import com.exemplo.minhaloja.data.Formatos
import com.exemplo.minhaloja.databinding.ItemFavoritoBinding
import java.text.DateFormat
import java.util.Locale

class FavoritoAdapter(private val aoRemover: (Favorito) -> Unit) :
    ListAdapter<Favorito, FavoritoAdapter.FavoritoViewHolder>(DIFERENCAS) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritoViewHolder {
        val binding = ItemFavoritoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FavoritoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavoritoViewHolder, position: Int) {
        holder.preencher(getItem(position))
    }

    inner class FavoritoViewHolder(private val binding: ItemFavoritoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun preencher(favorito: Favorito) {
            binding.txtCategoriaFavorito.text = favorito.categoria
            binding.txtTituloFavorito.text = favorito.titulo
            binding.txtPrecoFavorito.text = Formatos.precoEmDolares(favorito.preco)
            val formato = DateFormat.getDateTimeInstance(
                DateFormat.SHORT, DateFormat.SHORT, Locale.forLanguageTag("pt-BR")
            )
            binding.txtDataFavorito.text = favorito.salvoEm?.let {
                "Salvo em ${formato.format(it.toDate())}"
            } ?: "Data de salvamento indisponível"
            binding.btnRemover.setOnClickListener { aoRemover(favorito) }
        }
    }

    companion object {
        private val DIFERENCAS = object : DiffUtil.ItemCallback<Favorito>() {
            override fun areItemsTheSame(oldItem: Favorito, newItem: Favorito): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Favorito, newItem: Favorito): Boolean =
                oldItem == newItem
        }
    }
}

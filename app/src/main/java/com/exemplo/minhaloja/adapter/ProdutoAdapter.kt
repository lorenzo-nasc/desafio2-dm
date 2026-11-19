package com.exemplo.minhaloja.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.minhaloja.data.Formatos
import com.exemplo.minhaloja.data.Produto
import com.exemplo.minhaloja.databinding.ItemProdutoBinding

class ProdutoAdapter(private val aoSelecionar: (Produto) -> Unit) :
    ListAdapter<Produto, ProdutoAdapter.ProdutoViewHolder>(DIFERENCAS) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProdutoViewHolder {
        val binding = ItemProdutoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProdutoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProdutoViewHolder, position: Int) {
        holder.preencher(getItem(position))
    }

    inner class ProdutoViewHolder(private val binding: ItemProdutoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun preencher(produto: Produto) {
            binding.txtCategoria.text = produto.category
            binding.txtTitulo.text = produto.title
            binding.txtPreco.text = Formatos.precoEmDolares(produto.price)
            binding.root.contentDescription = "Salvar ${produto.title} como favorito"
            binding.root.setOnClickListener { aoSelecionar(produto) }
        }
    }

    companion object {
        private val DIFERENCAS = object : DiffUtil.ItemCallback<Produto>() {
            override fun areItemsTheSame(oldItem: Produto, newItem: Produto): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Produto, newItem: Produto): Boolean =
                oldItem == newItem
        }
    }
}

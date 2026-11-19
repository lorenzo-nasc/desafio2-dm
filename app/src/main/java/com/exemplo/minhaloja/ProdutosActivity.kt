package com.exemplo.minhaloja

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.minhaloja.adapter.ProdutoAdapter
import com.exemplo.minhaloja.data.Produto
import com.exemplo.minhaloja.data.RetrofitClient
import com.exemplo.minhaloja.databinding.ActivityProdutosBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ProdutosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProdutosBinding
    private lateinit var adapter: ProdutoAdapter
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (auth.currentUser == null) {
            voltarParaLogin()
            return
        }

        binding = ActivityProdutosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        adapter = ProdutoAdapter(::salvarFavorito)
        binding.rvProdutos.layoutManager = LinearLayoutManager(this)
        binding.rvProdutos.adapter = adapter

        binding.btnFavoritos.setOnClickListener {
            startActivity(Intent(this, FavoritosActivity::class.java))
        }
        binding.btnSair.setOnClickListener {
            auth.signOut()
            voltarParaLogin()
        }
        binding.btnTentarNovamente.setOnClickListener { carregarProdutos() }
        carregarProdutos()
    }

    private fun carregarProdutos() {
        mostrarEstado("Carregando produtos...", carregando = true)
        lifecycleScope.launch {
            try {
                val produtos = RetrofitClient.produtoService.listarProdutos()
                adapter.submitList(produtos)
                if (produtos.isEmpty()) {
                    mostrarEstado("A API não retornou produtos.")
                } else {
                    binding.estadoProdutos.visibility = View.GONE
                    binding.rvProdutos.visibility = View.VISIBLE
                }
            } catch (cancelado: CancellationException) {
                throw cancelado
            } catch (erro: Exception) {
                mostrarEstado(
                    "Não foi possível carregar os produtos. Verifique a internet.",
                    permitirRepetir = true
                )
            }
        }
    }

    private fun mostrarEstado(
        texto: String,
        carregando: Boolean = false,
        permitirRepetir: Boolean = false
    ) {
        binding.rvProdutos.visibility = View.GONE
        binding.estadoProdutos.visibility = View.VISIBLE
        binding.txtEstadoProdutos.text = texto
        binding.progressProdutos.visibility = if (carregando) View.VISIBLE else View.GONE
        binding.btnTentarNovamente.visibility =
            if (permitirRepetir) View.VISIBLE else View.GONE
    }

    private fun salvarFavorito(produto: Produto) {
        val uid = auth.currentUser?.uid ?: run {
            voltarParaLogin()
            return
        }
        val dados = hashMapOf<String, Any>(
            "id" to produto.id,
            "titulo" to produto.title,
            "preco" to produto.price,
            "categoria" to produto.category,
            "salvoEm" to FieldValue.serverTimestamp()
        )
        // document(id) evita salvar o mesmo produto mais de uma vez.
        firestore.collection("usuarios").document(uid)
            .collection("favoritos").document(produto.id.toString())
            .set(dados)
            .addOnSuccessListener {
                Snackbar.make(binding.root, "Produto salvo nos favoritos!", Snackbar.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Snackbar.make(binding.root, "Falha ao salvar. Tente novamente.", Snackbar.LENGTH_LONG).show()
            }
    }

    private fun voltarParaLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}

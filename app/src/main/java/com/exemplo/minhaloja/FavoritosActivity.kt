package com.exemplo.minhaloja

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.minhaloja.adapter.FavoritoAdapter
import com.exemplo.minhaloja.data.Favorito
import com.exemplo.minhaloja.databinding.ActivityFavoritosBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class FavoritosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritosBinding
    private lateinit var adapter: FavoritoAdapter
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (auth.currentUser == null) {
            voltarParaLogin()
            return
        }

        binding = ActivityFavoritosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        adapter = FavoritoAdapter(::confirmarRemocao)
        binding.rvFavoritos.layoutManager = LinearLayoutManager(this)
        binding.rvFavoritos.adapter = adapter
        binding.btnVoltar.setOnClickListener { finish() }
        binding.btnRecarregar.setOnClickListener { carregarFavoritos() }
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) carregarFavoritos()
    }

    private fun carregarFavoritos() {
        val uid = auth.currentUser?.uid ?: run {
            voltarParaLogin()
            return
        }
        mostrarEstado("Buscando seus favoritos...", carregando = true)

        firestore.collection("usuarios").document(uid)
            .collection("favoritos")
            .orderBy("salvoEm", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { resultado ->
                val favoritos = resultado.documents.mapNotNull { documento ->
                    val id = documento.getLong("id")?.toInt() ?: return@mapNotNull null
                    Favorito(
                        id = id,
                        titulo = documento.getString("titulo").orEmpty(),
                        preco = documento.getDouble("preco") ?: 0.0,
                        categoria = documento.getString("categoria").orEmpty(),
                        salvoEm = documento.getTimestamp("salvoEm")
                    )
                }
                adapter.submitList(favoritos)
                if (favoritos.isEmpty()) {
                    mostrarEstado("Você ainda não tem favoritos. Volte ao catálogo e salve um produto!")
                } else {
                    binding.estadoFavoritos.visibility = View.GONE
                    binding.rvFavoritos.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener {
                mostrarEstado("Erro ao carregar favoritos. Verifique sua conexão.", permitirRepetir = true)
            }
    }

    private fun confirmarRemocao(favorito: Favorito) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Remover favorito?")
            .setMessage("Deseja remover '${favorito.titulo}' da sua lista?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Remover") { _, _ -> removerFavorito(favorito) }
            .show()
    }

    private fun removerFavorito(favorito: Favorito) {
        val uid = auth.currentUser?.uid ?: run {
            voltarParaLogin()
            return
        }
        firestore.collection("usuarios").document(uid)
            .collection("favoritos").document(favorito.id.toString())
            .delete()
            .addOnSuccessListener {
                Snackbar.make(binding.root, "Favorito removido.", Snackbar.LENGTH_SHORT).show()
                carregarFavoritos()
            }
            .addOnFailureListener {
                Snackbar.make(binding.root, "Falha ao remover favorito.", Snackbar.LENGTH_LONG).show()
            }
    }

    private fun mostrarEstado(
        texto: String,
        carregando: Boolean = false,
        permitirRepetir: Boolean = false
    ) {
        binding.rvFavoritos.visibility = View.GONE
        binding.estadoFavoritos.visibility = View.VISIBLE
        binding.txtEstadoFavoritos.text = texto
        binding.progressFavoritos.visibility = if (carregando) View.VISIBLE else View.GONE
        binding.btnRecarregar.visibility =
            if (permitirRepetir) View.VISIBLE else View.GONE
    }

    private fun voltarParaLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}

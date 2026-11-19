package com.exemplo.minhaloja

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.exemplo.minhaloja.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // O Firebase Auth persiste a sessão automaticamente no dispositivo.
        if (auth.currentUser != null) {
            abrirProdutos()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEntrar.setOnClickListener { autenticar(criarConta = false) }
        binding.btnCriarConta.setOnClickListener { autenticar(criarConta = true) }
    }

    private fun autenticar(criarConta: Boolean) {
        val email = binding.editEmail.text?.toString()?.trim().orEmpty()
        val senha = binding.editSenha.text?.toString().orEmpty()
        limparErros()

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutEmail.error = "Informe um e-mail válido."
            return
        }
        if (senha.length < 6) {
            binding.layoutSenha.error = "A senha precisa ter pelo menos 6 caracteres."
            return
        }

        mostrarProgresso(true)
        val tarefa = if (criarConta) {
            auth.createUserWithEmailAndPassword(email, senha)
        } else {
            auth.signInWithEmailAndPassword(email, senha)
        }

        tarefa.addOnSuccessListener { abrirProdutos() }
            .addOnFailureListener { erro ->
                mostrarProgresso(false)
                binding.txtErro.visibility = View.VISIBLE
                binding.txtErro.text = when (erro) {
                    is FirebaseAuthUserCollisionException ->
                        "Este e-mail já está cadastrado. Use Entrar."
                    is FirebaseAuthWeakPasswordException ->
                        "Senha fraca. Use pelo menos 6 caracteres."
                    is FirebaseAuthInvalidCredentialsException ->
                        "E-mail ou senha incorretos. Confira os dados."
                    else -> "Não foi possível continuar. Verifique sua conexão e tente de novo."
                }
            }
    }

    private fun limparErros() {
        binding.layoutEmail.error = null
        binding.layoutSenha.error = null
        binding.txtErro.visibility = View.GONE
    }

    private fun mostrarProgresso(carregando: Boolean) {
        binding.progressLogin.visibility = if (carregando) View.VISIBLE else View.GONE
        binding.btnEntrar.isEnabled = !carregando
        binding.btnCriarConta.isEnabled = !carregando
    }

    private fun abrirProdutos() {
        startActivity(Intent(this, ProdutosActivity::class.java))
        finish()
    }
}

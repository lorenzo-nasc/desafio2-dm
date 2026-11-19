# MinhaLoja — Kotlin + XML + Retrofit + Firebase

Aplicativo Android com login/cadastro via Firebase Authentication, catálogo da
[Fake Store API](https://fakestoreapi.com/products) consultado com Retrofit e
favoritos separados por usuário e armazenados no Cloud Firestore.

## Integrantes
- Lorenzo Norberto RA:242251
- João Rafael RA:243199
- Ahmad Malat RA: 244551

## Tecnologias
- Android Studio, Kotlin, layouts XML, ViewBinding e RecyclerView
- Retrofit 3.0.0 + Gson converter
- Firebase Authentication (e-mail/senha)
- Firebase Firestore (favoritos)

## Estrutura
- `LoginActivity` — entrada, cadastro e sessão persistente
- `ProdutosActivity` — catálogo com carregamento/erro, salvar e logout
- `FavoritosActivity` — listar, confirmar e remover favoritos
- `data/Produto.kt`, `ProdutoService.kt`, `RetrofitClient.kt` — integração API
- `adapter/` — adaptadores dos RecyclerViews
- `firestore.rules` — regras de segurança por UID

## Como rodar
1. Instale Android Studio e o SDK Android 35; use JDK 17.
2. Configure seu projeto Firebase conforme **CONFIGURACAO_FIREBASE.md**.
3. Registre app Android com applicationId **com.exemplo.minhaloja**.
4. Copie `google-services.json` para `app/google-services.json`.
5. Habilite Authentication (E-mail/senha) e crie Firestore com regras de `firestore.rules`.
6. Abra o projeto no Android Studio, sincronize Gradle e execute em emulador/dispositivo.
7. Se faltar o JAR do Gradle Wrapper, leia a seção 4 do guia de configuração.

## Comportamento do app
- Cadastro e login com validação de e-mail e senha.
- Usuário previamente autenticado pula a tela de login.
- `GET https://fakestoreapi.com/products` lista todos os produtos.
- Toque no produto salva no Firestore:

  `usuarios/{uid}/favoritos/{idProduto}`

  campos: `id`, `titulo`, `preco`, `categoria`, `salvoEm` (timestamp do servidor).
- O documento usa o ID do produto para não duplicar favoritos.
- Meus favoritos lista em ordem decrescente de data e permite remoção.
- Sair encerra sessão e volta à tela de login.

## Segurança
- O arquivo **`google-services.json` NÃO é versionado** (`.gitignore`).
- As regras `firestore.rules` bloqueiam usuários não autenticados e acesso cruzado.
- Não use regras abertas de modo de teste num projeto em produção.

## Testes
Cadastro, login, erros, listagem, favoritos por UID, remoção, logout,
sessão persistente e conta separada. Consulte CONFIGURACAO_FIREBASE.md.

## Estado de validação
Os arquivos-fonte e os layouts foram verificados estaticamente.
Não houve compilação/execução em emulador neste ambiente; faça o teste local.

package br.unipar.gp.SERVICE

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await
import kotlin.math.*

object FirebaseHelper {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun getFirestore() = firestore
    fun getAuth() = auth
    fun usuarioAtual() = auth.currentUser

    suspend fun cadastrar(email: String, senha: String, nome: String, perfil: String): Result<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, senha).await()
            val uid = result.user?.uid ?: throw Exception("Falha ao gerar UID")

            val dadosUsuario = mapOf(
                "uid" to uid,
                "nome" to nome,
                "email" to email,
                "perfil" to perfil,
                "pontos" to 0L,
                "dataCadastro" to Timestamp.now()
            )

            firestore.collection("usuarios").document(uid).set(dadosUsuario).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, senha: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, senha).await()
            val uid = result.user?.uid ?: throw Exception("UID não encontrado")
            val doc = firestore.collection("usuarios").document(uid).get().await()

            val perfil = doc.getString("perfil") ?: ""
            Result.success(perfil)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun salvarPerfil(perfil: String): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Usuário não logado")
            firestore.collection("usuarios").document(uid)
                .update("perfil", perfil)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- IMPLEMENTADO: REGISTRO DE VEÍCULO (7 Parâmetros) ---
    suspend fun registrarVeiculoColetor(
        nome: String,
        email: String,
        proprietario: String,
        cpf: String,
        placa: String,
        chassi: String,
        renavam: String
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Usuário não logado")

            val dadosVeiculo = mapOf(
                "proprietario" to proprietario,
                "cpf" to cpf,
                "placa" to placa,
                "chassi" to chassi,
                "renavam" to renavam
            )

            firestore.collection("usuarios").document(uid).update(
                "nome", nome,
                "email", email,
                "veiculo", dadosVeiculo,
                "veiculoValidado", false
            ).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrarPedidoReciclagem(
        vidro: Int, plastico: Int, metal: Int, papel: Int, endereco: String, pontosCalculados: Int
    ): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw Exception("Usuário não logado")
            val pedido = mapOf(
                "usuarioId" to user.uid,
                "endereco" to endereco,
                "status" to "DISPONIVEL",
                "coletorId" to null,
                "pontos" to pontosCalculados,
                "materiais" to mapOf(
                    "vidro" to vidro,
                    "plastico" to plastico,
                    "metal" to metal,
                    "papel" to papel
                ),
                "dataCriacao" to Timestamp.now()
            )
            firestore.collection("pedidos").add(pedido).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun atualizarPedidoReciclagem(
        pedidoId: String,
        vidro: Int, plastico: Int, metal: Int, papel: Int, endereco: String, novosPontos: Int
    ): Result<Unit> {
        return try {
            val atualizacao = mapOf(
                "endereco" to endereco,
                "pontos" to novosPontos,
                "materiais" to mapOf(
                    "vidro" to vidro,
                    "plastico" to plastico,
                    "metal" to metal,
                    "papel" to papel
                ),
                "dataUltimaEdicao" to Timestamp.now()
            )
            firestore.collection("pedidos").document(pedidoId).update(atualizacao).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun confirmarColetaEALiberarPontos(
        pedidoId: String,
        usuarioId: String,
        pontosParaAdicionar: Int
    ): Result<Unit> {
        return try {
            val batch = firestore.batch()
            val pedidoRef = firestore.collection("pedidos").document(pedidoId)
            val usuarioRef = firestore.collection("usuarios").document(usuarioId)

            batch.update(pedidoRef, "status", "CONCLUIDO")
            batch.update(pedidoRef, "dataConclusao", Timestamp.now())
            batch.update(usuarioRef, "pontos", FieldValue.increment(pontosParaAdicionar.toLong()))

            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obterDadosUsuarioLogado(): Map<String, Any>? {
        return try {
            val uid = auth.currentUser?.uid ?: return null
            val doc = firestore.collection("usuarios").document(uid).get().await()
            doc.data
        } catch (e: Exception) {
            null
        }
    }

    fun calcularDistancia(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    suspend fun trocarPerfilAtivo(novoPerfil: String): Boolean {
        val uid = usuarioAtual()?.uid ?: return false
        return try {
            getFirestore().collection("usuarios").document(uid)
                .update("perfilAtivo", novoPerfil)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun deslogar() = auth.signOut()
}
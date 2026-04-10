package br.unipar.gp.SERVICE

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp
import kotlinx.coroutines.tasks.await
import kotlin.math.*

object FirebaseHelper {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun getFirestore() = firestore
    fun getAuth() = auth // Adicionado para facilitar acesso em outras telas
    fun usuarioAtual() = auth.currentUser

    suspend fun cadastrar(email: String, senha: String): Result<Unit> {
        return try {
            auth.createUserWithEmailAndPassword(email, senha).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obterPerfilUsuarioLogado(): String? {
        val uid = auth.currentUser?.uid ?: return null
        val doc = firestore.collection("usuarios").document(uid).get().await()
        return doc.getString("perfil")
    }

    suspend fun login(email: String, senha: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, senha).await()
            val uid = result.user?.uid ?: throw Exception("UID não encontrado")
            val doc = firestore.collection("usuarios").document(uid).get().await()
            val perfil = doc.getString("perfil") ?: throw Exception("Perfil não encontrado")
            Result.success(perfil)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun salvarPerfil(perfil: String): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Usuário não autenticado")
            firestore.collection("usuarios").document(uid)
                .set(mapOf("perfil" to perfil))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrarPedidoReciclagem(
        vidro: Int, plastico: Int, metal: Int, papel: Int, endereco: String
    ): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw Exception("Usuário não logado")
            val pedido = mapOf(
                "usuarioId" to user.uid,
                "endereco" to endereco,
                "status" to "DISPONIVEL",
                "coletorId" to null,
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
        vidro: Int, plastico: Int, metal: Int, papel: Int, endereco: String
    ): Result<Unit> {
        return try {
            val atualizacao = mapOf(
                "endereco" to endereco,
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

    // --- FUNÇÃO ATUALIZADA PARA SALVAR NOME E EMAIL NA RAIZ ---
    suspend fun registrarVeiculoColetor(
        nome: String,          // Novo parâmetro
        email: String,         // Novo parâmetro
        proprietario: String,
        cpf: String,
        placa: String,
        chassi: String,
        renavam: String
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Usuário não logado")

            val dadosParaAtualizar = mapOf(
                "nome" to nome,           // Salva na raiz para o Admin ver
                "email" to email,         // Salva na raiz para o Admin ver
                "veiculoValidado" to false,
                "veiculo" to mapOf(
                    "proprietario" to proprietario, // Ajustado para bater com seu banco
                    "cpf" to cpf,
                    "placa" to placa,
                    "chassi" to chassi,
                    "renavam" to renavam,
                    "dataRegistro" to Timestamp.now()
                )
            )

            firestore.collection("usuarios").document(uid)
                .update(dadosParaAtualizar)
                .await()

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

    fun deslogar() = auth.signOut()
}
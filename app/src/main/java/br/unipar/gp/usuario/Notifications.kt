package br.unipar.gp.USUARIO

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

// 1. Modelo de Dados para a Notificação
data class NotificacaoModel(
    val titulo: String = "",
    val mensagem: String = "",
    val data: Long = 0,
    val tipo: String = "INFO" // INFO, SUCESSO, ALERTA
)

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    val corFundoEcra = Color(0xFFF5F5F5)

    // Estado para a lista de notificações real
    var listaNotificacoes by remember { mutableStateOf(listOf<NotificacaoModel>()) }
    var isLoading by remember { mutableStateOf(true) }

    // 2. Listener em Tempo Real
    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("notificacoes")
                .whereEqualTo("usuarioId", uid)
                .orderBy("data", Query.Direction.DESCENDING) // Mais recentes primeiro
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        isLoading = false
                        return@addSnapshotListener
                    }

                    val notificacoes = snapshot?.documents?.mapNotNull { doc ->
                        NotificacaoModel(
                            titulo = doc.getString("titulo") ?: "",
                            mensagem = doc.getString("mensagem") ?: "",
                            data = doc.getLong("data") ?: 0L,
                            tipo = doc.getString("tipo") ?: "INFO"
                        )
                    } ?: emptyList()

                    listaNotificacoes = notificacoes
                    isLoading = false
                }
        } else {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoEcra)
    ) {
        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(corFundoVerde)
                .padding(16.dp)
        ) {
            IconButton(onClick = onBackClick, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White)
            }

            Text(
                text = "Minhas Notificações",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            )
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = corFundoVerde)
            }
        } else if (listaNotificacoes.isEmpty()) {
            // Estado Vazio
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.NotificationsOff, null, tint = Color.LightGray, modifier = Modifier.size(80.dp))
                Spacer(Modifier.height(16.dp))
                Text("Nenhuma notificação por enquanto.", color = Color.Gray)
            }
        } else {
            // LISTA REAL
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(listaNotificacoes) { notificacao ->
                    // Define o ícone com base no tipo
                    val (icone, cor) = when (notificacao.tipo) {
                        "SUCESSO" -> Icons.Default.CheckCircle to Color(0xFF4CAF50)
                        "ALERTA" -> Icons.Default.Warning to Color(0xFFFBC02D)
                        else -> Icons.Default.Info to Color(0xFF2196F3)
                    }

                    CartaoNotificacao(
                        icone = icone,
                        corFundoIcone = cor,
                        titulo = notificacao.titulo,
                        descricao = notificacao.mensagem,
                        timestamp = notificacao.data
                    )
                }
            }
        }
    }
}

@Composable
fun CartaoNotificacao(
    icone: ImageVector,
    corFundoIcone: Color,
    titulo: String,
    descricao: String,
    timestamp: Long
) {
    // Formatação da data
    val sdf = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    val dataFormatada = if (timestamp > 0) sdf.format(Date(timestamp)) else ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(corFundoIcone.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icone, null, tint = corFundoIcone, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(titulo, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(dataFormatada, fontSize = 10.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(descricao, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
            }
        }
    }
}
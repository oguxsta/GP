package br.unipar.gp.Coletor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Pix
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferenciasScreen(onBackClick: () -> Unit) {
    val corFundo = Color(0xFF16681A)
    val corCard = Color(0xFF09360E)

    var listaResgates by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Busca os resgates do usuário logado
    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("resgates_pix")
                .whereEqualTo("uid", uid)
                // .orderBy("dataSolicitacao", com.google.firebase.firestore.Query.Direction.DESCENDING) // Ative após criar o índice no Firebase
                .addSnapshotListener { snapshot, _ ->
                    listaResgates = snapshot?.documents?.map { it.data ?: emptyMap() } ?: emptyList()
                    isLoading = false
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MINHAS TRANSFERÊNCIAS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = corCard)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(corFundo)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color.White)
            } else if (listaResgates.isEmpty()) {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.HistoryEdu, null, tint = Color.White.copy(0.3f), modifier = Modifier.size(64.dp))
                    Text("Nenhuma transferência encontrada", color = Color.White.copy(0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listaResgates) { resgate ->
                        ItemTransferencia(resgate)
                    }
                }
            }
        }
    }
}

@Composable
fun ItemTransferencia(dados: Map<String, Any>) {
    val status = dados["status"] as? String ?: "PENDENTE"
    val valor = dados["valorReais"]?.toString() ?: "0"
    val pontos = dados["pontosResgatados"]?.toString() ?: "0"
    val dataTimestamp = dados["dataSolicitacao"] as? com.google.firebase.Timestamp
    val dataFormatada = dataTimestamp?.toDate()?.let {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
    } ?: "--/--/----"

    val corStatus = when (status) {
        "CONCLUIDO", "APROVADO" -> Color(0xFF4CAF50)
        "REJEITADO" -> Color(0xFFF44336)
        else -> Color(0xFFFBC02D) // Pendente
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D4612)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Pix, null, tint = Color(0xFF00BFA5), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Resgate via PIX", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text("Data: $dataFormatada", color = Color.White.copy(0.6f), fontSize = 12.sp)
                Text("$pontos pontos convertidos", color = Color.White.copy(0.6f), fontSize = 12.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("R$ $valor,00", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Surface(
                    color = corStatus.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, corStatus)
                ) {
                    Text(
                        text = status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = corStatus,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
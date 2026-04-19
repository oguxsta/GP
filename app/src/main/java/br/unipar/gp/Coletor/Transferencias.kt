package br.unipar.gp.Coletor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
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

    // Estado para a lista de resgates
    var listaResgates by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Busca os resgates do usuário logado
    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("resgates")
                .whereEqualTo("usuarioId", uid) // Filtra pelo ID do coletor
                .addSnapshotListener { snapshot, _ ->
                    listaResgates = snapshot?.documents?.mapNotNull { it.data } ?: emptyList()
                    isLoading = false
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EXTRATO PIX", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = corCard)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(corFundo)) {
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.Yellow)
                }
            } else if (listaResgates.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nenhuma transferência encontrada.", color = Color.White.copy(0.6f))
                }
            } else {
                LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Ordena pela data mais recente antes de exibir
                    val listaOrdenada = listaResgates.sortedByDescending { it["dataSolicitacao"] as? com.google.firebase.Timestamp }

                    items(listaOrdenada) { resgate ->
                        ItemTransferencia(resgate)
                    }
                }
            }
        }
    }
}

@Composable
fun ItemTransferencia(resgate: Map<String, Any>) {
    val status = resgate["status"]?.toString() ?: "PENDENTE"
    val valor = resgate["valorReais"]?.toString() ?: "0"
    val pontos = resgate["pontosResgatados"]?.toString() ?: "0"
    val timestamp = resgate["dataSolicitacao"] as? com.google.firebase.Timestamp
    val dataFormatada = timestamp?.let {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it.toDate())
    } ?: "--/--/--"

    val corStatus = when (status) {
        "PAGO" -> Color(0xFF4CAF50)
        "RECUSADO" -> Color(0xFFE53935)
        else -> Color(0xFFFBC02D) // PENDENTE
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Resgate de Pontos", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Data: $dataFormatada", color = Color.White.copy(0.6f), fontSize = 12.sp)
                Text("$pontos GP -> R$ $valor,00", color = Color.White.copy(0.8f), fontSize = 14.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    color = corStatus.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, corStatus)
                ) {
                    Text(
                        text = status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = corStatus,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
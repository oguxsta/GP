package br.unipar.gp.Coletor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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

@Composable
fun HistoricoColetasScreen(onBackClick: () -> Unit) {
    val corFundoVerde = Color(0xFF16681A)
    val corCard = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    var listaHistorico by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("pedidos")
                .whereEqualTo("coletorId", uid)
                .whereEqualTo("status", "FINALIZADO")
                .get()
                .addOnSuccessListener { snapshot ->
                    listaHistorico = snapshot.documents.mapNotNull { it.data }
                    isLoading = false
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
    ) {
        // HEADER
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            Text(
                "Histórico de Coletas",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = corAmarela)
            }
        } else if (listaHistorico.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nenhuma coleta finalizada ainda.", color = Color.White.copy(0.7f))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(listaHistorico) { coleta ->
                    CardHistorico(coleta, corCard, corAmarela)
                }
            }
        }
    }
}

@Composable
fun CardHistorico(coleta: Map<String, Any>, corCard: Color, corAmarela: Color) {
    val pontos = coleta["pontosGanhos"] ?: 0
    val km = coleta["distanciaKm"] ?: 0.0
    val tempo = coleta["tempoTotal"] ?: "--"
    val data = (coleta["dataFinalizacao"] as? com.google.firebase.Timestamp)?.toDate()
    val dataFormatada = data?.let { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it) } ?: ""

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = corCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dataFormatada, color = Color.White.copy(0.6f), fontSize = 12.sp)
                Surface(
                    color = Color.White.copy(0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "+$pontos GP",
                        color = corAmarela,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(coleta["descricao"] as? String ?: "Coleta de Resíduos", color = Color.White, fontWeight = FontWeight.Bold)

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(0.1f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                InfoItem(Icons.Default.Route, "$km km")
                InfoItem(Icons.Default.Timer, tempo.toString())
                InfoItem(Icons.Default.LocationOn, "Finalizado")
            }
        }
    }
}

@Composable
fun InfoItem(icone: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icone, null, tint = Color(0xFF8CC63F), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(texto, color = Color.White, fontSize = 13.sp)
    }
}
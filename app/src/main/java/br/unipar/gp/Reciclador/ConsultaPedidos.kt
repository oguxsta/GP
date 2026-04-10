package br.unipar.gp.Reciclador

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper

@Composable
fun ConsultaPedidosScreen(
    onBackClick: () -> Unit,
    onEditPedido: (String) -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    var listaPedidos by remember { mutableStateOf<List<Pair<String, Map<String, Any>>>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore()
                .collection("pedidos")
                .whereEqualTo("usuarioId", uid)
                .addSnapshotListener { snapshot, _ ->
                    listaPedidos = snapshot?.documents?.map { it.id to (it.data ?: emptyMap()) } ?: emptyList()
                    carregando = false
                }
        } else {
            carregando = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(corFundoVerde).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Text(text = "Meus Pedidos", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (carregando) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (listaPedidos.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Nenhum pedido.", color = Color.White.copy(0.6f))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listaPedidos) { item ->
                    ItemPedidoCard(
                        pedido = item.second,
                        pedidoId = item.first,
                        onClick = { onEditPedido(item.first) }
                    )
                }
            }
        }
    }
}

@Composable
fun ItemPedidoCard(pedido: Map<String, Any>, pedidoId: String, onClick: () -> Unit) {
    val status = pedido["status"]?.toString()?.uppercase() ?: "PENDENTE"
    val endereco = pedido["endereco"]?.toString() ?: ""
    val materiais = pedido["materiais"] as? Map<String, Any> ?: emptyMap()

    // Cálculo dos pontos do card
    val v = (materiais["vidro"] as? Number)?.toInt() ?: 0
    val pa = (materiais["papel"] as? Number)?.toInt() ?: 0
    val pl = (materiais["plastico"] as? Number)?.toInt() ?: 0
    val m = (materiais["metal"] as? Number)?.toInt() ?: 0
    val pontosCard = (v * 20) + (pa * 40) + (pl * 60) + (m * 100)

    val podeEditar = status == "DISPONIVEL"
    val corStatus = when (status) {
        "DISPONIVEL" -> Color(0xFFFBC02D)
        "COLETANDO" -> Color(0xFF2196F3)
        "FINALIZADO" -> Color(0xFF4CAF50)
        else -> Color.Gray
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)),
        modifier = Modifier.fillMaxWidth().clickable(enabled = podeEditar) { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "ID: ${pedidoId.take(4)}", color = Color.White.copy(0.7f), fontSize = 12.sp)

                // Selo de Pontos
                Surface(
                    color = Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "⭐ $pontosCard pts",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color(0xFFFBC02D),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val resumoMateriais: String = materiais.filter { (it.value as? Number)?.toLong() ?: 0L > 0 }
                .map { "${it.key.replaceFirstChar { c -> c.uppercase() }}: ${it.value}" }
                .joinToString(", ")

            Text(
                text = if (resumoMateriais.isNotEmpty()) resumoMateriais else "Sem materiais",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(text = "📍 $endereco", color = Color.White.copy(0.6f), fontSize = 13.sp)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                if (podeEditar) {
                    Text(text = "Toque para editar", color = Color(0xFFFBC02D), fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                }
                Surface(color = corStatus, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
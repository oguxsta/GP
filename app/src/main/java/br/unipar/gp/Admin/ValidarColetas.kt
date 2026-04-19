package br.unipar.gp.Admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import com.google.firebase.firestore.FieldValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValidarColetasAdminScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val corFundo = Color(0xFF16681A)
    val corCard = Color(0xFF09360E)

    var listaPedidos by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("pedidos")
            .whereEqualTo("status", "FINALIZADO")
            .addSnapshotListener { snapshot, _ ->
                listaPedidos = snapshot?.documents?.mapNotNull { doc ->
                    val map = doc.data?.toMutableMap() ?: mutableMapOf()
                    map["id"] = doc.id
                    map
                } ?: emptyList()
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("VALIDAR COLETAS", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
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
            } else if (listaPedidos.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nenhuma coleta pendente para validação.", color = Color.White.copy(0.6f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listaPedidos) { pedido ->
                        CardPedidoAdmin(pedido) { aprovado ->
                            processarValidacao(pedido, aprovado, context)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardPedidoAdmin(pedido: Map<String, Any>, onAction: (Boolean) -> Unit) {
    val materiaisMap = pedido["materiais"] as? Map<String, Long>
    val resumoMateriais = materiaisMap?.filter { it.value > 0 }
        ?.map { "${it.key.replaceFirstChar { c -> c.uppercase() }}: ${it.value}" }
        ?.joinToString(", ") ?: "Nenhum material detectado"

    val ptsReciclador = pedido["pontos"]?.toString()?.toDoubleOrNull()?.toInt() ?: 0
    val ptsColetor = pedido["pontosGanhos"]?.toString()?.toDoubleOrNull()?.toInt() ?: (ptsReciclador / 2)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = "Materiais: $resumoMateriais", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = "Endereço: ${pedido["endereco"] ?: "N/A"}", color = Color.White.copy(0.7f), fontSize = 13.sp)

            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color.White.copy(0.1f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("RECICLADOR", color = Color.White.copy(0.5f), fontSize = 10.sp)
                    Text("$ptsReciclador GP", color = Color(0xFFFBC02D), fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("COLETOR", color = Color.White.copy(0.5f), fontSize = 10.sp)
                    Text("$ptsColetor GP", color = Color(0xFF8CC63F), fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { onAction(false) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red), border = BorderStroke(1.dp, Color.Red)) {
                    Icon(Icons.Default.Close, null)
                    Text(" Reprovar")
                }
                Button(onClick = { onAction(true) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                    Icon(Icons.Default.Check, null)
                    Text(" Aprovar")
                }
            }
        }
    }
}

fun processarValidacao(pedido: Map<String, Any>, aprovado: Boolean, context: android.content.Context) {
    val db = FirebaseHelper.getFirestore()
    val pedidoId = pedido["id"] as String
    val recicladorId = pedido["usuarioId"] as? String
    val coletorId = pedido["coletorId"] as? String

    val pontosReciclador = pedido["pontos"]?.toString()?.toDoubleOrNull()?.toLong() ?: 0L
    val pontosColetor = pedido["pontosGanhos"]?.toString()?.toDoubleOrNull()?.toLong() ?: (pontosReciclador / 2)

    if (aprovado) {
        val batch = db.batch()
        val pedidoRef = db.collection("pedidos").document(pedidoId)
        batch.update(pedidoRef, "status", "VALIDADO")

        if (recicladorId != null) {
            val recRef = db.collection("usuarios").document(recicladorId)
            batch.update(recRef, "pontos", FieldValue.increment(pontosReciclador))

            // NOTIFICAÇÃO RECICLADOR
            val notifRec = mapOf(
                "usuarioId" to recicladorId,
                "titulo" to "Pontos Recebidos! ♻️",
                "mensagem" to "Sua reciclagem foi validada. Você recebeu $pontosReciclador GP!",
                "data" to System.currentTimeMillis(),
                "tipo" to "SUCESSO"
            )
            db.collection("notificacoes").add(notifRec)
        }

        if (coletorId != null) {
            val colRef = db.collection("usuarios").document(coletorId)
            batch.update(colRef, "pontos", FieldValue.increment(pontosColetor))

            // NOTIFICAÇÃO COLETOR
            val notifCol = mapOf(
                "usuarioId" to coletorId,
                "titulo" to "Coleta Aprovada! 🚛",
                "mensagem" to "Sua viagem foi validada pelo Admin. +$pontosColetor GP na carteira.",
                "data" to System.currentTimeMillis(),
                "tipo" to "SUCESSO"
            )
            db.collection("notificacoes").add(notifCol)
        }

        batch.commit().addOnSuccessListener {
            Toast.makeText(context, "Sucesso! Saldo atualizado para ambos.", Toast.LENGTH_SHORT).show()
        }
    } else {
        // REPROVAÇÃO
        db.collection("pedidos").document(pedidoId)
            .update("status", "DISPONIVEL", "coletorId", null, "pontosGanhos", null)
            .addOnSuccessListener {
                // AVISA O COLETOR QUE DEU RUIM
                if (coletorId != null) {
                    val notifErro = mapOf(
                        "usuarioId" to coletorId,
                        "titulo" to "Coleta Recusada ❌",
                        "mensagem" to "O Admin não validou sua última coleta. O pedido retornou ao mapa.",
                        "data" to System.currentTimeMillis(),
                        "tipo" to "ALERTA"
                    )
                    db.collection("notificacoes").add(notifErro)
                }
                Toast.makeText(context, "Pedido devolvido ao mapa.", Toast.LENGTH_SHORT).show()
            }
    }
}
package br.unipar.gp.Admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import br.unipar.gp.SERVICE.FirebaseHelper
import com.google.firebase.firestore.FieldValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValidarColetasAdminScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val corFundoVerde = Color(0xFF116415)
    val corCardEscuro = Color(0xFF09360E)

    var listaColetas by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Estados do Modal
    var showActionModal by remember { mutableStateOf(false) }
    var coletaSelecionada by remember { mutableStateOf<Map<String, Any>?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("pedidos")
            .whereEqualTo("status", "FINALIZADO")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                listaColetas = snapshot?.documents?.map {
                    it.data?.plus("id" to it.id) ?: emptyMap()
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = corCardEscuro)
            )
        }
    ) { paddingValues ->
        // O Box principal com a cor de fundo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(corFundoVerde)
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color.White)
            } else if (listaColetas.isEmpty()) {
                Text("Nenhuma coleta pendente", color = Color.White.copy(0.6f), modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listaColetas, key = { it["id"].toString() }) { coleta ->
                        // Componente de Card Reescrito para máxima sensibilidade
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .zIndex(1f), // Garante que o card esteja "acima" do fundo
                            shape = RoundedCornerShape(12.dp),
                            color = corCardEscuro,
                            tonalElevation = 4.dp,
                            shadowElevation = 8.dp,
                            onClick = {
                                // Forçamos a atualização do estado antes de abrir o modal
                                coletaSelecionada = coleta
                                showActionModal = true
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("PEDIDO: #${coleta["id"].toString().takeLast(6)}", color = Color.White.copy(0.5f), fontSize = 10.sp)
                                    Text("${coleta["pontosGanhos"] ?: 0} PONTOS", color = Color(0xFF8CC63F), fontSize = 20.sp, fontWeight = FontWeight.Black)
                                    Text("${coleta["endereco"] ?: "Toledo/PR"}", color = Color.LightGray, fontSize = 12.sp, maxLines = 1)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG (Movido para fora do Scaffold para evitar conflito de UI) ---
    if (showActionModal && coletaSelecionada != null) {
        Dialog(onDismissRequest = { if (!isProcessing) showActionModal = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEEEEEE))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF1B5E20), modifier = Modifier.size(50.dp))

                    Spacer(Modifier.height(16.dp))

                    Text("VALIDAR PONTUAÇÃO", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Deseja creditar ${coletaSelecionada!!["pontosGanhos"]} pontos para este coletor?",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = Color.DarkGray
                    )

                    Spacer(Modifier.height(24.dp))

                    if (isProcessing) {
                        CircularProgressIndicator(color = corFundoVerde)
                    } else {
                        Button(
                            onClick = {
                                val pId = coletaSelecionada!!["id"].toString()
                                val cId = coletaSelecionada!!["coletorId"]?.toString()
                                val pts = (coletaSelecionada!!["pontosGanhos"] as? Number)?.toInt() ?: 0

                                if (!cId.isNullOrEmpty()) {
                                    isProcessing = true
                                    processarValidacao(pId, cId, pts, context) {
                                        isProcessing = false
                                        showActionModal = false
                                        coletaSelecionada = null
                                    }
                                } else {
                                    Toast.makeText(context, "Erro: Sem ID do coletor", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("PONTUAR AGORA", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                            onClick = {
                                isProcessing = true
                                rejeitarColeta(coletaSelecionada!!["id"].toString(), context) {
                                    isProcessing = false
                                    showActionModal = false
                                    coletaSelecionada = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("RECUSAR", color = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

private fun processarValidacao(pedidoId: String, coletorUid: String, pontos: Int, context: android.content.Context, onComplete: () -> Unit) {
    val db = FirebaseHelper.getFirestore()
    db.collection("pedidos").document(pedidoId).update("status", "CONCLUIDO")
        .addOnSuccessListener {
            db.collection("usuarios").document(coletorUid).update("pontos", FieldValue.increment(pontos.toLong()))
                .addOnSuccessListener {
                    Toast.makeText(context, "Sucesso!", Toast.LENGTH_SHORT).show()
                    onComplete()
                }
        }
}

private fun rejeitarColeta(pedidoId: String, context: android.content.Context, onComplete: () -> Unit) {
    FirebaseHelper.getFirestore().collection("pedidos").document(pedidoId)
        .update("status", "DISPONIVEL", "coletorId", null)
        .addOnSuccessListener {
            Toast.makeText(context, "Rejeitado", Toast.LENGTH_SHORT).show()
            onComplete()
        }
}
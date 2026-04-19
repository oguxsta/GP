package br.unipar.gp.Coletor

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.launch

data class PedidoColeta(
    val id: String = "",
    val endereco: String = "",
    val materiais: Map<String, Int> = emptyMap(),
    val usuarioId: String = "" // Adicionado para sabermos quem notificar
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaColetasScreen(
    onBackClick: () -> Unit,
    onColetaAceita: (String) -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)
    val context = LocalContext.current

    val scope = rememberCoroutineScope()
    var listaPedidos by remember { mutableStateOf<List<PedidoColeta>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var processandoId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("pedidos")
            .whereEqualTo("status", "DISPONIVEL")
            .addSnapshotListener { snapshot, _ ->
                val pedidos = snapshot?.documents?.mapNotNull { doc ->
                    val materiaisRaw = doc.get("materiais") as? Map<String, Any>
                    val materiaisMap: Map<String, Int> = materiaisRaw?.mapValues {
                        it.value.toString().toIntOrNull() ?: 0
                    } ?: emptyMap()

                    PedidoColeta(
                        id = doc.id,
                        endereco = doc.getString("endereco") ?: "Sem endereço",
                        materiais = materiaisMap,
                        usuarioId = doc.getString("usuarioId") ?: "" // Pegamos o ID do dono
                    )
                } ?: emptyList()

                listaPedidos = pedidos
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Coletas Disponíveis", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = corCardEscuro)
            )
        },
        containerColor = corFundoVerde
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = corAmarela)
                }
            } else if (listaPedidos.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nenhuma coleta encontrada.", color = Color.White.copy(0.7f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(listaPedidos) { pedido ->
                        CardColeta(
                            pedido = pedido,
                            corFundo = corCardEscuro,
                            corDestaque = corAmarela,
                            isAcepting = processandoId == pedido.id,
                            onAceitarClick = {
                                if (processandoId == null) {
                                    processandoId = pedido.id
                                    scope.launch {
                                        val uid = FirebaseHelper.usuarioAtual()?.uid
                                        if (uid != null) {
                                            val db = FirebaseHelper.getFirestore()

                                            // 1. Atualiza o status do pedido
                                            db.collection("pedidos")
                                                .document(pedido.id)
                                                .update(mapOf(
                                                    "status" to "EM_ANDAMENTO",
                                                    "coletorId" to uid,
                                                    "dataInicio" to com.google.firebase.Timestamp.now()
                                                ))
                                                .addOnSuccessListener {
                                                    // 2. ENVIAR NOTIFICAÇÃO AO RECICLADOR
                                                    if (pedido.usuarioId.isNotEmpty()) {
                                                        val notificacao = mapOf(
                                                            "usuarioId" to pedido.usuarioId,
                                                            "titulo" to "Coletor a caminho! 🚛",
                                                            "mensagem" to "Boas notícias! Um coletor aceitou seu pedido e já está se deslocando.",
                                                            "data" to System.currentTimeMillis(),
                                                            "tipo" to "INFO"
                                                        )
                                                        db.collection("notificacoes").add(notificacao)
                                                    }

                                                    processandoId = null
                                                    onColetaAceita(pedido.id)
                                                }
                                                .addOnFailureListener {
                                                    processandoId = null
                                                    Toast.makeText(context, "Erro ao aceitar pedido.", Toast.LENGTH_SHORT).show()
                                                }
                                        } else {
                                            processandoId = null
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CardColeta(
    pedido: PedidoColeta,
    corFundo: Color,
    corDestaque: Color,
    isAcepting: Boolean,
    onAceitarClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = corFundo)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = corDestaque)
                Spacer(Modifier.width(8.dp))
                Text(pedido.endereco, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(12.dp))
            Text("Itens para coleta:", color = Color.White.copy(0.6f), fontSize = 12.sp)

            pedido.materiais.entries.forEach { entry ->
                if (entry.value > 0) {
                    Text(
                        text = "• ${entry.value} ${entry.key}",
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onAceitarClick,
                enabled = !isAcepting,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = corDestaque,
                    disabledContainerColor = corDestaque.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isAcepting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.PlayArrow, null, tint = Color.Black)
                    Spacer(Modifier.width(8.dp))
                    Text("ACEITAR E SELECIONAR DESTINO", color = Color.Black, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
package br.unipar.gp.Admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AprovarResgateScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val corFundo = Color(0xFF16681A)
    val corCard = Color(0xFF09360E)

    var listaResgates by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("resgates")
            .whereEqualTo("status", "PENDENTE")
            .addSnapshotListener { snapshot, _ ->
                listaResgates = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = doc.id
                    data
                } ?: emptyList()
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("APROVAR RESGATES PIX", color = Color.White, fontWeight = FontWeight.Bold) },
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
                    Text("Nenhum resgate pendente.", color = Color.White.copy(0.6f))
                }
            } else {
                LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listaResgates) { resgate ->
                        CardResgateAdmin(resgate)
                    }
                }
            }
        }
    }
}

@Composable
fun CardResgateAdmin(resgate: Map<String, Any>) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val db = FirebaseHelper.getFirestore()

    val docId = resgate["id"] as String
    val chavePix = resgate["chavePix"]?.toString() ?: ""
    val valor = resgate["valorReais"]?.toString() ?: "0"
    val usuarioId = resgate["usuarioId"]?.toString() ?: ""

    var nomeUsuario by remember { mutableStateOf("Carregando...") }

    LaunchedEffect(usuarioId) {
        db.collection("usuarios").document(usuarioId).get()
            .addOnSuccessListener { nomeUsuario = it.getString("nome") ?: "Usuário Desconhecido" }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Solicitante: $nomeUsuario", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Valor: R$ $valor,00", color = Color(0xFFFBC02D), fontSize = 18.sp, fontWeight = FontWeight.Black)

            Spacer(Modifier.height(8.dp))

            Surface(
                color = Color.White.copy(0.1f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("PIX: $chavePix", color = Color.White.copy(0.8f), fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        clipboardManager.setText(AnnotatedString(chavePix))
                        Toast.makeText(context, "Chave copiada!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ContentCopy, null, tint = Color.Yellow, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Button(
                onClick = {
                    db.collection("resgates").document(docId)
                        .update("status", "PAGO")
                        .addOnSuccessListener {
                            // --- ENVIO DA NOTIFICAÇÃO ---
                            if (usuarioId.isNotEmpty()) {
                                val notifPagamento = mapOf(
                                    "usuarioId" to usuarioId,
                                    "titulo" to "PIX Enviado! 💸",
                                    "mensagem" to "Seu resgate de R$ $valor,00 foi pago com sucesso. Confira sua conta!",
                                    "data" to System.currentTimeMillis(),
                                    "tipo" to "SUCESSO"
                                )
                                db.collection("notificacoes").add(notifPagamento)
                            }

                            Toast.makeText(context, "Resgate marcado como PAGO!", Toast.LENGTH_SHORT).show()
                        }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Check, null)
                Text(" Confirmar Pagamento")
            }
        }
    }
}
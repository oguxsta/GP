package br.unipar.gp.Admin

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AprovarResgateScreen(onBackClick: () -> Unit) {
    val corFundo = Color(0xFF116415)
    val context = LocalContext.current

    // Lista de resgates pendentes
    var resgates by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Monitorar resgates pendentes no Firestore
    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("resgates_pix")
            .whereEqualTo("status", "PENDENTE")
            .addSnapshotListener { snapshot, _ ->
                resgates = snapshot?.documents?.map { it.data?.plus("id" to it.id) ?: emptyMap() } ?: emptyList()
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("APROVAR RESGATES", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF09360E))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(corFundo)
                .padding(16.dp)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (resgates.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nenhum resgate pendente!", color = Color.White.copy(alpha = 0.6f))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(resgates) { resgate ->
                        CardResgateAdmin(
                            resgate = resgate,
                            onAprovar = { id -> atualizarStatusResgate(id, "CONCLUÍDO", context) },
                            onRejeitar = { id -> atualizarStatusResgate(id, "REJEITADO", context) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CardResgateAdmin(
    resgate: Map<String, Any>,
    onAprovar: (String) -> Unit,
    onRejeitar: (String) -> Unit
) {
    val id = resgate["id"].toString()
    val nome = resgate["nomeColetor"]?.toString() ?: "Coletor Desconhecido"
    val valor = resgate["valorResgate"]?.toString() ?: "0.00"
    val chavePix = resgate["chavePix"]?.toString() ?: "N/A"
    val dataTs = resgate["dataSolicitacao"] as? Timestamp
    val dataFormatada = dataTs?.toDate()?.let {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
    } ?: ""

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountCircle, null, tint = Color(0xFF8CC63F), modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(nome, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(dataFormatada, color = Color.White.copy(0.6f), fontSize = 12.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("R$ $valor", color = Color(0xFFFBC02D), fontWeight = FontWeight.Black, fontSize = 18.sp)
            }

            Divider(Modifier.padding(vertical = 12.dp), color = Color.White.copy(0.1f))

            Text("CHAVE PIX:", color = Color.White.copy(0.6f), fontSize = 10.sp)
            Text(chavePix, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)

            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onRejeitar(id) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("REJEITAR", fontSize = 12.sp)
                }

                Button(
                    onClick = { onAprovar(id) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("APROVAR", fontSize = 12.sp)
                }
            }
        }
    }
}

private fun atualizarStatusResgate(id: String, novoStatus: String, context: android.content.Context) {
    FirebaseHelper.getFirestore().collection("resgates_pix")
        .document(id)
        .update("status", novoStatus)
        .addOnSuccessListener {
            val msg = if (novoStatus == "CONCLUÍDO") "Resgate aprovado!" else "Resgate rejeitado."
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener {
            Toast.makeText(context, "Erro ao atualizar status.", Toast.LENGTH_SHORT).show()
        }
}
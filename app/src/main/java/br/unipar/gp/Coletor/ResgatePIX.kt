package br.unipar.gp.Coletor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import com.google.firebase.firestore.FieldValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResgatePixScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val corFundo = Color(0xFF16681A)
    val corAmarela = Color(0xFFFBC02D)
    val corCinzaBotao = Color(0xFFB0BEC5)

    var pontosDisponiveis by remember { mutableIntStateOf(0) }
    var pontosAResgatar by remember { mutableStateOf("") }
    var chavePix by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // Busca o saldo real e atualizado do usuário
    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("usuarios").document(uid)
                .addSnapshotListener { doc, _ ->
                    pontosDisponiveis = doc?.getLong("pontos")?.toInt() ?: 0
                }
        }
    }

    val ptsInt = pontosAResgatar.toIntOrNull() ?: 0
    // Lógica: 25 pontos = 5 Reais
    val valorReais = (ptsInt / 25) * 5

    Column(
        modifier = Modifier.fillMaxSize().background(corFundo).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth()) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White)
            }
        }

        Text("PONTOS DISPONÍVEIS", color = Color.White, fontWeight = FontWeight.Bold)

        Surface(
            modifier = Modifier.padding(vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            color = corCinzaBotao
        ) {
            Text(
                text = pontosDisponiveis.toString(),
                modifier = Modifier.padding(horizontal = 40.dp, vertical = 4.dp),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(16.dp))

        TextField(
            value = pontosAResgatar,
            onValueChange = { pontosAResgatar = it },
            placeholder = { Text("PONTOS A RESGATAR") },
            modifier = Modifier.fillMaxWidth(0.8f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(25.dp),
            colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
        )

        if (valorReais > 0) {
            Text(
                text = "Você receberá: R$ $valorReais,00",
                color = corAmarela,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }

        TextField(
            value = chavePix,
            onValueChange = { chavePix = it },
            placeholder = { Text("CHAVE PIX") },
            modifier = Modifier.fillMaxWidth(0.8f).padding(top = 16.dp),
            shape = RoundedCornerShape(25.dp),
            colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val pts = pontosAResgatar.toIntOrNull() ?: 0
                if (pts < 25) {
                    Toast.makeText(context, "O resgate mínimo é de 25 pontos", Toast.LENGTH_SHORT).show()
                } else if (pts > pontosDisponiveis) {
                    Toast.makeText(context, "Saldo insuficiente", Toast.LENGTH_SHORT).show()
                } else if (chavePix.isEmpty()) {
                    Toast.makeText(context, "Informe a chave PIX para o recebimento", Toast.LENGTH_SHORT).show()
                } else {
                    isLoading = true
                    enviarSolicitacaoResgate(pts, valorReais, chavePix, context) {
                        isLoading = false
                        onBackClick()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(30.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("SOLICITAR RESGATE", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

fun enviarSolicitacaoResgate(pontos: Int, valor: Int, chave: String, context: android.content.Context, onSuccess: () -> Unit) {
    val uid = FirebaseHelper.usuarioAtual()?.uid ?: return
    val db = FirebaseHelper.getFirestore()

    // 1. Criamos um documento único para o resgate
    val solicitacao = mapOf(
        "usuarioId" to uid,
        "pontosResgatados" to pontos,
        "valorReais" to valor,
        "chavePix" to chave,
        "status" to "PENDENTE", // Admin filtra por este status
        "dataSolicitacao" to com.google.firebase.Timestamp.now(),
        "tipoUsuario" to "coletor"
    )

    // Adiciona na coleção "resgates" que o Admin monitora
    db.collection("resgates").add(solicitacao)
        .addOnSuccessListener {
            // 2. Subtrai os pontos do saldo do usuário imediatamente
            db.collection("usuarios").document(uid)
                .update("pontos", FieldValue.increment(-pontos.toLong()))
                .addOnSuccessListener {
                    Toast.makeText(context, "Solicitação de R$ $valor,00 enviada ao Admin!", Toast.LENGTH_LONG).show()
                    onSuccess()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Erro ao atualizar saldo.", Toast.LENGTH_SHORT).show()
                }
        }
        .addOnFailureListener {
            Toast.makeText(context, "Erro ao enviar solicitação.", Toast.LENGTH_SHORT).show()
        }
}
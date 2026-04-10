package br.unipar.gp.Coletor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper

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

    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("usuarios").document(uid)
                .addSnapshotListener { doc, _ ->
                    pontosDisponiveis = doc?.getLong("pontos")?.toInt() ?: 0
                }
        }
    }

    val valorReais = (pontosAResgatar.toIntOrNull() ?: 0) / 25 * 5

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundo)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // HEADER
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }

        Text("PONTOS DISPONÍVEL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)

        Surface(
            modifier = Modifier.padding(vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            color = corCinzaBotao
        ) {
            Text(
                text = pontosDisponiveis.toString(),
                modifier = Modifier.padding(horizontal = 40.dp, vertical = 4.dp),
                fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.Black
            )
        }

        Text("HISTÓRICO DE RESGATE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 16.dp))
        Text("TABELA DE RESGATE\nA CADA 25 PONTOS 5 REAIS", color = Color.White, fontSize = 12.sp, textAlign = TextAlign.Center)

        Spacer(Modifier.height(16.dp))

        // INPUT PONTOS
        Text("PONTOS A RESGATAR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

        TextField(
            value = pontosAResgatar,
            onValueChange = { pontosAResgatar = it },
            modifier = Modifier.fillMaxWidth(0.8f).padding(vertical = 8.dp),
            // CORREÇÃO AQUI: Passando os parâmetros nomeados corretamente
            colors = TextFieldDefaults.colors(
                focusedContainerColor = corCinzaBotao,
                unfocusedContainerColor = corCinzaBotao,
                disabledContainerColor = corCinzaBotao,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            shape = RoundedCornerShape(25.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        )

        if (valorReais > 0) {
            Text("Você receberá: R$ ${valorReais},00", color = corAmarela, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // INPUT CHAVE PIX
        Text("FORMAS DE PAGAMENTO", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        TextField(
            value = chavePix,
            onValueChange = { chavePix = it },
            modifier = Modifier.fillMaxWidth(0.8f).padding(vertical = 8.dp),
            // CORREÇÃO AQUI: Igual ao campo de cima
            colors = TextFieldDefaults.colors(
                focusedContainerColor = corCinzaBotao,
                unfocusedContainerColor = corCinzaBotao,
                disabledContainerColor = corCinzaBotao,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            shape = RoundedCornerShape(25.dp),
            placeholder = { Text("CHAVE PIX", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        )

        // LOGO PIX
        Surface(
            modifier = Modifier.size(120.dp).padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFB2DFDB)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.PlayArrow, "Pix", tint = Color(0xFF00BFA5), modifier = Modifier.size(60.dp))
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // BOTÃO RESGATAR
        Button(
            onClick = {
                val pts = pontosAResgatar.toIntOrNull() ?: 0
                if (pts < 25) {
                    Toast.makeText(context, "Mínimo 25 pontos", Toast.LENGTH_SHORT).show()
                } else if (pts > pontosDisponiveis) {
                    Toast.makeText(context, "Saldo insuficiente", Toast.LENGTH_SHORT).show()
                } else if (chavePix.isEmpty()) {
                    Toast.makeText(context, "Informe a chave PIX", Toast.LENGTH_SHORT).show()
                } else {
                    isLoading = true
                    enviarSolicitacaoResgate(pts, valorReais, chavePix, context) {
                        isLoading = false
                        onBackClick()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(listOf(Color(0xFF8BC34A), Color(0xFF1B5E20))),
                        shape = RoundedCornerShape(30.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White)
                else Text("RESGATAR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
    }
}

fun enviarSolicitacaoResgate(pontos: Int, valor: Int, chave: String, context: android.content.Context, onSuccess: () -> Unit) {
    val uid = FirebaseHelper.usuarioAtual()?.uid ?: return
    val db = FirebaseHelper.getFirestore()

    val solicitacao = mapOf(
        "uid" to uid,
        "pontosResgatados" to pontos,
        "valorReais" to valor,
        "chavePix" to chave,
        "status" to "PENDENTE",
        "dataSolicitacao" to com.google.firebase.Timestamp.now()
    )

    db.collection("resgates_pix").add(solicitacao)
        .addOnSuccessListener {
            db.collection("usuarios").document(uid)
                .update("pontos", com.google.firebase.firestore.FieldValue.increment(-pontos.toLong()))
                .addOnSuccessListener {
                    Toast.makeText(context, "Sucesso! Aguarde aprovação.", Toast.LENGTH_LONG).show()
                    onSuccess()
                }
        }
}
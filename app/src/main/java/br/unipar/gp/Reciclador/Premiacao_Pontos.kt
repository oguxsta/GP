package br.unipar.gp.Reciclador

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// --- MODELOS DE DADOS ---
data class Premio(val id: Int, val parceiro: String, val desconto: String, val custoPontos: Int, val sigla: String)

// --- 1. TELA DE INTRODUÇÃO (Puxando dados Reais) ---
@Composable
fun RewardsIntroScreen(onBackClick: () -> Unit, onVerDescontosClick: () -> Unit) {
    val corFundoVerde = Color(0xFF1B8721)
    val corCardEscuro = Color(0xFF0D4A10)

    var totalPedidos by remember { mutableStateOf(0) }

    // Busca total de reciclagens no Firebase
    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            val snapshot = FirebaseHelper.getFirestore().collection("pedidos")
                .whereEqualTo("usuarioId", uid)
                .get().await()
            totalPedidos = snapshot.size()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(corFundoVerde)) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick, modifier = Modifier.background(Color.White, CircleShape).size(40.dp)) {
                    Icon(Icons.Default.ArrowBack, null, tint = corFundoVerde)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text("Como funciona\nnosso sistema?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text("Troque seus pontos por benefícios reais em nossos parceiros!", color = Color.White, textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(48.dp))

            Box(modifier = Modifier.fillMaxWidth().background(corCardEscuro, RoundedCornerShape(24.dp)).padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total de\nreciclagens", color = Color.White, fontSize = 22.sp, textAlign = TextAlign.Center)
                    Text(text = "$totalPedidos", color = Color(0xFFFBC02D), fontSize = 72.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(onClick = onVerDescontosClick, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(corCardEscuro), shape = RoundedCornerShape(24.dp)) {
                Text("Ver descontos disponíveis", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- 2. TELA MARKETPLACE (Com Débito de Pontos) ---
@Composable
fun RewardsMarketplaceScreen(onBackClick: () -> Unit, onResgateSucesso: (String) -> Unit) {
    val corFundoVerde = Color(0xFF1B8721)
    val corCardEscuro = Color(0xFF0D4A10)
    val scope = rememberCoroutineScope()

    var saldoAtual by remember { mutableStateOf(0) }
    var premioSelecionado by remember { mutableStateOf<Premio?>(null) }
    var mostrarModalConfirmacao by remember { mutableStateOf(false) }
    var mostrarModalErro by remember { mutableStateOf(false) }

    val listaPremios = listOf(
        Premio(1, "Posto Shell", "05% de desconto", 500, "SHL"),
        Premio(2, "Posto Idaza", "10% de desconto", 800, "IDZ"),
        Premio(3, "Max Atacadista", "R$ 20,00 Vale", 1200, "MAX"),
        Premio(4, "Mercado Schoor", "15% de desconto", 1000, "SCR"),
        Premio(5, "Mercado Stock", "05% de desconto", 400, "STK")
    )

    // Puxa o saldo real do usuário
    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("usuarios").document(uid)
                .addSnapshotListener { doc, _ ->
                    saldoAtual = (doc?.get("pontos") as? Number)?.toInt() ?: 0
                }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(corFundoVerde)) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(24.dp))

            // Card de Saldo
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(corCardEscuro)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Stars, null, tint = Color(0xFFFBC02D))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("MEU SALDO: $saldoAtual PONTOS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listaPremios) { premio ->
                    PremioCard(premio) {
                        premioSelecionado = premio
                        if (saldoAtual >= premio.custoPontos) mostrarModalConfirmacao = true
                        else mostrarModalErro = true
                    }
                }
            }

            Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), colors = ButtonDefaults.buttonColors(corCardEscuro)) {
                Text("Voltar ao Painel")
            }
        }

        if (mostrarModalErro) ErrorModal { mostrarModalErro = false }

        if (mostrarModalConfirmacao && premioSelecionado != null) {
            ConfirmModal(
                onDismiss = { mostrarModalConfirmacao = false },
                onConfirm = {
                    scope.launch {
                        val uid = FirebaseHelper.usuarioAtual()?.uid
                        if (uid != null) {
                            // DÉBITO NO FIREBASE
                            val novoSaldo = saldoAtual - premioSelecionado!!.custoPontos
                            FirebaseHelper.getFirestore().collection("usuarios").document(uid)
                                .update("pontos", novoSaldo).await()

                            // GERA SEQUENCIA ALEATORIA (Ex: SHL-8374-GP)
                            val voucher = "${premioSelecionado!!.sigla}-${(1000..9999).random()}-GP"
                            mostrarModalConfirmacao = false
                            onResgateSucesso(voucher)
                        }
                    }
                }
            )
        }
    }
}

// --- 3. TELA DE VOUCHER COM QR CODE ---
@Composable
fun VoucherScreen(codigoGerado: String, onReturnHomeClick: () -> Unit) {
    val corFundoVerde = Color(0xFF1B8721)
    val corCardEscuro = Color(0xFF0D4A10)

    Box(modifier = Modifier.fillMaxSize().background(corFundoVerde).padding(24.dp)) {
        Column(
            modifier = Modifier.fillMaxSize().background(corCardEscuro, RoundedCornerShape(28.dp)).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("VOUCHER GERADO!", color = Color(0xFFFBC02D), fontSize = 22.sp, fontWeight = FontWeight.Black)

            Spacer(modifier = Modifier.height(24.dp))

            // Simulação de QR Code
            Surface(modifier = Modifier.size(220.dp), color = Color.White, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.QrCode2, null, modifier = Modifier.padding(16.dp).fillMaxSize(), tint = Color.Black)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Código Aleatório
            Surface(color = Color.White.copy(0.1f), shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = codigoGerado,
                    modifier = Modifier.padding(16.dp),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Apresente este código no\nestabelecimento parceiro.", color = Color.White.copy(0.7f), textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(40.dp))

            Button(onClick = onReturnHomeClick, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(corFundoVerde)) {
                Text("CONCLUIR", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- COMPONENTES AUXILIARES ---

@Composable
fun PremioCard(premio: Premio, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.1f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(50.dp), shape = CircleShape, color = Color.White) {
                Icon(Icons.Default.Storefront, null, tint = Color.Gray, modifier = Modifier.padding(12.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(premio.parceiro, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(premio.desconto, color = Color.White.copy(0.7f), fontSize = 13.sp)
                Text("${premio.custoPontos} pts", color = Color(0xFFFBC02D), fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun ErrorModal(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(Color(0xFFFFF1F0))) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.ErrorOutline, null, tint = Color.Red, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("SALDO INSUFICIENTE", fontWeight = FontWeight.Bold, color = Color.Black)
                Text("Você precisa de mais pontos para este benefício.", textAlign = TextAlign.Center, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(Color.Red)) { Text("Fechar") }
            }
        }
    }
}

@Composable
fun ConfirmModal(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(Color.White)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CONFIRMAR RESGATE?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Os pontos serão debitados agora.", color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                    TextButton(onClick = onDismiss) { Text("CANCELAR", color = Color.Gray) }
                    Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(Color(0xFF1B8721))) { Text("RESGATAR") }
                }
            }
        }
    }
}
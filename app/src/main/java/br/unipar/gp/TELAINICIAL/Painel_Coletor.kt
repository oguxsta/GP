package br.unipar.gp.TELAINICIAL

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper

@Composable
fun PainelColetorScreen(
    onBackClick: () -> Unit,
    onPedidosClick: () -> Unit,
    onHistoricoClick: () -> Unit,
    onResgateClick: () -> Unit,
    onUsuarioClick: () -> Unit,
    onDescarteClick: () -> Unit,
    onMeuVeiculoClick: () -> Unit,
    onTransferenciasClick: () -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    // ESTADOS PARA TEMPO REAL
    var coletasDisponiveisCount by remember { mutableIntStateOf(0) }
    var coletasFinalizadasCount by remember { mutableIntStateOf(0) }
    var saldoPontos by remember { mutableIntStateOf(0) }

    // ESTADOS DE VALIDAÇÃO DO VEÍCULO
    var veiculoValidado by remember { mutableStateOf(false) }
    var temVeiculoCadastrado by remember { mutableStateOf(false) }

    // 1. Monitora dados do Usuário (Veículo e Saldo)
    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("usuarios").document(uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        veiculoValidado = snapshot.getBoolean("veiculoValidado") ?: false
                        temVeiculoCadastrado = snapshot.contains("veiculo")
                        saldoPontos = snapshot.getLong("pontos")?.toInt() ?: 0
                    }
                }
        }
    }

    // 2. Escuta coletas DISPONÍVEIS no radar
    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("pedidos")
            .whereEqualTo("status", "DISPONIVEL")
            .addSnapshotListener { snapshot, _ ->
                coletasDisponiveisCount = snapshot?.size() ?: 0
            }
    }

    // 3. Escuta coletas FINALIZADAS pelo coletor logado
    LaunchedEffect(Unit) {
        val coletorUid = FirebaseHelper.usuarioAtual()?.uid
        if (coletorUid != null) {
            FirebaseHelper.getFirestore().collection("pedidos")
                .whereEqualTo("status", "FINALIZADO")
                .whereEqualTo("coletorId", coletorUid)
                .addSnapshotListener { snapshot, _ ->
                    coletasFinalizadasCount = snapshot?.size() ?: 0
                }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(corFundoVerde).padding(24.dp)) {

        // --- CABEÇALHO ---
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.Logout, "Sair", tint = Color.White)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SALDO ATUAL", color = Color.White.copy(0.7f), fontSize = 10.sp)
                Text("$saldoPontos pts", color = corAmarela, fontWeight = FontWeight.Black, fontSize = 20.sp)
            }

            IconButton(onClick = onUsuarioClick) {
                Icon(Icons.Default.AccountCircle, null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
        }

        // --- CONTEÚDO PRINCIPAL ---
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // CARD DE PEDIDOS DISPONÍVEIS (Radar)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = veiculoValidado) { onPedidosClick() },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (veiculoValidado) corCardEscuro else corCardEscuro.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Pedidos no Radar", color = Color.White.copy(0.7f), fontSize = 14.sp)
                        if (!veiculoValidado) {
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.Lock, null, tint = corAmarela, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text(
                        text = coletasDisponiveisCount.toString(),
                        color = if (veiculoValidado) corAmarela else Color.Gray,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text("COLETAS DISPONÍVEIS", color = Color.White.copy(0.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // CARD DE RESUMO DE TRABALHO
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D4612)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("CONCLUÍDAS", color = Color.White.copy(0.6f), fontSize = 11.sp)
                        Text("$coletasFinalizadasCount", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Divider(modifier = Modifier.height(30.dp).width(1.dp), color = Color.White.copy(0.2f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("NÍVEL", color = Color.White.copy(0.6f), fontSize = 11.sp)
                        Text("Bronze", color = corAmarela, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // --- AVISO DE VEÍCULO ---
            if (!veiculoValidado) {
                Spacer(modifier = Modifier.height(16.dp))
                val mensagem = if (temVeiculoCadastrado) "Aguardando aprovação do veículo..." else "Cadastre um veículo para coletar!"

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = corAmarela.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, corAmarela.copy(alpha = 0.4f))
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = corAmarela, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(mensagem, color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // GRID DE BOTÕES (AÇÕES)
            val menus = listOf(
                MenuDataColetor("Pedidos", Icons.Default.Assignment, onPedidosClick),
                MenuDataColetor("Histórico", Icons.Default.History, onHistoricoClick),
                MenuDataColetor("Meu Veículo", Icons.Default.LocalShipping, onMeuVeiculoClick),
                MenuDataColetor("Resgate Pix", Icons.Default.AccountBalanceWallet, onResgateClick),
                MenuDataColetor("Descarte", Icons.Default.Map, onDescarteClick),
                MenuDataColetor("Extrato Pix", Icons.Default.ReceiptLong, onTransferenciasClick)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().height(240.dp)
            ) {
                items(menus.size) { index ->
                    val isClickable = if (menus[index].titulo == "Pedidos") veiculoValidado else true
                    BoxMenuColetor(menus[index], isClickable)
                }
            }
        }
    }
}

data class MenuDataColetor(val titulo: String, val icone: ImageVector, val acao: () -> Unit)

@Composable
fun BoxMenuColetor(menu: MenuDataColetor, enabled: Boolean = true) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable(enabled = enabled) { menu.acao() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) Color(0xFF09360E).copy(alpha = 0.8f) else Color.Gray.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                menu.icone,
                null,
                tint = if (enabled) Color.White else Color.White.copy(0.3f),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = menu.titulo,
                color = if (enabled) Color.White else Color.White.copy(0.3f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
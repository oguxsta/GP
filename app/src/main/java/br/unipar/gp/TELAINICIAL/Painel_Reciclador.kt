package br.unipar.gp.TELAINICIAL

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
fun PainelRecicladorScreen(
    onBackClick: () -> Unit,
    onRegistrarReciclagemClick: () -> Unit,
    onAprendaReciclarClick: () -> Unit,
    onPremiosPontosClick: () -> Unit,
    onPedidosHistoricoClick: () -> Unit,
    onUsuarioClick: () -> Unit,
    onSuporteClick: () -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    // --- LÓGICA DE SALDO EM TEMPO REAL ---
    var saldoValidado by remember { mutableLongStateOf(0L) }
    val uid = FirebaseHelper.usuarioAtual()?.uid

    LaunchedEffect(uid) {
        if (uid != null) {
            // Criamos um listener que fica "ouvindo" o documento do usuário
            val listener = FirebaseHelper.getFirestore()
                .collection("usuarios")
                .document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        // Pegamos o campo "pontos" que o Admin incrementa na validação
                        saldoValidado = snapshot.getLong("pontos") ?: 0L
                    }
                }
        }
    }
    // -------------------------------------

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
            .padding(24.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.Logout, "Sair", tint = Color.White)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Eco, null, tint = corAmarela, modifier = Modifier.size(28.dp))
                Text("GreenPoints", color = Color(0xFF8CC63F), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            IconButton(onClick = onUsuarioClick) {
                Icon(Icons.Default.AccountCircle, null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // CARD DE SALDO CORRIGIDO
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = corCardEscuro)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Meu Saldo Validado:", color = Color.White.copy(0.7f), fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Stars, null, tint = corAmarela, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        // AGORA EXIBE O SALDO REAL DO BANCO
                        Text("$saldoValidado Pontos", color = corAmarela, fontWeight = FontWeight.Black, fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(color = Color.White.copy(0.1f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "Aguardando validação do Admin",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Color.White.copy(0.5f),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Botão Nova Reciclagem
            Button(
                onClick = onRegistrarReciclagemClick,
                modifier = Modifier.fillMaxWidth().height(70.dp),
                colors = ButtonDefaults.buttonColors(containerColor = corAmarela),
                shape = RoundedCornerShape(20.dp),
                elevation = ButtonDefaults.buttonElevation(8.dp)
            ) {
                Icon(Icons.Default.AddCircle, null, tint = corCardEscuro)
                Spacer(modifier = Modifier.width(12.dp))
                Text("NOVA RECICLAGEM", color = corCardEscuro, fontWeight = FontWeight.Black, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Grid de Menus
            val menus = listOf(
                MenuData("Aprenda a\nReciclar", Icons.Default.MenuBook, onAprendaReciclarClick),
                MenuData("Trocar\nPontos", Icons.Default.Redeem, onPremiosPontosClick),
                MenuData("Meus\nPedidos", Icons.Default.History, onPedidosHistoricoClick),
                MenuData("Suporte", Icons.Default.SupportAgent, onSuporteClick)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth().height(260.dp)
            ) {
                items(menus.size) { index ->
                    BoxMenu(menus[index])
                }
            }
        }
    }
}

data class MenuData(val titulo: String, val icone: ImageVector, val acao: () -> Unit)

@Composable
fun BoxMenu(menu: MenuData) {
    Card(
        modifier = Modifier.fillMaxWidth().height(120.dp).clickable { menu.acao() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E).copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(menu.icone, null, tint = Color.White, modifier = Modifier.size(30.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = menu.titulo, color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
        }
    }
}
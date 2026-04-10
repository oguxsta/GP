package br.unipar.gp.Admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
fun PainelAdminScreen(
    onBackClick: () -> Unit,
    onEmpresasClick: () -> Unit,
    onResgatesClick: () -> Unit,
    onColetasClick: () -> Unit,
    onVeiculosClick: () -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)

    // ESTADOS PARA OS BADGES EM TEMPO REAL
    var pendenteResgates by remember { mutableIntStateOf(0) }
    var pendenteVeiculos by remember { mutableIntStateOf(0) }
    var totalEmpresas by remember { mutableIntStateOf(0) }

    // Monitorar Resgates Pix Pendentes
    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("resgates_pix")
            .whereEqualTo("status", "PENDENTE")
            .addSnapshotListener { snap, _ -> pendenteResgates = snap?.size() ?: 0 }
    }

    // Monitorar Veículos aguardando validação
    // Aqui filtramos usuários que são coletores e que o admin ainda não validou
    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("usuarios")
            .whereEqualTo("perfil", "coletor")
            .whereEqualTo("veiculoValidado", false)
            .addSnapshotListener { snap, _ ->
                // Só conta se o campo 'veiculo' existir (significa que ele cadastrou algo)
                pendenteVeiculos = snap?.documents?.count { it.contains("veiculo") } ?: 0
            }
    }

    // Monitorar total de empresas cadastradas no mapa
    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("empresas_descarte")
            .addSnapshotListener { snap, _ -> totalEmpresas = snap?.size() ?: 0 }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(corFundoVerde).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // CABEÇALHO
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.Logout, contentDescription = "Sair", tint = Color.White)
            }
            Spacer(modifier = Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Eco, null, tint = Color(0xFFFBC02D), modifier = Modifier.size(32.dp))
                Text("GreenPoints", color = Color(0xFF8CC63F), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.weight(1.5f))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // BANNER MODO ADMIN
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = corCardEscuro),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(80.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("PAINEL DE CONTROLE", color = Color.Red, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // GRELHA DE BOTÕES
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AdminMenuButton(
                    icone = Icons.Default.Domain,
                    texto = "Empresas",
                    badgeCount = 0, // Empresas geralmente não precisa de alerta
                    onClick = onEmpresasClick,
                    modifier = Modifier.weight(1f)
                )
                AdminMenuButton(
                    icone = Icons.Default.Payments,
                    texto = "Resgates",
                    badgeCount = pendenteResgates,
                    onClick = onResgatesClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AdminMenuButton(
                    icone = Icons.Default.Analytics,
                    texto = "Coletas",
                    badgeCount = 0,
                    onClick = onColetasClick,
                    modifier = Modifier.weight(1f)
                )
                AdminMenuButton(
                    icone = Icons.Default.LocalShipping,
                    texto = "Veículos",
                    badgeCount = pendenteVeiculos,
                    onClick = onVeiculosClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun AdminMenuButton(icone: ImageVector, texto: String, badgeCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(top = 12.dp).clickable { onClick() }
        ) {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(icone, contentDescription = texto, tint = Color.White, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(texto, color = Color.White, fontSize = 14.sp)
            }
        }

        if (badgeCount > 0) {
            Surface(
                modifier = Modifier.size(28.dp).align(Alignment.TopEnd),
                color = Color.Red,
                shape = CircleShape,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = badgeCount.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
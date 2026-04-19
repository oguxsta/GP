package br.unipar.gp.USUARIO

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToMyData: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onLogoutClick: () -> Unit,
    onSwitchProfile: (String) -> Unit // Nova função para navegar após a troca
) {
    val scope = rememberCoroutineScope()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var nomeUsuario by remember { mutableStateOf("Carregando...") }
    var perfilAtivo by remember { mutableStateOf("") }
    var isChangingProfile by remember { mutableStateOf(false) }

    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    // Carregar dados em tempo real para saber o perfil atual
    LaunchedEffect(Unit) {
        val uid = FirebaseHelper.usuarioAtual()?.uid
        if (uid != null) {
            FirebaseHelper.getFirestore().collection("usuarios").document(uid)
                .addSnapshotListener { snapshot, _ ->
                    nomeUsuario = snapshot?.getString("nome") ?: "Usuário GreenPoints"
                    perfilAtivo = snapshot?.getString("perfilAtivo") ?: "reciclador"
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
            .padding(16.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White)
            }
            Text(
                "MEU PERFIL",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Foto e Nome
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(100.dp).background(corCardEscuro, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(50.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(nomeUsuario, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)

            // Badge indicando o perfil atual
            Surface(
                color = corAmarela,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = perfilAtivo.uppercase(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = corCardEscuro
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // BOTÃO DE TROCAR PERFIL (A grande novidade)
        val textoTroca = if (perfilAtivo == "coletor") "SER UM RECICLADOR" else "SER UM COLETOR"
        val iconeTroca = if (perfilAtivo == "coletor") Icons.Default.Eco else Icons.Default.LocalShipping

        Button(
            onClick = {
                val novoPerfil = if (perfilAtivo == "coletor") "reciclador" else "coletor"
                isChangingProfile = true
                scope.launch {
                    val uid = FirebaseHelper.usuarioAtual()?.uid
                    if (uid != null) {
                        FirebaseHelper.getFirestore().collection("usuarios").document(uid)
                            .update("perfilAtivo", novoPerfil)
                            .addOnSuccessListener {
                                isChangingProfile = false
                                onSwitchProfile(novoPerfil) // Navega para o painel correto
                            }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = corAmarela),
            shape = RoundedCornerShape(16.dp),
            enabled = !isChangingProfile
        ) {
            if (isChangingProfile) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = corCardEscuro)
            } else {
                Icon(iconeTroca, null, tint = corCardEscuro)
                Spacer(Modifier.width(8.dp))
                Text("QUERO $textoTroca", color = corCardEscuro, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Menu de Opções
        Card(
            colors = CardDefaults.cardColors(containerColor = corCardEscuro),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                MenuItem(
                    icon = Icons.Default.Notifications,
                    title = "Notificações",
                    subtitle = "Alertas em tempo real",
                    onClick = onNavigateToNotifications
                )
                HorizontalDivider(color = Color.White.copy(0.05f))
                MenuItem(
                    icon = Icons.Default.Badge,
                    title = "Meus Dados",
                    subtitle = "Edite suas informações",
                    onClick = onNavigateToMyData
                )
                HorizontalDivider(color = Color.White.copy(0.05f))
                MenuItem(
                    icon = Icons.Default.Info,
                    title = "Sobre nós",
                    subtitle = "Conheça o GreenPoints",
                    onClick = onNavigateToAbout
                )
                HorizontalDivider(color = Color.White.copy(0.05f))
                MenuItem(
                    icon = Icons.Default.ExitToApp,
                    title = "Sair da conta",
                    subtitle = "Encerrar sessão",
                    isLogout = true,
                    onClick = { showLogoutDialog = true }
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sair?", fontWeight = FontWeight.Bold) },
            text = { Text("Deseja mesmo sair do aplicativo?") },
            confirmButton = {
                TextButton(onClick = {
                    FirebaseHelper.deslogar()
                    onLogoutClick()
                }) { Text("SAIR", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("CANCELAR") }
            }
        )
    }
}

@Composable
fun MenuItem(icon: ImageVector, title: String, subtitle: String, isLogout: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (isLogout) Color.Red else Color(0xFFFBC02D), modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column {
            Text(title, color = if (isLogout) Color.Red else Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(subtitle, color = Color.White.copy(0.5f), fontSize = 12.sp)
        }
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = Color.White.copy(0.2f))
    }
}
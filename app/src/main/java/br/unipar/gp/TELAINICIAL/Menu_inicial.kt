package br.unipar.gp.TELAINICIAL

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.unipar.gp.R
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.launch

@Composable
fun EscolhaPerfilScreen(
    onQueroColetarClick: () -> Unit,
    onQueroReciclarClick: () -> Unit
) {
    // Definição da paleta de cores conforme sua identidade visual
    val corFundoVerde = Color(0xFF16681A)
    val corBotao      = Color(0xFF09360E)

    // Estados para controle de UI e Erros
    var isLoading     by remember { mutableStateOf(false) }
    var errorMessage  by remember { mutableStateOf("") }
    var showErrorModal by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Logo Principal do Aplicativo
        Image(
            painter = painterResource(id = R.drawable.logogreenpoints),
            contentDescription = "Logo GreenPoints",
            modifier = Modifier
                .size(240.dp)
                .padding(bottom = 8.dp),
            contentScale = ContentScale.Fit
        )

        // Ilustração das Pessoas (Substituindo o antigo Box de marcação)
        Image(
            painter = painterResource(id = R.drawable.logopessoas),
            contentDescription = "Ilustração de Pessoas",
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(horizontal = 8.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Título de Chamada
        Text(
            text = "AJUDE A DEIXAR O\nMUNDO MELHOR",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.5f),
                    offset = Offset(2f, 4f),
                    blurRadius = 4f
                )
            )
        )

        Spacer(modifier = Modifier.weight(1f))

        // BOTÃO QUERO COLETAR
        Button(
            enabled = !isLoading,
            onClick = {
                isLoading = true
                scope.launch {
                    val resultado = FirebaseHelper.salvarPerfil("coletor")
                    isLoading = false
                    resultado.fold(
                        onSuccess = { onQueroColetarClick() },
                        onFailure = {
                            errorMessage = "Erro ao salvar perfil.\nTente novamente."
                            showErrorModal = true
                        }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = corBotao),
            shape = RoundedCornerShape(24.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Quero Coletar", color = Color.White, fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // BOTÃO QUERO RECICLAR
        Button(
            enabled = !isLoading,
            onClick = {
                isLoading = true
                scope.launch {
                    val resultado = FirebaseHelper.salvarPerfil("reciclador")
                    isLoading = false
                    resultado.fold(
                        onSuccess = { onQueroReciclarClick() },
                        onFailure = {
                            errorMessage = "Erro ao salvar perfil.\nTente novamente."
                            showErrorModal = true
                        }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = corBotao),
            shape = RoundedCornerShape(24.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Quero Reciclar", color = Color.White, fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }

    // DIALOG DE ERRO (MODAL)
    if (showErrorModal) {
        Dialog(onDismissRequest = { showErrorModal = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ERRO",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(
                        text = errorMessage,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = { showErrorModal = false }) {
                        Text("OK", fontWeight = FontWeight.Bold, color = corFundoVerde)
                    }
                }
            }
        }
    }
}
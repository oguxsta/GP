package br.unipar.gp.USUARIO

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.launch

@Composable
fun ChangePasswordScreen(
    onBackClick: () -> Unit
) {
    // Padronização de Cores GreenPoints
    val corFundoVerde = Color(0xFF16681A)
    val corCampoEscuro = Color(0xFF09360E)
    val corAmareloDestaque = Color(0xFFFBC02D)

    var senhaAtual by remember { mutableStateOf("") }
    var novaSenha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }

    var showErrorModal by remember { mutableStateOf(false) }
    var showSuccessModal by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(corFundoVerde)) {
        // Marca d'água no fundo
        Icon(
            imageVector = Icons.Default.Sync,
            contentDescription = null,
            tint = corCampoEscuro,
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomCenter)
                .offset(y = 50.dp)
                .alpha(0.3f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White)
                }
                Text(
                    text = "ALTERAR SENHA",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(40.dp))

            // CAMPOS
            CustomPasswordField(
                label = "SENHA ATUAL",
                value = senhaAtual,
                onValueChange = { senhaAtual = it },
                containerColor = corCampoEscuro
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomPasswordField(
                label = "NOVA SENHA",
                value = novaSenha,
                onValueChange = { novaSenha = it },
                containerColor = corCampoEscuro
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomPasswordField(
                label = "CONFIRMAR NOVA SENHA",
                value = confirmarSenha,
                onValueChange = { confirmarSenha = it },
                containerColor = corCampoEscuro
            )

            Spacer(modifier = Modifier.height(48.dp))

            // BOTÃO SALVAR
            Button(
                onClick = {
                    when {
                        senhaAtual.isEmpty() || novaSenha.isEmpty() || confirmarSenha.isEmpty() -> {
                            errorMessage = "Preencha todos os campos obrigatórios."
                            showErrorModal = true
                        }
                        novaSenha.length < 6 -> {
                            errorMessage = "A nova senha deve ter no mínimo 6 caracteres."
                            showErrorModal = true
                        }
                        novaSenha != confirmarSenha -> {
                            errorMessage = "A nova senha e a confirmação não coincidem."
                            showErrorModal = true
                        }
                        else -> {
                            isLoading = true
                            scope.launch {
                                // Aqui você chamaria o auth.currentUser?.updatePassword(novaSenha)
                                // Por enquanto simulamos o sucesso
                                isLoading = false
                                showSuccessModal = true
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = corAmareloDestaque),
                shape = RoundedCornerShape(28.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp), // O tamanho vai aqui agora!
                        color = corCampoEscuro,
                        strokeWidth = 2.dp // Opcional: deixa o traço mais fino e elegante
                    )
                } else {
                    Text("SALVAR NOVA SENHA", color = corCampoEscuro, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // MODAL ERRO
    if (showErrorModal) {
        StatusPasswordModal(
            icon = Icons.Default.Error,
            title = "ERRO NA SENHA",
            message = errorMessage,
            color = Color.Red,
            onDismiss = { showErrorModal = false }
        )
    }

    // MODAL SUCESSO
    if (showSuccessModal) {
        StatusPasswordModal(
            icon = Icons.Default.CheckCircle,
            title = "SUCESSO",
            message = "Sua senha foi alterada com sucesso!",
            color = Color(0xFF4CAF50),
            onDismiss = {
                showSuccessModal = false
                onBackClick()
            }
        )
    }
}

@Composable
fun CustomPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    containerColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = Color.White.copy(0.6f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            singleLine = true
        )
    }
}

@Composable
fun StatusPasswordModal(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    color: Color,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(title, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Text(message, textAlign = TextAlign.Center, color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = color),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("OK")
                }
            }
        }
    }
}
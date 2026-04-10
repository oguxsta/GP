package br.unipar.gp.TELAINICIAL

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.unipar.gp.R
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (perfil: String) -> Unit,
    onVoltarClick: () -> Unit,
    onCadastrarClick: () -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    val corInputFundo = Color(0xFF09360E)
    val corBotao      = Color(0xFF09360E)

    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var senhaVisivel by remember { mutableStateOf(false) }

    var showErrorModal    by remember { mutableStateOf(false) }
    var errorMessage      by remember { mutableStateOf("") }
    var errorTipo         by remember { mutableStateOf("") } // "sem_conta", "senha", "outro"
    var showSuccessModal  by remember { mutableStateOf(false) }
    var isLoading         by remember { mutableStateOf(false) }
    var perfilLogado      by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(showSuccessModal) {
        if (showSuccessModal) {
            delay(1500L)
            showSuccessModal = false
            onLoginSuccess(perfilLogado)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ← BOTÃO VOLTAR
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onVoltarClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Image(
                painter = painterResource(id = R.drawable.logogreenpoints),
                contentDescription = "Logo GreenPoints",
                modifier = Modifier.size(200.dp).padding(bottom = 8.dp),
                contentScale = ContentScale.Fit
            )

            // CAMPO E-MAIL
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("E-mail", color = Color.White, fontSize = 16.sp,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
                TextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor   = corInputFundo,
                        unfocusedContainerColor = corInputFundo,
                        focusedIndicatorColor   = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor        = Color.White,
                        unfocusedTextColor      = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CAMPO SENHA + OLHO
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Senha", color = Color.White, fontSize = 16.sp,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
                TextField(
                    value = senha,
                    onValueChange = { senha = it.trim() },
                    singleLine = true,
                    visualTransformation = if (senhaVisivel) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                            Icon(
                                imageVector = if (senhaVisivel) Icons.Default.Visibility
                                else Icons.Default.VisibilityOff,
                                contentDescription = if (senhaVisivel) "Ocultar senha" else "Mostrar senha",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor   = corInputFundo,
                        unfocusedContainerColor = corInputFundo,
                        focusedIndicatorColor   = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor        = Color.White,
                        unfocusedTextColor      = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // BOTÃO ENTRAR
            Button(
                enabled = !isLoading,
                onClick = {
                    when {
                        email.isBlank() || senha.isBlank() -> {
                            errorMessage = "E-mail e senha não\npodem estar vazios."
                            errorTipo    = "outro"
                            showErrorModal = true
                        }
                        else -> {
                            isLoading = true
                            scope.launch {
                                val resultado = FirebaseHelper.login(email, senha)
                                isLoading = false
                                resultado.fold(
                                    onSuccess = { perfil ->
                                        perfilLogado = perfil
                                        showSuccessModal = true
                                    },
                                    onFailure = { erro ->
                                        val msg = erro.message ?: ""
                                        when {
                                            msg.contains("no user record") ||
                                                    msg.contains("user-not-found") ||
                                                    msg.contains("INVALID_LOGIN_CREDENTIALS") -> {
                                                errorMessage = "Nenhuma conta encontrada\ncom este e-mail."
                                                errorTipo    = "sem_conta"
                                            }
                                            msg.contains("password is invalid") ||
                                                    msg.contains("INVALID_PASSWORD") ||
                                                    msg.contains("wrong-password") -> {
                                                errorMessage = "Senha incorreta.\nTente novamente."
                                                errorTipo    = "senha"
                                            }
                                            msg.contains("badly formatted") ||
                                                    msg.contains("invalid-email") -> {
                                                errorMessage = "E-mail inválido."
                                                errorTipo    = "outro"
                                            }
                                            msg.contains("Perfil não encontrado") -> {
                                                errorMessage = "Perfil não configurado.\nFaça o cadastro novamente."
                                                errorTipo    = "sem_conta"
                                            }
                                            else -> {
                                                errorMessage = "Erro ao fazer login.\nTente novamente."
                                                errorTipo    = "outro"
                                            }
                                        }
                                        showErrorModal = true
                                    }
                                )
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(56.dp)
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = corBotao),
                shape = RoundedCornerShape(24.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White,
                        modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Entrar", color = Color.White, fontSize = 20.sp)
                }
            }
        }

        // ── MODAL DE ERRO ──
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Close, contentDescription = "Erro",
                                tint = Color.Red, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ERRO", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray)
                        Text(errorMessage, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center)

                        // Botão "Cadastre-se aqui" aparece só quando não tem conta
                        if (errorTipo == "sem_conta") {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    showErrorModal = false
                                    onCadastrarClick()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16681A)),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("Ainda não tem conta?\nCadastre-se aqui",
                                    color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }

        // ── MODAL DE SUCESSO ──
        if (showSuccessModal) {
            Dialog(onDismissRequest = { }) {
                Card(shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                    Column(modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Login efetuado\ncom sucesso", fontSize = 20.sp,
                            fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Icon(Icons.Default.Check, contentDescription = "Sucesso",
                            tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
                    }
                }
            }
        }
    }
}
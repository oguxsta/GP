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
    onLoginSuccess: (perfil: String) -> Unit, // Agora passa o perfil para a navegação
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
    var errorTipo         by remember { mutableStateOf("") }
    var showSuccessModal  by remember { mutableStateOf(false) }
    var isLoading         by remember { mutableStateOf(false) }
    var perfilLogado      by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(showSuccessModal) {
        if (showSuccessModal) {
            delay(1000L)
            showSuccessModal = false
            onLoginSuccess(perfilLogado) // Navega usando o perfil obtido
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(corFundoVerde)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onVoltarClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Image(
                painter = painterResource(id = R.drawable.logogreenpoints),
                contentDescription = "Logo",
                modifier = Modifier.size(180.dp).padding(bottom = 8.dp),
                contentScale = ContentScale.Fit
            )

            // CAMPO E-MAIL
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("E-mail", color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
                TextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = corInputFundo,
                        unfocusedContainerColor = corInputFundo,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CAMPO SENHA
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Senha", color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
                TextField(
                    value = senha,
                    onValueChange = { senha = it.trim() },
                    singleLine = true,
                    visualTransformation = if (senhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                            Icon(
                                imageVector = if (senhaVisivel) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = corInputFundo,
                        unfocusedContainerColor = corInputFundo,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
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
                    if (email.isBlank() || senha.isBlank()) {
                        errorMessage = "E-mail e senha são obrigatórios."
                        errorTipo = "outro"
                        showErrorModal = true
                    } else {
                        isLoading = true
                        scope.launch {
                            val resultado = FirebaseHelper.login(email, senha)
                            isLoading = false
                            resultado.fold(
                                onSuccess = { perfil ->
                                    // Se o perfil for "vazio", ele ainda loga,
                                    // a navegação vai cuidar de mandar para a EscolhaPerfil
                                    perfilLogado = perfil
                                    showSuccessModal = true
                                },
                                onFailure = { erro ->
                                    val msg = erro.message ?: ""
                                    when {
                                        msg.contains("no user record") || msg.contains("user-not-found") || msg.contains("INVALID_LOGIN_CREDENTIALS") -> {
                                            errorMessage = "Conta não encontrada."
                                            errorTipo = "sem_conta"
                                        }
                                        msg.contains("wrong-password") || msg.contains("INVALID_PASSWORD") -> {
                                            errorMessage = "Senha incorreta."
                                            errorTipo = "senha"
                                        }
                                        msg.contains("Perfil não encontrado") -> {
                                            // IMPORTANTE: Se o usuário existe mas não tem perfil,
                                            // deixamos ele passar como vazio para ele escolher na próxima tela
                                            perfilLogado = ""
                                            showSuccessModal = true
                                        }
                                        else -> {
                                            errorMessage = "Erro ao entrar. Verifique sua conexão."
                                            errorTipo = "outro"
                                        }
                                    }
                                    if (!showSuccessModal) showErrorModal = true
                                }
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.7f).height(56.dp).padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = corBotao),
                shape = RoundedCornerShape(28.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Entrar", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // MODAL ERRO
        if (showErrorModal) {
            Dialog(onDismissRequest = { showErrorModal = false }) {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Close, null, tint = Color.Red, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMessage, textAlign = TextAlign.Center, color = Color.Black)

                        if (errorTipo == "sem_conta") {
                            TextButton(onClick = {
                                showErrorModal = false
                                onCadastrarClick()
                            }) {
                                Text("Criar uma conta agora", color = corFundoVerde, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // MODAL SUCESSO
        if (showSuccessModal) {
            Dialog(onDismissRequest = { }) {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                    Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Check, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Bem-vindo de volta!", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}
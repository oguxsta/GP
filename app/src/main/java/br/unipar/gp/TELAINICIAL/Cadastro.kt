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

// Calcula força da senha: 0 = fraca, 1 = média, 2 = forte
fun calcularForcaSenha(senha: String): Int {
    if (senha.length < 6) return 0
    var pontos = 0
    if (senha.length >= 8) pontos++
    if (senha.any { it.isUpperCase() }) pontos++
    if (senha.any { it.isDigit() }) pontos++
    if (senha.any { !it.isLetterOrDigit() }) pontos++
    return when {
        pontos >= 3 -> 2  // Forte
        pontos >= 1 -> 1  // Média
        else        -> 0  // Fraca
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroScreen(
    onCadastroSucesso: () -> Unit,
    onVoltarClick: () -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    val corInputFundo = Color(0xFF09360E)
    val corBotao      = Color(0xFF09360E)

    var email          by remember { mutableStateOf("") }
    var senha          by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var senhaVisivel        by remember { mutableStateOf(false) }
    var confirmarSenhaVisivel by remember { mutableStateOf(false) }

    var showErrorModal   by remember { mutableStateOf(false) }
    var errorMessage     by remember { mutableStateOf("") }
    var showSuccessModal by remember { mutableStateOf(false) }
    var isLoading        by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Força da senha calculada em tempo real
    val forcaSenha = calcularForcaSenha(senha)
    val forcaTexto = when (forcaSenha) { 0 -> "Fraca"; 1 -> "Média"; else -> "Forte" }
    val forcaCor   = when (forcaSenha) { 0 -> Color(0xFFE53935); 1 -> Color(0xFFFFA000); else -> Color(0xFF43A047) }

    // Senhas não coincidem
    val senhasNaoCoincidem = confirmarSenha.isNotEmpty() && senha != confirmarSenha

    LaunchedEffect(showSuccessModal) {
        if (showSuccessModal) {
            delay(1500L)
            showSuccessModal = false
            onCadastroSucesso()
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
                    placeholder = { Text("Digite seu e-mail", color = Color.White.copy(alpha = 0.4f)) },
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

            // CAMPO SENHA + OLHO + BARRA DE FORÇA
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Senha", color = Color.White, fontSize = 16.sp,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
                TextField(
                    value = senha,
                    onValueChange = { senha = it.trim() },
                    singleLine = true,
                    placeholder = { Text("Mínimo 6 caracteres", color = Color.White.copy(alpha = 0.4f)) },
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

                // BARRA DE FORÇA DA SENHA (só aparece quando o usuário começa a digitar)
                if (senha.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 3 segmentos da barra
                        listOf(0, 1, 2).forEach { nivel ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .padding(horizontal = 2.dp)
                                    .background(
                                        color = if (forcaSenha >= nivel) forcaCor
                                        else Color.White.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = forcaTexto,
                            color = forcaCor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CAMPO CONFIRMAR SENHA + OLHO + AVISO
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Confirmar senha", color = Color.White, fontSize = 16.sp,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
                TextField(
                    value = confirmarSenha,
                    onValueChange = { confirmarSenha = it.trim() },
                    singleLine = true,
                    placeholder = { Text("Repita a senha", color = Color.White.copy(alpha = 0.4f)) },
                    visualTransformation = if (confirmarSenhaVisivel) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { confirmarSenhaVisivel = !confirmarSenhaVisivel }) {
                            Icon(
                                imageVector = if (confirmarSenhaVisivel) Icons.Default.Visibility
                                else Icons.Default.VisibilityOff,
                                contentDescription = if (confirmarSenhaVisivel) "Ocultar senha" else "Mostrar senha",
                                tint = Color.White
                            )
                        }
                    },
                    // Borda vermelha se as senhas não coincidem
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor   = if (senhasNaoCoincidem) Color(0xFF4A0000) else corInputFundo,
                        unfocusedContainerColor = if (senhasNaoCoincidem) Color(0xFF4A0000) else corInputFundo,
                        focusedIndicatorColor   = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor        = Color.White,
                        unfocusedTextColor      = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // AVISO pequeno de senhas não coincidem
                if (senhasNaoCoincidem) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⚠ As senhas não coincidem",
                        color = Color(0xFFFF6B6B),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // BOTÃO CRIAR
            Button(
                enabled = !isLoading && !senhasNaoCoincidem,
                onClick = {
                    when {
                        email.isBlank() || senha.isBlank() || confirmarSenha.isBlank() -> {
                            errorMessage = "Nenhum campo pode\nficar em branco."
                            showErrorModal = true
                        }
                        senha.length < 6 -> {
                            errorMessage = "A senha deve ter\nno mínimo 6 caracteres."
                            showErrorModal = true
                        }
                        else -> {
                            isLoading = true
                            scope.launch {
                                val resultado = FirebaseHelper.cadastrar(email, senha)
                                isLoading = false
                                resultado.fold(
                                    onSuccess = { showSuccessModal = true },
                                    onFailure = { erro ->
                                        val msg = erro.message ?: ""
                                        errorMessage = when {
                                            msg.contains("email address is already") ||
                                                    msg.contains("email-already-in-use") ->
                                                "Este e-mail já está\ncadastrado."
                                            msg.contains("badly formatted") ||
                                                    msg.contains("invalid-email") ->
                                                "E-mail inválido."
                                            else -> "Erro ao criar conta.\nTente novamente."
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
                    .padding(bottom = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = corBotao),
                shape = RoundedCornerShape(24.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White,
                        modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Criar", color = Color.White, fontSize = 20.sp)
                }
            }
        }

        // MODAL ERRO
        if (showErrorModal) {
            Dialog(onDismissRequest = { showErrorModal = false }) {
                Card(shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                    Column(modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Close, contentDescription = "Erro",
                                tint = Color.Red, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ERRO", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray)
                        Text(errorMessage, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        // MODAL SUCESSO
        if (showSuccessModal) {
            Dialog(onDismissRequest = { }) {
                Card(shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                    Column(modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Conta criada\ncom sucesso", fontSize = 20.sp,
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
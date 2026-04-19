package br.unipar.gp.TELAINICIAL

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
fun CadastroScreen(
    onCadastroSucesso: () -> Unit,
    onVoltarClick: () -> Unit
) {
    val corFundoVerde = Color(0xFF16681A)
    val corInputFundo = Color(0xFF09360E)
    val corBotao      = Color(0xFF09360E)

    var nome           by remember { mutableStateOf("") }
    var email          by remember { mutableStateOf("") }
    var senha          by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }

    var senhaVisivel   by remember { mutableStateOf(false) }
    var isLoading      by remember { mutableStateOf(false) }
    var showErrorModal by remember { mutableStateOf(false) }
    var errorMessage   by remember { mutableStateOf("") }
    var showSuccessModal by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val senhasNaoCoincidem = confirmarSenha.isNotEmpty() && senha != confirmarSenha

    LaunchedEffect(showSuccessModal) {
        if (showSuccessModal) {
            delay(1500L)
            onCadastroSucesso()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(corFundoVerde)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally // CORRETO: Alignment para Column
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onVoltarClick) {
                    Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White)
                }
            }

            Image(
                painter = painterResource(id = R.drawable.logogreenpoints),
                contentDescription = "Logo",
                modifier = Modifier.size(180.dp).padding(bottom = 8.dp),
                contentScale = ContentScale.Fit
            )

            Text("CRIAR CONTA", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(24.dp))

            Text("Nome Completo", color = Color.White, modifier = Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 4.dp))
            CustomTextField(value = nome, onValueChange = { nome = it }, placeholder = "Seu nome", corFundo = corInputFundo)

            Spacer(modifier = Modifier.height(16.dp))

            Text("E-mail", color = Color.White, modifier = Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 4.dp))
            CustomTextField(
                value = email,
                onValueChange = { email = it.trim() },
                placeholder = "email@exemplo.com",
                corFundo = corInputFundo,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Senha", color = Color.White, modifier = Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 4.dp))
            CustomTextField(
                value = senha,
                onValueChange = { senha = it.trim() },
                placeholder = "Mínimo 6 caracteres",
                corFundo = corInputFundo,
                isPassword = true,
                senhaVisivel = senhaVisivel,
                onToggleSenha = { senhaVisivel = !senhaVisivel }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Confirmar Senha", color = Color.White, modifier = Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 4.dp))
            CustomTextField(
                value = confirmarSenha,
                onValueChange = { confirmarSenha = it.trim() },
                placeholder = "Repita a senha",
                corFundo = if (senhasNaoCoincidem) Color(0xFF4A0000) else corInputFundo,
                isPassword = true
            )

            if (senhasNaoCoincidem) {
                Text("⚠ Senhas não coincidem", color = Color(0xFFFF6B6B), fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(start = 8.dp))
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                enabled = !isLoading && !senhasNaoCoincidem,
                onClick = {
                    if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
                        errorMessage = "Preencha todos os campos!"
                        showErrorModal = true
                    } else {
                        isLoading = true
                        scope.launch {
                            // Enviando perfil vazio conforme combinado
                            val result = FirebaseHelper.cadastrar(email, senha, nome, "")
                            isLoading = false
                            if (result.isSuccess) showSuccessModal = true
                            else {
                                errorMessage = result.exceptionOrNull()?.message ?: "Erro ao cadastrar"
                                showErrorModal = true
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.7f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = corBotao),
                shape = RoundedCornerShape(28.dp)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("CADASTRAR", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        // --- MODAL DE ERRO ---
        if (showErrorModal) {
            Dialog(onDismissRequest = { showErrorModal = false }) {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEA))) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally // CORRETO
                    ) {
                        Icon(Icons.Default.Error, null, tint = Color.Red, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(errorMessage, color = Color.Black, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        // --- MODAL DE SUCESSO ---
        if (showSuccessModal) {
            Dialog(onDismissRequest = { }) {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                    Column(
                        modifier = Modifier.padding(30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally // CORRETO
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(50.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Conta criada!", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    corFundo: Color,
    isPassword: Boolean = false,
    senhaVisivel: Boolean = false,
    onToggleSenha: () -> Unit = {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = { Text(placeholder, color = Color.White.copy(0.4f)) },
        visualTransformation = if (isPassword && !senhaVisivel) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = keyboardOptions,
        trailingIcon = {
            if (isPassword) {
                IconButton(onClick = onToggleSenha) {
                    Icon(if (senhaVisivel) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = Color.White)
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = corFundo,
            unfocusedContainerColor = corFundo,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
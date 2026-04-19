package br.unipar.gp.Coletor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleRegistrationScreen(onBackClick: () -> Unit) {
    val corFundoVerde = Color(0xFF16681A)
    val corInputFundo = Color(0xFF09360E)
    val corAvisoAmarelo = Color(0xFFFBC02D)

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var isFetchingData by remember { mutableStateOf(true) }

    var nomeUsuario by remember { mutableStateOf("") }
    var emailUsuario by remember { mutableStateOf("") }
    var proprietario by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var placa by remember { mutableStateOf("") }
    var chassi by remember { mutableStateOf("") }
    var renavam by remember { mutableStateOf("") }

    var veiculoValidado by remember { mutableStateOf(false) }
    var temDadosSalvos by remember { mutableStateOf(false) }
    var showErrorModal by remember { mutableStateOf(false) }
    var showSuccessModal by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val userAuth = FirebaseHelper.usuarioAtual()
        val dados = FirebaseHelper.obterDadosUsuarioLogado()

        nomeUsuario = dados?.get("nome")?.toString() ?: userAuth?.displayName ?: ""
        emailUsuario = dados?.get("email")?.toString() ?: userAuth?.email ?: ""
        veiculoValidado = dados?.get("veiculoValidado") as? Boolean ?: false

        val veiculo = dados?.get("veiculo") as? Map<String, Any>
        if (veiculo != null) {
            temDadosSalvos = true
            proprietario = veiculo["proprietario"]?.toString() ?: ""
            cpf = veiculo["cpf"]?.toString() ?: ""
            placa = veiculo["placa"]?.toString() ?: ""
            chassi = veiculo["chassi"]?.toString() ?: ""
            renavam = veiculo["renavam"]?.toString() ?: ""
        }
        isFetchingData = false
    }

    LaunchedEffect(showSuccessModal) {
        if (showSuccessModal) {
            delay(2000L)
            showSuccessModal = false
            onBackClick()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(corFundoVerde)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally // CORRIGIDO: Alinhamento correto para Column
        ) {
            // Header
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White)
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(50.dp).background(corInputFundo, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.LocalShipping, null, tint = Color.White)
                }
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(48.dp))
            }

            Text("CADASTRO VEICULAR", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.padding(top = 16.dp))

            Spacer(modifier = Modifier.height(20.dp))

            if (temDadosSalvos) {
                val statusTexto = if (veiculoValidado) "VEÍCULO VALIDADO" else "AGUARDANDO VALIDAÇÃO"
                val statusCor = if (veiculoValidado) Color(0xFF4CAF50) else corAvisoAmarelo

                Card(
                    colors = CardDefaults.cardColors(containerColor = statusCor.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (veiculoValidado) Icons.Default.Verified else Icons.Default.History, null, tint = statusCor, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(statusTexto, color = statusCor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            if (isFetchingData) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.padding(top = 50.dp))
            } else {
                CustomInputField("NOME COMPLETO DO COLETOR", nomeUsuario, { nomeUsuario = it }, KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next), corInputFundo, !veiculoValidado)
                CustomInputField("NOME DO PROPRIETÁRIO", proprietario, { proprietario = it }, KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next), corInputFundo, !veiculoValidado)
                CustomInputField("CPF", cpf, { if (it.length <= 11) cpf = it }, KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next), corInputFundo, !veiculoValidado)
                CustomInputField("PLACA DO VEÍCULO", placa, { if (it.length <= 7) placa = it.uppercase() }, KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Next), corInputFundo, !veiculoValidado)
                CustomInputField("CHASSI", chassi, { if (it.length <= 17) chassi = it.uppercase() }, KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Next), corInputFundo, !veiculoValidado)
                CustomInputField("RENAVAM", renavam, { if (it.length <= 11) renavam = it }, KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done), corInputFundo, !veiculoValidado)

                Spacer(modifier = Modifier.height(32.dp))

                if (!veiculoValidado) {
                    Button(
                        onClick = {
                            if (proprietario.isBlank() || cpf.isBlank() || placa.isBlank() || chassi.isBlank() || renavam.isBlank()) {
                                showErrorModal = true
                            } else {
                                isLoading = true
                                scope.launch {
                                    // Certifique-se que no FirebaseHelper a função aceite estes 7 parâmetros
                                    val result = FirebaseHelper.registrarVeiculoColetor(
                                        nomeUsuario, emailUsuario, proprietario, cpf, placa, chassi, renavam
                                    )
                                    isLoading = false
                                    if (result.isSuccess) showSuccessModal = true
                                }
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = corAvisoAmarelo),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth(0.8f).height(56.dp)
                    ) {
                        if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = corInputFundo)
                        else Text(if (temDadosSalvos) "ATUALIZAR DADOS" else "ENVIAR PARA ANÁLISE", color = corInputFundo, fontWeight = FontWeight.Black)
                    }
                } else {
                    Text("✅ Veículo aprovado pelo sistema.\nAlterações bloqueadas.", color = Color.White.copy(0.6f), textAlign = TextAlign.Center, fontSize = 12.sp)
                }
            }
        }

        // MODAIS CORRIGIDOS (Troquei Alignment.Horizontal por horizontalAlignment nas Columns)
        if (showErrorModal) {
            Dialog(onDismissRequest = { showErrorModal = false }) {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally // CORRIGIDO
                    ) {
                        Icon(Icons.Default.Error, null, tint = Color.Red, modifier = Modifier.size(40.dp))
                        Text("CAMPOS VAZIOS", fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("Preencha todos os dados do veículo.", color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        if (showSuccessModal) {
            Dialog(onDismissRequest = {}) {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally // CORRIGIDO
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(50.dp))
                        Text("SUCESSO!", fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("Dados enviados para análise do Admin.", color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomInputField(label: String, value: String, onValueChange: (String) -> Unit, keyboardOptions: KeyboardOptions, backgroundColor: Color, enabled: Boolean) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.White.copy(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(0.85f))
        TextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = backgroundColor,
                unfocusedContainerColor = backgroundColor,
                disabledContainerColor = backgroundColor.copy(alpha = 0.5f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth(0.9f).height(54.dp)
        )
    }
}
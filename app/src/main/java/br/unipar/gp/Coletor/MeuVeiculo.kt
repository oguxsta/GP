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
    val corFundoVerde = Color(0xFF008000)
    val corInputFundo = Color(0xFF004D00)
    val corBotao = Color(0xFF003300)
    val corAvisoAmarelo = Color(0xFFFBC02D)

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var isFetchingData by remember { mutableStateOf(true) }

    // Estados para Identificação (Serão salvos na raiz do documento)
    var nomeUsuario by remember { mutableStateOf("") }
    var emailUsuario by remember { mutableStateOf("") }

    // Estados dos Campos do Veículo
    var proprietario by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var placa by remember { mutableStateOf("") }
    var chassi by remember { mutableStateOf("") }
    var renavam by remember { mutableStateOf("") }

    // Estados de Validação
    var veiculoValidado by remember { mutableStateOf(false) }
    var temDadosSalvos by remember { mutableStateOf(false) }

    // Estados dos Modais
    var showErrorModal by remember { mutableStateOf(false) }
    var showSuccessModal by remember { mutableStateOf(false) }

    // CARREGAR DADOS EXISTENTES
    LaunchedEffect(Unit) {
        // Tenta pegar nome e email do login atual (Firebase Auth)
        val userAuth = FirebaseHelper.usuarioAtual()
        nomeUsuario = userAuth?.displayName ?: ""
        emailUsuario = userAuth?.email ?: ""

        val dados = FirebaseHelper.obterDadosUsuarioLogado()

        // Se o nome não estiver no perfil do Auth, tenta ler do Firestore
        if (nomeUsuario.isEmpty()) nomeUsuario = dados?.get("nome")?.toString() ?: ""
        if (emailUsuario.isEmpty()) emailUsuario = dados?.get("email")?.toString() ?: ""

        val veiculo = dados?.get("veiculo") as? Map<String, Any>
        veiculoValidado = dados?.get("veiculoValidado") as? Boolean ?: false

        if (veiculo != null) {
            temDadosSalvos = true
            // Aceita tanto 'propritario' (erro do banco) quanto 'proprietario'
            proprietario = veiculo["proprietario"] as? String ?: veiculo["proprietario"] as? String ?: ""
            cpf = veiculo["cpf"] as? String ?: ""
            placa = veiculo["placa"] as? String ?: ""
            chassi = veiculo["chassi"] as? String ?: ""
            renavam = veiculo["renavam"] as? String ?: ""
        }
        isFetchingData = false
    }

    LaunchedEffect(showSuccessModal) {
        if (showSuccessModal) {
            delay(2500L)
            showSuccessModal = false
            onBackClick()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // CABEÇALHO
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(corInputFundo, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.LocalShipping, null, tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(48.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // STATUS DE VALIDAÇÃO
        if (temDadosSalvos) {
            val statusTexto = if (veiculoValidado) "VEÍCULO VALIDADO" else "AGUARDANDO VALIDAÇÃO"
            val statusCor = if (veiculoValidado) Color(0xFF4CAF50) else corAvisoAmarelo

            Surface(
                color = statusCor.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (veiculoValidado) Icons.Default.Verified else Icons.Default.Info, null, tint = statusCor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(statusTexto, color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }

        if (isFetchingData) {
            CircularProgressIndicator(color = Color.White)
        } else {
            // CAMPOS
            CustomInputField("NOME COMPLETO", nomeUsuario, { nomeUsuario = it }, KeyboardOptions(capitalization = KeyboardCapitalization.Words), corInputFundo)

            CustomInputField("PROPRIETARIO", proprietario, { proprietario = it }, KeyboardOptions(capitalization = KeyboardCapitalization.Words), corInputFundo)

            CustomInputField("CPF", cpf, {
                val digits = it.filter { char -> char.isDigit() }.take(11)
                cpf = formatCpf(digits)
            }, KeyboardOptions(keyboardType = KeyboardType.Number), corInputFundo)

            CustomInputField("PLACA DO VEICULO", placa, {
                val alpha = it.filter { char -> char.isLetterOrDigit() }.take(7).uppercase()
                placa = formatPlaca(alpha)
            }, KeyboardOptions(capitalization = KeyboardCapitalization.Characters), corInputFundo)

            CustomInputField("CHASSI", chassi, { chassi = it.uppercase() }, KeyboardOptions(capitalization = KeyboardCapitalization.Characters), corInputFundo)

            CustomInputField("RENAVAM", renavam, { renavam = it.filter { char -> char.isDigit() }.take(11) }, KeyboardOptions(keyboardType = KeyboardType.Number), corInputFundo)

            Spacer(modifier = Modifier.height(32.dp))

            // BOTÃO DE REGISTRO
            if (!veiculoValidado) {
                Button(
                    onClick = {
                        if (proprietario.isBlank() || cpf.isBlank() || placa.isBlank() || chassi.isBlank() || renavam.isBlank() || nomeUsuario.isBlank()) {
                            showErrorModal = true
                        } else {
                            isLoading = true
                            scope.launch {
                                // CORREÇÃO: Agora envia os 7 parâmetros necessários
                                val result = FirebaseHelper.registrarVeiculoColetor(
                                    nome = nomeUsuario,
                                    email = emailUsuario.ifBlank { "email@naoinformado.com" },
                                    proprietario = proprietario,
                                    cpf = cpf,
                                    placa = placa,
                                    chassi = chassi,
                                    renavam = renavam
                                )
                                isLoading = false
                                if (result.isSuccess) {
                                    showSuccessModal = true
                                    temDadosSalvos = true
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = corBotao),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(0.8f).height(56.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(if (temDadosSalvos) "ATUALIZAR DADOS" else "REGISTRAR VEÍCULO", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text(
                    "Seus dados estão validados e não podem ser alterados pelo app.",
                    color = Color.White.copy(0.6f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        }
    }

    // --- MODAIS ---
    if (showErrorModal) {
        Dialog(onDismissRequest = { showErrorModal = false }) {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0))) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Close, null, tint = Color.Red, modifier = Modifier.size(32.dp))
                    Text("ERRO", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White, thickness = 2.dp)
                    Text("Preencha todos os campos, inclusive seu Nome.", color = Color.Black, textAlign = TextAlign.Center)
                }
            }
        }
    }

    if (showSuccessModal) {
        Dialog(onDismissRequest = { }) {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0))) {
                Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sucesso!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(8.dp))
                    Icon(Icons.Default.Check, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Seus dados foram enviados para análise.", fontSize = 14.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomInputField(label: String, value: String, onValueChange: (String) -> Unit, keyboardOptions: KeyboardOptions, backgroundColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            keyboardOptions = keyboardOptions,
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = backgroundColor,
                unfocusedContainerColor = backgroundColor,
                focusedBorderColor = Color.White.copy(0.5f),
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth(0.9f).height(54.dp)
        )
    }
}

fun formatCpf(cpf: String): String {
    val b = StringBuilder()
    for (i in cpf.indices) {
        b.append(cpf[i])
        if (i == 2 || i == 5) b.append(".")
        if (i == 8) b.append("-")
    }
    return b.toString()
}

fun formatPlaca(placa: String): String {
    val b = StringBuilder()
    for (i in placa.indices) {
        b.append(placa[i])
        if (i == 2 && placa.length > 3) b.append("-")
    }
    return b.toString()
}
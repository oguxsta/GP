package br.unipar.gp.USUARIO

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun EditAddressScreen(
    onBackClick: () -> Unit
) {
    // Padronização GreenPoints
    val corFundoVerde = Color(0xFF16681A)
    val corCampoEscuro = Color(0xFF09360E)
    val corAmareloDestaque = Color(0xFFFBC02D)

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    // Variáveis de Estado
    var rua by remember { mutableStateOf("") }
    var bairro by remember { mutableStateOf("") }
    var cidade by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("") }
    var numero by remember { mutableStateOf("") }
    var cep by remember { mutableStateOf("") }

    var showErrorModal by remember { mutableStateOf(false) }
    var showSuccessModal by remember { mutableStateOf(false) }

    // CARREGAR ENDEREÇO ATUAL
    LaunchedEffect(Unit) {
        val dados = FirebaseHelper.obterDadosUsuarioLogado()
        val enderecoMap = dados?.get("enderecoCompleto") as? Map<String, Any>

        if (enderecoMap != null) {
            rua = enderecoMap["rua"]?.toString() ?: ""
            bairro = enderecoMap["bairro"]?.toString() ?: ""
            cidade = enderecoMap["cidade"]?.toString() ?: ""
            estado = enderecoMap["estado"]?.toString() ?: ""
            numero = enderecoMap["numero"]?.toString() ?: ""
            cep = enderecoMap["cep"]?.toString() ?: ""
        }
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
                .padding(horizontal = 24.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // CABEÇALHO
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White)
                }
                Text(
                    text = "MEU ENDEREÇO",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(48.dp)) // Equilíbrio visual
            }

            Spacer(modifier = Modifier.height(32.dp))

            // FORMULÁRIO (Usando nosso estilo customizado)
            AddressInputField("RUA/AVENIDA", rua, { rua = it }, corCampoEscuro)
            AddressInputField("NÚMERO", numero, { numero = it }, corCampoEscuro, KeyboardType.Number)
            AddressInputField("BAIRRO", bairro, { bairro = it }, corCampoEscuro)
            AddressInputField("CIDADE", cidade, { cidade = it }, corCampoEscuro)
            AddressInputField("ESTADO (UF)", estado, { if (it.length <= 2) estado = it.uppercase() }, corCampoEscuro)
            AddressInputField("CEP", cep, { if (it.length <= 8) cep = it }, corCampoEscuro, KeyboardType.Number)

            Spacer(modifier = Modifier.height(40.dp))

            // BOTÃO SALVAR
            Button(
                onClick = {
                    if (rua.isBlank() || numero.isBlank() || cep.isBlank() || cidade.isBlank()) {
                        showErrorModal = true
                    } else {
                        isLoading = true
                        scope.launch {
                            // No futuro, você pode criar uma função no FirebaseHelper
                            // para salvar especificamente o mapa de endereço.
                            delay(1000) // Simulação
                            isLoading = false
                            showSuccessModal = true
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
                    Text(text = "SALVAR ENDEREÇO", color = corCampoEscuro, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // MODAL ERRO
    if (showErrorModal) {
        AddressStatusModal(
            icon = Icons.Default.Close,
            title = "CAMPOS VAZIOS",
            message = "Preencha o endereço completo para que possamos realizar a coleta.",
            iconColor = Color.Red,
            onDismiss = { showErrorModal = false }
        )
    }

    // MODAL SUCESSO
    if (showSuccessModal) {
        AddressStatusModal(
            icon = Icons.Default.Check,
            title = "SUCESSO",
            message = "Seu endereço foi atualizado com sucesso!",
            iconColor = Color(0xFF4CAF50),
            onDismiss = { showSuccessModal = false }
        )
    }
}

@Composable
fun AddressInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    containerColor: Color,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = label,
            color = Color.White.copy(0.6f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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
fun AddressStatusModal(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    iconColor: Color,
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
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(title, fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.Black)
                Spacer(modifier = Modifier.height(8.dp))
                Text(message, textAlign = TextAlign.Center, color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = iconColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("OK")
                }
            }
        }
    }
}
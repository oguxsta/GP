package br.unipar.gp.USUARIO

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.launch

@Composable
fun PersonalDataScreen(
    onBackClick: () -> Unit
) {
    // Cores GreenPoints
    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)
    val corDestaqueAmarelo = Color(0xFFFBC02D)

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    // Estados dos Campos
    var nome by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var receberNovidades by remember { mutableStateOf(false) }
    var tipoLocal by remember { mutableStateOf("Residência") }

    var mostrarModalErro by remember { mutableStateOf(false) }
    var mostrarModalSucesso by remember { mutableStateOf(false) }

    // Carregar dados iniciais
    LaunchedEffect(Unit) {
        val dados = FirebaseHelper.obterDadosUsuarioLogado()
        nome = dados?.get("nome")?.toString() ?: ""
        email = dados?.get("email")?.toString() ?: FirebaseHelper.usuarioAtual()?.email ?: ""

        // Se houver dados de veiculo/perfil, extraímos o CPF de lá
        val veiculo = dados?.get("veiculo") as? Map<String, Any>
        cpf = veiculo?.get("cpf")?.toString() ?: ""
    }

    Column(modifier = Modifier.fillMaxSize().background(corFundoVerde)) {
        // HEADER
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "Voltar", tint = Color.White)
            }
            Text("Meus Dados", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // AVATAR
            Box(
                modifier = Modifier.size(100.dp).background(corCardEscuro, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(60.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ALTERAR FOTO",
                color = corDestaqueAmarelo,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.clickable { /* Futura Galeria */ }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // INPUTS ESTILIZADOS
            CustomPersonalInput("NOME COMPLETO", nome, { nome = it }, KeyboardType.Text)
            CustomPersonalInput("CPF", cpf, { if (it.length <= 11) cpf = it }, KeyboardType.Number, CpfVisualTransformation())
            CustomPersonalInput("E-MAIL", email, { email = it }, KeyboardType.Email)

            Spacer(modifier = Modifier.height(24.dp))

            // PREFERÊNCIAS
            Text("Tipo de Local", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = tipoLocal == "Residência", onClick = { tipoLocal = "Residência" }, colors = RadioButtonDefaults.colors(selectedColor = corDestaqueAmarelo))
                Text("Residência", color = Color.White)
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(selected = tipoLocal == "Condomínio", onClick = { tipoLocal = "Condomínio" }, colors = RadioButtonDefaults.colors(selectedColor = corDestaqueAmarelo))
                Text("Condomínio", color = Color.White)
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(checked = receberNovidades, onCheckedChange = { receberNovidades = it }, colors = CheckboxDefaults.colors(checkedColor = corDestaqueAmarelo))
                Text("Quero receber novidades por e-mail", color = Color.White, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(40.dp))

            // BOTÃO SALVAR
            Button(
                onClick = {
                    if (nome.isEmpty() || cpf.isEmpty() || email.isEmpty()) {
                        mostrarModalErro = true
                    } else {
                        isLoading = true
                        scope.launch {
                            // Simulando salvamento ou integrando com Helper
                            // Aqui você pode criar uma função 'atualizarDadosPessoais' no Helper se quiser
                            isLoading = false
                            mostrarModalSucesso = true
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = corDestaqueAmarelo),
                shape = RoundedCornerShape(28.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = corCardEscuro, // Verifique se o nome da variável é corCardEscuro ou corCampoEscuro na sua tela
                        strokeWidth = 2.dp
                    )
                }
                else Text("SALVAR ALTERAÇÕES", color = corCardEscuro, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // MODAIS
    if (mostrarModalErro) {
        SimpleModal(Icons.Default.Error, "ERRO", "Preencha CPF e E-mail.", Color.Red) { mostrarModalErro = false }
    }
    if (mostrarModalSucesso) {
        SimpleModal(Icons.Default.CheckCircle, "SUCESSO", "Dados atualizados!", Color(0xFF4CAF50)) { mostrarModalSucesso = false }
    }
}

@Composable
fun CustomPersonalInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    type: KeyboardType,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(label, color = Color.White.copy(0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = type),
            visualTransformation = visualTransformation,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF09360E),
                unfocusedContainerColor = Color(0xFF09360E),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color(0xFFFBC02D)
            ),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun SimpleModal(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, text: String, color: Color, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, null, tint = color, modifier = Modifier.size(48.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text, textAlign = TextAlign.Center, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = color)) {
                    Text("OK")
                }
            }
        }
    }
}

// Mantenha a sua classe CpfVisualTransformation aqui embaixo...
class CpfVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 11) text.text.substring(0..10) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 2 || i == 5) out += "."
            if (i == 8) out += "-"
        }

        val cpfOffsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 2) return offset
                if (offset <= 5) return offset + 1
                if (offset <= 8) return offset + 2
                if (offset <= 11) return offset + 3
                return out.length
            }
            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 3) return offset
                if (offset <= 7) return offset - 1
                if (offset <= 11) return offset - 2
                if (offset <= 14) return offset - 3
                return 11
            }
        }
        return TransformedText(AnnotatedString(out), cpfOffsetTranslator)
    }
}
package br.unipar.gp.Admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import com.google.firebase.firestore.FieldValue

@Composable
fun ValidarVeiculoScreen(veiculoId: String, onBackClick: () -> Unit) {
    val context = LocalContext.current
    var dadosUsuario by remember { mutableStateOf<Map<String, Any>?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(veiculoId) {
        FirebaseHelper.getFirestore().collection("usuarios").document(veiculoId).get()
            .addOnSuccessListener { doc ->
                dadosUsuario = doc.data
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Erro ao carregar dados", Toast.LENGTH_SHORT).show()
            }
    }

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
    } else {
        // Extrai o mapa 'veiculo'
        val veiculoMap = dadosUsuario?.get("veiculo") as? Map<String, Any>

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF116415))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("DETALHES DO VEÍCULO", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)

            Spacer(Modifier.height(20.dp))

            // SEÇÃO COLETOR (Dados na raiz do documento)
            InfoCard(titulo = "COLETOR") {
                // Verifique no seu Firebase se o campo chama-se 'nome' ou 'nomeCompleto'
                InfoItem("NOME", dadosUsuario?.get("nome")?.toString() ?: "N/A")
                InfoItem("EMAIL", dadosUsuario?.get("email")?.toString() ?: "N/A")
            }

            // SEÇÃO PROPRIETÁRIO (Cuidado: no seu banco está 'propritario' sem o 'e')
            InfoCard(titulo = "PROPRIETÁRIO") {
                InfoItem("NOME", veiculoMap?.get("proprietario")?.toString() ?: "N/A")
                InfoItem("CPF", veiculoMap?.get("cpf")?.toString() ?: "N/A")
            }

            // SEÇÃO VEÍCULO (placa, chassi, renavam)
            InfoCard(titulo = "VEÍCULO") {
                InfoItem("PLACA", veiculoMap?.get("placa")?.toString() ?: "N/A")
                InfoItem("CHASSI", veiculoMap?.get("chassi")?.toString() ?: "N/A")
                InfoItem("RENAVAM", veiculoMap?.get("renavam")?.toString() ?: "N/A")
            }

            Spacer(Modifier.height(24.dp))

            // BOTÃO APROVAR
            Button(
                onClick = {
                    FirebaseHelper.getFirestore().collection("usuarios").document(veiculoId)
                        .update("veiculoValidado", true)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Veículo aprovado!", Toast.LENGTH_SHORT).show()
                            onBackClick()
                        }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF85)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("APROVAR VEÍCULO", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(12.dp))

            // BOTÃO REJEITAR (Deleta o objeto veiculo para permitir novo cadastro)
            Button(
                onClick = {
                    FirebaseHelper.getFirestore().collection("usuarios").document(veiculoId)
                        .update("veiculo", FieldValue.delete())
                        .addOnSuccessListener {
                            Toast.makeText(context, "Cadastro rejeitado e dados excluídos!", Toast.LENGTH_SHORT).show()
                            onBackClick()
                        }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("REJEITAR / EXCLUIR DADOS", color = Color.White, fontWeight = FontWeight.Bold)
            }

            TextButton(onClick = onBackClick) {
                Text("CANCELAR E VOLTAR", color = Color.White)
            }
        }
    }
}

@Composable
fun InfoCard(titulo: String, content: @Composable ColumnScope.() -> Unit) {
    Text(titulo, color = Color.White.copy(0.7f), fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(start = 4.dp))
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun InfoItem(label: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text("$label: ", color = Color(0xFF8CC63F), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(valor, color = Color.White, fontSize = 14.sp)
    }
}
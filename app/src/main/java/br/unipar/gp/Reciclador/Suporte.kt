package br.unipar.gp.Reciclador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SuporteScreen(onBackClick: () -> Unit) {
    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- HEADER ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.background(Color.White.copy(0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Suporte GreenPoints",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- ILUSTRAÇÃO/ÍCONE CENTRAL ---
            Icon(
                Icons.Default.SupportAgent,
                contentDescription = null,
                tint = corAmarela,
                modifier = Modifier.size(80.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Como podemos ajudar você hoje?",
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- CARD DE CONTATOS ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = corCardEscuro)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    ItemSuporte(
                        icone = Icons.Default.Phone,
                        titulo = "Telefones",
                        descricao = "(45) 99123-4567\n(45) 3055-1234"
                    )

                    Divider(color = Color.White.copy(0.1f), modifier = Modifier.padding(vertical = 16.dp))

                    ItemSuporte(
                        icone = Icons.Default.Email,
                        titulo = "E-mail",
                        descricao = "suporte@greenpoints.eco.br"
                    )

                    Divider(color = Color.White.copy(0.1f), modifier = Modifier.padding(vertical = 16.dp))

                    ItemSuporte(
                        icone = Icons.Default.Schedule,
                        titulo = "Horário de Atendimento",
                        descricao = "Segunda a Sexta: 08:00 às 18:00\nSábado: 08:00 às 12:00"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- MENSAGEM DE APOIO ---
            Surface(
                color = corAmarela.copy(0.1f),
                shape = RoundedCornerShape(16.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy()
            ) {
                Text(
                    text = "Conte com nossa equipe para dúvidas sobre validação de pontos, parcerias ou problemas técnicos.",
                    modifier = Modifier.padding(16.dp),
                    color = Color.White.copy(0.8f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = corAmarela),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("RETORNAR AO MENU", color = corCardEscuro, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ItemSuporte(icone: ImageVector, titulo: String, descricao: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icone, null, tint = Color(0xFF8CC63F), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(titulo, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(descricao, color = Color.White.copy(0.7f), fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}
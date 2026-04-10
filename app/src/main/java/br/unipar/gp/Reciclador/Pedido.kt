package br.unipar.gp.Reciclador

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Modelo de Dados para o Pedido
data class Pedido(
    val id: String,
    val pontos: Int,
    val status: StatusPedido
)

enum class StatusPedido {
    PENDENTE, CONCLUIDO
}

@Composable
fun HistoryScreen(
    onBackClick: () -> Unit,
    onPedidoClick: (String) -> Unit // Passamos o ID do pedido clicado para abrir os detalhes
) {
    // Cores base
    val corFundoVerde = Color(0xFF1B8721)

    // Lista simulada (Mock) igual ao teu wireframe
    val listaPedidos = listOf(
        Pedido("30130", 55, StatusPedido.PENDENTE),
        Pedido("30124", 35, StatusPedido.CONCLUIDO),
        Pedido("30123", 45, StatusPedido.CONCLUIDO),
        Pedido("30122", 20, StatusPedido.CONCLUIDO),
        Pedido("30121", 20, StatusPedido.CONCLUIDO)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // CABEÇALHO
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .background(Color.White, shape = CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Voltar",
                        tint = corFundoVerde
                    )
                }
                Text(
                    text = "Pedidos",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Divider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp)

            // LISTA DE PEDIDOS (O "FlatList" do Jetpack Compose)
            if (listaPedidos.isEmpty()) {
                // Empty State
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Você ainda não realizou coletas.",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(listaPedidos) { pedido ->
                        PedidoCard(pedido = pedido, onClick = { onPedidoClick(pedido.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun PedidoCard(pedido: Pedido, onClick: () -> Unit) {
    val corCardEscuro = Color(0xFF126316)
    val isPendente = pedido.status == StatusPedido.PENDENTE

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = corCardEscuro),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // TAG DE STATUS (Pendente ou Concluído)
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .background(Color(0xFF2C2C2C), shape = RoundedCornerShape(12.dp))
                    .border(
                        width = 1.dp,
                        color = if (isPendente) Color(0xFFAFB42B) else Color(0xFF4CAF50),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = pedido.status.name,
                    color = if (isPendente) Color(0xFFDCE775) else Color(0xFF81C784),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // CONTEÚDO PRINCIPAL DO CARD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Pontos (Círculo Branco)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+${pedido.pontos}",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Texto do Pedido
                Text(
                    text = "PEDIDO #${pedido.id}",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                // Ícone de Ação (Lápis ou Check)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFF2C2C2C), shape = CircleShape)
                        .border(
                            width = 2.dp,
                            color = if (isPendente) Color.Gray else Color(0xFF4CAF50),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPendente) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Default.Check, contentDescription = "Concluído", tint = Color(0xFF81C784), modifier = Modifier.size(24.dp))
                    }
                }
            }

            // Se for pendente, mostra o ícone da lixeira como no design
            if (isPendente) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .background(Color.LightGray, shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = Color.Red, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    HistoryScreen(onBackClick = {}, onPedidoClick = {})
}
package br.unipar.gp.USUARIO

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MyDataScreen(
    onBackClick: () -> Unit,
    onPersonalDataClick: () -> Unit,
    onAddressesClick: () -> Unit,
    onPasswordClick: () -> Unit
) {
    // Padronização de Cores GreenPoints
    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)
    val corDestaqueAmarelo = Color(0xFFFBC02D)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 32.dp, start = 8.dp, end = 8.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Voltar",
                    tint = Color.White
                )
            }

            Text(
                text = "Meus Dados",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // CORPO: Opções em Cards para melhor "clicabilidade"
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ItemMenuDados(
                titulo = "Dados Pessoais",
                subtitulo = "Nome, e-mail e foto",
                corDestaque = corDestaqueAmarelo,
                onClick = onPersonalDataClick
            )

            ItemMenuDados(
                titulo = "Meus Endereços",
                subtitulo = "Gerenciar locais de coleta",
                corDestaque = corDestaqueAmarelo,
                onClick = onAddressesClick
            )

            ItemMenuDados(
                titulo = "Segurança",
                subtitulo = "Alterar sua senha atual",
                corDestaque = corDestaqueAmarelo,
                onClick = onPasswordClick
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // RODAPÉ: Ilustração Decorativa
        Icon(
            imageVector = Icons.Default.Recycling,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.15f),
            modifier = Modifier
                .size(180.dp)
                .padding(bottom = 40.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemMenuDados(
    titulo: String,
    subtitulo: String,
    corDestaque: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)) // corCardEscuro
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
                Text(
                    text = subtitulo,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = corDestaque,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
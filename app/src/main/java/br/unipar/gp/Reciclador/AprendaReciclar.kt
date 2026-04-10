package br.unipar.gp.Reciclador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun LearnRecycleScreen(onBackClick: () -> Unit) {
    val corFundoVerde = Color(0xFF16681A) // Verde escuro de fundo

    // Configuração do Carrossel (Pager) com 2 páginas
    val pagerState = rememberPagerState(pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoVerde)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // O Carrossel que ocupa o espaço principal
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> TextInfoPage() // Página 1: Textos Informativos
                    1 -> PointsTablePage() // Página 2: Tabela de Pontos
                }
            }

            // Rodapé de Navegação (Botões igual à imagem)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, start = 24.dp, end = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botão Voltar/Anterior
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (pagerState.currentPage > 0) {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            } else {
                                onBackClick()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF09360E)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(56.dp).weight(1f)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                }

                Spacer(modifier = Modifier.width(20.dp))

                // Botão Próximo
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (pagerState.currentPage < 1) {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF09360E)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(56.dp).weight(1f),
                    enabled = pagerState.currentPage < 1
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun TextInfoPage() {
    val corCardInterno = Color(0xFF0D4612) // Verde levemente diferente para o card

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .background(corCardInterno, shape = RoundedCornerShape(28.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Aprenda a Reciclar",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Reciclar é importante porque ajuda a diminuir a quantidade de lixo nos aterros, preserva os recursos naturais, economiza energia na produção de novos materiais e ainda contribui para reduzir a poluição. Além disso, gera empregos e renda para muitas pessoas que trabalham na cadeia de reciclagem, promovendo sustentabilidade e qualidade de vida para todos.",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            InfoSection(title = "Recicláveis:", content = "A limpeza e separação dos materiais é importante para não prejudicar a reciclagem e o trabalho dos catadores.")
            InfoSection(title = "Orgânico:", content = "Tudo que pode ser reaproveitado e/ou compostado (cascas, podas e restos de comida).")
            InfoSection(title = "Rejeito:", content = "Material que não pode ser reciclado ou compostado (papel higiênico, fraldas, adesivos).")
        }
    }
}

@Composable
fun PointsTablePage() {
    val corCardInterno = Color(0xFF0D4612)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .background(corCardInterno, shape = RoundedCornerShape(28.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Pontuação a\ncada saco de\n100L",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Simulação da Imagem (Saco de Lixo)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(140.dp)
                    .background(Color.Gray.copy(0.3f), shape = RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Aqui você pode colocar um Image() com a foto do saco de lixo
                Icon(Icons.Default.Inventory, null, tint = Color.White, modifier = Modifier.size(60.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tabela de Pontos idêntica à imagem
            MaterialPointCard(icon = Icons.Default.WineBar, text = "Vidro: 20 pontos", backgroundColor = Color(0xFF00C853))
            Spacer(modifier = Modifier.height(14.dp))
            MaterialPointCard(icon = Icons.Default.Layers, text = "Papel: 40 pontos", backgroundColor = Color(0xFF1565C0))
            Spacer(modifier = Modifier.height(14.dp))
            MaterialPointCard(icon = Icons.Default.LocalDrink, text = "Plástico: 60 pontos", backgroundColor = Color(0xFFD50000))
            Spacer(modifier = Modifier.height(14.dp))
            MaterialPointCard(icon = Icons.Default.StayCurrentPortrait, text = "Metal: 100 pontos", backgroundColor = Color(0xFFFFD600), textColor = Color.Black)
        }
    }
}

@Composable
fun InfoSection(title: String, content: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = content, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun MaterialPointCard(icon: ImageVector, text: String, backgroundColor: Color, textColor: Color = Color.White) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        modifier = Modifier.fillMaxWidth().height(60.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = textColor, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = text, color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
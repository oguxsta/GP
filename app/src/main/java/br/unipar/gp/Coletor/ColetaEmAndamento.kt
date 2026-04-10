package br.unipar.gp.Coletor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper.calcularDistancia
import kotlinx.coroutines.delay

@Composable
fun ColetaEmAndamentoScreen(onFinalizarClick: (distancia: Double, pontos: Int, tempo: String) -> Unit) {
    val corFundo = Color(0xFF16681A)
    val corCard = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    var segundos by remember { mutableLongStateOf(0L) }
    var empresaSelecionada by remember { mutableStateOf<EmpresaDespache?>(null) }
    var coletaIniciada by remember { mutableStateOf(false) }

    // Simulação Toledo - PR
    val minhaLat = -24.7249
    val minhaLon = -53.7413

    // Cronômetro Reativo
    LaunchedEffect(coletaIniciada) {
        if (coletaIniciada) {
            while (true) {
                delay(1000)
                segundos++
            }
        }
    }

    val tempoFormatado = remember(segundos) {
        val h = segundos / 3600
        val m = (segundos % 3600) / 60
        val s = segundos % 60
        if (h > 0) String.format("%02d:%02d:%02d", h, m, s)
        else String.format("%02d:%02d", m, s)
    }

    val empresasDescarte = remember {
        listOf(
            EmpresaDespache("1", "EcoPonto Jd. Porto Alegre", -24.7088, -53.7255),
            EmpresaDespache("2", "Recicla Toledo Sul", -24.7450, -53.7580),
            EmpresaDespache("3", "Central de Resíduos Oeste", -24.7150, -53.7800)
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(corFundo).padding(20.dp)) {

        // Header do Tempo
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = corCard),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (coletaIniciada) "TEMPO EM MOVIMENTO" else "AGUARDANDO INÍCIO",
                    color = Color.White.copy(0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(tempoFormatado, color = corAmarela, fontSize = 48.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            if (!coletaIniciada) "SELECIONE O DESTINO DO DESCARTE:" else "DESTINO DEFINIDO:",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        LazyColumn(
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(empresasDescarte) { empresa ->
                val dist = calcularDistancia(minhaLat, minhaLon, empresa.lat, empresa.lon)
                val pontos = (dist * 100).toInt().coerceAtLeast(10) // Mínimo de 10 pontos
                val selecionada = empresaSelecionada?.id == empresa.id

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selecionada) Color(0xFF1B5E20) else corCard
                    ),
                    // Se já iniciou, não pode mais trocar de empresa para evitar fraudes de pontos
                    onClick = {
                        if (!coletaIniciada) {
                            empresaSelecionada = empresa.copy(
                                distanciaCalculada = dist,
                                pontosCalculados = pontos
                            )
                        }
                    }
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (selecionada) Icons.Default.CheckCircle else Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = if (selecionada) corAmarela else Color.White.copy(0.5f)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(empresa.nome, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(String.format("%.2f km de distância", dist), color = Color.White.copy(0.6f), fontSize = 12.sp)
                        }
                        Text("+$pontos GP", color = corAmarela, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                }
            }
        }

        // Botão de Ação
        if (empresaSelecionada != null) {
            Button(
                onClick = {
                    if (!coletaIniciada) {
                        coletaIniciada = true
                    } else {
                        // Passando os dados calculados para a MainActivity salvar no Firestore
                        onFinalizarClick(
                            empresaSelecionada!!.distanciaCalculada,
                            empresaSelecionada!!.pontosCalculados,
                            tempoFormatado
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = corAmarela),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = if (!coletaIniciada) "INICIAR PERCURSO AGORA" else "FINALIZAR E SOLICITAR PONTOS",
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

data class EmpresaDespache(
    val id: String,
    val nome: String,
    val lat: Double,
    val lon: Double,
    val distanciaCalculada: Double = 0.0,
    val pontosCalculados: Int = 0
)
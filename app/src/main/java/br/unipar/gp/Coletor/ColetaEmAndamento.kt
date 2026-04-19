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
import br.unipar.gp.SERVICE.FirebaseHelper
import br.unipar.gp.SERVICE.FirebaseHelper.calcularDistancia
import kotlinx.coroutines.delay

@Composable
fun ColetaEmAndamentoScreen(onFinalizarClick: (Double, Int, String) -> Unit) {
    val corFundo = Color(0xFF16681A)
    val corCard = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    var segundos by remember { mutableLongStateOf(0L) }

    // FIX: Especificando o tipo explicitamente para evitar erros de inferência
    var empresaSelecionada by remember { mutableStateOf<EmpresaDespache?>(null) }
    var coletaIniciada by remember { mutableStateOf(false) }
    var empresasDoAdmin by remember { mutableStateOf<List<EmpresaDespache>>(emptyList()) }

    // Simulação da posição do coletor (Toledo)
    val minhaLat = -24.7249
    val minhaLon = -53.7413

    // Busca em tempo real da coleção empresas_descartes
    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("empresas_descarte")
            .addSnapshotListener { snapshot, _ ->
                val lista = snapshot?.documents?.mapNotNull { doc ->
                    val latVal = doc.get("lat")?.toString()?.toDoubleOrNull() ?: 0.0
                    val lonVal = doc.get("lon")?.toString()?.toDoubleOrNull() ?: 0.0

                    val dist = calcularDistancia(minhaLat, minhaLon, latVal, lonVal)
                    val pts = (dist * 100).toInt().coerceAtLeast(10)

                    EmpresaDespache(
                        id = doc.id,
                        nome = doc.getString("nome") ?: "Destino",
                        lat = latVal,
                        lon = lonVal,
                        distanciaCalculada = dist,
                        pontosCalculados = pts
                    )
                }?.sortedBy { it.distanciaCalculada } ?: emptyList()

                empresasDoAdmin = lista
            }
    }

    // Cronômetro de coleta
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

    Column(modifier = Modifier.fillMaxSize().background(corFundo).padding(20.dp)) {

        // CARD DO TIMER
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = corCard),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (coletaIniciada) "TEMPO EM MOVIMENTO" else "AGUARDANDO INÍCIO",
                    color = Color.White.copy(0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(tempoFormatado, color = corAmarela, fontSize = 48.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("SELECIONE O DESTINO:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

        // LISTA DE DESTINOS DO ADMIN
        LazyColumn(
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(empresasDoAdmin) { empresa ->
                val selecionada = empresaSelecionada?.id == empresa.id
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selecionada) Color(0xFF1B5E20) else corCard
                    ),
                    onClick = { if (!coletaIniciada) empresaSelecionada = empresa }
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
                            Text(String.format("%.2f km", empresa.distanciaCalculada), color = Color.White.copy(0.6f), fontSize = 12.sp)
                        }
                        Text("+${empresa.pontosCalculados} GP", color = corAmarela, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                }
            }
        }

        // BOTÃO DE AÇÃO
        val selecionadaAtual = empresaSelecionada // Cópia local para permitir Smart Cast
        if (selecionadaAtual != null) {
            Button(
                onClick = {
                    if (!coletaIniciada) {
                        coletaIniciada = true
                    } else {
                        // Enviando os dados calculados para a MainActivity salvar
                        onFinalizarClick(
                            selecionadaAtual.distanciaCalculada,
                            selecionadaAtual.pontosCalculados,
                            tempoFormatado
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = corAmarela),
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (!coletaIniciada) "INICIAR PERCURSO" else "FINALIZAR COLETA",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
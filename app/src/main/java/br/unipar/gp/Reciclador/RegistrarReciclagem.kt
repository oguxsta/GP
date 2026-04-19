package br.unipar.gp.Reciclador

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.unipar.gp.SERVICE.FirebaseHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun RegisterRecyclingScreen(
    onBackClick: () -> Unit,
    pedidoId: String? = null
) {
    val corFundoVerde = Color(0xFF16681A)
    val corCardEscuro = Color(0xFF09360E)
    val corAcentuacaoAmarela = Color(0xFFFBC02D)
    val corDivider = Color.White.copy(alpha = 0.15f)

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    var vidroCount by remember { mutableStateOf(0) }
    var plasticoCount by remember { mutableStateOf(0) }
    var metalCount by remember { mutableStateOf(0) }
    var papelCount by remember { mutableStateOf(0) }
    var showSuccessModal by remember { mutableStateOf(false) }
    var locationText by remember { mutableStateOf("Toledo, PR - Centro") }

    // Calculador de Pontos em Tempo Real
    val pontosTotais = (vidroCount * 20) + (papelCount * 40) + (plasticoCount * 60) + (metalCount * 100)

    // Efeito para carregar dados caso seja EDIÇÃO
    LaunchedEffect(pedidoId) {
        if (pedidoId != null) {
            try {
                val doc = FirebaseHelper.getFirestore().collection("pedidos").document(pedidoId).get().await()
                locationText = doc.getString("endereco") ?: "Endereço não encontrado"
                val materiais = doc.get("materiais") as? Map<String, Any>
                materiais?.let {
                    vidroCount = (it["vidro"] as? Number)?.toInt() ?: 0
                    plasticoCount = (it["plastico"] as? Number)?.toInt() ?: 0
                    metalCount = (it["metal"] as? Number)?.toInt() ?: 0
                    papelCount = (it["papel"] as? Number)?.toInt() ?: 0
                }
            } catch (e: Exception) { e.printStackTrace() }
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally // CORRIGIDO: Alignment em vez de Arrangement
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // CARD DE EXIBIÇÃO DE PONTOS
            Card(
                colors = CardDefaults.cardColors(containerColor = corAcentuacaoAmarela),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Star, null, tint = corCardEscuro)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Total: $pontosTotais Pontos",
                        color = corCardEscuro,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                }
            }

            Text(
                text = if (pedidoId == null) "Nova Coleta" else "Editar Coleta",
                color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(32.dp))

            // SELEÇÃO DE MATERIAIS
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = corCardEscuro),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    CounterRow("Vidro (20pts)", vidroCount, { vidroCount++ }, { if (vidroCount > 0) vidroCount-- }, Icons.Outlined.Eco)
                    CounterRow("Papel (40pts)", papelCount, { papelCount++ }, { if (papelCount > 0) papelCount-- }, Icons.Outlined.Eco)
                    CounterRow("Plástico (60pts)", plasticoCount, { plasticoCount++ }, { if (plasticoCount > 0) plasticoCount-- }, Icons.Outlined.Eco)
                    CounterRow("Metal (100pts)", metalCount, { metalCount++ }, { if (metalCount > 0) metalCount-- }, Icons.Outlined.Eco)

                    Spacer(modifier = Modifier.height(32.dp))

                    Text("Adicionar foto (Opcional)", color = Color.White.copy(0.7f), fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(corDivider, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { /* Abrir Camera */ }
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AddAPhoto, null, tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // LOCALIZAÇÃO
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Icon(Icons.Outlined.LocationOn, null, tint = corAcentuacaoAmarela, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(locationText, color = Color.White, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { locationText = "Lat: -24.722, Lon: -53.743" },
                modifier = Modifier.fillMaxWidth(0.9f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Capturar Endereço Atual")
            }

            Spacer(modifier = Modifier.height(40.dp))

            // BOTÕES DE AÇÃO
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.height(56.dp).weight(1f),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Cancelar")
                }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = {
                        isLoading = true
                        scope.launch {
                            val result = if (pedidoId == null) {
                                FirebaseHelper.registrarPedidoReciclagem(
                                    vidroCount, plasticoCount, metalCount, papelCount,
                                    locationText, pontosTotais
                                )
                            } else {
                                // CORREÇÃO: Passando todos os parâmetros exigidos pelo novo FirebaseHelper
                                FirebaseHelper.atualizarPedidoReciclagem(
                                    pedidoId = pedidoId,
                                    vidro = vidroCount,
                                    plastico = plasticoCount,
                                    metal = metalCount,
                                    papel = papelCount,
                                    endereco = locationText,
                                    novosPontos = pontosTotais
                                )
                            }
                            isLoading = false
                            if (result.isSuccess) showSuccessModal = true
                        }
                    },
                    modifier = Modifier.height(56.dp).weight(1f),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = corAcentuacaoAmarela,
                        contentColor = corCardEscuro
                    ),
                    enabled = (vidroCount + plasticoCount + metalCount + papelCount) > 0 && !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = corCardEscuro, strokeWidth = 2.dp)
                    } else {
                        Text(if (pedidoId == null) "Enviar Pedido" else "Salvar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // MODAL DE SUCESSO
    if (showSuccessModal) {
        Dialog(onDismissRequest = { }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally // CORRETO
                ) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if(pedidoId == null) "Registrado!" else "Atualizado!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text("Pontos Estimados: $pontosTotais GP", color = Color.Gray, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun CounterRow(nome: String, count: Int, onAdd: () -> Unit, onRemove: () -> Unit, iconeMaterial: ImageVector) {
    val corCount = if (count > 0) Color(0xFFFBC02D) else Color.White
    Row(
        modifier = Modifier.fillMaxWidth().height(60.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(iconeMaterial, null, tint = Color.White.copy(0.5f), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(nome, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onRemove, enabled = count > 0) {
                Icon(
                    Icons.Default.RemoveCircleOutline,
                    null,
                    tint = if (count > 0) Color.White else Color.White.copy(0.3f)
                )
            }
            Text(count.toString(), color = corCount, fontSize = 20.sp, fontWeight = FontWeight.Black)
            IconButton(onClick = onAdd) {
                Icon(Icons.Default.AddCircleOutline, null, tint = Color.White)
            }
        }
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
}
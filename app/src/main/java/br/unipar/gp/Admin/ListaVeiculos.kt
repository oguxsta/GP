package br.unipar.gp.Admin

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListarValidacoesVeiculoScreen(onBackClick: () -> Unit, onItemClick: (String) -> Unit) {
    val corFundoVerde = Color(0xFF116415)
    val corCardEscuro = Color(0xFF09360E)

    var listaVeiculos by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("usuarios")
            .whereEqualTo("veiculoValidado", false) // Filtro boolean correto
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ERRO_FIREBASE", error.message.toString())
                    isLoading = false
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    listaVeiculos = snapshot.documents.map { doc ->
                        doc.data?.plus("id" to doc.id) ?: emptyMap()
                    }.filter { it.containsKey("veiculo") } // Filtra se o objeto 'veiculo' existe
                }
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("VALIDAÇÕES PENDENTES", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = corCardEscuro)
            )
        },
        containerColor = corFundoVerde
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color.White)
            } else if (listaVeiculos.isEmpty()) {
                Text(
                    "Nenhum veículo aguardando validação",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White.copy(alpha = 0.7f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listaVeiculos) { usuario ->
                        // Extraímos o mapa interno 'veiculo' que vimos no seu Firebase
                        val dadosVeiculo = usuario["veiculo"] as? Map<String, Any>

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = corCardEscuro),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onItemClick(usuario["id"].toString()) }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    // Nome do usuário (está na raiz do documento)
                                    Text(
                                        text = usuario["nome"]?.toString()?.uppercase() ?: "COLETOR",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    // Placa (está dentro do objeto 'veiculo')
                                    Text(
                                        text = "PLACA: ${dadosVeiculo?.get("placa") ?: "---"}",
                                        color = Color(0xFF8CC63F),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    // Proprietário (está como 'propritario' no seu banco)
                                    Text(
                                        text = "PROPRIETÁRIO: ${dadosVeiculo?.get("proprietario") ?: "Não informado"}",
                                        color = Color.LightGray,
                                        fontSize = 12.sp
                                    )
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
package br.unipar.gp.Coletor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

// DEFINIÇÃO ÚNICA DA DATA CLASS PARA O PROJETO INTEIRO
data class EmpresaDespache(
    val id: String = "",
    val nome: String = "",
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val distanciaCalculada: Double = 0.0,
    val pontosCalculados: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DescarteScreen(onBackClick: () -> Unit) {
    val corFundo = Color(0xFF16681A)
    val corCard = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    // Especificando o tipo explicitamente para evitar o erro "Cannot infer type"
    var listaEmpresas by remember { mutableStateOf<List<EmpresaDespache>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val toledoPos = LatLng(-24.7249, -53.7413)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(toledoPos, 13f)
    }

    LaunchedEffect(Unit) {
        // Busca na coleção correta definida por você: empresas_descartes
        FirebaseHelper.getFirestore().collection("empresas_descarte")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }

                val empresas = snapshot?.documents?.mapNotNull { doc ->
                    // Conversão ultra segura de tipos (String/Double para Double)
                    val latVal = doc.get("lat")?.toString()?.toDoubleOrNull() ?: 0.0
                    val lonVal = doc.get("lon")?.toString()?.toDoubleOrNull() ?: 0.0

                    EmpresaDespache(
                        id = doc.id,
                        nome = doc.getString("nome") ?: "Local sem nome",
                        lat = latVal,
                        lon = lonVal
                        // distancia e pontos aqui ficam como padrão 0.0 / 0
                    )
                } ?: emptyList()

                listaEmpresas = empresas
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PONTOS DE DESCARTE", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = corCard)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(corFundo)) {

            // MAPA (Topo)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    listaEmpresas.forEach { empresa ->
                        if (empresa.lat != 0.0) {
                            Marker(
                                state = MarkerState(position = LatLng(empresa.lat, empresa.lon)),
                                title = empresa.nome
                            )
                        }
                    }
                }

                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = corAmarela)
                    }
                }
            }

            // LISTA (Base)
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = corFundo)
            ) {
                LazyColumn(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("LOCAIS DISPONÍVEIS", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    if (listaEmpresas.isEmpty() && !isLoading) {
                        item {
                            Text("Nenhum local cadastrado pelo administrador.", color = Color.White.copy(0.5f), fontSize = 12.sp)
                        }
                    }

                    items(listaEmpresas) { empresa ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = corCard)
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = corAmarela)
                                Spacer(Modifier.width(12.dp))
                                Text(empresa.nome, color = Color.White, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
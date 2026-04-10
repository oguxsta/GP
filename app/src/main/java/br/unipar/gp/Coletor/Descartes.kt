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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DescarteScreen(onBackClick: () -> Unit) {
    val corFundo = Color(0xFF16681A)
    val corCard = Color(0xFF09360E)
    val corAmarela = Color(0xFFFBC02D)

    var listaEmpresas by remember { mutableStateOf<List<EmpresaDespache>>(emptyList()) }

    val toledoPos = LatLng(-24.7249, -53.7413)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(toledoPos, 13f)
    }

    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("empresas_descarte")
            .addSnapshotListener { snapshot, _ ->
                val empresas = snapshot?.documents?.mapNotNull { doc ->
                    EmpresaDespache(
                        id = doc.id,
                        nome = doc.getString("nome") ?: "",
                        lat = doc.getDouble("lat") ?: 0.0,
                        lon = doc.getDouble("lon") ?: 0.0
                    )
                } ?: emptyList()

                // Mockup caso o banco esteja vazio
                listaEmpresas = if (empresas.isEmpty()) {
                    listOf(
                        EmpresaDespache("1", "EcoPonto Jd. Porto Alegre", -24.7088, -53.7255),
                        EmpresaDespache("2", "Recicla Toledo Sul", -24.7450, -53.7580),
                        EmpresaDespache("3", "Central de Resíduos Oeste", -24.7150, -53.7800)
                    )
                } else empresas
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
            // MAPA
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    listaEmpresas.forEach { empresa ->
                        Marker(
                            state = MarkerState(position = LatLng(empresa.lat, empresa.lon)),
                            title = empresa.nome
                        )
                    }
                }
            }

            // LISTA
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = corFundo)
            ) {
                LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { Text("LOCAIS PARA ENTREGA", color = Color.White, fontWeight = FontWeight.Bold) }
                    items(listaEmpresas) { empresa ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = corCard)
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = corAmarela)
                                Spacer(Modifier.width(12.dp))
                                Text(empresa.nome, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
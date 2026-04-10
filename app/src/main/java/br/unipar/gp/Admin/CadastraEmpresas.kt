package br.unipar.gp.Admin

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.SERVICE.FirebaseHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GerenciarEmpresasScreen(onBackClick: () -> Unit) {
    val corFundo = Color(0xFF116415)
    val context = LocalContext.current

    // Estados
    var empresas by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var exibindoFormulario by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    // Bloqueia o botão voltar do Android para fechar o formulário se ele estiver aberto
    BackHandler(enabled = exibindoFormulario) {
        exibindoFormulario = false
    }

    // Busca empresas em tempo real
    LaunchedEffect(Unit) {
        FirebaseHelper.getFirestore().collection("empresas_descarte")
            .addSnapshotListener { snapshot, _ ->
                empresas = snapshot?.documents?.map { it.data?.plus("id" to it.id) ?: emptyMap() } ?: emptyList()
                isLoading = false
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("GERENCIAR EMPRESAS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF09360E))
                )
            },
            floatingActionButton = {
                if (!exibindoFormulario) {
                    FloatingActionButton(
                        onClick = { exibindoFormulario = true },
                        containerColor = Color(0xFFFBC02D)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Nova Empresa", tint = Color(0xFF09360E))
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding).background(corFundo)) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color.White)
                } else if (empresas.isEmpty()) {
                    Text("Nenhuma empresa cadastrada", color = Color.White.copy(0.6f), modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(empresas) { empresa ->
                            ItemEmpresaAdmin(empresa)
                        }
                    }
                }
            }
        }

        // --- FORMULÁRIO EM OVERLAY (ANIMAÇÃO DE SUBIDA) ---
        AnimatedVisibility(
            visible = exibindoFormulario,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF0D4612)
            ) {
                FormularioEmpresaContent(
                    onSucesso = { exibindoFormulario = false },
                    onCancelar = { exibindoFormulario = false }
                )
            }
        }
    }
}

@Composable
fun ItemEmpresaAdmin(empresa: Map<String, Any>) {
    val id = empresa["id"].toString()
    val nome = empresa["nome"].toString()
    val materiais = empresa["materiais"] as? Map<String, Int> ?: emptyMap()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09360E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(nome, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    text = "Materiais: ${materiais.keys.joinToString(", ")}",
                    color = Color(0xFF8CC63F),
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = {
                FirebaseHelper.getFirestore().collection("empresas_descarte").document(id).delete()
            }) {
                Icon(Icons.Default.Delete, null, tint = Color.Red)
            }
        }
    }
}

@Composable
fun FormularioEmpresaContent(onSucesso: () -> Unit, onCancelar: () -> Unit) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Estados
    var nome by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("") }
    var lon by remember { mutableStateOf("") }

    // Materiais
    var papel by remember { mutableStateOf(false) }
    var pPapel by remember { mutableStateOf("10") }
    var metal by remember { mutableStateOf(false) }
    var pMetal by remember { mutableStateOf("15") }
    var plastico by remember { mutableStateOf(false) }
    var pPlastico by remember { mutableStateOf("12") }
    var vidro by remember { mutableStateOf(false) }
    var pVidro by remember { mutableStateOf("20") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(scrollState)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancelar) {
                Icon(Icons.Default.Close, null, tint = Color.White)
            }
            Text("NOVA EMPRESA", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = nome, onValueChange = { nome = it },
            label = { Text("Nome da Empresa", color = Color.White) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = lat, onValueChange = { lat = it }, label = { Text("Lat") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = lon, onValueChange = { lon = it }, label = { Text("Lon") }, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))
        Text("MATERIAIS E PONTOS", color = Color(0xFFFBC02D), fontWeight = FontWeight.Bold)

        MaterialRow("Papel", papel, pPapel, { papel = it }, { pPapel = it })
        MaterialRow("Metal", metal, pMetal, { metal = it }, { pMetal = it })
        MaterialRow("Plástico", plastico, pPlastico, { plastico = it }, { pPlastico = it })
        MaterialRow("Vidro", vidro, pVidro, { vidro = it }, { pVidro = it })

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                if (nome.isEmpty()) return@Button
                val matMap = mutableMapOf<String, Int>()
                if (papel) matMap["papel"] = pPapel.toIntOrNull() ?: 0
                if (metal) matMap["metal"] = pMetal.toIntOrNull() ?: 0
                if (plastico) matMap["plastico"] = pPlastico.toIntOrNull() ?: 0
                if (vidro) matMap["vidro"] = pVidro.toIntOrNull() ?: 0

                val dados = hashMapOf(
                    "nome" to nome,
                    "lat" to (lat.toDoubleOrNull() ?: 0.0),
                    "lon" to (lon.toDoubleOrNull() ?: 0.0),
                    "materiais" to matMap
                )
                FirebaseHelper.getFirestore().collection("empresas_descarte").add(dados).addOnSuccessListener {
                    onSucesso()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBC02D))
        ) {
            Text("SALVAR EMPRESA", color = Color.Black, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(50.dp))
    }
}

@Composable
fun MaterialRow(label: String, checked: Boolean, pontos: String, onCheck: (Boolean) -> Unit, onPts: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheck, colors = CheckboxDefaults.colors(checkedColor = Color.Yellow))
        Text(label, color = Color.White, modifier = Modifier.weight(1f))
        if (checked) {
            OutlinedTextField(value = pontos, onValueChange = onPts, modifier = Modifier.width(70.dp), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White))
        }
    }
}


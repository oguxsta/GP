package br.unipar.gp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.unipar.gp.Reciclador.*
import br.unipar.gp.Coletor.*
import br.unipar.gp.Admin.*
import br.unipar.gp.SERVICE.FirebaseHelper
import br.unipar.gp.TELAINICIAL.*
import br.unipar.gp.USUARIO.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    NavHost(navController = navController, startDestination = "tela_inicial") {

        // --- ACESSO E LOGIN ---
        composable("tela_inicial") {
            WelcomeScreen(
                onEntrarClick = { navController.navigate("login") },
                onCadastrarClick = { navController.navigate("cadastro") }
            )
        }

        composable("login") {
            LoginScreen(
                onVoltarClick = { navController.popBackStack() },
                onCadastrarClick = { navController.navigate("cadastro") },
                onLoginSuccess = { perfil ->
                    val destino = when (perfil) {
                        "admin" -> "painel_admin"
                        "coletor" -> "painel_coletor"
                        else -> "painel_reciclador"
                    }
                    navController.navigate(destino) {
                        popUpTo("tela_inicial") { inclusive = true }
                    }
                }
            )
        }

        composable("cadastro") {
            CadastroScreen(
                onVoltarClick = { navController.popBackStack() },
                onCadastroSucesso = { navController.navigate("escolha_perfil") }
            )
        }

        composable("escolha_perfil") {
            EscolhaPerfilScreen(
                onQueroColetarClick = { navController.navigate("painel_coletor") },
                onQueroReciclarClick = { navController.navigate("painel_reciclador") }
            )
        }

        // --- MÓDULO DO COLETOR ---
        composable("painel_coletor") {
            PainelColetorScreen(
                onBackClick = {
                    FirebaseHelper.deslogar()
                    navController.navigate("tela_inicial") { popUpTo(0) }
                },
                onPedidosClick = {
                    val uid = FirebaseHelper.usuarioAtual()?.uid
                    if (uid != null) {
                        FirebaseHelper.getFirestore().collection("usuarios").document(uid).get()
                            .addOnSuccessListener { doc ->
                                if (doc.getBoolean("veiculoValidado") == true) {
                                    navController.navigate("lista_coletas_disponiveis")
                                } else {
                                    Toast.makeText(context, "Aguarde a validação do seu veículo!", Toast.LENGTH_LONG).show()
                                }
                            }
                    }
                },
                onHistoricoClick = { navController.navigate("historico_coletas") },
                onResgateClick = { navController.navigate("resgate_pix") },
                onUsuarioClick = { navController.navigate("perfil_usuario") },
                onDescarteClick = { navController.navigate("pontos_descarte") },
                onMeuVeiculoClick = { navController.navigate("registrar_veiculo") },
                onTransferenciasClick = { navController.navigate("historico_transferencias") }
            )
        }

        // --- MÓDULO DO RECICLADOR ---
        composable("painel_reciclador") {
            PainelRecicladorScreen(
                onBackClick = {
                    FirebaseHelper.deslogar()
                    navController.navigate("tela_inicial") { popUpTo(0) }
                },
                onRegistrarReciclagemClick = { navController.navigate("registrar_reciclagem") },
                onAprendaReciclarClick = { navController.navigate("aprenda_reciclar") },
                onPremiosPontosClick = { navController.navigate("premios_intro") },
                onPedidosHistoricoClick = { navController.navigate("consulta_pedidos") },
                onUsuarioClick = { navController.navigate("perfil_usuario") },
                onSuporteClick = { navController.navigate("suporte") }
            )
        }

        // --- MÓDULO DE PERFIL E CONFIGURAÇÕES (UNIFICADO) ---
        composable("perfil_usuario") {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onNavigateToNotifications = { navController.navigate("notificacoes") },
                onNavigateToMyData = { navController.navigate("menu_meus_dados") },
                onNavigateToAbout = { navController.navigate("sobre_nos") },
                onLogoutClick = {
                    navController.navigate("tela_inicial") { popUpTo(0) }
                },
                onSwitchProfile = { novoPerfil ->
                    // Lógica para alternar o painel inicial baseado na troca de perfil
                    val destino = if (novoPerfil == "coletor") "painel_coletor" else "painel_reciclador"
                    navController.navigate(destino) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("notificacoes") {
            NotificationsScreen(onBackClick = { navController.popBackStack() })
        }

        composable("menu_meus_dados") {
            MyDataScreen(
                onBackClick = { navController.popBackStack() },
                onPersonalDataClick = { navController.navigate("editar_dados_pessoais") },
                onAddressesClick = { navController.navigate("editar_endereco") },
                onPasswordClick = { navController.navigate("alterar_senha_usuario") }
            )
        }

        composable("editar_dados_pessoais") { PersonalDataScreen(onBackClick = { navController.popBackStack() }) }
        composable("editar_endereco") { EditAddressScreen(onBackClick = { navController.popBackStack() }) }
        composable("alterar_senha_usuario") { ChangePasswordScreen(onBackClick = { navController.popBackStack() }) }
        composable("sobre_nos") { AboutScreen(onBackClick = { navController.popBackStack() }) }

        // --- MÓDULO ADMIN ---
        composable("painel_admin") {
            PainelAdminScreen(
                onBackClick = {
                    FirebaseHelper.deslogar()
                    navController.navigate("tela_inicial") { popUpTo(0) }
                },
                onEmpresasClick = { navController.navigate("admin_gerenciar_empresas") },
                onResgatesClick = { navController.navigate("admin_resgates") },
                onColetasClick = {
                    focusManager.clearFocus()
                    navController.navigate("admin_validar_coletas")
                },
                onVeiculosClick = { navController.navigate("admin_lista_veiculos") }
            )
        }

        composable("admin_gerenciar_empresas") { GerenciarEmpresasScreen(onBackClick = { navController.popBackStack() }) }
        composable("admin_resgates") { AprovarResgateScreen(onBackClick = { navController.popBackStack() }) }
        composable("admin_validar_coletas") {
            LaunchedEffect(Unit) { focusManager.clearFocus() }
            ValidarColetasAdminScreen(onBackClick = { navController.popBackStack() })
        }
        composable("admin_lista_veiculos") {
            ListarValidacoesVeiculoScreen(
                onBackClick = { navController.popBackStack() },
                onItemClick = { id -> navController.navigate("admin_detalhe_veiculo/$id") }
            )
        }
        composable(
            route = "admin_detalhe_veiculo/{veiculoId}",
            arguments = listOf(navArgument("veiculoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("veiculoId") ?: ""
            ValidarVeiculoScreen(veiculoId = id, onBackClick = { navController.popBackStack() })
        }

        // --- OUTRAS ROTAS COLETOR ---
        composable("lista_coletas_disponiveis") {
            ListaColetasScreen(onBackClick = { navController.popBackStack() }, onColetaAceita = { id -> navController.navigate("coleta_em_andamento/$id") })
        }
        composable(
            route = "coleta_em_andamento/{pedidoId}",
            arguments = listOf(navArgument("pedidoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val idPedido = backStackEntry.arguments?.getString("pedidoId") ?: ""
            ColetaEmAndamentoScreen(onFinalizarClick = { d, p, t ->
                navController.navigate("painel_coletor") { popUpTo("painel_coletor") { inclusive = true } }
            })
        }
        composable("registrar_veiculo") { VehicleRegistrationScreen(onBackClick = { navController.popBackStack() }) }
        composable("pontos_descarte") { DescarteScreen(onBackClick = { navController.popBackStack() }) }
        composable("resgate_pix") { ResgatePixScreen(onBackClick = { navController.popBackStack() }) }
        composable("historico_transferencias") { TransferenciasScreen(onBackClick = { navController.popBackStack() }) }
        composable("historico_coletas") { HistoricoColetasScreen(onBackClick = { navController.popBackStack() }) }

        // --- OUTRAS ROTAS RECICLADOR ---
        composable("consulta_pedidos") {
            ConsultaPedidosScreen(onBackClick = { navController.popBackStack() }, onEditPedido = { id -> navController.navigate("registrar_reciclagem?pedidoId=$id") })
        }
        composable(
            route = "registrar_reciclagem?pedidoId={pedidoId}",
            arguments = listOf(navArgument("pedidoId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("pedidoId")
            RegisterRecyclingScreen(pedidoId = id, onBackClick = { navController.popBackStack() })
        }
        composable("suporte") { SuporteScreen(onBackClick = { navController.popBackStack() }) }
        composable("aprenda_reciclar") { LearnRecycleScreen(onBackClick = { navController.popBackStack() }) }
        composable("premios_intro") {
            RewardsIntroScreen(onBackClick = { navController.popBackStack() }, onVerDescontosClick = { navController.navigate("premios_market") })
        }
        composable("premios_market") {
            RewardsMarketplaceScreen(onBackClick = { navController.popBackStack() }, onResgateSucesso = { v -> navController.navigate("voucher_final/$v") })
        }
        composable(
            route = "voucher_final/{codigo}",
            arguments = listOf(navArgument("codigo") { type = NavType.StringType })
        ) { backStackEntry ->
            val codigo = backStackEntry.arguments?.getString("codigo") ?: ""
            VoucherScreen(codigo) { navController.navigate("painel_reciclador") { popUpTo("painel_reciclador") { inclusive = true } } }
        }
    }
}
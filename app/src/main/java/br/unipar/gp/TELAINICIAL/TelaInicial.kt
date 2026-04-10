package br.unipar.gp.TELAINICIAL

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.unipar.gp.R

@Composable
fun WelcomeScreen(
    onEntrarClick: () -> Unit,
    onCadastrarClick: () -> Unit
) {
    // Cores exatas extraídas da sua imagem
    val corFundoEscuro = Color(0xFF104A1B)
    val corTextoVerdeClaro = Color(0xFF8CC63F)
    val corBotao = Color(0xFF2C6C38)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundoEscuro)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(id = R.drawable.logogreenpoints), // Nome do seu PNG
            contentDescription = "Logo GreenPoints",
            modifier = Modifier
                .size(240.dp) // Ajustei o tamanho para ficar imponente como na foto
                .padding(bottom = 8.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(24.dp))

        // TEXTO MOTIVACIONAL
        Text(
            text = "Juntos por um planeta\nmelhor!\nNo GreenPoints, cada\nmaterial reciclado vira\npontos e benefícios para\nvocê.",
            color = Color.White,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            lineHeight = 26.sp
        )

        Spacer(modifier = Modifier.height(56.dp))

        // BOTÃO ENTRAR
        Button(
            onClick = onEntrarClick,
            colors = ButtonDefaults.buttonColors(containerColor = corBotao),
            shape = RoundedCornerShape(24.dp), // Bordas bem arredondadas
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp), // Sombrinha do botão
            modifier = Modifier
                .fillMaxWidth(0.65f) // Ocupa 65% da largura da tela
                .height(52.dp)
        ) {
            Text("Entrar", fontSize = 18.sp, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÃO CADASTRAR
        Button(
            onClick = onCadastrarClick,
            colors = ButtonDefaults.buttonColors(containerColor = corBotao),
            shape = RoundedCornerShape(24.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .height(52.dp)
        ) {
            Text("Cadastrar", fontSize = 18.sp, color = Color.White)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen(onEntrarClick = {}, onCadastrarClick = {})
}
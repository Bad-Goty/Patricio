package com.gotyro.patricio.presentation.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gotyro.patricio.R
import com.gotyro.patricio.models.Boleto
import com.gotyro.patricio.presentation.components.MyScaffold
import com.gotyro.patricio.presentation.viewmodels.BoletoViewModel
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter


private val pagadoSuave: Color = Color(0xFFD6FFCF)
private val pagadoFuerte: Color = Color(0xFF1F8404)
private val techGray: Color = Color(0xFF757575)

@Preview
@Composable
fun BoletoUI(
    boleto: String = "asdfasf",
    boletoViewModel: BoletoViewModel = viewModel()
) {
    val boletoData = boletoViewModel.obtenerDatosBoleto(boleto)

    // 1. Creamos el estado para controlar el scroll
    val scrollState = rememberLazyListState()

    // 2. Efecto automático al iniciar la pantalla
    LaunchedEffect(Unit) {
        // Un pequeño delay opcional para que el usuario alcance a ver el icono antes de que suba
        kotlinx.coroutines.delay(2000)
        scrollState.animateScrollToItem(index = 1)
    }

    MyScaffold {
        // Fondo fijo con el icono (Z-index bajo)
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(Color.White)
        ) {
            statusUI()
        }

        // 3. Pasamos el state al LazyColumn
        LazyColumn(
            state = scrollState,
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                // Espacio transparente que deja ver el icono de atrás
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Color.Transparent)
                )
            }

            item {
                Column(modifier = Modifier
                    .fillParentMaxSize()
                    .background(Color(0xFFF4FFF4)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    folioUI(boleto)

                    // Mostramos horarios solo si los datos existen
                    boletoData?.let {
                        Horarios(boletoData = it)
                    } ?: Text("Boleto no encontrado")
                }
            }
        }
    }
}

@Composable
private fun statusUI() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Image(
            painter = painterResource(R.drawable.palomita),
            contentDescription = null,
            modifier = Modifier
                .size(100.dp)
                .background(
                    color = pagadoSuave,
                    shape = RoundedCornerShape(60.dp)
                )
                .border(width = 2.dp, color = pagadoFuerte, shape = RoundedCornerShape(50.dp))
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "PAGADO",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = pagadoFuerte
        )

    }
}

@Composable
private fun folioUI(boleto: String) {
    Box( modifier = Modifier
        .fillMaxWidth()
        .height(120.dp)
        .padding(8.dp)
        .border(
            width = 1.dp,
            color = techGray,
            shape = RoundedCornerShape(10.dp)
        )
        .background(Color.White, shape = RoundedCornerShape(10.dp))
        .padding(16.dp),
        contentAlignment = Alignment.Center

    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Text("DETALLES DEL TICKET", style = MaterialTheme.typography.labelSmall, color = techGray)
            Text(
                text = boleto, //boleto.uppercase(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                ),
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            HorizontalDivider(thickness = 0.5.dp)
            Text(
                text = "Estatus: Pagado",
                color = pagadoFuerte,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )

        }
    }
}

@Composable
fun Horarios(boletoData: Boleto) {

    val start = boletoData.HoraEntrada
    val end = boletoData.HoraSalida

    val duration = Duration.between(start, end)

    val horas = duration.toHours()
    val minutos = duration.toMinutes() % 60


    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
            .padding(16.dp)
            .border(
                1.dp,
                Color(0xFFD4D4D4),
                RoundedCornerShape(10.dp)
            )
            .background(Color.White)
            .padding(10.dp)
    ) {

        item{
            horarioData(
                label = "Hora entrada",
                value = boletoData.HoraEntrada.toString()
            )
        }
        item{
            horarioData(
                label = "Hora pago",
                value = boletoData.HoraPago.toString()
            )
        }
        item(span = { GridItemSpan(2) }) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = Color(0xFFEEEEEE)
            )
        }
        item{
            horarioData(
                label = "Tiempo estancia",
                value = "${horas}h ${minutos}m"
            )
        }
    }
}

@Composable
private fun horarioData(label: String, value: String) {
    Column(modifier = Modifier
        .padding(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray
        )

        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
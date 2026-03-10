package com.gotyro.patricio.presentation.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.gotyro.patricio.R
import com.gotyro.patricio.presentation.components.MyScaffold
import com.gotyro.patricio.presentation.navigation.BoletoScreen
import com.gotyro.patricio.presentation.viewmodels.BoletoViewModel
import com.gotyro.patricio.presentation.viewmodels.ReadCodeViewModel

// Colores
val Griss = Color(0xFF3B3B3B)
val ScannerGreen = Color(0xFF000000)

@Composable
fun MainScreen(
    readCodeViewModel: ReadCodeViewModel = viewModel(),
    boletoViewModel: BoletoViewModel = viewModel(),
    navHostController: NavHostController
) {

    val code by readCodeViewModel.barcodeData.collectAsStateWithLifecycle()
    val mensajeCode by boletoViewModel.mensaje.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(isPressed) {
        if (isPressed) readCodeViewModel.dispararEscaneo(context)
        else readCodeViewModel.detenerEscaneo(context)
    }

    LaunchedEffect(Unit) {
        readCodeViewModel.scanEvent.collect { code ->
            boletoViewModel.validarBoleto(
                folio = code,
                onNavigate = {
                    navHostController.navigate(BoletoScreen(boleto = code))
                }
            )
        }
    }

    LifecycleResumeEffect(readCodeViewModel) {
        readCodeViewModel.resumirEscaner()
        onPauseOrDispose { readCodeViewModel.pausarEscaner() }
    }

    MyScaffold {
        Column(modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4FFF4))
            .padding(
                vertical = 16.dp,
                horizontal = 8.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            HeaderSection()

            ScannerDisplay(
                data = code,
                mensaje = mensajeCode,
                isPressed)

            ScannerActionArea(
                isPressed = isPressed,
                interactionSource = interactionSource
            )
        }
    }
}

@Composable
private fun HeaderSection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = R.drawable.casacreeser),
            contentDescription = "Logo",
            modifier = Modifier
                .size(90.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Griss.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "CONTROL DE ESTACIONAMIENTO",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Black,
            fontSize = 16.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun ScannerDisplay(data: String, mensaje: String, isScanning: Boolean) {
    val density = LocalDensity.current
    val borderColor by animateColorAsState(
        if (isScanning) ScannerGreen else Griss.copy(alpha = 0.5f),
        animationSpec = tween(300)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .drawWithContent {
                drawContent()
                val cornerSize = 30.dp.toPx()
                val stroke = 3.dp.toPx()

                // Dibujo de esquinas tipo visor
                drawLine(borderColor, Offset(0f, 0f), Offset(cornerSize, 0f), stroke)
                drawLine(borderColor, Offset(0f, 0f), Offset(0f, cornerSize), stroke)
                drawLine(borderColor, Offset(size.width, 0f), Offset(size.width - cornerSize, 0f), stroke)
                drawLine(borderColor, Offset(size.width, 0f), Offset(size.width, cornerSize), stroke)
                drawLine(borderColor, Offset(0f, size.height), Offset(cornerSize, size.height), stroke)
                drawLine(borderColor, Offset(0f, size.height), Offset(0f, size.height - cornerSize), stroke)
                drawLine(borderColor, Offset(size.width, size.height), Offset(size.width - cornerSize, size.height), stroke)
                drawLine(borderColor, Offset(size.width, size.height), Offset(size.width, size.height - cornerSize), stroke)
            }
            .background(Griss.copy(alpha = 0.03f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(if(isScanning) Color(0xFF7FAF82) else Color.Red, RoundedCornerShape(50.dp)))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isScanning) "SCANNING..." else "READY TO READ",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isScanning) ScannerGreen else Griss.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = data.uppercase(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                color = Color.Black,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(mensaje, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        // Animación de Láser de Escaneo
        if (isScanning) {
            val infiniteTransition = rememberInfiniteTransition()
            val yOffset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse)
            )
            val heightPx = with(density) { 200.dp.toPx() }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
                    .graphicsLayer(translationY = heightPx * yOffset)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, ScannerGreen, Color.Transparent)))
            )
        }
    }
}

@Composable
private fun ScannerActionArea(
    isPressed: Boolean,
    interactionSource: MutableInteractionSource
) {
    val scale by animateFloatAsState(if (isPressed) 0.9f else 1f)

    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .background(
                    brush = Brush.radialGradient(
                        colors = if (isPressed) listOf(ScannerGreen.copy(0.3f), Color.Transparent)
                        else listOf(Griss.copy(0.1f), Color.Transparent)
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(Griss, Color.Transparent, Griss)),
                    shape = RoundedCornerShape(100.dp)
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.barcode),
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = if (isPressed) ScannerGreen else Griss
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (isPressed) "SISTEMA ACTIVO" else "PRESIONAR PARA ESCANEAR",
            style = MaterialTheme.typography.labelLarge,
            color = if (isPressed) ScannerGreen else Griss,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp
        )
    }
}


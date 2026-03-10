package com.gotyro.patricio.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.gotyro.patricio.models.Boleto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalTime

class BoletoViewModel : ViewModel() {

    private val mensajeCode = MutableStateFlow("")
    val mensaje: StateFlow<String> = mensajeCode.asStateFlow()

    val boletos: List<Boleto> = listOf(
        Boleto(
            Folio = "1542B58AVC",
            HoraEntrada = LocalTime.of(19, 30),
            HoraPago = LocalTime.of(20, 30),
            HoraSalida = LocalTime.of(23, 51)
        ),
        Boleto(
            Folio = "22632LEO123",
            HoraEntrada = LocalTime.of(19, 30),
            HoraPago = LocalTime.of(20, 30),
            HoraSalida = LocalTime.of(20, 30)
        ),
        Boleto(
            Folio = "1784PruebaAPP",
            HoraEntrada = LocalTime.of(19, 30),
            HoraPago = LocalTime.of(20, 30),
            HoraSalida = LocalTime.of(20, 30)
        )
    )

    fun validarBoleto(folio: String, onNavigate: () -> Unit ) {
        val boletoEncontrado = boletos.find { it.Folio.equals(folio, ignoreCase = true) }
        if (boletoEncontrado != null) {
            mensajeCode.value = ""
            onNavigate()
        } else {
            mensajeCode.value = "Boleto no encontrado"
        }
    }

    fun obtenerDatosBoleto(folio: String) : Boleto? {
        return boletos.find { it.Folio.equals(folio, ignoreCase = true) }
    }
}
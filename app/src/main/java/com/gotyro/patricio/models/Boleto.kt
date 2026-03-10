package com.gotyro.patricio.models

import java.time.LocalTime

data class Boleto(
    val Folio: String,
    val HoraEntrada: LocalTime,
    val HoraPago: LocalTime,
    val HoraSalida: LocalTime
)

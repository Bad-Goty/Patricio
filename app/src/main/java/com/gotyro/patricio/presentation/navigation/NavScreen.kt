package com.gotyro.patricio.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
data class BoletoScreen(
    val boleto: String
)
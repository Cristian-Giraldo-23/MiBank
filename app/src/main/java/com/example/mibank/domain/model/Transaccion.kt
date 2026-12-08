package com.example.mibank.domain.model

data class Transaccion(
    val id: String = "",
    val cedulaOrigen: String = "",
    val cedulaDestino: String = "",
    val monto: Double = 0.0,
    val fecha: Long = 0L
)

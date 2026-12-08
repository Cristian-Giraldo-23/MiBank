package com.example.mibank.domain.model

data class Usuario(
    val cedula: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val saldo: Double = 0.0
)

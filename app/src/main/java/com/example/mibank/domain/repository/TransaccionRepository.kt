package com.example.mibank.domain.repository

import com.example.mibank.domain.model.Transaccion

interface TransaccionRepository {
    fun transferir(transaccion: Transaccion, onSuccess: () -> Unit, onFailure: (Exception) -> Unit)
    fun obtenerTransacciones(
        cedula: String,
        onSuccess: (List<Transaccion>) -> Unit,
        onFailure: (Exception) -> Unit
    )
}

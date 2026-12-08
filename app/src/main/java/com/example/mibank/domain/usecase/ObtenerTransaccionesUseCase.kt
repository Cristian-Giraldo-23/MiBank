package com.example.mibank.domain.usecase

import com.example.mibank.domain.model.Transaccion
import com.example.mibank.domain.repository.TransaccionRepository

class ObtenerTransaccionesUseCase(private val repository: TransaccionRepository) {

    fun ejecutar(
        cedula: String,
        onSuccess: (List<Transaccion>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        repository.obtenerTransacciones(
            cedula,
            // se ordenan para que salgan primero las mas recientes
            onSuccess = { transacciones -> onSuccess(transacciones.sortedByDescending { it.fecha }) },
            onFailure = { onFailure(ERROR_CONEXION) }
        )
    }
}

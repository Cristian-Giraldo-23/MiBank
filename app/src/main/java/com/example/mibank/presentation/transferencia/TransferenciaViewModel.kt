package com.example.mibank.presentation.transferencia

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mibank.data.datasource.remote.FirebaseTransaccionRepositoryImpl
import com.example.mibank.data.datasource.remote.FirebaseUsuarioRepositoryImpl
import com.example.mibank.domain.usecase.TransferenciaUseCase

class TransferenciaViewModel : ViewModel() {

    private val transferenciaUseCase = TransferenciaUseCase(
        FirebaseUsuarioRepositoryImpl(),
        FirebaseTransaccionRepositoryImpl()
    )

    var cedulaDestino by mutableStateOf("")
        private set
    var monto by mutableStateOf("")
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun cambiarCedulaDestino(valor: String) {
        cedulaDestino = valor
    }

    fun cambiarMonto(valor: String) {
        monto = valor
    }

    fun transferir(cedulaOrigen: String, onTransferenciaExitosa: () -> Unit) {
        cargando = true
        mensajeError = null
        // toDoubleOrNull devuelve null si escriben algo que no es numero
        transferenciaUseCase.ejecutar(
            cedulaOrigen,
            cedulaDestino.trim(),
            monto.trim().toDoubleOrNull(),
            onSuccess = {
                cargando = false
                limpiar()
                onTransferenciaExitosa()
            },
            onFailure = { mensaje ->
                cargando = false
                mensajeError = mensaje
            }
        )
    }

    fun limpiar() {
        cedulaDestino = ""
        monto = ""
        mensajeError = null
    }
}

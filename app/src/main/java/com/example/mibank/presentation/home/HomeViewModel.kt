package com.example.mibank.presentation.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mibank.data.datasource.remote.FirebaseTransaccionRepositoryImpl
import com.example.mibank.data.datasource.remote.FirebaseUsuarioRepositoryImpl
import com.example.mibank.domain.model.Transaccion
import com.example.mibank.domain.model.Usuario
import com.example.mibank.domain.usecase.ObtenerTransaccionesUseCase
import com.example.mibank.domain.usecase.ObtenerUsuarioUseCase

class HomeViewModel : ViewModel() {

    private val obtenerUsuarioUseCase = ObtenerUsuarioUseCase(FirebaseUsuarioRepositoryImpl())
    private val obtenerTransaccionesUseCase =
        ObtenerTransaccionesUseCase(FirebaseTransaccionRepositoryImpl())

    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var transacciones by mutableStateOf<List<Transaccion>>(emptyList())
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    // primero trae los datos del usuario (saldo) y despues los movimientos
    fun cargarDatos(cedula: String) {
        cargando = true
        mensajeError = null
        obtenerUsuarioUseCase.ejecutar(
            cedula,
            onSuccess = { usuarioEncontrado ->
                usuario = usuarioEncontrado
                cargarTransacciones(cedula)
            },
            onFailure = { mensaje ->
                cargando = false
                mensajeError = mensaje
            }
        )
    }

    private fun cargarTransacciones(cedula: String) {
        obtenerTransaccionesUseCase.ejecutar(
            cedula,
            onSuccess = { lista ->
                transacciones = lista
                cargando = false
            },
            onFailure = { mensaje ->
                cargando = false
                mensajeError = mensaje
            }
        )
    }

    fun limpiar() {
        usuario = null
        transacciones = emptyList()
        mensajeError = null
    }
}

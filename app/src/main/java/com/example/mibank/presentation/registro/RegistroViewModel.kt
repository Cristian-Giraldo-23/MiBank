package com.example.mibank.presentation.registro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mibank.data.datasource.remote.FirebaseUsuarioRepositoryImpl
import com.example.mibank.domain.model.Usuario
import com.example.mibank.domain.usecase.RegistroUseCase

class RegistroViewModel : ViewModel() {

    private val registroUseCase = RegistroUseCase(FirebaseUsuarioRepositoryImpl())

    var name by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var cedula by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var confirmarPassword by mutableStateOf("")
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun cambiarName(valor: String) {
        name = valor
    }

    fun cambiarEmail(valor: String) {
        email = valor
    }

    fun cambiarCedula(valor: String) {
        cedula = valor
    }

    fun cambiarPassword(valor: String) {
        password = valor
    }

    fun cambiarConfirmarPassword(valor: String) {
        confirmarPassword = valor
    }

    fun registrar(onRegistroExitoso: (Usuario) -> Unit) {
        cargando = true
        mensajeError = null
        registroUseCase.ejecutar(
            name.trim(),
            email.trim(),
            cedula.trim(),
            password,
            confirmarPassword,
            onSuccess = { usuario ->
                cargando = false
                onRegistroExitoso(usuario)
            },
            onFailure = { mensaje ->
                cargando = false
                mensajeError = mensaje
            }
        )
    }

    fun limpiar() {
        name = ""
        email = ""
        cedula = ""
        password = ""
        confirmarPassword = ""
        mensajeError = null
    }
}

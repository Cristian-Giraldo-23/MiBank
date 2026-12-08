package com.example.mibank.presentation.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mibank.data.datasource.remote.FirebaseUsuarioRepositoryImpl
import com.example.mibank.domain.model.Usuario
import com.example.mibank.domain.usecase.LoginUseCase

class LoginViewModel : ViewModel() {

    private val loginUseCase = LoginUseCase(FirebaseUsuarioRepositoryImpl())

    // estados que la vista va mostrando
    var cedula by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun cambiarCedula(valor: String) {
        cedula = valor
    }

    fun cambiarPassword(valor: String) {
        password = valor
    }

    fun login(onLoginExitoso: (Usuario) -> Unit) {
        cargando = true
        mensajeError = null
        loginUseCase.ejecutar(
            cedula.trim(),
            password,
            onSuccess = { usuario ->
                cargando = false
                onLoginExitoso(usuario)
            },
            onFailure = { mensaje ->
                cargando = false
                mensajeError = mensaje
            }
        )
    }

    fun limpiar() {
        cedula = ""
        password = ""
        mensajeError = null
    }
}

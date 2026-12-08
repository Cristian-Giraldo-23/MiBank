package com.example.mibank.domain.usecase

import com.example.mibank.domain.model.Usuario
import com.example.mibank.domain.repository.UsuarioRepository

class LoginUseCase(private val repository: UsuarioRepository) {

    fun ejecutar(
        cedula: String,
        password: String,
        onSuccess: (Usuario) -> Unit,
        onFailure: (String) -> Unit
    ) {
        if (cedula.isBlank() || password.isBlank()) {
            onFailure("Ingresa tu cédula y tu contraseña")
            return
        }
        // se trae el usuario por la cedula y se compara la contraseña
        repository.obtenerUsuario(
            cedula,
            onSuccess = { usuario ->
                if (usuario == null || usuario.password != password) {
                    onFailure("Cédula o contraseña incorrecta")
                } else {
                    onSuccess(usuario)
                }
            },
            onFailure = { onFailure(ERROR_CONEXION) }
        )
    }
}

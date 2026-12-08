package com.example.mibank.domain.usecase

import com.example.mibank.domain.model.Usuario
import com.example.mibank.domain.repository.UsuarioRepository

class ObtenerUsuarioUseCase(private val repository: UsuarioRepository) {

    fun ejecutar(cedula: String, onSuccess: (Usuario) -> Unit, onFailure: (String) -> Unit) {
        repository.obtenerUsuario(
            cedula,
            onSuccess = { usuario ->
                if (usuario == null) {
                    onFailure("No se encontró la cuenta")
                } else {
                    onSuccess(usuario)
                }
            },
            onFailure = { onFailure(ERROR_CONEXION) }
        )
    }
}

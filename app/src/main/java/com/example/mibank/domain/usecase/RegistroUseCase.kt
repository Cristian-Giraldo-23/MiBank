package com.example.mibank.domain.usecase

import com.example.mibank.domain.model.Usuario
import com.example.mibank.domain.repository.UsuarioRepository

private const val SALDO_INICIAL = 1_000_000.0
private const val MINIMO_PASSWORD = 6

class RegistroUseCase(private val repository: UsuarioRepository) {

    fun ejecutar(
        name: String,
        email: String,
        cedula: String,
        password: String,
        confirmarPassword: String,
        onSuccess: (Usuario) -> Unit,
        onFailure: (String) -> Unit
    ) {
        when {
            name.isBlank() || email.isBlank() || cedula.isBlank() || password.isBlank() ->
                onFailure("Todos los campos son obligatorios")
            !cedula.all { it.isDigit() } ->
                onFailure("La cédula solo debe tener números")
            !email.contains("@") ->
                onFailure("Ingresa un correo válido")
            password.length < MINIMO_PASSWORD ->
                onFailure("La contraseña debe tener mínimo $MINIMO_PASSWORD caracteres")
            password != confirmarPassword ->
                onFailure("Las contraseñas no coinciden")
            else -> {
                val usuario = Usuario(
                    cedula = cedula,
                    name = name,
                    email = email,
                    password = password,
                    saldo = SALDO_INICIAL
                )
                crearUsuario(usuario, onSuccess, onFailure)
            }
        }
    }

    // antes de guardar se revisa que no haya otra cuenta con la misma cedula
    private fun crearUsuario(
        usuario: Usuario,
        onSuccess: (Usuario) -> Unit,
        onFailure: (String) -> Unit
    ) {
        repository.obtenerUsuario(
            usuario.cedula,
            onSuccess = { usuarioExistente ->
                if (usuarioExistente != null) {
                    onFailure("Ya existe una cuenta con esa cédula")
                } else {
                    repository.guardarUsuario(
                        usuario,
                        onSuccess = { onSuccess(usuario) },
                        onFailure = { onFailure(ERROR_CONEXION) }
                    )
                }
            },
            onFailure = { onFailure(ERROR_CONEXION) }
        )
    }
}

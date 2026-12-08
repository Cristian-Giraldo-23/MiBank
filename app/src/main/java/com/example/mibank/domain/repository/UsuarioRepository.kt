package com.example.mibank.domain.repository

import com.example.mibank.domain.model.Usuario

// interfaz con las funciones del usuario, la implementacion esta en data
interface UsuarioRepository {
    fun obtenerUsuario(cedula: String, onSuccess: (Usuario?) -> Unit, onFailure: (Exception) -> Unit)
    fun guardarUsuario(usuario: Usuario, onSuccess: () -> Unit, onFailure: (Exception) -> Unit)
}

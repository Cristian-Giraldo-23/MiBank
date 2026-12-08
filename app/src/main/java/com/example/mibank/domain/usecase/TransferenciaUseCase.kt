package com.example.mibank.domain.usecase

import com.example.mibank.domain.model.Transaccion
import com.example.mibank.domain.repository.TransaccionRepository
import com.example.mibank.domain.repository.UsuarioRepository

class TransferenciaUseCase(
    private val usuarioRepository: UsuarioRepository,
    private val transaccionRepository: TransaccionRepository
) {

    fun ejecutar(
        cedulaOrigen: String,
        cedulaDestino: String,
        monto: Double?,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        if (cedulaDestino.isBlank()) {
            onFailure("Ingresa la cédula del destinatario")
            return
        }
        if (cedulaDestino == cedulaOrigen) {
            onFailure("No puedes transferirte a ti mismo")
            return
        }
        if (monto == null || monto <= 0.0) {
            onFailure("Ingresa un monto válido")
            return
        }
        val transaccion = Transaccion(
            cedulaOrigen = cedulaOrigen,
            cedulaDestino = cedulaDestino,
            monto = monto,
            fecha = System.currentTimeMillis()
        )
        // primero se valida que el que envia si tenga saldo suficiente
        usuarioRepository.obtenerUsuario(
            cedulaOrigen,
            onSuccess = { origen ->
                if (origen == null) {
                    onFailure("No se encontró tu cuenta")
                } else if (origen.saldo < transaccion.monto) {
                    onFailure("Saldo insuficiente")
                } else {
                    validarDestino(transaccion, onSuccess, onFailure)
                }
            },
            onFailure = { onFailure(ERROR_CONEXION) }
        )
    }

    // despues se valida que la cedula destino si exista antes de hacer la transferencia
    private fun validarDestino(
        transaccion: Transaccion,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        usuarioRepository.obtenerUsuario(
            transaccion.cedulaDestino,
            onSuccess = { destino ->
                if (destino == null) {
                    onFailure("La cédula destino no tiene cuenta en MiBank")
                } else {
                    transaccionRepository.transferir(
                        transaccion,
                        onSuccess = onSuccess,
                        onFailure = { onFailure(ERROR_CONEXION) }
                    )
                }
            },
            onFailure = { onFailure(ERROR_CONEXION) }
        )
    }
}

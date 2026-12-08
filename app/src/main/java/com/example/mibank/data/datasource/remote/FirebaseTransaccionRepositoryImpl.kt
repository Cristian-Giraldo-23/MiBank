package com.example.mibank.data.datasource.remote

import com.example.mibank.domain.model.Transaccion
import com.example.mibank.domain.repository.TransaccionRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class FirebaseTransaccionRepositoryImpl : TransaccionRepository {

    private val db = FirebaseFirestore.getInstance()
    private val usuariosCollection = db.collection("usuarios")
    private val transaccionesCollection = db.collection("transacciones")

    override fun transferir(
        transaccion: Transaccion,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        // participantes guarda las dos cedulas para despues poder traer los movimientos de cada uno
        val datos = hashMapOf(
            "cedulaOrigen" to transaccion.cedulaOrigen,
            "cedulaDestino" to transaccion.cedulaDestino,
            "monto" to transaccion.monto,
            "fecha" to transaccion.fecha,
            "participantes" to listOf(transaccion.cedulaOrigen, transaccion.cedulaDestino)
        )
        // con el batch se hacen los 3 cambios juntos, si uno falla no se guarda ninguno
        val batch = db.batch()
        batch.update(
            usuariosCollection.document(transaccion.cedulaOrigen),
            "saldo",
            FieldValue.increment(-transaccion.monto)
        )
        batch.update(
            usuariosCollection.document(transaccion.cedulaDestino),
            "saldo",
            FieldValue.increment(transaccion.monto)
        )
        batch.set(transaccionesCollection.document(), datos)
        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { error -> onFailure(error) }
    }

    override fun obtenerTransacciones(
        cedula: String,
        onSuccess: (List<Transaccion>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        transaccionesCollection.whereArrayContains("participantes", cedula).get()
            .addOnSuccessListener { resultado ->
                val transacciones = resultado.documents.map { documento ->
                    Transaccion(
                        id = documento.id,
                        cedulaOrigen = documento.getString("cedulaOrigen") ?: "",
                        cedulaDestino = documento.getString("cedulaDestino") ?: "",
                        monto = documento.getDouble("monto") ?: 0.0,
                        fecha = documento.getLong("fecha") ?: 0L
                    )
                }
                onSuccess(transacciones)
            }
            .addOnFailureListener { error -> onFailure(error) }
    }
}

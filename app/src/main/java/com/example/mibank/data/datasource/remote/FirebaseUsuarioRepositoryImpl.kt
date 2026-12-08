package com.example.mibank.data.datasource.remote

import com.example.mibank.domain.model.Usuario
import com.example.mibank.domain.repository.UsuarioRepository
import com.google.firebase.firestore.FirebaseFirestore

class FirebaseUsuarioRepositoryImpl : UsuarioRepository {

    private val db = FirebaseFirestore.getInstance()
    private val usuariosCollection = db.collection("usuarios")

    // el id de cada documento es la cedula, por eso se busca directo con document(cedula)
    override fun obtenerUsuario(
        cedula: String,
        onSuccess: (Usuario?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        usuariosCollection.document(cedula).get()
            .addOnSuccessListener { documento ->
                if (documento.exists()) {
                    val usuario = Usuario(
                        cedula = documento.id,
                        name = documento.getString("name") ?: "",
                        email = documento.getString("email") ?: "",
                        password = documento.getString("password") ?: "",
                        saldo = documento.getDouble("saldo") ?: 0.0
                    )
                    onSuccess(usuario)
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { error -> onFailure(error) }
    }

    override fun guardarUsuario(usuario: Usuario, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        // los nombres de las llaves tienen que ser iguales a los campos en firestore
        val datos = hashMapOf(
            "name" to usuario.name,
            "email" to usuario.email,
            "password" to usuario.password,
            "saldo" to usuario.saldo
        )
        usuariosCollection.document(usuario.cedula).set(datos)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { error -> onFailure(error) }
    }
}

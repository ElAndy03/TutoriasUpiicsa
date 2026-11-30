package com.example.upiicsatutors.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

typealias FirestoreDoc = Map<String, Any>
typealias FirestoreWriteDoc = Map<String, Any?>

class FirebaseDataSource(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val currentUserUid: String?
        get() = auth.currentUser?.uid

    private fun authEmailDeBoleta(boleta: String): String =
        "${boleta.trim()}@smei.upiicsa.mx"

    suspend fun registrarAuthPorBoleta(boleta: String, password: String): String {
        val result = auth.createUserWithEmailAndPassword(authEmailDeBoleta(boleta), password).await()
        return result.user?.uid ?: throw IllegalStateException("No se obtuvo UID de Firebase")
    }

    suspend fun iniciarSesionAuthPorBoleta(boleta: String, password: String): String {
        val result = auth.signInWithEmailAndPassword(authEmailDeBoleta(boleta), password).await()
        return result.user?.uid ?: throw IllegalStateException("No se obtuvo UID de Firebase")
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    suspend fun guardarUsuarioFirestore(boleta: String, data: FirestoreWriteDoc) {
        db.collection("usuarios").document(boleta.trim()).set(data).await()
    }

    suspend fun actualizarCamposUsuario(boleta: String, campos: FirestoreWriteDoc) {
        db.collection("usuarios").document(boleta.trim()).update(campos).await()
    }

    suspend fun obtenerUsuarioPorBoleta(boleta: String): FirestoreDoc? {
        val doc = db.collection("usuarios").document(boleta.trim()).get().await()
        return doc.data
    }

    suspend fun obtenerUsuarioPorUid(uid: String): FirestoreDoc? {
        val snap = db.collection("usuarios")
            .whereEqualTo("firebaseUid", uid)
            .limit(1)
            .get()
            .await()
        return snap.documents.firstOrNull()?.data
    }

    suspend fun guardarAsesoriaFirestore(idAsesoria: String, data: FirestoreWriteDoc) {
        db.collection("asesorias").document(idAsesoria).set(data).await()
    }

    suspend fun actualizarEstadoAsesoria(idAsesoria: String, nuevoEstado: String) {
        db.collection("asesorias").document(idAsesoria)
            .update("estado", nuevoEstado)
            .await()
    }

    suspend fun guardarResenaFirestore(idResena: String, data: FirestoreWriteDoc) {
        db.collection("resenas").document(idResena).set(data).await()
    }

    fun escucharTutores(onCambio: (List<FirestoreDoc>) -> Unit): ListenerRegistration {
        return db.collection("usuarios")
            .whereEqualTo("esTutor", true)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onCambio(snapshot.documents.mapNotNull { it.data })
                }
            }
    }

    fun escucharAsesorias(onCambio: (List<FirestoreDoc>) -> Unit): ListenerRegistration {
        return db.collection("asesorias")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onCambio(snapshot.documents.mapNotNull { it.data })
                }
            }
    }

    fun escucharResenas(onCambio: (List<FirestoreDoc>) -> Unit): ListenerRegistration {
        return db.collection("resenas")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onCambio(snapshot.documents.mapNotNull { it.data })
                }
            }
    }
}
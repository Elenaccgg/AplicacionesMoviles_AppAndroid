package com.ucam.petworldapplication.datos.repositorio

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

class RepositorioAccesoFirebase @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : RepositorioAcceso {

    override suspend fun registrar(
        nombre: String,
        correo: String,
        contrasena: String
    ): ResultadoAcceso {
        return try {
            // 1. Crear la cuenta. Firebase deja la sesión iniciada automáticamente
            val usuario = auth.createUserWithEmailAndPassword(correo, contrasena).await().user
                ?: return ResultadoAcceso.Error(ErrorAcceso.DESCONOCIDO)

            // 2. Guardar el nombre también en Authentication, por si falta el documento
            usuario.updateProfile(userProfileChangeRequest { displayName = nombre }).await()

            // 3. Crear el documento en "usuarios" con el uid como identificador
            guardarDocumentoUsuario(usuario.uid, nombre, correo)

            ResultadoAcceso.Exito
        } catch (e: CancellationException) {
            throw e // Si se cancela la corrutina, no es un error de registro
        } catch (e: Exception) {
            ResultadoAcceso.Error(traducirError(e))
        }
    }

    private suspend fun guardarDocumentoUsuario(uid: String, nombre: String, correo: String) {
        val datos = mapOf(
            "nombre" to nombre,
            "correo" to correo
        )
        // Si Firestore no responde en 10 s, la escritura queda en su cola local
        // y se sube sola cuando vuelva la conexión, sin bloquear al usuario
        withTimeoutOrNull(TIEMPO_MAXIMO_ESCRITURA) {
            firestore.collection(COLECCION_USUARIOS).document(uid).set(datos).await()
        }
    }

    private fun traducirError(e: Exception): ErrorAcceso = when (e) {
        is FirebaseAuthUserCollisionException -> ErrorAcceso.CORREO_YA_REGISTRADO
        is FirebaseAuthWeakPasswordException -> ErrorAcceso.CONTRASENA_DEBIL
        is FirebaseAuthInvalidCredentialsException -> ErrorAcceso.CORREO_NO_VALIDO
        is FirebaseNetworkException -> ErrorAcceso.SIN_CONEXION
        else -> ErrorAcceso.DESCONOCIDO
    }

    private companion object {
        const val COLECCION_USUARIOS = "usuarios"
        val TIEMPO_MAXIMO_ESCRITURA = 10.seconds
    }
}


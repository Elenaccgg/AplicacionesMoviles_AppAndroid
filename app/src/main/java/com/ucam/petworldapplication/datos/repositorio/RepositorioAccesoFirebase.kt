package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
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
        // 1. Crear la cuenta: si falla, es un error que el usuario debe ver
        val usuario = try {
            auth.createUserWithEmailAndPassword(correo, contrasena).await().user
                ?: return ResultadoAcceso.Error(ErrorAcceso.DESCONOCIDO)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return ResultadoAcceso.Error(traducirError(e))
        }

        // 2. La cuenta ya existe y la sesión está iniciada. Lo que falle a partir
        // de aquí no se muestra como error: el documento que falte se crea al iniciar sesión
        completarPerfil(usuario, nombre, correo)

        return ResultadoAcceso.Exito
    }

    private suspend fun completarPerfil(usuario: FirebaseUser, nombre: String, correo: String) {
        intentar("guardar el nombre en Authentication") {
            usuario.updateProfile(userProfileChangeRequest { displayName = nombre }).await()
        }
        intentar("crear el documento en usuarios") {
            guardarDocumentoUsuario(usuario.uid, nombre, correo)
        }
    }

    private suspend fun guardarDocumentoUsuario(uid: String, nombre: String, correo: String) {
        val datos = mapOf(
            "nombre" to nombre,
            "correo" to correo
        )
        // Si Firestore no responde a tiempo, la escritura queda en su cola local
        // y se sube sola cuando vuelva la conexión
        withTimeoutOrNull(TIEMPO_MAXIMO_ESCRITURA) {
            firestore.collection(COLECCION_USUARIOS).document(uid).set(datos).await()
        }
    }

    // Ejecuta un paso que no debe impedir el registro: si falla, lo anota en Logcat
    private suspend fun intentar(descripcion: String, accion: suspend () -> Unit) {
        try {
            accion()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "Cuenta creada, pero no se pudo $descripcion", e)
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
        const val ETIQUETA_LOG = "RepositorioAcceso"
        val TIEMPO_MAXIMO_ESCRITURA = 10.seconds
    }
}


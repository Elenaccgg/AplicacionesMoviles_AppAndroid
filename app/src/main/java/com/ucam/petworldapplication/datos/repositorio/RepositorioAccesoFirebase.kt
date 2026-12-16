package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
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
            return ResultadoAcceso.Error(traducirErrorRegistro(e))
        }

        // 2. La cuenta ya existe y la sesión está iniciada. Lo que falle a partir
        // de aquí no se muestra como error: el documento que falte se crea al iniciar sesión
        completarPerfil(usuario, nombre, correo)

        return ResultadoAcceso.Exito
    }

    override suspend fun iniciarSesion(correo: String, contrasena: String): ResultadoAcceso {
        // 1. Iniciar sesión: si falla, es un error que el usuario debe ver
        val usuario = try {
            auth.signInWithEmailAndPassword(correo, contrasena).await().user
                ?: return ResultadoAcceso.Error(ErrorAcceso.DESCONOCIDO)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return ResultadoAcceso.Error(traducirErrorLogin(e))
        }

        // 2. Si el registro no llegó a crear el documento en "usuarios", se crea ahora.
        // Si esto falla, el usuario entra igualmente y se reintenta en el próximo inicio
        intentar("crear el documento que faltaba en usuarios") {
            crearDocumentoSiFalta(usuario, correo)
        }

        return ResultadoAcceso.Exito
    }

    override suspend fun enviarCorreoRecuperacion(correo: String): ResultadoAcceso {
        return try {
            auth.sendPasswordResetEmail(correo).await()
            ResultadoAcceso.Exito
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthInvalidUserException) {
            // Por privacidad, si el correo no existe se devuelve éxito genérico
            ResultadoAcceso.Exito
        } catch (e: Exception) {
            ResultadoAcceso.Error(traducirErrorRecuperacion(e))
        }
    }

    // Firebase avisa con un AuthStateListener cada vez que cambia la sesión,
    // y también nada más registrarlo. callbackFlow convierte esos avisos en un Flow
    override val idUsuarioActual: Flow<String?> = callbackFlow {
        val oyente = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(oyente)
        // Cuando nadie escuche el Flow, se quita el oyente para no dejar fugas
        awaitClose { auth.removeAuthStateListener(oyente) }
    }.distinctUntilChanged()

    override fun cerrarSesion() {
        auth.signOut()
    }

    override suspend fun obtenerPerfil(): ResultadoPerfil {
        val usuario = auth.currentUser
            ?: return ResultadoPerfil.Error(ErrorAcceso.DESCONOCIDO)
        return try {
            val documento = firestore.collection(COLECCION_USUARIOS)
                .document(usuario.uid)
                .get()
                .await()
            // Si falta el documento o algún campo, se usan los datos de Authentication
            val perfil = PerfilUsuario(
                nombre = documento.getString("nombre") ?: usuario.displayName.orEmpty(),
                correo = documento.getString("correo") ?: usuario.email.orEmpty()
            )
            ResultadoPerfil.Exito(perfil)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoPerfil.Error(traducirErrorPerfil(e))
        }
    }

    private suspend fun crearDocumentoSiFalta(usuario: FirebaseUser, correo: String) {
        // Source.SERVER pregunta al servidor y no a la caché del móvil: sin conexión
        // lanza un error en vez de decir "no existe" y sobrescribir un documento bueno
        val documento = withTimeoutOrNull(TIEMPO_MAXIMO_ESCRITURA) {
            firestore.collection(COLECCION_USUARIOS).document(usuario.uid)
                .get(Source.SERVER).await()
        } ?: return // Sin respuesta a tiempo: se comprobará en el próximo inicio de sesión

        if (!documento.exists()) {
            guardarDocumentoUsuario(
                uid = usuario.uid,
                nombre = usuario.displayName.orEmpty(),
                correo = usuario.email ?: correo
            )
        }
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

    // Ejecuta un paso que no debe impedir el acceso: si falla, lo anota en Logcat
    private suspend fun intentar(descripcion: String, accion: suspend () -> Unit) {
        try {
            accion()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudo $descripcion", e)
        }
    }

    private fun traducirErrorRegistro(e: Exception): ErrorAcceso = when (e) {
        is FirebaseAuthUserCollisionException -> ErrorAcceso.CORREO_YA_REGISTRADO
        is FirebaseAuthWeakPasswordException -> ErrorAcceso.CONTRASENA_DEBIL
        is FirebaseAuthInvalidCredentialsException -> ErrorAcceso.CORREO_NO_VALIDO
        is FirebaseNetworkException -> ErrorAcceso.SIN_CONEXION
        else -> ErrorAcceso.DESCONOCIDO
    }

    // Con la protección contra la enumeración de correos, un correo que no existe y una
    // contraseña incorrecta llegan como el mismo error. Si se desactivara, el correo que no
    // existe llegaría como InvalidUser: se trata igual para no revelar qué correos hay
    private fun traducirErrorLogin(e: Exception): ErrorAcceso = when (e) {
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> ErrorAcceso.CREDENCIALES_INCORRECTAS

        is FirebaseTooManyRequestsException -> ErrorAcceso.DEMASIADOS_INTENTOS
        is FirebaseNetworkException -> ErrorAcceso.SIN_CONEXION
        else -> ErrorAcceso.DESCONOCIDO
    }

    private fun traducirErrorRecuperacion(e: Exception): ErrorAcceso = when (e) {
        is FirebaseTooManyRequestsException -> ErrorAcceso.DEMASIADOS_INTENTOS
        is FirebaseNetworkException -> ErrorAcceso.SIN_CONEXION
        is FirebaseAuthInvalidCredentialsException -> ErrorAcceso.CORREO_NO_VALIDO
        else -> ErrorAcceso.DESCONOCIDO
    }

    // Al leer de Firestore sin conexión y sin copia en el móvil, llega UNAVAILABLE
    private fun traducirErrorPerfil(e: Exception): ErrorAcceso = when {
        e is FirebaseFirestoreException &&
                e.code == FirebaseFirestoreException.Code.UNAVAILABLE -> ErrorAcceso.SIN_CONEXION

        e is FirebaseNetworkException -> ErrorAcceso.SIN_CONEXION
        else -> ErrorAcceso.DESCONOCIDO
    }

    private companion object {
        const val COLECCION_USUARIOS = "usuarios"
        const val ETIQUETA_LOG = "RepositorioAcceso"
        val TIEMPO_MAXIMO_ESCRITURA = 10.seconds
    }
}

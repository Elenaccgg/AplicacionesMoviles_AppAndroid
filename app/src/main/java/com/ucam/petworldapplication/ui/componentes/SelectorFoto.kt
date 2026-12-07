package com.ucam.petworldapplication.ui.componentes

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/**
 * Deja elegir una foto con la cámara o con el Photo Picker y la devuelve en alElegirFoto.
 * No guarda nada: quien lo usa decide qué hacer con la foto (perfil F5-10, hogar F5-04).
 *
 * Tiene que estar siempre en la pantalla, aunque no se vea, para recibir la foto
 * cuando se vuelve de la cámara o de la galería. Lo que se muestra o no es el diálogo (visible).
 *
 * alQuitarFoto es opcional: si se pasa, el diálogo muestra también «Quitar foto».
 */
@Composable
fun SelectorFoto(
    visible: Boolean,
    alCerrar: () -> Unit,
    crearUriCamara: () -> Uri,
    alElegirFoto: (Uri) -> Unit,
    alQuitarFoto: (() -> Unit)? = null
) {
    val contexto = LocalContext.current
    val mensajeSinPermiso = stringResource(R.string.selector_foto_sin_permiso_camara)
    val mensajeSinCamara = stringResource(R.string.selector_foto_sin_app_camara)

    // Dónde guardará la cámara la foto. rememberSaveable lo conserva aunque Android
    // recree la pantalla mientras la cámara está abierta (por ejemplo, al girar el móvil)
    var uriCamara by rememberSaveable { mutableStateOf<Uri?>(null) }

    // 1. Cámara: devuelve true si se ha hecho la foto y false si se ha cancelado
    val lanzadorCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { fotoHecha ->
        val uri = uriCamara
        if (fotoHecha && uri != null) alElegirFoto(uri)
        uriCamara = null
    }

    // 2. Photo Picker: devuelve el Uri de la foto elegida, o null si se ha cancelado
    val lanzadorGaleria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) alElegirFoto(uri)
    }

    fun abrirCamara() {
        val uri = crearUriCamara()
        uriCamara = uri
        try {
            lanzadorCamara.launch(uri)
        } catch (e: ActivityNotFoundException) {
            // Dispositivo sin app de cámara: se avisa en vez de cerrar la app
            uriCamara = null
            Toast.makeText(contexto, mensajeSinCamara, Toast.LENGTH_LONG).show()
        }
    }

    // 3. Permiso de cámara: se pide solo al pulsar «Hacer foto»
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirCamara()
        } else {
            // Sin permiso la app sigue funcionando: se recuerda que queda la galería
            Toast.makeText(contexto, mensajeSinPermiso, Toast.LENGTH_LONG).show()
        }
    }

    fun hacerFoto() {
        val tienePermiso = ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (tienePermiso) abrirCamara() else lanzadorPermiso.launch(Manifest.permission.CAMERA)
    }

    fun elegirDeGaleria() {
        // ImageOnly: solo fotos, sin vídeos. El Photo Picker no necesita permisos
        lanzadorGaleria.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    if (visible) {
        DialogoOrigenFoto(
            alHacerFoto = {
                alCerrar()
                hacerFoto()
            },
            alElegirDeGaleria = {
                alCerrar()
                elegirDeGaleria()
            },
            // Si hay alQuitarFoto, se envuelve para cerrar también el diálogo.
            // Si es null, sigue siendo null y la opción no se muestra
            alQuitarFoto = alQuitarFoto?.let { quitar ->
                {
                    alCerrar()
                    quitar()
                }
            },
            alCerrar = alCerrar
        )
    }
}

// Diálogo con las opciones. Se abre en una ventana aparte,
// por eso la vista previa no lo puede dibujar entero
@Composable
private fun DialogoOrigenFoto(
    alHacerFoto: () -> Unit,
    alElegirDeGaleria: () -> Unit,
    alQuitarFoto: (() -> Unit)?,
    alCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text(stringResource(R.string.selector_foto_titulo)) },
        text = {
            OpcionesOrigenFoto(
                alHacerFoto = alHacerFoto,
                alElegirDeGaleria = alElegirDeGaleria,
                alQuitarFoto = alQuitarFoto
            )
        },
        confirmButton = {
            TextButton(onClick = alCerrar) {
                Text(stringResource(R.string.comun_cancelar))
            }
        }
    )
}

// Los botones del diálogo. Están aparte para poder verlos en la vista previa
@Composable
private fun OpcionesOrigenFoto(
    alHacerFoto: () -> Unit,
    alElegirDeGaleria: () -> Unit,
    alQuitarFoto: (() -> Unit)?
) {
    Column {
        TextButton(onClick = alHacerFoto, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.selector_foto_camara),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        TextButton(onClick = alElegirDeGaleria, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.selector_foto_galeria),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        if (alQuitarFoto != null) {
            TextButton(
                onClick = alQuitarFoto,
                modifier = Modifier.fillMaxWidth(),
                // Color de error del tema: avisa de que es una acción que borra algo
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    text = stringResource(R.string.selector_foto_quitar),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Preview(name = "Claro")
@Preview(name = "Oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaOpcionesOrigenFoto() {
    PetWorldApplicationTheme {
        // Surface pone el color de fondo del tema, para que en oscuro se vea oscuro
        Surface {
            OpcionesOrigenFoto(alHacerFoto = {}, alElegirDeGaleria = {}, alQuitarFoto = {})
        }
    }
}
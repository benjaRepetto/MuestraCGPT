package com.example.nutriapp.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

@Composable
fun CameraCaptureScreen(
    onResult: (String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // ---- Permiso de cámara ----
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permanentlyDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (!granted) {
            // Si el sistema ya no mostrará el diálogo (usuario marcó "No volver a preguntar")
            permanentlyDenied = true
        }
    }

    if (!hasPermission) {
        PermissionUi(
            permanentlyDenied = permanentlyDenied,
            onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onOpenSettings = {
                val uri = Uri.fromParts("package", context.packageName, null)
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply { data = uri }
                )
            },
            onCancel = onCancel
        )
        return
    }

    // ---- Preview + captura ----
    val previewView = remember {
        PreviewView(context).apply {
            // Mejora compatibilidad en emuladores y algunos devices
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    // Bind de CameraX sin bloquear el hilo UI
    LaunchedEffect(Unit) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            val provider = future.get()
            try {
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }
                val selector = CameraSelector.DEFAULT_BACK_CAMERA
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
            } catch (t: Throwable) {
                Log.e("CameraX", "bindToLifecycle failed", t)
                Toast.makeText(context, "No se pudo iniciar la cámara", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    Column(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) { Text("Cancelar") }

            Button(
                onClick = {
                    try {
                        // 1) Crea archivo físico en almacenamiento interno
                        val photoFile = File(
                            context.filesDir,
                            "pictures/IMG_${System.currentTimeMillis()}.jpg"
                        ).apply { parentFile?.mkdirs() }

                        // 2) URI mediante FileProvider (debe coincidir con tu provider del Manifest)
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            photoFile
                        )

                        // 3) Captura a archivo
                        val output = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                        imageCapture.takePicture(
                            output,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onError(exc: ImageCaptureException) {
                                    Log.e("CameraX", "Error guardando foto", exc)
                                    Toast.makeText(
                                        context,
                                        "Error al guardar foto",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                                    Log.d("CameraX", "Foto guardada: $uri")
                                    onResult(uri.toString())
                                }
                            }
                        )
                    } catch (e: Exception) {
                        Log.e("CameraX", "Fallo al tomar la foto", e)
                        Toast.makeText(context, "Fallo al tomar foto", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Tomar foto") }
        }
    }
}

@Composable
private fun PermissionUi(
    permanentlyDenied: Boolean,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Permiso de cámara requerido", style = MaterialTheme.typography.titleLarge)
        if (permanentlyDenied) {
            Text("La app no tiene permiso de cámara. Ábrelo desde los Ajustes de la aplicación.")
            Button(onClick = onOpenSettings) { Text("Abrir Ajustes") }
        } else {
            Text("Necesitamos el permiso para mostrar la cámara y tomar la foto.")
            Button(onClick = onRequest) { Text("Conceder permiso") }
        }
        OutlinedButton(onClick = onCancel) { Text("Cancelar") }
    }
}

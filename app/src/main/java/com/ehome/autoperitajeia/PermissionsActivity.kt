package com.ehome.autoperitajeia

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class PermissionsActivity : AppCompatActivity() {

    private lateinit var requestMultiplePermissionsLauncher: ActivityResultLauncher<Array<String>>
    private var isGpsDialogShowing = false
    private var isNavigating = false

    private val permissionsToRequest: Array<String>
        get() = mutableListOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ).apply {
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            } else if (Build.VERSION.SDK_INT == Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_MEDIA_IMAGES)
            }
        }.toTypedArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permissions)

        requestMultiplePermissionsLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions(),
        ) { permissionsMap ->
            Log.d("PermissionsActivity", "Permissions callback received: $permissionsMap")
            if (checkPermissions()) {
                Log.d("PermissionsActivity", "All required permissions granted.")
                verificarGpsYNavegar()
            } else {
                Log.d("PermissionsActivity", "Required permissions denied.")
                showPermissionDeniedDialog()
            }
        }

        if (checkPermissions()) {
            Log.d("PermissionsActivity", "Permissions already granted on onCreate.")
            verificarGpsYNavegar()
        } else {
            Log.d("PermissionsActivity", "Permissions not granted on onCreate, requesting.")
            requestMultiplePermissionsLauncher.launch(permissionsToRequest)
        }
    }

    override fun onResume() {
        super.onResume()
        if (checkPermissions()) {
            verificarGpsYNavegar()
        }
    }

    private fun getMissingPermissionsList(): List<String> {
        val missing = mutableListOf<String>()

        val cameraGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (!cameraGranted) {
            missing.add("📷 Cámara")
        }

        val fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fineGranted && !coarseGranted) {
            missing.add("📍 Ubicación (GPS)")
        }

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            val readGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            val writeGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            if (!readGranted || !writeGranted) {
                missing.add("💾 Almacenamiento")
            }
        } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            val readGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            if (!readGranted) {
                missing.add("💾 Almacenamiento / Lectura")
            }
        }

        return missing
    }

    private fun checkPermissions(): Boolean {
        return getMissingPermissionsList().isEmpty()
    }

    private fun verificarGpsYNavegar() {
        val locationManager = getSystemService(LocationManager::class.java) ?: return
        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)

        if (!isGpsEnabled) {
            Log.w("PermissionsActivity", "El GPS está desactivado. Mostrando diálogo obligatorio.")
            mostrarDialogoGpsObligatorio()
        } else {
            Log.d("PermissionsActivity", "GPS activo. Navegando a LoginActivity.")
            navigateToLoginActivity()
        }
    }

    private fun mostrarDialogoGpsObligatorio() {
        if (isGpsDialogShowing || isNavigating) return
        isGpsDialogShowing = true

        AlertDialog.Builder(this)
            .setTitle("GPS Desactivado")
            .setMessage("Para usar AutoPeritajeIA y realizar la valoración del peritaje, es obligatorio que active la ubicación por GPS. ¿Desea activarlo ahora?")
            .setPositiveButton("Activar GPS") { dialog, _ ->
                isGpsDialogShowing = false
                dialog.dismiss()
                try {
                    val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                    startActivity(intent)
                } catch (e: Exception) {
                    Log.e("PermissionsActivity", "Error al abrir ajustes de ubicación: ${e.message}", e)
                }
            }
            .setNegativeButton("Salir de la aplicación") { dialog, _ ->
                isGpsDialogShowing = false
                dialog.dismiss()
                finishAffinity()
            }
            .setCancelable(false)
            .show()
    }

    private fun navigateToLoginActivity() {
        if (isNavigating) return
        isNavigating = true
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun showPermissionDeniedDialog() {
        val missingList = getMissingPermissionsList()
        val missingText = if (missingList.isNotEmpty()) {
            "\n\nPermisos pendientes por autorizar:\n• " + missingList.joinToString("\n• ")
        } else ""

        val message = "Para usar AutoPeritajeIA y realizar la valoración de siniestros, es necesario conceder los permisos solicitados.$missingText\n\nSi el sistema no muestra el diálogo de permisos, pulsa en 'Ir a Ajustes' para activarlos manualmente."

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.permisos_denegados))
            .setMessage(message)
            .setPositiveButton("Ir a Ajustes") { dialog, _ ->
                dialog.dismiss()
                try {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", packageName, null)
                    }
                    startActivity(intent)
                } catch (e: Exception) {
                    Log.e("PermissionsActivity", "Error al abrir ajustes de la aplicación: ${e.message}", e)
                }
            }
            .setNeutralButton(getString(R.string.retry_button)) { dialog, _ ->
                dialog.dismiss()
                requestMultiplePermissionsLauncher.launch(permissionsToRequest)
            }
            .setNegativeButton(getString(R.string.exit_button)) { dialog, _ ->
                dialog.dismiss()
                finishAffinity()
            }
            .setCancelable(false)
            .show()
    }
}
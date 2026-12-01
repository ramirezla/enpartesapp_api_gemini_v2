package com.ehome.autoperitajeia

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import com.google.android.material.navigation.NavigationView
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import com.ehome.autoperitajeia.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private lateinit var navigationView: NavigationView
    var currentUserAccount: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Se recibe el valor del id del usuario y el password permitido.
        val nombreUsuario = intent.extras?.getString("username") ?: ""
        currentUserAccount = nombreUsuario
//        val passwordUsuario = intent.extras?.getString("userpassword")

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.appBarMain.toolbar)

        val drawerLayout: DrawerLayout = binding.drawerLayout
        navigationView = binding.navView // Use the binding reference
        val navController = findNavController(R.id.nav_host_fragment_content_main)

        // Configurar el AppBarConfiguration
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_presupuestofragment,
                R.id.nav_consultas_abiertas,
                R.id.nav_gallery,
                R.id.exitMenuItem,
            ),
            drawerLayout,
        )
        setupActionBarWithNavController(navController, appBarConfiguration)

        // Establecer Reportar Siniestro como seleccionado por defecto
        navigationView.setCheckedItem(R.id.nav_reportar_siniestro)

        // Get the header view
        val headerView = navigationView.getHeaderView(0)
        val usernameTextView: TextView = headerView.findViewById(R.id.username)

        val prefs = getSharedPreferences("autoperitaje_user_session", MODE_PRIVATE)
        val userDisplayName = prefs.getString("user_display_name", null)
            ?: intent.extras?.getString("user_display_name")
            ?: nombreUsuario

        usernameTextView.text = userDisplayName

        // Get the footer view
        //val menu = navigationView.menu
        val footerView: View? = navigationView.getChildAt(navigationView.childCount - 1)
        // Find the TextView in the footer
        val appVersionTextView: TextView? = footerView?.findViewById(R.id.appVersionTextView)

        // Mostrar versión activa de la app en el footer del menú lateral
        try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            val versionName = packageInfo.versionName
            appVersionTextView?.text = getString(R.string.version, versionName)
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            appVersionTextView?.text = getString(R.string.version_na)
        }

        // Se activa el NavigationItemSelectedListener para obtener la opcion seleccionada
        // Manejar la selección de ítems del menú
        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_gallery -> {
                    navController.navigate(R.id.nav_gallery)
                    drawerLayout.closeDrawer(GravityCompat.START)
                    return@setNavigationItemSelectedListener true
                }
                R.id.nav_consultas_abiertas -> {
                    // Navegar al fragmento de consultas abiertas
                    navController.navigate(R.id.nav_consultas_abiertas)// verificar
                    drawerLayout.closeDrawer(GravityCompat.START)
                    return@setNavigationItemSelectedListener true
                }
                // opcion para el Perfil de usuario
//                R.id.nav_consultar_siniestro -> {
//                    // Expandir o colapsar el submenú de Siniestro
//                    //toggleSiniestroSubmenu()
//                    return@setNavigationItemSelectedListener false // No navegar
//                }
                R.id.nav_reportar_siniestro -> {
                    // Navegar al fragmento de reportar siniestro
                    navController.navigate(R.id.nav_presupuestofragment)
                    // verificar
                    drawerLayout.closeDrawer(GravityCompat.START)
                    return@setNavigationItemSelectedListener true
                }
                R.id.nav_consultar_siniestro -> {
                    // Navegar al fragmento de consultar siniestro
                    navController.navigate(R.id.nav_consultafragment)
                    // verificar
                    drawerLayout.closeDrawer(GravityCompat.START)
                    return@setNavigationItemSelectedListener true
                }
                else -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    return@setNavigationItemSelectedListener true
                }
            }
        }

// Botón de salida
        //val navigationView: NavigationView = findViewById(R.id.nav_view) // Remove this line
        // Botón de salida del menú lateral
        val exitMenuItem = navigationView.menu.findItem(R.id.exitMenuItem)
        exitMenuItem.setOnMenuItemClickListener {
            val builder = AlertDialog.Builder(this@MainActivity)
            builder.setTitle(getString(R.string.confirmar_salir))
                .setMessage(getString(R.string.esta_seguro_que_desea_salir))
                .setPositiveButton(getString(R.string.si)) { _, _ ->
                    val prefs = getSharedPreferences("autoperitaje_user_session", MODE_PRIVATE)
                    prefs.edit().clear().apply()

                    val intent = Intent(this@MainActivity, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton(getString(R.string.no)) { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
            true
        }

// Controlando si presiona retroceder para salir de la aplicación
        val onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val builder = AlertDialog.Builder(this@MainActivity)
                builder.setTitle(getString(R.string.confirmar_salir))
                    .setMessage(getString(R.string.esta_seguro_que_desea_salir))
                    .setPositiveButton(getString(R.string.si)) { _, _ ->
                        val intent = Intent(this@MainActivity, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish() // Opcional: Finalizar la actividad actual
                    }
                    .setNegativeButton(getString(R.string.no)) { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
    }

//    private fun toggleSiniestroSubmenu() {
//        val menu = navigationView.menu
//        val mainMenuItem = menu.findItem(R.id.nav_consultar_siniestro) // Get the "Siniestro" menu item
//
//        // Get the submenu group
//        val submenuGroup = menu.findItem(R.id.nav_consultar_siniestro).subMenu?.findItem(R.id.group_siniestros)
//
//        if (submenuGroup != null) {
//            val isVisible = submenuGroup.isVisible // Get the current visibility
//            submenuGroup.subMenu?.setGroupVisible(R.id.group_siniestros, !isVisible) // Toggle visibility
//            isSiniestroExpanded = !isVisible //Updatethe state
//            // Set the item as checked
//            mainMenuItem.isChecked = !isVisible
//        }
//    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_photo_guide -> {
                mostrarGuiaFotografias()
                true
            }
            R.id.action_update_gps -> {
                actualizarUbicacionGps()
                true
            }
            R.id.action_terms_license -> {
                mostrarTerminosYLicencia()
                true
            }
            R.id.action_about -> {
                mostrarDialogoAcercaDe()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun mostrarGuiaFotografias() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_photo_guide, null)
        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun actualizarUbicacionGps() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)
        val currentFragment = navHostFragment?.childFragmentManager?.fragments?.firstOrNull()

        if (currentFragment is com.ehome.autoperitajeia.ui.presupuesto.PresupuestoFragment) {
            currentFragment.detectarUbicacionDispositivo()
            android.widget.Toast.makeText(this, "Sincronizando ubicación GPS...", android.widget.Toast.LENGTH_SHORT).show()
        } else {
            android.widget.Toast.makeText(this, "La detección GPS está lista para tu próxima valoración", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun mostrarTerminosYLicencia() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_terms_license, null)
        val tvContent = dialogView.findViewById<TextView>(R.id.tvTermsContent)

        val fullText = StringBuilder().apply {
            append(getString(R.string.licencia_derechos)).append("\n\n")
            append(getString(R.string.licencia_derechos_2)).append("\n\n")
            append(getString(R.string.licencia_derechos_3)).append("\n\n")
            append(getString(R.string.licencia_derechos_4)).append("\n\n")
            append(getString(R.string.licencia_derechos_5))
        }.toString()

        tvContent.text = androidx.core.text.HtmlCompat.fromHtml(
            fullText,
            androidx.core.text.HtmlCompat.FROM_HTML_MODE_LEGACY,
        )

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Cerrar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun mostrarDialogoAcercaDe() {
        val versionStr = try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            packageInfo.versionName
        } catch (_: Exception) {
            "2.0.1"
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_about, null)
        val tvVersion = dialogView.findViewById<TextView>(R.id.tvAboutVersion)
        val tvObjective = dialogView.findViewById<TextView>(R.id.tvAboutObjective)

        tvVersion.text = getString(R.string.version, versionStr)
        tvObjective.text = androidx.core.text.HtmlCompat.fromHtml(
            getString(R.string.about_objective_description),
            androidx.core.text.HtmlCompat.FROM_HTML_MODE_LEGACY
        )

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Cerrar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}
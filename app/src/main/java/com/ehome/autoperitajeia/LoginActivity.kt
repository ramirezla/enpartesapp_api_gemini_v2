package com.ehome.autoperitajeia

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ehome.autoperitajeia.databinding.ActivityLoginBinding
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Toast

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import android.provider.Settings
import androidx.activity.OnBackPressedCallback
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val WEB_CLIENT_ID = "899023832983-f6bbanhisj2d8tf08mhaecgmlc6bigjh.apps.googleusercontent.com"

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("autoperitaje_user_session", Context.MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)
        if (isLoggedIn) {
            val savedEmail = prefs.getString("user_email", "") ?: ""
            val savedDisplayName = prefs.getString("user_display_name", savedEmail) ?: savedEmail
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("username", savedEmail)
                putExtra("user_display_name", savedDisplayName)
            }
            startActivity(intent)
            finish()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // If you detect that there's no network connection
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, getString(R.string.no_hay_conexion_de_red_disponible), Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS)
            startActivity(intent)
        }

        binding.login.setOnClickListener {
            setLoadingState(true)
            val accessCode = binding.username.text.toString()
            val cKey = binding.password.text.toString()
            makeApiRequest(accessCode, cKey)
        }

        binding.btnGoogleSignIn.setOnClickListener {
            iniciarSesionConGoogle()
        }

        binding.btnRegister.setOnClickListener {
            val intent = Intent(this@LoginActivity, RegistrarActivity::class.java)
            startActivity(intent)
        }

        // Controlando si presiona retroceder para salir de la aplicacion
        val onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val builder = AlertDialog.Builder(this@LoginActivity)
                builder.setTitle(getString(R.string.confirmar_salir))
                    .setMessage(getString(R.string.esta_seguro_que_desea_salir))
                    .setPositiveButton(getString(R.string.si)) { _, _ ->
                        if (isTaskRoot) {finishAffinity()
                        } else {
                            finish()
                        }
                    }
                    .setNegativeButton(getString(R.string.no)) { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
    }

    object NetworkUtils {
        fun isNetworkAvailable(context: Context): Boolean {
            val connectivityManager =
                context.getSystemService(ConnectivityManager::class.java) ?: return false

            val network = connectivityManager.activeNetwork ?: return false
            val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

            return when {
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
                else -> false
            }
        }
    }

    // Se configura la clase que guardara la respuesta de integracion cuando se pregunta si el usuario es valido
    data class AuthResponse(
        val code: String,
        val msg: String
    )

    // Interfaz para la solicitud en integracion
    interface ApiService {
        @GET("/integracion") // Endpoint
        fun verifyLogin(@Query("q") query: String): Call<AuthResponse>
    }

    // Crea el servicio para preguntar a integracion
    object RetrofitClient {
        //private const val BASE_URL = "http://192.168.1.127/" // ip URL desde eHome ethernet
        //private const val BASE_URL = "http://192.168.1.143/" // ip URL desde eHome wifi eHome5.0
        //private const val BASE_URL = "http://192.168.1.117/" // ip URL desde eHome wifi eHome5.0
        private const val BASE_URL = "https://www.google.com/" // ip URL desde eHome wifi eHome5.0
        //private const val BASE_URL = "http://192.168.0.100/" // ip URL desde olax ethernet

        val instance: ApiService by lazy {
            //Create a logging interceptor
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY // Set the logging level
            }

            // Create an OkHttpClient and add the logging interceptor
            val client = OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor) //Add the interceptor here
                .build()

            // Create the Retrofit instance
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create()) // Add Gson converter
                .client(client) // Set the OkHttpClient
                .build()

            // Create the ApiService
            retrofit.create(ApiService::class.java)
        }
    }

    // Function to make the API request
    private fun makeApiRequest(accessCode:String, cKey: String) {
        val apiService = RetrofitClient.instance
        // Construct the query string
        val queryString = "{\"action\":\"VERIFYLOGIN\",\"accessCode\":\"$accessCode\",\"cKey\":\"$cKey\"}"
        val call = apiService.verifyLogin(queryString)

        call.enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                setLoadingState(false)

                // Temporal sin validar el login
                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                val bundle = Bundle()
                bundle.putString("username", accessCode)
                bundle.putString("userpassword", cKey)
                intent.putExtras(bundle)
                startActivity(intent)
                finish() // Close LoginActivity
                // Temporal sin validar el login

//                if (response.isSuccessful) {
//                    val authResponse = response.body()
//                    // Thread.sleep(3000) // Sleep for 3 seconds (for testing only)
//                    if (authResponse != null) {
//                        // Handle the successful response using a when statement
//                        when (authResponse.code) {
//                            "200" -> {
//                                // Handle code 200 (success)
//                                // Log.d("API Response", "Code 200: ${authResponse.msg}")
//                                // Toast.makeText(this@LoginActivity, "Success: ${authResponse.msg}", Toast.LENGTH_LONG).show()
//                                // Navigate to MainActivity
//                                val intent = Intent(this@LoginActivity, MainActivity::class.java)
//                                val bundle = Bundle()
//                                bundle.putString("username", accessCode)
//                                bundle.putString("userpassword", cKey)
//                                intent.putExtras(bundle)
//                                startActivity(intent)
//                                finish() // Close LoginActivity
//                            }
//
//                            else -> {
//                                // Handle other codes or unknown codes
//                                Log.e(getString(R.string.api_response), "Code: ${authResponse.code}, Message: ${authResponse.msg}")
//                                // Show error dialog
//                                showErrorDialog(authResponse.code, authResponse.msg)
//                            }
//                        }
//                    }
//                } else {
//                    // Temporal sin validar el login
//                    val intent = Intent(this@LoginActivity, MainActivity::class.java)
//                    val bundle = Bundle()
//                    bundle.putString("username", accessCode)
//                    bundle.putString("userpassword", cKey)
//                    intent.putExtras(bundle)
//                    startActivity(intent)
//                    finish() // Close LoginActivity
//                    // Temporal sin validar el login
//                    // Handle the error response
//                    Log.e(getString(R.string.api_error), "Code: ${response.code()}, Message: ${response.message()}")
//                    // Show error dialog
//                    showErrorDialog(response.code().toString(), response.message())
//                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                setLoadingState(false)
                // Handle the network failure
                Log.e(getString(R.string.api_failure), "Error: ${t.message}")
                // Show error dialog
                showErrorDialog(getString(R.string.error_de_red_en_caso_de_falla), t.message ?: getString(R.string.error_de_red_desconocido))
//                // Temporal sin internet solo para pruebas
//                val intent = Intent(this@LoginActivity, MainActivity::class.java)
//                val bundle = Bundle()
//                bundle.putString("username", accessCode)
//                bundle.putString("userpassword", cKey)
//                intent.putExtras(bundle)
//                startActivity(intent)
//                finish() // Close LoginActivity
//                // Temporal sin internet
            }
        })
    }

    private fun setLoadingState(isLoading: Boolean) {
        if (isLoading) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            )
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        }
        binding.layoutLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.login.isEnabled = !isLoading
        binding.btnGoogleSignIn.isEnabled = !isLoading
        binding.username.isEnabled = !isLoading
        binding.password.isEnabled = !isLoading
        binding.btnRegister.isEnabled = !isLoading
        binding.login.alpha = if (isLoading) 0.6f else 1.0f
    }

    private fun iniciarSesionConGoogle() {
        setLoadingState(true)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(WEB_CLIENT_ID)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credentialManager = CredentialManager.create(this)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = credentialManager.getCredential(this@LoginActivity, request)
                val credential = result.credential

                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val email = googleIdTokenCredential.id
                    val displayName = googleIdTokenCredential.displayName ?: email
                    val profilePictureUri = googleIdTokenCredential.profilePictureUri?.toString() ?: ""

                    withContext(Dispatchers.Main) {
                        setLoadingState(false)
                        Log.d("LoginActivity", "Google Sign-In exitoso: $email ($displayName)")
                        guardarSesionYContinuar(email, displayName, profilePictureUri)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        setLoadingState(false)
                        Toast.makeText(this@LoginActivity, "Tipo de credencial no soportado", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: GetCredentialCancellationException) {
                withContext(Dispatchers.Main) {
                    setLoadingState(false)
                    Log.d("LoginActivity", "Inicio de sesión con Google cancelado por el usuario")
                }
            } catch (e: GetCredentialException) {
                withContext(Dispatchers.Main) {
                    setLoadingState(false)
                    Log.e("LoginActivity", "Error de Credential Manager: ${e.message}", e)
                    Toast.makeText(this@LoginActivity, "Error al iniciar sesión con Google: ${e.message}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setLoadingState(false)
                    Log.e("LoginActivity", "Error inesperado en Google Sign-In: ${e.message}", e)
                    Toast.makeText(this@LoginActivity, "Error al conectar con Google", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun guardarSesionYContinuar(email: String, displayName: String, profilePictureUri: String) {
        val prefs = getSharedPreferences("autoperitaje_user_session", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_email", email)
            putString("user_display_name", displayName)
            putString("user_photo_uri", profilePictureUri)
            apply()
        }

        Toast.makeText(this, "Bienvenido, $displayName", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("username", email)
            putExtra("user_display_name", displayName)
        }
        startActivity(intent)
        finish()
    }

    private fun showErrorDialog(code: String, message: String) {val dialogFragment = ErrorDialogFragment.newInstance(code, message)
        dialogFragment.show(supportFragmentManager, "errorDialog")
    }
}
package com.gama.field.data.sync

import android.app.Activity
import android.content.Context
import android.util.Log
import com.gama.field.R
import com.microsoft.identity.client.*
import com.microsoft.identity.client.exception.MsalException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Autenticación con Microsoft Graph usando MSAL (flujo delegado).
 *
 * CÓMO FUNCIONA:
 *   - Primera vez: el usuario ve la pantalla de login de Microsoft (solo una vez).
 *   - Siguientes veces: token silencioso, sin ningún popup.
 *
 * PENDIENTE EN AZURE PORTAL (portal.azure.com → PruebaSincApp → Authentication):
 *   → "Add a platform" → "Mobile and desktop applications"
 *   → URI de redirección: msalea85b9a5-3f86-4f77-972a-d3c34bfcd6d2://auth
 *   (API permissions Files.ReadWrite ya configurado ✅)
 */
object OneDriveAuthManager {
    private const val TAG = "OneDriveAuth"

    /** Carpeta dentro del OneDrive donde se guardan los archivos */
    const val ONEDRIVE_FOLDER = "GamaField"

    private val SCOPES = listOf("Files.ReadWrite")

    @Volatile
    private var msalApp: ISingleAccountPublicClientApplication? = null

    /**
     * Inicializa MSAL de forma asíncrona. Llamar en MainActivity.onCreate().
     * Es seguro llamarlo múltiples veces.
     */
    fun init(context: Context) {
        if (msalApp != null) return
        try {
            PublicClientApplication.createSingleAccountPublicClientApplication(
                context.applicationContext,
                R.raw.msal_config,
                object : IPublicClientApplication.ISingleAccountApplicationCreatedListener {
                    override fun onCreated(app: ISingleAccountPublicClientApplication) {
                        msalApp = app
                        Log.i(TAG, "MSAL inicializado. Sesión activa: ${isSignedIn()}")
                    }
                    override fun onError(e: MsalException) {
                        Log.e(TAG, "Error al inicializar MSAL", e)
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Excepción al inicializar MSAL", e)
        }
    }

    /**
     * true si ya hay sesión guardada — el token se obtiene en silencio,
     * sin mostrar ningún popup al usuario.
     */
    fun isSignedIn(): Boolean = try {
        msalApp?.currentAccount?.currentAccount != null
    } catch (e: Exception) {
        false
    }

    /**
     * Obtiene token en silencio (sin UI). Devuelve null si no hay sesión activa.
     * Llamar desde Dispatchers.IO.
     */
    suspend fun getTokenSilently(): String? = withContext(Dispatchers.IO) {
        val app = msalApp ?: run {
            Log.w(TAG, "MSAL no inicializado todavía")
            return@withContext null
        }
        return@withContext try {
            val account = app.currentAccount?.currentAccount
                ?: return@withContext null.also {
                    Log.w(TAG, "Sin sesión activa. Conectar OneDrive primero.")
                }
            val result = app.acquireTokenSilent(
                AcquireTokenSilentParameters.Builder()
                    .fromAuthority(account.authority)
                    .withScopes(SCOPES)
                    .forAccount(account)
                    .build()
            )
            Log.i(TAG, "Token silencioso para: ${account.username}")
            result?.accessToken
        } catch (e: MsalException) {
            Log.w(TAG, "Token silencioso falló (${e.errorCode}): ${e.message}")
            null
        } catch (e: Exception) {
            Log.w(TAG, "Excepción token silencioso", e)
            null
        }
    }

    /**
     * Abre la pantalla de login de Microsoft. Solo la primera vez.
     * Llamar desde el hilo principal (Dispatchers.Main) con un Activity activo.
     */
    suspend fun loginInteractive(activity: Activity): String? =
        suspendCancellableCoroutine { cont ->
            val app = msalApp ?: run {
                Log.e(TAG, "MSAL no inicializado para login interactivo")
                cont.resume(null)
                return@suspendCancellableCoroutine
            }
            app.acquireToken(
                AcquireTokenParameters.Builder()
                    .startAuthorizationFromActivity(activity)
                    .withScopes(SCOPES)
                    .withCallback(object : AuthenticationCallback {
                        override fun onSuccess(result: IAuthenticationResult) {
                            Log.i(TAG, "Login exitoso: ${result.account.username}")
                            cont.resume(result.accessToken)
                        }
                        override fun onError(e: MsalException) {
                            Log.e(TAG, "Error login Microsoft: ${e.message}")
                            cont.resume(null)
                        }
                        override fun onCancel() {
                            Log.i(TAG, "Login cancelado por el usuario")
                            cont.resume(null)
                        }
                    })
                    .build()
            )
        }

    /** Cierra la sesión de Microsoft. */
    fun signOut() {
        try {
            msalApp?.signOut(object : ISingleAccountPublicClientApplication.SignOutCallback {
                override fun onSignOut() { Log.i(TAG, "Sesión cerrada") }
                override fun onError(e: MsalException) { Log.e(TAG, "Error signOut", e) }
            })
        } catch (e: Exception) {
            Log.e(TAG, "Excepción signOut", e)
        }
    }
}

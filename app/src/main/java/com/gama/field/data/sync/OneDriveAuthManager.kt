package com.gama.field.data.sync

import android.app.Activity
import android.content.Context
import android.util.Log
import com.gama.field.R
import com.microsoft.identity.client.AcquireTokenParameters
import com.microsoft.identity.client.AcquireTokenSilentParameters
import com.microsoft.identity.client.AuthenticationCallback
import com.microsoft.identity.client.IAccount
import com.microsoft.identity.client.IAuthenticationResult
import com.microsoft.identity.client.IPublicClientApplication
import com.microsoft.identity.client.ISingleAccountPublicClientApplication
import com.microsoft.identity.client.PublicClientApplication
import com.microsoft.identity.client.exception.MsalException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Maneja la autenticación con Microsoft (OneDrive) usando MSAL OAuth.
 *
 * Flujo:
 * 1. Al arrancar la app se llama a init() + loadCachedAccount() para ver si el
 *    usuario ya inició sesión antes.
 * 2. Si no hay sesión → mostrar botón "Conectar OneDrive" → llama acquireTokenInteractive().
 * 3. Para sync en background → acquireTokenSilent() renueva el token sin molestar al usuario.
 * 4. El usuario puede desconectarse con signOut().
 *
 * CONFIGURACIÓN REQUERIDA (una sola vez):
 *   - Registrar la app en portal.azure.com → App Registrations → New registration
 *     · Tipo: Public client/native (mobile & desktop)
 *     · URI de redirección: msauth://com.gama.field/{KEY_HASH}
 *   - Obtener KEY_HASH del keystore debug:
 *       keytool -exportcert -alias androiddebugkey -keystore ~/.android/debug.keystore | openssl sha1 -binary | openssl base64
 *   - Llenar res/raw/msal_config.json con client_id y redirect_uri obtenidos
 */
object OneDriveAuthManager {
    private const val TAG = "OneDriveAuth"
    val SCOPES = listOf("https://graph.microsoft.com/Files.ReadWrite")

    @Volatile private var msalApp: ISingleAccountPublicClientApplication? = null
    @Volatile private var currentAccount: IAccount? = null

    // ─────────────────────────────────────────────────────────
    // Inicialización
    // ─────────────────────────────────────────────────────────

    /**
     * Inicializa MSAL. Llamar una sola vez en MainActivity.onCreate().
     * El callback devuelve el resultado de forma asíncrona, así que la
     * app puede seguir cargando mientras tanto.
     */
    fun init(context: Context) {
        if (msalApp != null) return
        try {
            PublicClientApplication.createSingleAccountPublicClientApplication(
                context.applicationContext,
                R.raw.msal_config,
                object : IPublicClientApplication.ISingleAccountApplicationCreatedListener {
                    override fun onCreated(application: ISingleAccountPublicClientApplication) {
                        msalApp = application
                        Log.i(TAG, "MSAL inicializado correctamente")
                    }
                    override fun onError(exception: MsalException) {
                        Log.e(TAG, "Error al inicializar MSAL: ${exception.message}")
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Excepción al inicializar MSAL", e)
        }
    }

    // ─────────────────────────────────────────────────────────
    // Estado de sesión
    // ─────────────────────────────────────────────────────────

    /**
     * Verifica si hay una cuenta en caché (sesión previa).
     * Devuelve el email si hay sesión activa, null si no.
     * Llamar en el init del ViewModel de Home.
     */
    suspend fun loadCachedAccount(): String? = withContext(Dispatchers.IO) {
        val app = msalApp ?: return@withContext null
        suspendCancellableCoroutine { cont ->
            app.getCurrentAccountAsync(object : ISingleAccountPublicClientApplication.CurrentAccountCallback {
                override fun onAccountLoaded(activeAccount: IAccount?) {
                    currentAccount = activeAccount
                    cont.resume(activeAccount?.username)
                }
                override fun onAccountChanged(prior: IAccount?, current: IAccount?) {
                    currentAccount = current
                    cont.resume(current?.username)
                }
                override fun onError(exception: MsalException) {
                    Log.e(TAG, "Error cargando cuenta en caché", exception)
                    cont.resume(null)
                }
            })
        }
    }

    fun getSignedInEmail(): String? = currentAccount?.username

    // ─────────────────────────────────────────────────────────
    // Autenticación con UI (primera vez)
    // ─────────────────────────────────────────────────────────

    /**
     * Abre el login de Microsoft en el navegador del dispositivo.
     * DEBE llamarse desde el hilo principal (lo hace withContext(Main)).
     * Devuelve el email del usuario si tuvo éxito, null si canceló o falló.
     */
    suspend fun acquireTokenInteractive(activity: Activity): String? =
        withContext(Dispatchers.Main) {
            val app = msalApp ?: return@withContext null
            suspendCancellableCoroutine { cont ->
                val params = AcquireTokenParameters.Builder()
                    .startAuthorizationFromActivity(activity)
                    .withScopes(SCOPES)
                    .withCallback(object : AuthenticationCallback {
                        override fun onSuccess(result: IAuthenticationResult) {
                            currentAccount = result.account
                            Log.i(TAG, "Login exitoso: ${result.account.username}")
                            cont.resume(result.account.username)
                        }
                        override fun onError(exception: MsalException) {
                            Log.e(TAG, "Error en login interactivo", exception)
                            cont.resume(null)
                        }
                        override fun onCancel() {
                            Log.i(TAG, "Login cancelado por el usuario")
                            cont.resume(null)
                        }
                    })
                    .build()
                app.acquireToken(params)
            }
        }

    // ─────────────────────────────────────────────────────────
    // Token silencioso (background sync)
    // ─────────────────────────────────────────────────────────

    /**
     * Obtiene un token de acceso válido sin mostrar UI.
     * MSAL lo renueva automáticamente si el token expiró.
     * Devuelve null si no hay sesión activa (el usuario necesita autenticarse).
     */
    suspend fun acquireTokenSilent(): String? = withContext(Dispatchers.IO) {
        val app = msalApp ?: return@withContext null

        // Si currentAccount está vacío, intentamos cargar desde caché
        if (currentAccount == null) {
            loadCachedAccount()
        }

        val account = currentAccount ?: return@withContext null

        return@withContext try {
            val params = AcquireTokenSilentParameters.Builder()
                .withScopes(SCOPES)
                .forAccount(account)
                .fromAuthority(account.authority)
                .build()
            val result = app.acquireTokenSilent(params)
            result.accessToken
        } catch (e: MsalException) {
            Log.w(TAG, "Token silencioso falló (${e.errorCode}). Se requiere login.", e)
            null
        } catch (e: Exception) {
            Log.w(TAG, "Error obteniendo token silencioso", e)
            null
        }
    }

    // ─────────────────────────────────────────────────────────
    // Cerrar sesión
    // ─────────────────────────────────────────────────────────

    suspend fun signOut() = withContext(Dispatchers.IO) {
        val app = msalApp ?: return@withContext
        suspendCancellableCoroutine<Unit> { cont ->
            app.signOut(object : ISingleAccountPublicClientApplication.SignOutCallback {
                override fun onSignOut() {
                    currentAccount = null
                    Log.i(TAG, "Sesión OneDrive cerrada")
                    cont.resume(Unit)
                }
                override fun onError(exception: MsalException) {
                    Log.e(TAG, "Error al cerrar sesión", exception)
                    cont.resume(Unit)
                }
            })
        }
    }
}

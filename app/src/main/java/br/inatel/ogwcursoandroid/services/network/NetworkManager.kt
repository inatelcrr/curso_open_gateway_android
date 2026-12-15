package br.inatel.ogwcursoandroid.services.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import br.inatel.ogwcursoandroid.R
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

private const val TAG = "NetworkManager"

sealed interface CellularRequestResult {
    data class Completed(val response: Response) : CellularRequestResult
    data class Error(val message: String) : CellularRequestResult
    data class CellularNetworkNotAvailable(val message: String) : CellularRequestResult
    data class CellularNetworkLost(val message: String) : CellularRequestResult
    data class PermissionDeniedForNetworkState(val message: String) : CellularRequestResult
}

@Singleton
class NetworkManager @Inject constructor() {
    fun isCellularAvailable(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        val result = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        Log.i(TAG, "isCellularAvailable: ${result}")
        return result
    }

    suspend fun makeCellularRequest(context: Context, request: Request): CellularRequestResult {
        Log.i(TAG, "Starting the request using cellular interface")

        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val networkRequest =
            NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                .build()

        return suspendCancellableCoroutine { continuation ->
            val networkCallback = object : ConnectivityManager.NetworkCallback() {

                override fun onAvailable(network: Network) {
                    Log.i(TAG, "onAvailable")
                    Log.i(TAG, "Cellular interface is available")
                    try {
                        val client =
                            OkHttpClient
                                .Builder()
                                .followRedirects(false)
                                .followSslRedirects(false)
                                .socketFactory(network.socketFactory)
                                .connectTimeout(60, TimeUnit.SECONDS)
                                .readTimeout(60, TimeUnit.SECONDS)
                                .writeTimeout(60, TimeUnit.SECONDS)
                                .callTimeout(60, TimeUnit.SECONDS)
                                .build()
                        Log.i(TAG, "Sending the request...")
                        val response = client.newCall(request).execute()
                        Log.i(TAG, "Response received...")
                        continuation.resume(CellularRequestResult.Completed(response))
                    } catch (e: IOException) {
                        Log.e("CellularRequest", "Network request failed", e)
                        continuation.resume(CellularRequestResult.Error(
                            context.getString(
                                R.string.str_network_request_failed,
                                e.message
                            )))
                    } catch (e: Exception) {
                        Log.e("CellularRequest", "An unexpected error occurred", e)
                        continuation.resume(CellularRequestResult.Error(
                            context.getString(
                                R.string.str_an_unexpected_error_occurred_message,
                                e.message
                            )))
                    }
                }

                override fun onUnavailable() {
                    Log.i(TAG, "onUnavailable")
                    try {
                        connectivityManager.unregisterNetworkCallback(this)
                        if (continuation.isActive) {
                            Log.e(TAG, "Cellular network not available")
                            continuation.resume(CellularRequestResult.CellularNetworkNotAvailable(context.getString(R.string.str_cellular_network_not_available)))
                        }
                    } catch (e: IllegalArgumentException) {
                        Log.e(TAG, "Failed to unregister network callback", e)
                        continuation.resume(CellularRequestResult.Error(context.getString(R.string.str_failed_to_unregister_network_callback)))
                    }
                }

                override fun onLost(network: Network) {
                    Log.i(TAG, "onLost")
                    try {
                        connectivityManager.unregisterNetworkCallback(this)
                        if (continuation.isActive) {
                            Log.e(TAG, "Cellular network was lost")
                            continuation.resume(CellularRequestResult.CellularNetworkLost(context.getString(R.string.str_cellular_network_was_lost)))
                        }
                    } catch (_: IllegalArgumentException) {
                        Log.e(TAG, "Callback might have already been unregistered. Ignoring...")
                    }
                }
            }

            try {
                Log.i(TAG, "Starting the network callback")
                val result = connectivityManager.requestNetwork(networkRequest, networkCallback, 5_000)
                Log.i(TAG, "Network callback result: $result")
            } catch (e: SecurityException) {
                Log.e("CellularRequest", "Permission denied for network state", e)
                continuation.resume(CellularRequestResult.PermissionDeniedForNetworkState(context.getString(R.string.str_permission_denied_for_network_state)))
            }

            continuation.invokeOnCancellation {
                Log.i(TAG, "Cancelling the network callback")
                try {
                    connectivityManager.unregisterNetworkCallback(networkCallback)
                } catch (_: IllegalArgumentException) {
                    Log.e(TAG, "Already unregistered. Ignoring...")
                }
            }
        }
    }
}
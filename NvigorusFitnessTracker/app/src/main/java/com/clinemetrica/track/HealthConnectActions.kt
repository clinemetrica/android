package com.clinemetrica.track

//https://note-com.translate.goog/jazzy_briony4453/n/n27b5a386c671?_x_tr_sl=auto&_x_tr_tl=en&_x_tr_hl=en-US&_x_tr_pto=wapp&_x_tr_hist=true

import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat.startActivity
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.HealthConnectClient.Companion.SDK_AVAILABLE
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull


// The minimum android level that can use Health Connect
const val MIN_SUPPORTED_SDK = Build.VERSION_CODES.O_MR1

val PERMISSIONS =
    setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
    )

/**
 * Demonstrates reading and writing from Health Connect.
 */
class HealthConnectActions(private val context: Context) {
    private val healthConnectClient by lazy { HealthConnectClient.getOrCreate(context) }


    private var availability = mutableStateOf(HealthConnectAvailability.NOT_SUPPORTED)

    init {
        checkAvailability()
    }

    fun hcAvailability() : HealthConnectAvailability{
        return availability.value
    }


    private fun checkAvailability(){
        availability.value = when {
            HealthConnectClient.getSdkStatus(context) == SDK_AVAILABLE -> HealthConnectAvailability.INSTALLED
            isSupported() -> HealthConnectAvailability.NOT_INSTALLED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }


    fun downloadHealthConnect(){
        val uriString = "market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setPackage("com.android.vending")
                data = Uri.parse(uriString)
                putExtra("overlay", true)
                putExtra("callerId", context.packageName)
            }
        )
    }


    fun openSettings(){
        Log.d(TAG, "openSettings enter")
        val settingsIntent = Intent()
        settingsIntent.action = HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS
        startActivity(context, settingsIntent, null)

        /*
                okay on emulator.
                on device receives fatal error requires android.permission.GRANT_RUNTIME_PERMISSIONS
                fallback to ACTION_HEALTH_CONNECT_SETTINGS for now
                Intent(HealthConnectManager.ACTION_MANAGE_HEALTH_PERMISSIONS)
                    .putExtra(Intent.EXTRA_PACKAGE_NAME, context.packageName)
        */
    }


    private fun isSupported() = Build.VERSION.SDK_INT >= MIN_SUPPORTED_SDK

    enum class HealthConnectAvailability {
        INSTALLED,
        NOT_INSTALLED,
        NOT_SUPPORTED
    }






    // https://www.dhiwise.com/post/mastering-asynchronous-programming-a-deep-dive
    fun hasPermissions() : Boolean {
        Log.d(TAG,"HealthConnectManager Enter")

        val granted: Boolean =  runBlocking {
            try {
                withTimeoutOrNull(1000) {
                    Log.d(TAG,"HealthConnectManager calling client.permissionController getGrantedPermissions.containsAll")

                    healthConnectClient.permissionController.getGrantedPermissions().containsAll(PERMISSIONS)
                }  ?: false

            } catch (e: TimeoutCancellationException) {
                Log.d(TAG,"HealthConnectManager hasPermissions time out waiting for the result return false")
                return@runBlocking false
            }
        }

        return granted
    }

}
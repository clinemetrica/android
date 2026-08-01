package com.clinemetrica.track

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class HealthConnectPermissionsActivity : AppCompatActivity() {
    var tag = "HealthConnectPermissionsActivity"

    private val permissionsSet = setOf(
        HealthPermission.getReadPermission(StepsRecord::class)
    )

    companion object {
        const val NO = 0
        const val YES = 1
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(tag,"HealthConnectPermissions onCreate")
        super.onCreate(savedInstanceState)
        checkPermissionsAndRun()
    }


    private fun checkPermissionsAndRun() {
        Log.d(tag,"HealthConnectPermissions checkPermissionsAndRun ENTER")


        val requestPermissionActivityContract = PermissionController.createRequestPermissionResultContract()
        val requestPermissions = registerForActivityResult(
            requestPermissionActivityContract
            ) { granted ->
            Log.d(tag,"HealthConnectPermissions checkPermissionsAndRun granted")
                if (granted.containsAll(permissionsSet)) {
                    // Permissions successfully granted

                    val intent = Intent()
                    intent.putExtra("result", YES)
                    setResult(RESULT_OK, intent)
                    finish()

                    //lifecycleScope.launch {
                    //    Log.d(tag,"HealthConnectPermissions checkPermissionsAndRun onPermissionAvailable")
                    //    onPermissionAvailable(client)
                    //}
                } else {
                    Log.d(tag,"HealthConnectPermissions checkPermissionsAndRun onPermissionDenied")
                    val intent = Intent()
                    intent.putExtra("result", NO)
                    setResult(RESULT_OK, intent)
                    finish()
                }
        }


        lifecycleScope.launch {
            requestPermissions.launch(permissionsSet)
        }
    }
}


/*
 fun hasPermissions() : Boolean {
    Log.d(tag,"HealthConnectPermissionsTimed hasPermissions Enter")
    val client = HealthConnectClient.getOrCreate(this)
    val granted: Boolean =  runBlocking {
        try {
            withTimeoutOrNull(1000) {
                Log.d(tag,"HealthConnectPermissionsTimed calling client.permissionController.")

                client.permissionController.getGrantedPermissions().containsAll(permissionsSet)
            }  ?: false

        } catch (e: TimeoutCancellationException) {
            Log.d(tag,"HealthConnectPermissionsTimed hasPermissions out waiting for the result")
            return@runBlocking true
        }
    }

    return granted
}

fun hasPermissionsScope(healthConnectClient: HealthConnectClient) {
    lifecycleScope.launch {
        val granted = healthConnectClient.permissionController.getGrantedPermissions()
        if (granted.containsAll(permissionsSet)) {

        } else {

        }
    }
}
*/
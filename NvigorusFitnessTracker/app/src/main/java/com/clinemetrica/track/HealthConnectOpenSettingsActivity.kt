package com.clinemetrica.track

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class HealthConnectOpenSettingsActivity : AppCompatActivity() {

    val tag = "HealthConnectOpenSettingsActivity"

    companion object {
        const val NO = 0
        const val YES = 1
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(tag, "HealthConnectOpenSettingsActivity onCreate enter")
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_open_health_connect_settings)

        val allowButton: Button = findViewById(R.id.open_health_connect_settings_allow_button)
        val cancelButton: ImageButton = findViewById(R.id.open_health_connect_settings_deny_button)

        allowButton.setOnClickListener {
            Log.d(tag, "HealthConnectOpenSettingsActivity allowButton.setOnClickListener  call clickYes")
            clickYes()
        }


        cancelButton.setOnClickListener {
            clickCancel()
        }

        val extras = intent.extras
        val lang = if ((extras != null)) extras.getString("lang", "en") else "en"
        localize(lang)
    }

    private fun localize(lang: String) {
        val context = this.applicationContext
        val configuration = context.resources.configuration
        configuration.setLocale(Locale(lang))
        val newRes = context.createConfigurationContext(configuration).resources

        val title: TextView = findViewById(R.id.open_health_connect_settings_title)
        val heading: TextView = findViewById(R.id.open_health_connect_settings_heading)
        val text: TextView = findViewById(R.id.open_health_connect_settings_text)
        val allow: Button = findViewById(R.id.open_health_connect_settings_allow_button)
        val deny: ImageButton = findViewById(R.id.open_health_connect_settings_deny_button)

        title.text = newRes.getString(R.string.HEALTH_CONNECT_TITLE)
        heading.text = newRes.getString(R.string.HEALTH_CONNECT_SETTINGS_PERMISSION_REQUIRED)
        text.text = newRes.getString(R.string.HEALTH_CONNECT_PERMISSIONS_TEXT)
        allow.text = newRes.getString(R.string.HEALTH_CONNECT_SETTINGS_OPEN)
        deny.contentDescription = newRes.getString(R.string.HEALTH_CONNECT_BACK)
    }


    private fun clickYes(){
        val intent = Intent()
        setResult(RESULT_OK, intent)
        intent.putExtra("BUTTON_VALUE", YES)
        Log.d(tag, "HealthConnectOpenSettingsActivity clickYes  call finish")
        finish()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Log.d(tag, "HealthConnectOpenSettingsActivity clickYes  call overrideActivityTransition")
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        }
    }

    private fun clickCancel(){
        setResult(RESULT_OK, intent)
        intent.putExtra("BUTTON_VALUE", NO)
        finish()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } 
    }

}

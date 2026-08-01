package com.clinemetrica.track

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class PermissionsRationaleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permission_rationale)

        val backButton: ImageButton = findViewById(R.id.privacy_policy_back)

        backButton.setOnClickListener {
            closeView()
        }


        val sharedPreferences = this.applicationContext.getSharedPreferences("com.clinemetrica.track", MODE_PRIVATE)
        val userSettings = UserSettings(sharedPreferences)
        localize(userSettings.lang)
    }

    private fun localize(lang: String) {
        val context = this.applicationContext
        val configuration = context.resources.configuration
        configuration.setLocale(Locale(lang))
        val newRes = context.createConfigurationContext(configuration).resources

        val title: TextView = findViewById(R.id.privacy_policy_title)
        val heading: TextView = findViewById(R.id.privacy_policy_heading)
        val privacyText: TextView = findViewById(R.id.privacy_policy_text)
        val backButton: ImageButton = findViewById(R.id.privacy_policy_back)

        title.text = newRes.getString(R.string.HEALTH_CONNECT_TITLE)
        heading.text = newRes.getString(R.string.HEALTH_CONNECT_PRIVACY_POLICY)
        privacyText.text = newRes.getString(R.string.HEALTH_CONNECT_PRIVACY_POLICY_TEXT)
        backButton.contentDescription = newRes.getString(R.string.HEALTH_CONNECT_BACK)
    }


    private fun closeView(){
        finish()
    }

}
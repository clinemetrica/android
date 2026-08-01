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

//   https://developer.android.com/health-and-fitness/guides/health-connect/test/test-cases

class HealthConnectPromptActivity : AppCompatActivity() {

    val tag = "HealthConnectPromptActivity"

    companion object {
        const val NO = 0
        const val YES = 1
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(tag, "HealthConnectPrompt onCreate enter")
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permissions)

        val allowButton: Button = findViewById(R.id.activity_permissions_allow)
        val cancelButton: ImageButton = findViewById(R.id.activity_permissions_deny)

        allowButton.setOnClickListener {
            Log.d(tag, "HealthConnectPrompt allowButton.setOnClickListener  call clickYes")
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

        val title: TextView = findViewById(R.id.activity_permissions_title)
        val heading: TextView = findViewById(R.id.activity_permissions_heading)
        val text: TextView = findViewById(R.id.activity_permissions_text)
        val allow: Button = findViewById(R.id.activity_permissions_allow)
        val deny: ImageButton = findViewById(R.id.activity_permissions_deny)
        val edit: TextView = findViewById(R.id.activity_permissions_edit)

        title.text = newRes.getString(R.string.HEALTH_CONNECT_TITLE)
        heading.text = newRes.getString(R.string.PROMPT_HEALTH_CONNECT_PERMISSIONS_HEADING)
        text.text = newRes.getString(R.string.HEALTH_CONNECT_PERMISSIONS_TEXT)
        allow.text = newRes.getString(R.string.PROMPT_HEALTH_CONNECT_CONTINUE)
        deny.contentDescription = newRes.getString(R.string.HEALTH_CONNECT_BACK)
        edit.text = newRes.getString(R.string.PROMPT_HEALTH_CONNECT_CAN_EDIT)

    }

        private fun clickYes(){
            val intent = Intent()
            setResult(RESULT_OK, intent)
            intent.putExtra("BUTTON_VALUE", YES)
            Log.d(tag, "HealthConnectPrompt clickYes  call finish")
            finish()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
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

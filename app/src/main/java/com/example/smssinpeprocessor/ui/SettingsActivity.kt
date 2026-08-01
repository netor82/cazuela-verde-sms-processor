package com.example.smssinpeprocessor.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smssinpeprocessor.data.Settings
import com.example.smssinpeprocessor.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var settings: Settings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settings = Settings(this)
        loadCurrentSettings()

        binding.buttonSave.setOnClickListener {
            saveSettings()
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadCurrentSettings() {
        binding.editSourceNumber.setText(settings.sourceNumber)
        binding.editEndpointUrl.setText(settings.endpointUrl)
        binding.editBearerToken.setText(settings.bearerToken)
        binding.editJsonTemplate.setText(settings.jsonTemplate)
        binding.checkboxTrustAllCerts.isChecked = settings.trustAllCerts
    }

    private fun saveSettings() {
        settings.sourceNumber = binding.editSourceNumber.text.toString()
        settings.endpointUrl = binding.editEndpointUrl.text.toString()
        settings.bearerToken = binding.editBearerToken.text.toString()
        settings.jsonTemplate = binding.editJsonTemplate.text.toString()
        settings.trustAllCerts = binding.checkboxTrustAllCerts.isChecked
    }
}

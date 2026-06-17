package com.smsforwarder.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.smsforwarder.databinding.ActivityMainBinding
import com.smsforwarder.service.EmailSender
import com.smsforwarder.util.EmailSettings
import com.smsforwarder.util.SettingsManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var settingsManager: SettingsManager

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            showStatus("✅ Permissions granted. App is active.")
        } else {
            showStatus("❌ SMS permission required! Please grant permission.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settingsManager = SettingsManager(this)

        loadSettings()
        setupButtons()
        checkPermissions()
    }

    private fun loadSettings() {
        lifecycleScope.launch {
            val settings = settingsManager.settingsFlow.first()
            binding.apply {
                etSmtpHost.setText(settings.smtpHost)
                etSmtpPort.setText(settings.smtpPort)
                etSenderEmail.setText(settings.senderEmail)
                etSenderPassword.setText(settings.senderPassword)
                etRecipientEmail.setText(settings.recipientEmail)
            }
        }
    }

    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            saveSettings()
        }

        binding.btnTest.setOnClickListener {
            testEmail()
        }
    }

    private fun saveSettings() {
        val settings = EmailSettings(
            smtpHost = binding.etSmtpHost.text.toString().trim(),
            smtpPort = binding.etSmtpPort.text.toString().trim(),
            senderEmail = binding.etSenderEmail.text.toString().trim(),
            senderPassword = binding.etSenderPassword.text.toString().trim(),
            recipientEmail = binding.etRecipientEmail.text.toString().trim()
        )

        lifecycleScope.launch {
            settingsManager.saveSettings(settings)
            showStatus("✅ Settings saved")
        }
    }

    private fun testEmail() {
        showStatus("📧 Sending test email...")
        lifecycleScope.launch {
            val settings = settingsManager.settingsFlow.first()
            val result = EmailSender.sendOtpEmail(
                settings = settings,
                sender = "Test",
                otpCode = "123456",
                fullMessage = "This is a test message. Your OTP code: 123456"
            )
            if (result.isSuccess) {
                showStatus("✅ Test email sent!")
            } else {
                showStatus("❌ Error: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    private fun checkPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        } else {
            showStatus("✅ App is active — OTPs will be forwarded to email")
        }
    }

    private fun showStatus(message: String) {
        runOnUiThread {
            binding.tvStatus.text = message
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }
}
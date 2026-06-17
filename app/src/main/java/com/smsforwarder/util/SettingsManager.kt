package com.smsforwarder.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

data class EmailSettings(
    val smtpHost: String = "smtp.gmail.com",
    val smtpPort: String = "587",
    val senderEmail: String = "",
    val senderPassword: String = "",   // Gmail App Password kullan!
    val recipientEmail: String = ""
)

class SettingsManager(private val context: Context) {

    companion object {
        val SMTP_HOST = stringPreferencesKey("smtp_host")
        val SMTP_PORT = stringPreferencesKey("smtp_port")
        val SENDER_EMAIL = stringPreferencesKey("sender_email")
        val SENDER_PASSWORD = stringPreferencesKey("sender_password")
        val RECIPIENT_EMAIL = stringPreferencesKey("recipient_email")
    }

    val settingsFlow: Flow<EmailSettings> = context.dataStore.data.map { prefs ->
        EmailSettings(
            smtpHost = prefs[SMTP_HOST] ?: "smtp.gmail.com",
            smtpPort = prefs[SMTP_PORT] ?: "587",
            senderEmail = prefs[SENDER_EMAIL] ?: "",
            senderPassword = prefs[SENDER_PASSWORD] ?: "",
            recipientEmail = prefs[RECIPIENT_EMAIL] ?: ""
        )
    }

    suspend fun saveSettings(settings: EmailSettings) {
        context.dataStore.edit { prefs ->
            prefs[SMTP_HOST] = settings.smtpHost
            prefs[SMTP_PORT] = settings.smtpPort
            prefs[SENDER_EMAIL] = settings.senderEmail
            prefs[SENDER_PASSWORD] = settings.senderPassword
            prefs[RECIPIENT_EMAIL] = settings.recipientEmail
        }
    }
}

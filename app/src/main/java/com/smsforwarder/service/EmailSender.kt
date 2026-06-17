package com.smsforwarder.service

import android.util.Log
import com.smsforwarder.util.EmailSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailSender {

    private const val TAG = "EmailSender"

    suspend fun sendOtpEmail(
        settings: EmailSettings,
        sender: String,
        otpCode: String,
        fullMessage: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (settings.senderEmail.isEmpty() || settings.senderPassword.isEmpty() || settings.recipientEmail.isEmpty()) {
                return@withContext Result.failure(Exception("Email settings are incomplete"))
            }

            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.host", settings.smtpHost)
                put("mail.smtp.port", settings.smtpPort)
                put("mail.smtp.ssl.trust", settings.smtpHost)
            }

            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication() =
                    PasswordAuthentication(settings.senderEmail, settings.senderPassword)
            })

            val subject = "OTP Code:"
            val body = """
                $fullMessage
                           """.trimMargin()

            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(settings.senderEmail))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(settings.recipientEmail))
                setSubject(subject)
                setText(body, "UTF-8")
            }

            Transport.send(message)
            Log.d(TAG, "Email sent: $otpCode")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to send email", e)
            Result.failure(e)
        }
    }
}
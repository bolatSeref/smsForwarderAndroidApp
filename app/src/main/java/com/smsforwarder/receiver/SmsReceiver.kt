package com.smsforwarder.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.smsforwarder.service.EmailSender
import com.smsforwarder.util.OtpDetector
import com.smsforwarder.util.SettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    private val TAG = "SmsReceiver"
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        // Çoklu parçalı SMS'leri birleştir
        val sender = messages[0].originatingAddress ?: "Bilinmeyen"
        val body = messages.joinToString("") { it.messageBody }

        Log.d(TAG, "SMS alındı. Gönderen: $sender")

        // OTP mu kontrol et
        if (!OtpDetector.isOtpMessage(body)) {
            Log.d(TAG, "OTP değil, atlandı")
            return
        }

        val otpCode = OtpDetector.extractOtpCode(body) ?: run {
            Log.w(TAG, "OTP kodu çıkarılamadı")
            return
        }

        Log.d(TAG, "OTP tespit edildi: $otpCode")

        // Email gönder
        scope.launch {
            try {
                val settings = SettingsManager(context).settingsFlow.first()
                val result = EmailSender.sendOtpEmail(
                    settings = settings,
                    sender = sender,
                    otpCode = otpCode,
                    fullMessage = body
                )
                if (result.isSuccess) {
                    Log.d(TAG, "✅ OTP email gönderildi")
                } else {
                    Log.e(TAG, "❌ Email gönderilemedi: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Hata", e)
            }
        }
    }
}

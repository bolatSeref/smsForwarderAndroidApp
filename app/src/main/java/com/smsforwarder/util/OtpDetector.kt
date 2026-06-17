package com.smsforwarder.util

object OtpDetector {

    // Regex patterns to capture OTP/2FA codes
    private val OTP_PATTERNS = listOf(
        Regex("""(?i)(?:code|kod|otp|pin|verification|doğrulama|şifre)[^\d]*(\d{4,8})"""),
        Regex("""(\d{4,8})\s*(?:is your|kodunuz|code|verification)"""),
        Regex("""(?i)(?:your|sizin).*?(\d{4,8})"""),
        Regex("""G-(\d{6})"""),           // Google
        Regex("""(\d{6})\s*is your"""),   // Generic 6-digit
        Regex("""(\d{4,8})\b""")          // Fallback:
    )

    // Check if the message contains an OTP
    fun isOtpMessage(body: String): Boolean {
        val lowerBody = body.lowercase()
        val otpKeywords = listOf(
            "code", "kod", "otp", "verification", "doğrulama",
            "authenticate", "token", "pin", "şifre", "verify",
            "security code", "güvenlik kodu", "one-time", "tek kullanım", "sicherheitscode"
        )
        return otpKeywords.any { lowerBody.contains(it) } &&
                OTP_PATTERNS.dropLast(1).any { it.containsMatchIn(body) }
    }

    // Extract OTP code from message
    fun extractOtpCode(body: String): String? {
        for (pattern in OTP_PATTERNS) {
            val match = pattern.find(body)
            if (match != null) {
                return match.groupValues[1]
            }
        }
        return null
    }
}

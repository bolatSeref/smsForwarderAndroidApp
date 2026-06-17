# SMS OTP Forwarder — Android Kotlin

Gelen OTP/2FA SMS'lerini otomatik olarak email ile ileten Android uygulaması.
Cypress pipeline testleri için geliştirildi.

## Nasıl Çalışır

1. Telefona SMS gelir
2. Uygulama OTP içerip içermediğini kontrol eder
3. OTP ise kodu çıkarıp email olarak iletir

## Kurulum

### 1. Android Studio'da Aç
```
File → Open → SmsForwarder klasörünü seç
```

### 2. Gmail App Password Oluştur
Gmail kullanıyorsan normal şifren **çalışmaz**, App Password gerekli:
1. [myaccount.google.com](https://myaccount.google.com) → Güvenlik
2. 2 Adımlı Doğrulama → Uygulama Şifreleri
3. "Diğer" seç → "SMS Forwarder" yaz → Oluştur
4. Çıkan 16 haneli şifreyi kaydet

### 3. Uygulamayı Yapılandır
Uygulamayı aç ve şunları gir:
- **SMTP Sunucu**: `smtp.gmail.com`
- **SMTP Port**: `587`
- **Gönderen Email**: Gmail adresin
- **App Password**: Az önce oluşturduğun şifre
- **Alıcı Email**: Kodların geleceği email

### 4. Test Et
"Test Emaili Gönder" butonuna bas — email gelirse hazırsın!

## Proje Yapısı

```
app/src/main/java/com/smsforwarder/
├── receiver/
│   └── SmsReceiver.kt       # SMS yakalama
├── service/
│   └── EmailSender.kt       # Email gönderme (JavaMail)
├── ui/
│   └── MainActivity.kt      # Ayarlar ekranı
└── util/
    ├── OtpDetector.kt        # OTP regex tespiti
    └── SettingsManager.kt    # DataStore ile ayar saklama
```

## OTP Tespiti

Şu pattern'leri yakalar:
- `code: 123456`
- `kodunuz: 1234`
- `G-123456` (Google)
- `123456 is your verification code`
- Ve daha fazlası...

## Diğer SMTP Sağlayıcıları

| Sağlayıcı | Host | Port |
|-----------|------|------|
| Gmail | smtp.gmail.com | 587 |
| Outlook | smtp-mail.outlook.com | 587 |
| Yahoo | smtp.mail.yahoo.com | 587 |

## Dikkat

- Uygulama telefon yeniden başlatılsa bile SMS'leri yakalamaya devam eder (BroadcastReceiver)
- Şifre DataStore'da saklanır (şifreli değil) — sadece kişisel kullanım için
- Doğu üretim uygulamaları için EncryptedSharedPreferences kullan

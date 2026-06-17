# 🔐 SMS OTP Forwarder

An Android app that automatically detects incoming OTP/2FA SMS messages and forwards them to your email — so you never miss a verification code, even when your phone is out of reach.

---

## 📱 Screenshots

<!-- Add your screenshots here -->
| Main Screen | Status Active |
|---|---|
| ![main](screenshots/main.png) | ![status](screenshots/status.png) |

---

## ✨ Features

- 📩 Automatically detects incoming OTP/2FA SMS messages
- 📧 Forwards OTP codes to your email instantly
- 🔍 Smart regex-based OTP detection
- ⚙️ Configurable SMTP settings (works with Gmail, Outlook, etc.)
- 🔒 Credentials stored securely with Jetpack DataStore
- 📬 Built-in test email functionality
- 🚀 Runs silently in the background via BroadcastReceiver

---

## 🏗️ Architecture & Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | ViewBinding + CardView |
| Background | BroadcastReceiver |
| Email | JavaMail (SMTP) |
| Storage | Jetpack DataStore |
| Async | Kotlin Coroutines |
| Min SDK | API 21 (Android 5.0) |
| Target SDK | API 34 (Android 14) |

---

## ⚙️ How It Works

```
Incoming SMS
     │
     ▼
SmsReceiver (BroadcastReceiver)
     │
     ▼
OtpDetector → Regex pattern matching
     │
     ├── Not OTP? → Ignore
     │
     └── OTP detected?
              │
              ▼
         EmailSender (SMTP)
              │
              ▼
      Email delivered to inbox
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- A Gmail account with **2FA enabled**
- A Gmail **App Password** (not your regular password)

### Setup

1. Clone the repo
```bash
git clone https://github.com/bolatSeref/sms-otp-forwarder.git
```

2. Open in Android Studio

3. Build and run on your device

4. In the app:
   - Enter your SMTP settings
   - Enter sender and recipient email
   - Tap **Save Settings**
   - Tap **Send Test Email** to verify

---

## 📧 Gmail SMTP Configuration

| Field | Value |
|---|---|
| SMTP Server | smtp.gmail.com |
| SMTP Port | 587 |
| Sender Email | your@gmail.com |
| App Password | xxxx xxxx xxxx xxxx |

> 💡 Go to [Google Account → Security → App Passwords](https://myaccount.google.com/apppasswords) to generate your App Password.

---

## 🔐 Permissions

| Permission | Reason |
|---|---|
| `RECEIVE_SMS` | To intercept incoming SMS messages |
| `READ_SMS` | To read SMS content for OTP extraction |
| `POST_NOTIFICATIONS` | To show forwarding status (Android 13+) |

---

## 📁 Project Structure

```
app/
├── ui/
│   └── MainActivity.kt          # Settings UI & permission handling
├── receiver/
│   └── SmsReceiver.kt           # BroadcastReceiver for incoming SMS
├── service/
│   └── EmailSender.kt           # SMTP email sending via JavaMail
└── util/
    ├── OtpDetector.kt           # Regex-based OTP detection
    ├── SettingsManager.kt       # Jetpack DataStore wrapper
    └── EmailSettings.kt         # Data class for email config
```

---

## ⚠️ Important Notes

- This app is intended for **personal use only**
- Due to Google Play's SMS permission policy, this app is distributed as an APK
- Your credentials are stored **locally on your device** only — never sent to any server
- Only OTP/2FA messages are forwarded — regular SMS messages are ignored

---

## 🛠️ Built With

- [Kotlin](https://kotlinlang.org/)
- [Jetpack DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- [JavaMail API](https://javaee.github.io/javamail/)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

---

## 👨‍💻 Author

**Seref BOLAT**  
[GitHub](https://github.com/bolatSeref) · [LinkedIn](https://linkedin.com/in/seref-bolat-7568a01aa)

---

## 📄 License

MIT License — feel free to use, modify and distribute.

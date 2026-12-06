# KTS Enterprises for Android

The app opens the live [KTS Enterprise website](https://www.ktsacademy.in/kts%20group.html) and keeps navigation on the KTS website in the same view. Website content, forms, and sign-in use the live site and require an internet connection. External sites, phone links, WhatsApp, and PDFs open in the appropriate Android app. File inputs use the Android file picker.

Install the debug APK on a phone running Android 6.0 or later, or open this folder in Android Studio with JDK 17 and Android SDK 35. Build the debug APK with Gradle 8.9 using `gradle :app:assembleDebug`. The build output is `app/build/outputs/apk/debug/app-debug.apk`.

Package ID: `in.ktsacademy.enterprise`. For Play Store distribution, configure release signing and build a signed Android App Bundle.

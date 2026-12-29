# Neon Racer

Game balapan neon native Android (Kotlin, Canvas custom View, tanpa library eksternal).
Hindari rintangan merah, ambil koin kuning, 3 nyawa, kontrol sentuh kiri/kanan layar.

## Build APK debug
Butuh JDK 17 + Android SDK (platform 34, build-tools 34.0.0).

    export JAVA_HOME=<jdk17>
    export ANDROID_HOME=<android-sdk>
    gradle assembleDebug

APK: app/build/outputs/apk/debug/app-debug.apk

## Play Store (AAB)
1. Buat keystore rilis dan signingConfig release di app/build.gradle.
2. `gradle bundleRelease` -> app/build/outputs/bundle/release/app-release.aab
3. Akun Google Play Console (sekali bayar $25, atas nama pemilik), upload AAB,
   isi listing (ikon 512, screenshot, deskripsi, rating konten, kebijakan privasi), submit review.

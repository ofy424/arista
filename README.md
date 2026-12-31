# ARISTA

**Arsip Digital dan Inventaris Aset Transfer Masuk**

ARISTA adalah aplikasi Android untuk memindai dokumen menjadi PDF, membaca teks dengan OCR, mengelola arsip scan, serta membuka layanan Transfer BMN Masuk dan To-Do List.

## Tampilan aplikasi

<div align="center">
  <img src="docs/screenshots/arista-portal.png" alt="Layar utama ARISTA" width="320">
  <img src="docs/screenshots/arista-arsip.png" alt="Arsip dokumen ARISTA" width="320">
</div>

## Fitur

- Memindai dokumen menggunakan Google ML Kit Document Scanner dan menyimpannya sebagai PDF.
- Mengenali teks PDF dengan OCR agar isi dokumen dapat dicari.
- Menelusuri, mengganti nama, dan menghapus arsip scan yang tersimpan di perangkat.
- Membuka dokumen, menyalin teks OCR, membagikan PDF, atau menyimpannya ke Unduhan.
- Membuka layanan web [Transfer BMN Masuk](https://ofy424.github.io/aset-bmn/) dan [To-Do List](https://ofy424.github.io/todo-kantor/).
- Memilih bahasa Indonesia, English, atau mengikuti bahasa sistem.

## Teknologi

- Kotlin, Jetpack Compose, dan Material 3
- Android Gradle Plugin 9.4.1 dan Gradle Wrapper 9.7.1
- Android SDK 36; minimum Android 8.0 (API 26)
- Room untuk metadata arsip lokal
- Google ML Kit Document Scanner dan Text Recognition

## Menjalankan dan membangun

Persyaratan: JDK 17 dan Android SDK 36. Buka proyek di Android Studio atau jalankan dari terminal Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

APK debug tersedia di `app/build/outputs/apk/debug/app-debug.apk`. Untuk memasang ke perangkat Android yang terhubung melalui ADB:

```powershell
.\gradlew.bat :app:installDebug
```

Pemindaian dokumen menggunakan layanan Google Play services pada perangkat. Antarmuka Transfer BMN dan To-Do List dibuka dari layanan web masing-masing.

## Penandatanganan rilis

Keystore dan kredensial penandatanganan tidak disertakan dalam repository. Build release ditandatangani dengan konfigurasi lokal hanya jika file `keystore/arista-release.jks` tersedia dan environment variable berikut telah diatur:

- `ARISTA_KEYSTORE_PASS`
- `ARISTA_KEY_ALIAS`
- `ARISTA_KEY_PASS`

Jangan commit keystore, kata sandi, atau dokumen hasil scan. Berkas lokal dan hasil build dikecualikan melalui `.gitignore`.

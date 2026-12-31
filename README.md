# ARISTA

Aplikasi Android untuk memindai dan mengarsipkan dokumen PDF secara lokal, sekaligus membuka layanan web pencatatan Barang Milik Negara (BMN) masuk dan manajemen tugas kantor dari satu portal.

![Tampilan utama ARISTA: Portal utama dan Pemindai Arsip Dokumen dalam frame ponsel](docs/images/arista-hero.png)

## Daftar Isi

- [Unduh APK Demo](#unduh-apk-demo)
- [Hubungan Antar-Repository](#hubungan-antar-repository)
- [Fitur Aplikasi](#fitur-aplikasi)
- [Teknologi yang Dipakai](#teknologi-yang-dipakai)
- [Cara Menjalankan di Lokal](#cara-menjalankan-di-lokal)
- [Penandatanganan Rilis](#penandatanganan-rilis)
- [Keterbatasan yang Diketahui](#keterbatasan-yang-diketahui)
- [Lisensi](#lisensi)

## Unduh APK Demo

[Unduh ARISTA Demo v2.1.0 (APK)](https://github.com/ofy424/arista/releases/download/v2.1.0-demo/ARISTA-demo-v2.1.0.apk) melalui halaman [GitHub Releases](https://github.com/ofy424/arista/releases/tag/v2.1.0-demo).

APK ini adalah build demo yang ditandatangani dengan **debug key**, bukan rilis produksi, dan membutuhkan Android 8.0 (API 26) atau lebih baru. Jika sebelumnya sudah memasang versi dengan tanda tangan berbeda, cadangkan dokumen lokal sebelum menghapus aplikasi lama.

## Hubungan Antar-Repository

ARISTA tidak menyatukan source code maupun database kedua aplikasi web ke dalam proyek Android. Halaman portal di aplikasi hanya membuka URL GitHub Pages masing-masing layanan melalui WebView:

| Layanan | Repository Sumber | Halaman yang Dibuka ARISTA |
|---|---|---|
| Pengelola Aset BMN Masuk | [ofy424/aset-bmn](https://github.com/ofy424/aset-bmn) | [ofy424.github.io/aset-bmn](https://ofy424.github.io/aset-bmn/) |
| To-Do List Kantor | [ofy424/todo-kantor](https://github.com/ofy424/todo-kantor) | [ofy424.github.io/todo-kantor](https://ofy424.github.io/todo-kantor/) |

Kedua halaman GitHub Pages tersebut berjalan dalam mode demo terisolasi di browser dan memakai data simulasi. Jangan memasukkan dokumen atau data pribadi asli ke halaman demo publik.

## Fitur Aplikasi

### 1. Portal dan Pengaturan Aplikasi

![Portal utama ARISTA dengan akses ke Scan Dokumen, Transfer BMN Masuk, dan To-Do List](docs/images/arista-fitur-portal.png)

Halaman awal menampilkan tiga pintasan utama: **Scan Dokumen**, **Transfer BMN Masuk**, dan **To-Do List**. Pengguna cukup mengetuk kartu layanan untuk membuka pemindai lokal atau halaman WebView terkait. Di sudut kanan atas tersedia menu **Pengaturan** untuk memilih bahasa antarmuka (Indonesia, English, atau mengikuti bahasa sistem) serta melihat informasi versi aplikasi.

### 2. Pemindai dan Arsip Dokumen Lokal

![Halaman Scan Dokumen ARISTA untuk memindai, mencari teks OCR, dan mengelola arsip PDF](docs/images/arista-fitur-scan.png)

Modul ini digunakan untuk memindai dokumen fisik atau mengimpor gambar dari galeri menjadi file PDF melalui Google ML Kit Document Scanner. Setelah pemindaian selesai, aplikasi mengenali teks pada halaman (OCR), menyimpan file PDF dan thumbnail ke penyimpanan internal perangkat, serta mencatat metadata ke database Room. Pengguna dapat mencari dokumen berdasarkan nama file atau isi teks OCR, membaca PDF di dalam aplikasi, menyalin teks OCR, mengganti nama, menghapus, menyimpan salinan ke folder Unduhan, atau membagikan PDF ke aplikasi lain termasuk WhatsApp.

### 3. WebView Pengelola Aset BMN Masuk

![Tampilan dashboard Pengelola Aset BMN Masuk di dalam WebView ARISTA](docs/images/arista-fitur-bmn.png)

Menu **Transfer BMN Masuk** membuka aplikasi web [ofy424/aset-bmn](https://github.com/ofy424/aset-bmn) di dalam WebView dengan dukungan unggah file dan navigasi tombol kembali. Pengguna dapat mencatat surat masuk beserta daftar barang, memantau ringkasan jumlah unit dan status distribusi per bidang, serta mengekspor laporan tanpa keluar dari ARISTA. Pengembangan fitur BMN dikerjakan langsung di repository `aset-bmn`.

### 4. WebView To-Do List Kantor

![Tampilan dashboard To-Do List Kantor di dalam WebView ARISTA](docs/images/arista-fitur-todo.png)

Menu **To-Do List** membuka aplikasi web [ofy424/todo-kantor](https://github.com/ofy424/todo-kantor) di dalam WebView. Pengguna dapat memantau ringkasan pekerjaan tim, tugas rutin, tenggat mingguan, dan arsip tugas harian dari satu akses yang sama dengan pemindai dokumen. Pengembangan fitur To-Do dikerjakan langsung di repository `todo-kantor`.

## Teknologi yang Dipakai

- **Bahasa dan UI:** Kotlin `2.2.10`, Jetpack Compose (BOM `2025.05.00`), Material 3, AndroidX Navigation Compose `2.9.0`
- **Penyimpanan Lokal:** Room `2.7.1` dengan KSP `2.3.2`
- **Pemindaian dan OCR:** Google ML Kit Document Scanner `16.0.0` dan ML Kit Text Recognition `16.0.1`
- **Build dan Target SDK:** Android Gradle Plugin `9.4.1`, Gradle Wrapper `9.7.1`, JDK 17, `minSdk 26`, `targetSdk 36`

## Cara Menjalankan di Lokal

Prasyarat: **JDK 17** dan **Android SDK 36** (atau Android Studio versi terbaru).

1. Clone repository ini:
   ```powershell
   git clone https://github.com/ofy424/arista.git
   cd arista
   ```
2. Build APK debug menggunakan Gradle Wrapper:
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```
   File APK hasil build akan tersedia di `app/build/outputs/apk/debug/app-debug.apk`.
3. Pasang ke perangkat Android atau emulator yang terhubung melalui ADB:
   ```powershell
   .\gradlew.bat :app:installDebug
   ```

Catatan: fitur pemindaian dokumen memakai Google Play services di perangkat, sehingga emulator atau ponsel uji perlu memiliki Google Play services.

## Penandatanganan Rilis

Keystore dan kredensial penandatanganan tidak disimpan di repository. Konfigurasi di `app/build.gradle.kts` hanya mengaktifkan signing `release` jika file lokal `keystore/arista-release.jks` tersedia dan tiga environment variable berikut diisi:

- `ARISTA_KEYSTORE_PASS`
- `ARISTA_KEY_ALIAS`
- `ARISTA_KEY_PASS`

Jika salah satunya tidak tersedia, build `release` tetap berjalan tetapi menghasilkan APK tanpa tanda tangan (unsigned).

## Keterbatasan yang Diketahui

- **APK rilis memakai debug key:** Build APK yang dibagikan di GitHub Releases (`v2.1.0-demo`) ditandatangani dengan debug key dan ditujukan untuk demo, bukan distribusi produksi.
- **Belum ada test otomatis dan CI:** Repository belum memiliki unit test (`app/src/test/`), instrumentation test (`app/src/androidTest/`), maupun workflow GitHub Actions.
- **Ketergantungan WebView dan Play services:** Fitur BMN dan To-Do membutuhkan koneksi internet ke GitHub Pages terkait, sedangkan pemindaian ML Kit membutuhkan Google Play services pada perangkat.
- **Konfigurasi manifest bawaan:** `android:allowBackup="true"` masih aktif pada `AndroidManifest.xml`, dan WebView mengaktifkan akses file lokal serta `MIXED_CONTENT_COMPATIBILITY_MODE` untuk kebutuhan pemuatan halaman layanan.

## Lisensi

Repository ini tidak menggunakan lisensi open-source (hak cipta dilindungi pemilik). Kode dan aset disediakan sebagai portofolio publik untuk keperluan peninjauan karya, bukan untuk disalin atau didistribusikan ulang tanpa izin.

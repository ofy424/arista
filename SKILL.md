---
name: publish-github-demo
description: Siapkan aplikasi Android ARISTA untuk publikasi GitHub dengan audit repo, README berbahasa Indonesia, CI Gradle, dan distribusi APK melalui GitHub Releases. Gunakan ketika pengguna meminta menyiapkan atau memublikasikan proyek Android ini ke GitHub.
---

# Siapkan ARISTA untuk GitHub

Gunakan alur ini untuk proyek Android ARISTA. Jangan menerapkan pola web app seperti akun demo, `localStorage`, `.env.example`, atau demo interaktif GitHub Pages: aplikasi ini adalah aplikasi native Android.

## 1. Pahami proyek sebelum mengubahnya

- Periksa struktur, source Kotlin, manifest, resource, konfigurasi Gradle, dan file lokal yang ada.
- Konfirmasi deskripsi hanya dari implementasi. Fitur yang terlihat mencakup Jetpack Compose, pemindaian dokumen ML Kit, OCR, penyimpanan dan pencarian dokumen lokal, penampil PDF, berbagi/menyimpan file, pengaturan, dan halaman web BMN/Todo.
- Catat URL layanan eksternal yang digunakan. Jangan mengganti URL atau branding ARISTA/instansi tanpa permintaan.
- Jangan menganggap ada login, backend aplikasi, database produksi, atau akun demo jika kode tidak menunjukkannya.

## 2. Lindungi file lokal dan rahasia

- Pastikan `.gitignore` mengecualikan:
  - `.gradle/`, `.kotlin/`, `**/build/`, `local.properties`
  - file konfigurasi IDE dan sistem operasi
  - `keystore/`, `*.jks`, `*.keystore`
- Cari sandi, token, dan kredensial signing yang tertanam di kode atau konfigurasi. Jangan memindahkannya ke file contoh jika nilai aslinya dapat ikut terunggah.
- Konfigurasi signing harus memakai environment variable atau GitHub Actions secrets. Keystore tetap lokal/di secret storage; jangan commit atau lampirkan dalam README, artifact, maupun log.
- Hapus hanya cache dan output build yang dapat dibuat ulang. Pertahankan Gradle wrapper, source, resource, logo, dan aset aplikasi.
- Jangan sertakan PDF hasil scan, thumbnail, atau data pengguna. Jika perlu screenshot, gunakan data sintetis yang tidak sensitif.

## 3. Dokumentasikan cara menjalankan

Buat atau perbarui `README.md` dalam Bahasa Indonesia yang memuat:

- Nama dan tujuan aplikasi sesuai identitas yang sudah ada.
- Fitur yang terverifikasi dari source.
- Screenshot dari aplikasi yang berjalan, bukan gambar promosi yang menyamar sebagai UI aktual.
- Teknologi dan kebutuhan build yang sesuai konfigurasi proyek.
- Perintah Gradle wrapper untuk build, test, dan lint jika task tersedia.
- Cara memasang APK debug dan penjelasan bahwa APK release memerlukan signing yang aman.
- Cara memperoleh demo APK melalui GitHub Releases atau artifact CI.

Jangan menjanjikan GitHub Pages sebagai demo aplikasi native. Pages hanya dapat menyajikan dokumentasi/landing page statis terpisah, bila diminta.

## 4. CI dan rilis APK

- Bila diminta atau bermanfaat untuk persiapan, buat workflow GitHub Actions yang memakai Gradle wrapper, JDK/Android SDK yang sesuai, dan membangun varian debug.
- Gunakan task test/lint yang benar-benar tersedia; jangan mengklaim test ada atau lulus bila tidak dijalankan.
- Siapkan publikasi APK hanya jika diminta. Untuk APK release bertanda tangan, gunakan GitHub Actions secrets dan keystore yang disediakan pengguna. Jangan membuat key baru atau menampilkan nilainya.
- Jika build tanpa signing credentials berhasil menghasilkan APK unsigned, jelaskan keterbatasannya dan jangan menyebutnya siap untuk distribusi installable.

## 5. Validasi dan publikasi

- Jalankan pemeriksaan paling relevan yang tersedia; hapus artefak build/cache setelah validasi jika memang diminta merapikan folder.
- Tinjau daftar file yang akan dipublikasikan untuk mencegah keystore, konfigurasi lokal, dokumen scan, dan output build masuk repo.
- Jangan membuat repo publik, commit, push, membuat GitHub Release, atau mengaktifkan Pages tanpa instruksi eksplisit yang menentukan target/tindakan. Bila target repo belum jelas, minta owner dan nama repo terlebih dahulu.
- Laporkan ringkas perubahan, file yang sengaja dipertahankan, langkah signing yang masih diperlukan, dan batasan demo/distribusi.

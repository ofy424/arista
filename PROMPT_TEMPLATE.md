# Prompt Siap Pakai: Siapkan ARISTA untuk GitHub

Salin prompt ini untuk menyiapkan aplikasi Android ARISTA agar rapi dan siap dipublikasikan:

```text
Siapkan proyek Android ARISTA ini agar siap saya publikasikan ke GitHub: <USERNAME_GITHUB>/<NAMA_REPO>.

Pelajari struktur dan implementasi yang ada terlebih dahulu. Ini aplikasi Android Kotlin dengan Jetpack Compose; fitur yang terlihat mencakup pemindaian dokumen ke PDF, OCR, penyimpanan lokal, pencarian/penamaan/penghapusan dokumen, penampil PDF, berbagi/menyimpan file, pengaturan, dan halaman web BMN/Todo. Pastikan setiap keterangan README sesuai kode yang benar-benar ada; jangan mengarang fitur, akun demo, backend, atau data.

1. Audit kesiapan publik:
   - Periksa source, manifest, konfigurasi Gradle, resource, URL eksternal, dan file yang berpotensi berisi data pribadi atau rahasia.
   - Jangan unggah dokumen hasil scan pengguna, data pribadi, APK hasil build, `local.properties`, keystore, atau sandi/token signing.
   - Pertahankan identitas dan aset ARISTA yang memang bagian dari aplikasi. Jangan mengganti branding instansi atau URL layanan yang dipakai aplikasi tanpa instruksi saya.
   - Jangan menghapus source, aset aplikasi, atau Gradle wrapper sebagai bagian dari pembersihan.

2. Rapikan repo:
   - Pastikan `.gitignore` mengecualikan cache/output Gradle dan Android (`.gradle/`, `.kotlin/`, `**/build/`, `local.properties`), konfigurasi IDE lokal, serta keystore (`keystore/`, `*.jks`, `*.keystore`).
   - Hilangkan rahasia yang tertulis di kode. Untuk signing, gunakan environment variable/properti rahasia; jangan menaruh nilainya di repo atau README. Jelaskan bila build rilis tanpa kredensial akan tidak ditandatangani.
   - Hapus hanya artefak/cache yang dapat dibuat ulang dan sudah dipastikan bukan source.

3. Dokumentasikan aplikasi:
   - Buat atau perbarui `README.md` dalam Bahasa Indonesia: tujuan aplikasi, fitur yang sudah terverifikasi, screenshot aplikasi dengan data contoh non-pribadi, teknologi, persyaratan Android/JDK, dan cara build/install lokal memakai Gradle wrapper.
   - Jelaskan bahwa aplikasi native Android tidak berjalan sebagai live demo interaktif di GitHub Pages. Untuk demo publik, siapkan distribusi APK lewat GitHub Releases atau artifact workflow; gunakan GitHub Pages hanya untuk halaman dokumentasi/landing page jika diminta.
   - Jangan membuat kredensial demo atau mode simulasi karena aplikasi ini tidak memiliki alur login.

4. CI dan distribusi:
   - Jika sesuai, siapkan GitHub Actions untuk build dan pemeriksaan Android menggunakan Gradle wrapper. Ikuti versi SDK/JDK dan konfigurasi proyek yang ada.
   - Workflow rilis APK bertanda tangan hanya boleh memakai GitHub Actions secrets dan keystore yang disediakan aman; jangan membuat atau mengunggah signing key baru tanpa persetujuan.
   - Jangan membuat mockup yang seolah-olah screenshot aplikasi. Gunakan screenshot emulator dari UI aktual; pastikan tidak ada dokumen atau informasi pribadi.

5. Verifikasi dan publikasi:
   - Jalankan pemeriksaan/build yang tersedia dan laporkan hasil serta batasannya.
   - Periksa file yang akan masuk commit agar tidak ada data lokal, output build, atau keystore.
   - Jangan membuat repository publik, commit, push, membuat release, atau mengaktifkan GitHub Pages sampai saya secara eksplisit menyetujui target dan tindakan tersebut. Jika detail repo belum ada, tanyakan owner/nama repo terlebih dahulu.
```

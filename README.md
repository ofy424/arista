# ARISTA

**Arsip Digital dan Inventaris Aset Transfer Masuk**

ARISTA adalah aplikasi Android pendamping untuk pemindaian dan pengarsipan dokumen. Dari portal yang sama, pengguna dapat membuka layanan web pengelolaan BMN masuk dan manajemen tugas kantor.

<div align="center">
  <img src="docs/showcase-promosi.png" alt="Showcase ARISTA: arsip digital, pengelolaan BMN masuk, dan To-Do Kantor" width="800">
</div>

## Unduh APK Demo

[Unduh ARISTA Demo v2.1.0 (APK)](https://github.com/ofy424/arista/releases/download/v2.1.0-demo/ARISTA-demo-v2.1.0.apk) dari [GitHub Releases](https://github.com/ofy424/arista/releases/tag/v2.1.0-demo). APK ini adalah build demo yang ditandatangani dengan debug key, bukan rilis produksi, dan memerlukan Android 8.0 (API 26) atau lebih baru. Jika terjadi konflik tanda tangan dengan versi yang sudah terpasang, cadangkan dokumen lokal sebelum menghapus versi lama.

## Hubungan antar-repository

ARISTA Android menghubungkan dua aplikasi web melalui halaman portalnya. Aplikasi membuka keduanya di dalam WebView; kode Android, kode kedua web app, dan penyimpanannya tetap dikelola di repository masing-masing.

| Layanan | Repository sumber | Halaman yang dibuka ARISTA |
|---|---|---|
| Pengelola Aset BMN Masuk | [`ofy424/aset-bmn`](https://github.com/ofy424/aset-bmn) | [ofy424.github.io/aset-bmn](https://ofy424.github.io/aset-bmn/) |
| To-Do List Kantor | [`ofy424/todo-kantor`](https://github.com/ofy424/todo-kantor) | [ofy424.github.io/todo-kantor](https://ofy424.github.io/todo-kantor/) |

Alamat GitHub Pages pada kedua repository sudah cocok dengan tautan yang ditetapkan pada navigasi aplikasi. Deployment dan source web app tidak disalin ke repository ARISTA: perubahan fitur BMN dikerjakan di `aset-bmn`, sedangkan perubahan fitur tugas dikerjakan di `todo-kantor`.

**Mode demo:** kedua halaman GitHub Pages menyediakan mode simulasi terisolasi di browser. Data demo tidak sama dengan database produksi. Integrasi backend produksi—jika digunakan—dikelola secara terpisah oleh masing-masing web app.

## Galeri tampilan fitur

Mockup ponsel membingkai screenshot aktual ARISTA dan halaman demo BMN/To-Do. Bingkai hanya untuk presentasi; isi layar adalah tampilan aplikasi. Data pada screenshot web merupakan data simulasi.

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/mockups/arista-portal.png" alt="Mockup ponsel: portal utama ARISTA" width="220"><br>
      <strong>Portal ARISTA</strong><br>
      Akses arsip digital, BMN Masuk, dan To-Do dari satu tempat.
    </td>
    <td align="center" width="33%">
      <img src="docs/mockups/arista-arsip.png" alt="Mockup ponsel: pemindai dan arsip dokumen ARISTA" width="220"><br>
      <strong>Pemindai &amp; Arsip</strong><br>
      Scan atau impor PDF, cari teks OCR, lalu simpan atau bagikan.
    </td>
    <td align="center" width="33%">
      <img src="docs/mockups/bmn-dashboard.png" alt="Mockup ponsel: dashboard Aset BMN Masuk" width="220"><br>
      <strong>Dashboard BMN</strong><br>
      Pantau jumlah unit, status distribusi, BAST, dan ringkasan aset.
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/mockups/bmn-form.png" alt="Mockup ponsel: formulir pencatatan BMN dengan OCR" width="220"><br>
      <strong>Pencatatan BMN</strong><br>
      Catat surat dan barang; OCR membantu pengisian data awal.
    </td>
    <td align="center" width="33%">
      <img src="docs/mockups/todo-dashboard.png" alt="Mockup ponsel: dashboard To-Do Kantor" width="220"><br>
      <strong>Dashboard To-Do</strong><br>
      Pantau pekerjaan, rutinitas, tenggat, dan progres tim.
    </td>
    <td align="center" width="33%">
      <img src="docs/mockups/todo-kalender.png" alt="Mockup ponsel: kalender tugas To-Do Kantor" width="220"><br>
      <strong>Kalender Tugas</strong><br>
      Lihat agenda dan tenggat tim dalam tampilan mingguan.
    </td>
  </tr>
</table>

## Fitur aplikasi Android

### Pemindai dan arsip dokumen

- **Pemindaian PDF:** membuka Google ML Kit Document Scanner; pengguna dapat memindai dokumen dan mengimpor gambar dari galeri. Hasilnya diterima sebagai PDF.
- **OCR dan PDF yang dapat dicari:** teks pada halaman hasil scan dikenali dan disimpan bersama dokumen agar pencarian dapat mencocokkan nama file maupun isi OCR.
- **Penyimpanan lokal:** PDF, thumbnail, nama, tanggal, jumlah halaman, dan teks OCR dikelola pada perangkat. Metadata arsip disimpan menggunakan Room; aplikasi tidak mengirim arsip scan ke dua web app yang ditautkan.
- **Daftar dan pencarian arsip:** menampilkan dokumen terbaru, mencari berdasarkan nama atau teks OCR, dan membuka dokumen yang dipilih.
- **Pengelolaan file:** mengganti nama dokumen, menghapus dokumen dari arsip, atau menyimpan salinan PDF ke folder Unduhan.
- **Pembaca dan berbagi PDF:** membuka PDF di dalam aplikasi, menyalin teks OCR, membagikan dokumen melalui Android, atau mengirimkannya ke WhatsApp bila tersedia.
- **Pengaturan bahasa:** memilih Bahasa Indonesia, English, atau mengikuti bahasa sistem.

### Pengelola Aset BMN Masuk — `ofy424/aset-bmn`

Web app BMN berfokus pada penerimaan dan pencatatan barang transfer masuk:

- **Dashboard dan analitik:** ringkasan jenis BMN, jumlah unit, status menunggu/terkirim, dan grafik distribusi BMN per bidang.
- **Pencatatan surat dengan OCR:** memproses foto atau PDF surat masuk untuk membantu mengambil nomor dan tanggal surat, perihal, tembusan, bidang tujuan, serta daftar barang. Pemrosesan PDF membaca dua halaman pertama.
- **Banyak barang dalam satu surat:** mencatat beberapa baris barang sekaligus dan menyimpan draf otomatis di browser.
- **Distribusi dan BAST:** membagikan satu surat ke satu atau beberapa bidang, membagi kuantitas antarbidang, dan menghasilkan dokumen BAST per bidang.
- **Dokumen pendukung:** membuat draf surat balasan, mengelola galeri foto BMN, dan mengunggah dokumen yang telah ditandatangani secara elektronik.
- **Arsip dan pencarian:** pencarian multi-kata dengan sorotan hasil, filter bidang/status/rentang tanggal, serta beberapa pilihan pengurutan.
- **Pelaporan:** mengekspor laporan terfilter ke Excel atau mencetak PDF, baik laporan umum maupun per bidang.
- **PWA:** dapat dipasang sebagai aplikasi web dan mendukung pemulihan sesi aktif ke beranda.

### To-Do List Kantor — `ofy424/todo-kantor`

Web app To-Do membantu tim mencatat pekerjaan, tenggat, surat masuk, dan bukti kerja:

- **Beranda progres tim:** ringkasan pekerjaan hari ini, terlambat, dan selesai; progres tugas/rutin; filter anggota; serta penyelesaian cepat dari kartu tugas.
- **Akun anggota:** login anggota menggunakan PIN enam angka. Mode demo di halaman GitHub Pages memakai data simulasi lokal.
- **Manajemen tugas:** menambah, mengubah, dan mengarsipkan tugas; menetapkan beberapa PIC; mencari serta memfilter status, prioritas, PIC, dan kategori; mengurungkan pengarsipan atau memulihkan tugas.
- **Surat masuk dan OCR:** mengunggah gambar atau PDF untuk membantu mengenali nomor, tanggal, pengirim, dan perihal; mendeteksi nomor surat ganda; dan membuat tugas dari surat.
- **Tugas rutin:** mengatur jadwal harian, mingguan, atau bulanan, mencegah duplikasi per periode, dan mereset pengecekan rutin bulanan pada pergantian bulan.
- **Bukti kerja:** mengunggah foto yang dikompresi otomatis atau PDF hingga 5 MB ke penyimpanan Google Drive privat pada konfigurasi produksi.
- **Kalender tenggat:** strip kalender tujuh hari dengan penanda tugas dan linimasa berdasarkan tenggat.
- **Laporan:** melihat dan mengunduh PDF A4 per hari, minggu, bulan, tahun, atau rentang tanggal pilihan.

## Batas integrasi dan penyimpanan

- Aplikasi Android menyediakan pintasan dan WebView ke alamat layanan di atas; ia tidak menyatukan backend atau database kedua web app.
- PDF scan ARISTA dikelola lokal melalui penyimpanan aplikasi dan metadata Room.
- Mode demo BMN dan To-Do berjalan terpisah dari backend produksi. Fitur backend produksi mereka memerlukan konfigurasi dan deployment masing-masing.
- Jangan memasukkan dokumen asli atau data sensitif ke mode demo publik.

## Teknologi

- **Android:** Kotlin, Jetpack Compose, Material 3, AndroidX Navigation, Room
- **Pemindaian dan OCR Android:** Google ML Kit Document Scanner dan Text Recognition
- **Build Android:** Android Gradle Plugin 9.4.1, Gradle Wrapper 9.7.1, JDK 17, Android SDK 36
- **BMN web app:** HTML/CSS/JavaScript, Tesseract.js, PDF.js, SheetJS, dan Chart.js; backend produksi opsional menggunakan Google Apps Script, Sheets, dan Drive
- **To-Do web app:** HTML/CSS, JavaScript ES Modules, Cloudflare Pages Functions, Google Apps Script, Google Sheets, dan Google Drive

## Menjalankan dan membangun Android

Persyaratan: JDK 17 dan Android SDK 36. Buka proyek di Android Studio atau jalankan dari terminal Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

APK debug tersedia di `app/build/outputs/apk/debug/app-debug.apk`. Untuk memasang ke perangkat Android yang terhubung melalui ADB:

```powershell
.\gradlew.bat :app:installDebug
```

Pemindaian memakai Google Play services pada perangkat. Untuk menjalankan atau mengembangkan BMN dan To-Do secara mandiri, lihat panduan lokal di [repository aset-bmn](https://github.com/ofy424/aset-bmn#cara-menjalankan-di-lokal) dan [repository todo-kantor](https://github.com/ofy424/todo-kantor#cara-menjalankan-di-lokal).

## Penandatanganan rilis

Keystore dan kredensial penandatanganan tidak disertakan dalam repository. Build release ditandatangani dengan konfigurasi lokal hanya jika `keystore/arista-release.jks` tersedia dan environment variable berikut telah diatur:

- `ARISTA_KEYSTORE_PASS`
- `ARISTA_KEY_ALIAS`
- `ARISTA_KEY_PASS`

Jangan commit keystore, kata sandi, atau dokumen hasil scan. Berkas lokal dan hasil build dikecualikan melalui `.gitignore`.

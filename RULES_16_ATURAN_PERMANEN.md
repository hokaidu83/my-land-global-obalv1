# 16 ATURAN UTAMA PRODUKSI PERMANEN (GETRYX · MODE ANDROID KOTLIN & JETPACK COMPOSE)

> **Versi Kebijakan:** `2030.6.0`  
> **Status:** **TERKUNCI PERMANEN — BERLAKU UNTUK SELURUH TOKO APLIKASI DI DUNIA**

## 1. WAJIB FIREBASE - DILARANG DEMO - SELURUH TOKO APLIKASI
Semua aplikasi wajib produksi nyata untuk semua toko (Google Play, App Store, AppGallery, GetApps, Galaxy Store, OPPO/vivo/Realme, Amazon). Dilarang demo, tombol/data/video/notifikasi/login/pembayaran palsu. Wajib Firebase Auth (Gmail/Apple) & Firestore + google-services.json + GoogleService-Info.plist (diinjeksikan aman saat build dari GitHub Secrets) + billing resmi toko.
- [x] Firebase Auth & Firestore aktif untuk sinkron lintas perangkat
- [x] Sertakan google-services.json (Android) & GoogleService-Info.plist (iOS) HANYA via GitHub Secrets saat build (dilarang commit ke Git)
- [x] Dilarang demo, video simulasi palsu, notifikasi palsu, atau tombol bayar palsu
- [x] Pembayaran hanya lewat Google Play Billing / Apple IAP / Huawei IAP resmi

## 2. LOGO & TAMPILAN WAJIB FUTURISTIK 2030
Icon unik (inisial huruf menjadi Mata/Sensor AI menyala di latar hitam pekat dengan neon ungu + cyan + biru elektrik). UI Dark Futuristik (#050510 / #0A0A1A), card glassmorphism bergaris neon, tombol gradasi ungu-cyan glow, animasi halus, HUD & radar AI.
- [x] Logo huruf awal berubah menjadi Mata AI futuristik neon ungu/cyan/biru
- [x] Tema konsisten #050510 / #0A0A1A + Glassmorphism di semua layar
- [x] Transisi halus, radar AI, HUD kamera, dan tombol kontrol bercahaya

## 3. CEK NAMA UNIK & PATUH ATURAN SEMUA TOKO
Cek merek dagang & semua toko sebelum mengunci nama agar tidak mirip merek besar (Xiaomi, Samsung, Bardi, Tapo, dll). Nama final saat ini: SIOUM AI CAM (tidak boleh diubah tanpa izin pemilik).
- [x] Bebas konflik merek dagang di Play Store, App Store, AppGallery, GetApps, Galaxy Store, Amazon
- [x] Nama terkunci: SIOUM AI CAM (jangan ubah tanpa izin)
- [x] Patuhi kebijakan privasi, izin perangkat, dan anti-peniruan merek

## 4. PILIH BAHASA SAAT INSTALASI & 1 BAHASA ON-DEMAND
Layar Pilih Bahasa wajib muncul pertama kali sebelum halaman utama tanpa default bahasa HP dan tanpa tombol skip. Unduh & simpan HANYA 1 bahasa yang dipilih (App Bundle Language Split / On-Demand); saat ganti bahasa, hapus bahasa lama agar HP tetap ringan.
- [x] Layar Pilih Bahasa wajib tampil sebelum masuk halaman utama
- [x] Dilarang ikut bahasa HP secara otomatis sebelum pengguna memilih
- [x] Hanya 1 file bahasa aktif yang diunduh & disimpan; ganti bahasa menghapus cache bahasa lama
- [x] Android App Bundle language split enabled (enableSplit = true)

## 5. PRIVASI & KEAMANAN - DILARANG CURI DATA PENGGUNA
Video hanya di HP atau Google Drive milik pengguna sendiri. Dilarang melihat/menyimpan video di server developer, dilarang melacak tanpa izin. Wajib ada Privacy Policy jelas dan dialog penjelasan izin sebelum meminta akses Kamera/Mikrofon/Notifikasi.
- [x] Privacy Policy: "Kami tidak melihat video kamu, kami tidak mencuri data kamu."
- [x] Dialog penjelasan izin jelas sebelum meminta Kamera, Mikrofon, atau Notifikasi
- [x] Tidak ada password polos tersimpan atau dikirim ke cloud tanpa enkripsi

## 6. RINGAN, CEPAT (< 3 DETIK), HEMAT BATERAI
Ukuran APK ramping, waktu buka maksimal 3 detik, gambar terkompresi, kode bersih tanpa file sampah atau dependensi berat yang memanaskan HP.
- [x] Boot aplikasi cepat (maksimal 3 detik termasuk splash)
- [x] Tidak memaketkan 9 bahasa lain ke bundle utama saat tidak dipakai
- [x] Tanpa library/aset berat yang boros baterai atau RAM

## 7. TANPA IKLAN MENGGANGGU
Dilarang iklan pop-up layar penuh atau iklan video yang tidak bisa di-skip. Versi gratis hanya boleh banner kecil sopan di bawah yang bisa ditutup; versi berbayar bebas iklan 100%.
- [x] Nol iklan pop-up nutup layar & nol video paksa
- [x] Versi berbayar/Pro 100% bebas iklan

## 8. BISA OFFLINE & HEMAT KUOTA
Jika internet terputus, aplikasi tetap berjalan dan menampilkan status "Offline, mencoba lagi...". Rekaman/foto tetap tersimpan lokal saat offline dan baru disinkronkan saat internet kembali sesuai izin Wi-Fi/Hemat Kuota.
- [x] Status "Offline, mencoba lagi..." tanpa force-close atau layar putih
- [x] Antrean sinkronisasi lokal saat offline & opsi "Hemat Kuota / Hanya Upload Wi-Fi"

## 9. BANTUAN NYATA & ULASAN JUJUR (DILARANG SUAP BINTANG 5)
Wajib ada menu Bantuan (Email/WhatsApp nyata), versi aplikasi jelas, serta menerima bintang 1-5 setara tanpa suap bintang 5. Semua pengulas jujur (1-5 bintang) maupun pemberi saran berhak atas bonus fitur yang sama.
- [x] Menu Bantuan/Hubungi Kami (Email & WhatsApp) serta informasi versi aplikasi jelas
- [x] Dilarang menulis syarat bintang 5 untuk dapat fitur atau menyembunyikan bintang 1-4
- [x] Pesan ucapan: "Terima kasih sudah kasih ulasan jujur"

## 10. VOUCHER / KODE PROMO WAJIB GOOGLE PLAY CONSOLE
Setiap aplikasi berlangganan wajib memiliki halaman "Tukarkan Kode Promo" di menu Langganan & Setting dengan teks: "Masukkan kode promo. Kode promo dibuat dari Google Play Console." Verifikasi kode WAJIB lewat Google Play Billing nyata (bukan daftar palsu di kode/Firebase), menerima kode apa pun dari Play Console, menampilkan "Kode tidak valid / sudah dipakai" jika gagal, dan "Selamat! Kode berhasil! Kamu dapat [Hadiahnya]." saat sukses.
- [x] Halaman Tukarkan Kode Promo di Langganan & pintasan di Setting
- [x] Keterangan wajib: "Masukkan kode promo. Kode promo dibuat dari Google Play Console."
- [x] Cek nyata via Google Play Billing — nol daftar kode promo palsu di aplikasi/Firebase

## 11. HANYA 3 POP-UP RESMI: BAHASA (INGGRIS DULU), TRIAL HABIS, REVIEW HARI KE-2
Hanya 3 pop-up sopan ini yang diizinkan: (A) Pilih Bahasa dalam Bahasa Inggris dulu ("Choose Your Language" / "Please choose your language") tanpa skip, unduh 1 bahasa saja; (B) Trial Habis dengan [Langganan Sekarang] [Tukarkan Kode Promo] [Nanti Saja]; (C) Review Jujur muncul tepat HARI KE-2, bintang 1-5 sama rata mendapat +1 Fitur/Kamera Gratis sampai HARI KE-7 (tetap 7 hari, dilarang jadi 14 hari) dengan [Nanti Saja] (+1 hari) & [Jangan Tanya Lagi].
- [x] Pop-up A (Pilih Bahasa): wajib tampil Bahasa Inggris ("Choose Your Language" / "Please choose your language") sebelum dipilih
- [x] Pop-up B (Trial Habis): tetap izinkan fitur gratis, kunci fitur berbayar, tampilkan 3 tombol sopan
- [x] Pop-up C (Review Jujur): muncul HARI KE-2, bonus +1 Fitur/Kamera hanya sampai HARI KE-7 (bukan 14 hari)

## 12. ANTI-CURANG TRIAL 7 HARI TERKUNCI DI SERVER & GOOGLE PLAY
Status trial 7 hari DILARANG hanya disimpan di HP/localStorage. Wajib dikunci ke akun Gmail (Firebase Auth UID) di Firestore dengan timestamp server (trialMulai, trialSudahPernahDipakai, trialHabis) serta dicek ke Google Play Billing sebagai sumber kebenaran utama. Hapus-install atau ganti HP dengan Gmail yang sama TIDAK BOLEH mengulang trial dan menyembunyikan tombol "Coba Gratis 7 Hari".
- [x] Trial dikunci permanen ke Firebase Auth UID di Firestore (dilarang delete/reset dari klien)
- [x] Verifikasi waktu server Firestore + Google Play Billing (tahan hapus-install & ganti jam HP)
- [x] Jika sudah pernah trial, tampilkan "Trial Gratis Kamu Sudah Pernah Dipakai. Lanjut Langganan?" tanpa tombol Coba Gratis 7 Hari

## 13. CARA TERIMA PROMPT PANJANG - UTUH TANPA POTONG & TANPA RINGKAS
Baca penuh prompt 3000-5000+ kata dari kata pertama hingga kata terakhir (dilarang bilang "prompt kepotong"). Jika dikirim bertahap dengan tulisan "LANJUTAN PROMPT", gabungkan semua bagian dan JANGAN kerjakan sebelum ada tulisan "PROMPT SELESAI" / "PROMPT SELESAI, KERJAKAN SEKARANG". Dilarang meringkas atau membuang detail (RTSP, harga Rp 18.000, merek CCTV, semua poin nomor 1-8). Konfirmasi dengan format wajib dan tampilkan prompt utuh di bawah "JUDUL: PROMPT YANG SAYA TERIMA DARI BOS:" + "JUDUL: CEK KELENGKAPAN:" tanpa "...", "dan seterusnya", atau "Show More".
- [x] Terima penuh prompt hingga 60.000 karakter (3000-5000+ kata) tanpa dipotong dan tanpa bilang "prompt kepotong"
- [x] Tampung pesan bertanda "LANJUTAN PROMPT" berurutan dan tunggu sampai ada "PROMPT SELESAI" baru kerjakan semua sekaligus
- [x] Dilarang meringkas/membuang bagian apa pun (RTSP, Rp 18.000, merek CCTV, seluruh poin bernomor wajib dikerjakan semua)
- [x] Wajib konfirmasi "SIAP BOS, PROMPT PANJANG SUDAH SAYA TERIMA UTUH, ADA X BAGIAN..." dan tampilkan ulang seluruh prompt utuh di bawah JUDUL: PROMPT YANG SAYA TERIMA DARI BOS & JUDUL: CEK KELENGKAPAN tanpa "..." atau "Show More"

## 14. ANTI-BOCOR KUNCI API / SECRET — WAJIB GITHUB SECRETS & REPO PRIVATE
DILARANG KERAS upload kunci API, secret, password, token, file google-services.json, GoogleService-Info.plist, firebase-applet-config.json, atau .env ke GitHub publik maupun menaruhnya di dalam kode aplikasi. Semua kunci WAJIB disimpan di GitHub Secrets (Settings -> Secrets and variables -> Actions), seluruh repositori aplikasi di GitHub WAJIB disetel PRIVATE, wajib ada .gitignore anti-secret di setiap repo, dan kunci yang pernah bocor wajib segera di-rotate/matikan di Google Cloud / Firebase Console.
- [x] Nol file google-services.json, GoogleService-Info.plist, firebase-applet-config.json, .env, atau literal API key di GitHub & riwayat commit
- [x] Semua kunci & config sensitif WAJIB disimpan di GitHub Actions Secrets dan disuntikkan sementara saat build
- [x] Setiap repo GitHub aplikasi WAJIB berstatus PRIVATE (private: true) dengan file .gitignore lengkap
- [x] Pemindai secret pra-push wajib memblokir commit jika terdeteksi pola kunci API/token/password

## 15. ALUR AAB & APK PERMANEN KE FIREBASE STORAGE (TANPA DRIVE / LINK SEMENTARA)
Semua file hasil build (.apk & .aab) WAJIB otomatis diunggah permanen ke Firebase Storage dalam struktur folder rapi /builds/[product-id]/[version]/[nama-file]-[version].apk|.aab serta /builds/[product-id]/latest.apk|.aab. Link unduhan resmi wajib berawalan https://firebasestorage.googleapis.com/ dan dilarang memakai link sementara atau Google Drive.
- [x] Otomatis build & upload file .apk dan .aab hasil kompilasi ke Firebase Storage
- [x] Simpan arsip per versi di /builds/[product-id]/[version]/ tanpa menimpa versi lama
- [x] Perbarui /builds/[product-id]/latest.apk & latest.aab untuk link Coba & Jual terbaru
- [x] Link publik wajib permanen https://firebasestorage.googleapis.com/ — dilarang link ?sig= sementara atau Google Drive
- [x] Nonaktifkan tombol Coba & Jual sebelum build selesai & file permanen tersedia di Firebase Storage

## 16. ATURAN PRODUKSI - MODE ANDROID (KOTLIN & JETPACK COMPOSE)
Jangan pakai bahasa Web (dilarang HTML, CSS, Javascript, WebView, atau Capacitor). Wajib pakai bahasa Android murni: Kotlin dan Jetpack Compose. Setiap aplikasi WAJIB memiliki file MainActivity.kt, AndroidManifest.xml, dan build.gradle (beserta app/build.gradle & settings.gradle) sehingga output 100% langsung bisa di-build menjadi APK / AAB di Android Studio.
- [x] DILARANG bahasa Web: nol HTML, nol CSS, nol Javascript, nol WebView/Capacitor
- [x] Wajib bahasa Android murni: Kotlin + Jetpack Compose (Material 3)
- [x] Setiap aplikasi wajib punya MainActivity.kt, AndroidManifest.xml, dan build.gradle (plus app/build.gradle & settings.gradle)
- [x] Output proyek langsung bisa dibuka & di-build jadi APK / AAB di Android Studio maupun Gradle CLI

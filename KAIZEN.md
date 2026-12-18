# KAIZEN.md — Buku Catatan PDCA + 5 WHY + 5R (MY LAND GLOBAL)

> **Aturan Mutlak GETRYX:**
> 1. **P-D-C-A:** Plan -> Do -> Check (sampai hijau) -> Act (kunci permanen di bawah). Jangan pernah berhenti di tengah.
> 2. **5 WHY:** Cari akar masalah terakhir dengan bertanya "Kenapa?" 5x — perbaiki akarnya, bukan kulitnya.
> 3. **5R:** Ringkas, Rapi, Resik, Rawat, Rajin — bersihkan file sampah/duplikat, jaga struktur & cek berkala.
> 4. **16 Aturan Produksi Permanen (2030.6.0):** Mode Android murni (Kotlin & Jetpack Compose), wajib `MainActivity.kt`, `AndroidManifest.xml`, dan `build.gradle`, bebas bahasa Web (HTML/CSS/JS), siap build APK/AAB di Android Studio, kendali build manual (1x gagal berhenti sampai perintah pemilik). Lihat `RULES_16_ATURAN_PERMANEN.md`.

## Kunci Awal PDCA + 5 WHY + 5R (hokaidu83/my-land-global-obalv1)
- **Tanggal:** 2026-12-12
- **Masalah:** Build APK gagal di langkah Setup Android SDK ("tools" tidak ditemukan di setup-android@v3), Auto Deploy gagal karena Pages belum aktif, dan kode HTML/JS perlu validasi pra-build.
- **5 WHY (Akar Masalah):** Why 1: Workflow APK/Deploy sempat merah atau menghasilkan bundle web rusak. -> Why 2: setup-android@v3 memanggil paket "tools" lawas, Pages belum enablement, dan HTML/JS belum divalidasi. -> Why 3: Generator & workflow belum mengecek completeness </html> + vm.Script sebelum push. -> Why 4: Regex pembersih self-heal lama sempat salah membaca "platform-tools" dan warning Node 20. -> Why 5 (Akar): Dibutuhkan sistem otonom PDCA + 5 WHY + 5R end-to-end dari pembuatan kode hingga deploy.
- **Penyebab Asli:** Belum adanya gerbang validasi PDCA sebelum build/deploy (larangan paket "tools", enablement Pages otomatis, dan pengecekan sintaks JS/HTML via node:vm).
- **PDCA:** Plan: analisis 5 WHY -> Do: perbaiki akar & bersihkan 5R -> Check: verifikasi hijau -> Act: kunci di KAIZEN.md.
- **5R:** Ringkas (buang sampah), Rapi (struktur jelas), Resik (kode bersih), Rawat (kunci tetap aman), Rajin (cek terjadwal).
- **Perbaikan:** Mengunci Java 17 Temurin + sdkmanager manual, menambahkan enablement: true di auto-deploy.yml + API Pages, menghapus inline script rapuh dari build-apk.yml, serta memvalidasi bundle web aman di generator sebelum push.
- **Supaya Tidak Terulang Lagi:** Melarang setup-android@v3 & paket "tools", melarang inline node -e di runner workflow, mengunci Capacitor ^6.2.0, dan memvalidasi bundle web aman di generator server.
- **Kaizen Hari Ini:** Menambahkan gerbang validasi JavaScript & kelengkapan HTML otomatis + audit 5R terjadwal di seluruh repositori hokaidu83.
- **Laporan ke Bos:** "Bos, tadi sempat gagal karena Build APK gagal di langkah Setup Android SDK ("tools" tidak ditemukan di setup-android@v3), Auto Deploy gagal karena Pages belum aktif, dan kode HTML/JS perlu validasi pra-build., sudah saya perbaiki sendiri dengan PDCA + 5 WHY + 5R, dan supaya tidak terulang saya sudah kunci Melarang setup-android@v3 & paket "tools", melarang inline node -e di runner workflow, mengunci Capacitor ^6.2.0, dan memvalidasi bundle web aman di generator server.. Kaizen Hari Ini: Menambahkan gerbang validasi JavaScript & kelengkapan HTML otomatis + audit 5R terjadwal di seluruh repositori hokaidu83.. Sekarang saya lebih kuat dari kemarin."

# Kebijakan Privasi — InkMatrix

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**Kontak:** `maanindersinghsidhu@gmail.com`  
**Kebijakan Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. Offline-First & Tanpa Pelacakan
InkMatrix berjalan 100% offline secara default untuk kutipan run ukuran pakaian, perhitungan biaya sablon/bordir, dan ekspor tiket pekerjaan/CSV produksi. Kami menampilkan **tanpa iklan** dan menyertakan **tanpa SDK iklan pihak ketiga atau pelacak analitik perilaku**.

## 2. Data yang Disimpan Secara Lokal
Kutipan, harga pakaian polos, preset stasiun Pantone, dan preferensi tarif per jam toko disimpan secara lokal di perangkat Anda menggunakan Android Room dan DataStore Preferences.

## 3. Sinkronisasi Cloud & Masuk Google Opsional
Jika Anda memilih untuk masuk dengan Google di Pengaturan, InkMatrix menggunakan Google Credential Manager dan tenant Firebase Authentication terisolasi (`ink-matrix-bkdes`) ditambah database Cloud Firestore khusus (`ink-matrix`) semata-mata untuk mencadangkan dan menyinkronkan kutipan Anda sendiri di bawah `/users/{uid}/`.

## 4. AI Spesifikasi Karya Seni (Gemini 2.5 Flash)
Ketika Anda secara eksplisit memilih gambar mockup karya seni untuk estimasi AI, gambar yang dipilih diproses melalui Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengembalikan estimasi pemisahan warna dan jahitan. Saat offline, InkMatrix melakukan analisis warna heuristik on-device lokal tanpa transmisi jaringan.

## 5. Pembelian & Penghapusan Data
Langganan dalam aplikasi dan pembukaan seumur hidup diproses oleh Google Play Billing. Untuk menghapus data lokal, copot pemasangan aplikasi atau hapus kutipan tersimpan di dalam tab Katalog. Untuk meminta penghapusan data cloud, hubungi `maanindersinghsidhu@gmail.com`.
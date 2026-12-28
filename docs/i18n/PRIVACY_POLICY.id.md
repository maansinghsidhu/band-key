# Kebijakan Privasi — BandKey (`com.northfield.bandkey`)

**Tanggal Efektif:** 28 Desember 2026  
**Penerbit:** Northfield Software LTD (Pengembang: Maani Singh)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Kontak:** `maanindersinghsidhu@gmail.com`

## 1. Berbasis Offline & Tanpa Paksaan Akun
Inti latihan ujian FCC BandKey, skema vektor, atlas rencana band, kalkulator dipol/SWR, dan pemberitahuan pertanyaan harian berjalan 100% secara lokal di perangkat Anda menggunakan Room dan Android DataStore. Tidak diperlukan pembuatan akun atau koneksi internet untuk belajar.

## 2. Masuk dengan Google Opsional & Sinkronisasi Cloud Firestore
Jika Anda secara opsional memilih untuk masuk dengan Google di Pengaturan untuk menyinkronkan upaya ujian, subelemen lemah, catatan tutor AI, dan bangunan antena yang disimpan di seluruh perangkat:
- Otentikasi ditangani melalui Google Credential Manager dan Firebase Authentication (`fleet-04-maani`, tenant `band-key-vwwzu`).
- Catatan yang disinkronkan disimpan secara ketat di bawah dokumen pengguna pribadi Anda (`/users/{uid}/...`) di Cloud Firestore (`band-key`).
- Kami tidak menjual, menyewakan, atau membagikan data pribadi Anda kepada pengiklan atau pialang data pihak ketiga.

## 3. Tutor Konsep RF Gemini AI Opsional
Saat Anda mengetuk **Tanya Tutor RF Gemini**, hanya teks pertanyaan FCC publik yang dipilih, kode subelemen, dan judul skematik yang dikirim ke Firebase AI Logic (`gemini-2.5-flash`) untuk menghasilkan penjelasan RF Anda. Tidak ada informasi identitas pribadi yang disertakan dalam prompt AI.

## 4. Pembayaran & Penagihan Google Play
Langganan dan pembukaan seumur hidup diproses langsung oleh Penagihan Google Play. Northfield Software LTD tidak pernah menerima atau menyimpan nomor kartu kredit atau detail perbankan Anda.

## 5. Izin & Penghapusan Data
BandKey meminta nol izin runtime sensitif (tanpa kamera, lokasi, mikrofon, atau kontak). Pemberitahuan (`POST_NOTIFICATIONS`) bersifat opsional untuk tindakan Kuis Harian. Anda dapat keluar, mengekspor/menghapus catatan studi lokal, atau meminta penghapusan catatan cloud kapan saja dengan mengirim email ke `maanindersinghsidhu@gmail.com`.

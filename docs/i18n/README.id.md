# BandKey — Panduan Lapangan RF Taktis & Persiapan Ujian Ham FCC

**BandKey** (`com.northfield.bandkey`) adalah buku kerja ujian radio amatir berbasis offline, pelatih skematik vektor interaktif, kalkulator saluran umpan dipol/koaks, dan atlas rencana band ITU/ARRL yang dirancang oleh **Northfield Software LTD**.

## Fitur Utama

### Tingkat Gratis yang Dermawan (100% Offline, Tanpa Iklan, Tanpa Paksaan Masuk)
- **Latihan Ujian Technician, General & Extra Lengkap**: Pembobotan spasi subelemen lemah Leitner di seluruh konsep domain publik FCC NCVEC dan pertanyaan skematik.
- **Inspektur Skematik Vektor Interaktif**: Resonansi RLC vektor, pencocokan Pi, emitor-bersama NPN, penyearah jembatan, filter lolos-bawah, dan diagram coupler SWR terarah dengan peran komponen ketuk-untuk-memeriksa.
- **Penggaris Spektrum Rencana Band ITU / ARRL**: Penggaris spektrum 160m–70cm yang dapat digeser sentuh, dapat difilter berdasarkan kelas lisensi, mode (CW, Data/FT8, SSB, FM), dan pencarian frekuensi.
- **Laboratorium Saluran Umpan Dipol & Koaks**: Visualisator geometri setengah gelombang (`468 / f_MHz`) dan seperempat gelombang (`234 / f_MHz`) dengan atenuasi saluran tangga RG-58, RG-8X, RG-213, LMR-400, dan 450-ohm + matematika ERP ketidakcocokan SWR.
- **Notifikasi Pertanyaan Harian FCC**: Jawab A/B/C/D langsung di dalam panel notifikasi Android tanpa membuka aplikasi.
- **Cadangan Teks Biasa, CSV & JSON**: Log studi portabel dengan perlindungan injeksi rumus.

### BandKey Pro (Penagihan Google Play)
- **Tutor Konsep RF Gemini 2.5 Flash**: Analogi lapangan terstruktur, matematika ohm/desibel langkah demi langkah, dan jembatan keledai untuk pertanyaan ujian yang terlewat.
- **Paket Diagnostik PDF yang Dapat Dicetak**: Ekspor kesiapan subelemen dan lembar pembuatan dipol melalui Lembar Bagikan Android.
- **Sinkronisasi Awan Lintas Perangkat Opsional**: Masuk Google yang tercakup dalam penyewa + cadangan Cloud Firestore.
- **Generator Latihan Topik Lemah Kustom**: Fokus khusus pada subelemen di bawah tanda kelulusan FCC 74%.

## Membangun dari Sumber (GitHub Actions / Gradle)
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privasi
Baca [Kebijakan Privasi](PRIVACY_POLICY.md) lengkap kami atau kunjungi `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#band-key`.

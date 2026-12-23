# Uji Coba RTC — VideoSDK

Proyek Android mandiri untuk menguji kestabilan video real-time. Tidak mengambil atau mengubah kode Promagh/nmaX.

## Varian aplikasi

- **Parent**: membuat Room melalui token API sementara ber-role **Crawler**, lalu bergabung dengan mode `RECV_ONLY` untuk menerima video.
- **Child**: bergabung ke Room yang sama menggunakan token peserta **RTC**, kamera aktif dengan mode `SEND_AND_RECV`.
- Dua APK dibuat dari satu basis kode melalui product flavors.

## Persiapan VideoSDK

1. Buka dashboard VideoSDK → **API Keys**.
2. Generate token sementara baru dengan role **Crawler**. Token ini hanya untuk tombol **Buat Room Baru** di aplikasi Parent.
3. Generate token sementara lain dengan role **RTC**. Token ini dipakai untuk bergabung pada kedua aplikasi.
4. Jangan kirim token atau API Secret ke chat, jangan commit ke GitHub, dan jangan masukkan API Secret ke APK. Token Crawler dan RTC dimasukkan manual setiap kali aplikasi dibuka dan tidak disimpan oleh aplikasi. Room ID dan nama perangkat saja yang disimpan secara lokal.

## Menjalankan pengujian

1. Install APK Parent dan APK Child pada dua perangkat/klien yang berbeda.
2. Di Parent, tempel token **Crawler**, tekan **Buat Room Baru**, lalu salin Room ID yang muncul.
3. Bagikan Room ID kepada Child. Masukkan Room ID yang sama pada aplikasi Child.
4. Tempel token **RTC** pada Parent dan Child.
5. Hubungkan Parent, lalu Child. Pastikan Parent menerima gambar kamera Child.
6. Ulangi pengujian dengan Wi-Fi dan data seluler pada kondisi yang sebanding.

## Keamanan

Token Crawler memiliki hak untuk mengakses API v2, sehingga perlakukan sebagai rahasia sementara. Jangan membagikannya atau menyimpannya di repositori. Untuk produksi, pembuatan Room dan token harus dipindahkan ke backend tepercaya; jangan menanam API Secret dalam aplikasi Android.

## Build

JDK 17, Android Gradle Plugin 8.7.3, Gradle 8.9:

```bash
gradle assembleParentDebug assembleChildDebug
```

GitHub Actions menjalankan build otomatis dan mengunggah kedua APK sebagai artifact jika build berhasil.

## Batasan tahap uji

- SDK Android 3.x memerlukan Android API 24+ dan perangkat ARM64/ARMv7.
- Mode yang tersedia adalah `SEND_AND_RECV`, `RECV_ONLY`, dan `SIGNALLING_ONLY`; tidak ada `SEND_ONLY`.
- Token dashboard adalah token pengembangan/pengujian, bukan mekanisme autentikasi produksi.
- Child hanya menampilkan fungsi pengirim kamera, tetapi SDK memakai mode `SEND_AND_RECV`.
- Belum ada backend token, Firebase, Cloudflare Worker, LiveKit, Agora, atau konfigurasi Promagh di repository ini.

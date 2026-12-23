# Uji Coba RTC — VideoSDK

Proyek Android mandiri untuk menguji kestabilan video real-time. Tidak mengambil atau mengubah kode Promagh/nmaX.

## Varian aplikasi

- **Parent**: bergabung dengan mode `RECV_ONLY`, hanya menerima video.
- **Child**: kamera aktif dan bergabung dengan mode `SEND_AND_RECV`. SDK Android 3.x tidak menyediakan mode `SEND_ONLY`; tampilan aplikasi Child tidak menampilkan video peserta lain.

Dua APK dibuat dari satu basis kode melalui product flavors.

## Persiapan VideoSDK

1. Masuk ke https://app.videosdk.live/dashboard.
2. Buat Room/Meeting di dashboard dan salin **Room ID**.
3. Di API Keys, buat token dengan pilihan role **RTC** dan masa berlaku 7 hari.
4. Simpan token di tempat pribadi. Jangan kirim token atau API Secret ke chat, jangan commit ke GitHub, dan jangan masukkan ke kode sumber.

## Menjalankan pengujian

1. Install APK Parent dan APK Child pada dua perangkat/klien yang berbeda.
2. Masukkan Room ID yang sama pada keduanya.
3. Tempel RTC Token pada masing-masing aplikasi (token yang sama dapat digunakan untuk smoke test awal; untuk pengujian terkontrol/produksi, terbitkan token peserta yang terikat ke room dan participant dari backend).
4. Hubungkan Parent terlebih dahulu, lalu Child.
5. Pastikan Parent menerima gambar kamera Child.
6. Ulangi pengujian dengan Wi-Fi dan data seluler pada kondisi yang sebanding.

## Build

JDK 17, Android Gradle Plugin 8.7.3, Gradle 8.9:

```bash
gradle assembleParentDebug assembleChildDebug
```

GitHub Actions menjalankan build otomatis dan mengunggah kedua APK sebagai artifact jika build berhasil.

## Batasan tahap uji

- SDK VideoSDK 3.x memerlukan Android API 24+ dan perangkat ARM64/ARMv7.
- Mode Android SDK 3.x yang tersedia adalah `SEND_AND_RECV`, `RECV_ONLY`, dan `SIGNALLING_ONLY`; tidak ada `SEND_ONLY`.
- Token dashboard 7 hari adalah token pengembangan/pengujian, bukan mekanisme autentikasi produksi.
- Token dimasukkan manual di layar dan hanya disimpan dalam memori selama aplikasi berjalan.
- Belum ada backend token, Firebase, Cloudflare Worker, LiveKit, Agora, atau konfigurasi Promagh di repository ini.

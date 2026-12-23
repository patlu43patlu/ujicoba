# Uji Coba RTC — 100ms

Proyek Android terpisah untuk menguji kestabilan video real-time antara dua aplikasi:
- **Parent** menerima video.
- **Child** mengirim video kamera.

Provider tahap pertama: **100ms**. Proyek ini tidak mengambil atau mengubah kode Promagh/nmaX.

## Status

Kerangka Android awal menggunakan 100ms Room Kit (Prebuilt). Build menghasilkan dua varian APK dari satu basis kode:
- `app-parent-debug.apk`
- `app-child-debug.apk`

## Persiapan akun 100ms

1. Buat akun di https://www.100ms.live/
2. Buat satu template/room untuk uji coba video.
3. Pastikan template memiliki dua role: satu role yang dapat publish kamera (Child) dan satu role penerima (Parent).
4. Buat/copy **Room Code** untuk masing-masing role.
5. Room Code bukan secret server-side, tetapi tetap jangan commit token sementara atau kredensial dashboard.

## Menyiapkan Room Code di aplikasi

Saat pertama dibuka, masing-masing aplikasi meminta Room Code dan nama pengguna. Masukkan:
- APK Parent: Room Code untuk role Parent.
- APK Child: Room Code untuk role Child.

Kedua APK harus memakai room/template yang sama, tetapi Room Code sesuai role masing-masing.

## Build lokal

Gunakan JDK 17 dan Gradle 8.9 atau versi kompatibel dengan Android Gradle Plugin 8.7.3.

```bash
gradle assembleParentDebug assembleChildDebug
```

## Pengujian

1. Install APK Parent dan Child pada perangkat uji.
2. Jalankan Parent dan masukkan Room Code Parent.
3. Jalankan Child dan masukkan Room Code Child, lalu izinkan kamera/mikrofon.
4. Periksa video dari Child pada Parent.
5. Ulangi dengan Wi-Fi dan data seluler. Jangan ubah konfigurasi jaringan di tengah satu sesi pengukuran.

## Catatan

- Ini proyek uji provider, bukan aplikasi produksi.
- Tidak ada Firebase, Cloudflare Worker, LiveKit, Agora, atau konfigurasi Promagh di repository ini.
- Kualitas dan adaptasi jaringan mengikuti konfigurasi room/role dan kemampuan SDK 100ms. Pengujian nyata tetap diperlukan.
- Jangan memasukkan API secret, management token, atau kredensial dashboard ke APK maupun Git.

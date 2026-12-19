# Ular Tangga — Kotlin Lokal (2–4 Pemain + Chat)

Permainan **Ular Tangga (Snakes and Ladders)** ditulis ulang dengan **Kotlin murni** dan **tanpa server / tanpa internet**: satu perangkat dipakai bergantian (hot-seat) oleh **2–4 pemain**. Tersedia dua bentuk: **console (fat jar JVM)** dan **APK Android**. Fitur chat tetap ada, tetapi bersifat lokal — pesan tampil bersama di layar yang sama.

## Fitur

- **Kotlin murni**, tanpa library jaringan, tanpa socket, tanpa server.
- **2–4 pemain** bergiliran di satu perangkat; pemenang pertama mencapai kotak **100**.
- Papan 100 kotak dengan **ular dan tangga** klasik; dadu 1–6; **dadu 6 main lagi**; tidak boleh melebihi kotak 100.
- **Chat lokal**: ketik pesan saat giliran/luar giliran, langsung muncul di layar semua pemain (riwayat chat dengan jam).
- Dua antarmuka berbagi mesin game yang sama: console ASCII dan APK Android.
- Uji otomatis untuk **2 dan 4 pemain** (pemenang terdeteksi, log chat terisi).

## Arsitektur

Tidak ada jaringan. Mesin game (`engine`) murni logika; UI terpisah.

```
src/main/kotlin/ular/
├── common/Board.kt            # papan: posisi ular & tangga
├── engine/
│   ├── Player.kt              # data pemain + pesan chat + event gerakan
│   ├── GameEngine.kt          # giliran, dadu, ular/tangga, pemenang, chat
└── cli/
    ├── ConsoleGame.kt          # UI console (fat jar)
    └── AsciiBoard.kt           # papan ASCII
src/test/kotlin/ular/test/AutomatedTest.kt
android/app/src/main/kotlin/ular/android/
├── MainActivity.kt              # layar APK (memakai engine sama)
└── view/
    ├── BoardView.kt              # papan kartun 10x10 digambar di Canvas (sel warna, ular, tangga, token)
    └── DiceView.kt               # dadu bergambar pip 1–6
android/app/src/main/res/mipmap-*   # ikon launcher: ular hijau + tangga di latar kuning
tools/make_launcher_icons.py        # generator PNG ikon untuk Android 7 (API 24–25)
```

## Persyaratan

- **Console**: JDK 17+ untuk menjalankan jar; compiler `kotlinc` 2.0.21 untuk membangun (bisa diunduh dari rilis Kotlin GitHub).
- **APK Android**: Android SDK (compileSdk 34), Gradle 8.10.x, AGP 8.5.2, Kotlin 2.0.21. Tanpa dependensi UI eksternal.

## Versi console (JVM)

Compile (butuh `kotlinc` di PATH; atau set `KOTLINC=/path/ke/kotlinc`):

```bash
bash scripts/compile.sh        # menghasilkan out/ular-tangga.jar (fat jar, stdlib ikut)
```

Jalankan:

```bash
bash scripts/run-game.sh
```

Perintah di dalam permainan:

| Perintah | Fungsi |
|---|---|
| `roll` / `r` | Kocok dadu saat giliran Anda |
| `chat <pesan>` | Kirim chat lokal yang tampil di layar |
| `status` | Tampilkan ulang papan |
| `quit` | Keluar |

Uji otomatis:

```bash
bash scripts/run-test.sh
# OK 4 pemain -> pemenang ..., chat 1 pesan ...
# OK 2 pemain -> pemenang ...
# SEMUA TES LULUS
```

## Versi APK Android

Build:

```bash
cd android
./gradlew assembleDebug
```

Hasil: `android/app/build/outputs/apk/debug/app-debug.apk` (debug-signed, bisa langsung di-install).

Pasang ke HP:

```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

atau salin file APK ke HP dan buka (izinkan instalasi dari sumber tidak dikenal).

Cara main di HP:

1. Buka aplikasi → pilih jumlah pemain (2/3/4) dan isi nama → **Mulai Main**.
2. Papan 10×10 berwarna tampil: ular kartun bergelombang dan tangga kayu tergambar langsung di papan; token lingkaran warna (merah, biru, hijau, oranye) menandai posisi tiap pemain.
3. Tekan **ROLL DADU**; dadu putih bergambar pip 1–6 muncul di samping banner giliran. Tombol aktif saat permainan berjalan.
4. Ketik pesan di kotak chat lalu **Kirim**; riwayat chat tampil di kartu chat.
5. Pemain pertama tepat di kotak 100 menang (muncul dialog pemenang).

Tampilan & ikon:

- Papan digambar sendiri dengan `Canvas` (`BoardView`): sel pastel selang-seling, 10 ular warna dengan kepala bermata + lidah, 9 tangga kayu dua rel + anak tangga, dan token bernomor.
- Dadu `DiceView` menggambar pip hitam sesuai nilai dadu terakhir (0 = belum dikocok).
- Ikon launcher: adaptif Android 8+ (`mipmap-anydpi-v26`, vektor ular + tangga di latar kuning) dan PNG fallback untuk Android 7 (API 24–25) di `mipmap-mdpi` … `mipmap-xxxhdpi`. Ubah desain lalu jalankan `python3 tools/make_launcher_icons.py` untuk regenerasi PNG.
- Tetap **tanpa dependensi UI eksternal**: hanya framework Android + Kotlin stdlib.

Spesifikasi APK: minSdk 24 (Android 7.0+), targetSdk 34, applicationId `com.maden77.ulartangga`, **tanpa izin INTERNET** (murni lokal).

## Aturan permainan

1. 2–4 pemain bergiliran di satu perangkat; semua mulai di kotak 0.
2. Hanya pemain yang sedang giliran yang menekan/mengetik `roll`.
3. Dadu 1–6 menggerakkan token maju; dadu **6 berhak main lagi**.
4. Mendarat di kaki tangga (T) naik; mendarat di kepala ular (U) turun.
5. Gerakan yang melebihi kotak 100 membuat token tetap di tempat.
6. Pemain pertama tepat di kotak **100** menjadi pemenang.

Posisi ular & tangga:

- Tangga: 1→38, 4→14, 9→31, 21→42, 28→84, 36→44, 51→67, 71→91, 80→100
- Ular: 16→6, 47→26, 49→11, 56→53, 62→19, 64→60, 87→24, 93→73, 95→75, 98→78

## CI (GitHub Actions)

- `.github/workflows/android.yml` — build APK debug setiap push ke `main`, artifact `ular-tangga-debug-apk`.
- `.github/workflows/java-cli.yml` — compile Kotlin + `run-test.sh` (uji 2 & 4 pemain).

## Troubleshooting

- **`kotlinc: command not found`**: unduh Kotlin compiler 2.0.21, lalu `export KOTLINC=$HOME/kotlinc/kotlinc/bin/kotlinc` sebelum `compile.sh`.
- **Build APK gagal SDK**: set `ANDROID_HOME` ke folder Android SDK dan pastikan platform `android-34` terpasang.
- **Tombol ROLL nonaktif**: menunggu giliran pemain tersebut; giliran tertulis di banner atas papan.

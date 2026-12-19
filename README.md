# Ular Tangga — 2–4 Pemain dengan Fitur Chat

Permainan **Ular Tangga (Snakes and Ladders)** berbasis jaringan sederhana yang ditulis dengan **Java murni (tanpa library eksternal, JDK 8 ke atas)**. Satu server mengatur papan dan giliran untuk **2–4 pemain**; setiap pemain berjalan di konsol klien masing-masing, dan dilengkapi **fitur chat antar-pemain** — pesan yang dikirim satu pemain langsung ditampilkan di semua klien.

## Fitur

- **2–4 pemain** per room: permainan otomatis mulai saat 4 pemain terhubung, atau dimulai lebih awal dengan perintah `start` begitu minimal 2 pemain sudah siap.
- Papan 100 kotak lengkap dengan **ular dan tangga** klasik.
- **Dadu 1–6**, aturan **dadu 6 main lagi**, dan tidak boleh melebihi kotak 100 (posisi menahan di tempat).
- Giliran berputar otomatis bergantian antar pemain; pemenang adalah yang pertama mencapai kotak **100**.
- **Chat antar-pemain**: perintah `chat <pesan>` disiarkan server ke semua klien.
- Tampilan **papan ASCII** di konsol beserta posisi tiap pemain (T = kaki tangga, U = kepala ular, angka 1–4 = pemain).
- Mode **simulasi bot** untuk pengujian otomatis tanpa mengetik manual (bisa 2 atau 3 pemain).

## Arsitektur

```
                         ┌────────────────────────────┐
   klien 1 ── socket ──► │  SnakeLadderServer          │
   klien 2 ── socket ──► │  - GameRoom (atur giliran,  │
   klien 3 ── socket ──► │    dadu, ular/tangga)       │
   klien 4 ── socket ──► │  - relay chat ke semua klien│
                         └────────────────────────────┘
```

- **Server** (`ular.server.SnakeLadderServer`) membuka `ServerSocket` (default port `8888`).
- Tiap klien (`ular.client.SnakeLadderClient`) terkoneksi lewat TCP socket dan bertukar pesan teks satu baris.
- Logika papan ada di server; klien hanya menampilkan papan, giliran, dan chat.
- Maksimal 4 pemain per room; koneksi baru saat room sudah berjalan masuk ke room tunggu baru.

## Persyaratan

- **JDK 8 atau lebih baru** (untuk compile). Jalankan cukup butuh JRE 8+.
- Tidak ada dependensi eksternal, tidak perlu Maven/Gradle.

## Cara compile

Linux / macOS:

```bash
cd ular_tangga
bash scripts/compile.sh
```

Windows (Command Prompt):

```bat
cd ular_tangga
scripts\compile.bat
```

Hasil file kelas berada di folder `out/`.

## Cara menjalankan permainan

### 1. Jalankan server (satu terminal)

Linux / macOS:

```bash
bash scripts/run-server.sh          # default port 8888
# atau menentukan port:
bash scripts/run-server.sh 9000
```

Windows:

```bat
scripts\run-server.bat
```

### 2. Jalankan klien (2–4 terminal)

**Empat pemain** (semua di satu komputer, buka empat terminal terpisah):

```bash
bash scripts/run-client.sh localhost 8888 Andi
bash scripts/run-client.sh localhost 8888 Budi
bash scripts/run-client.sh localhost 8888 Citra
bash scripts/run-client.sh localhost 8888 Dewi
```

**Dua atau tiga pemain**: buka dua/tiga terminal, misalnya:

```bash
bash scripts/run-client.sh localhost 8888 Andi
bash scripts/run-client.sh localhost 8888 Budi
# Setelah keduanya terhubung, ketik di salah satu klien:
> start
```

Windows:

```bat
scripts\run-client.bat localhost 8888 Andi
scripts\run-client.bat localhost 8888 Budi
```

Bermain lewat **jaringan LAN/WiFi**: klien di komputer lain menggunakan alamat IP komputer server, misalnya:

```bash
bash scripts/run-client.sh 192.168.1.10 8888 Andi
```

Pastikan port server terbuka di firewall komputer server.

Aturan mulai:

- **4 pemain** → permainan otomatis dimulai begitu pemain ke-4 terhubung.
- **2 atau 3 pemain** → salah satu pemain mengetik `start` setelah semua yang mau main sudah terhubung.
- Sambil menunggu, pemain sudah bisa mengirim chat.

## Perintah di dalam klien

| Perintah | Keterangan |
|---|---|
| `start` | Mulai permainan bila minimal 2 pemain sudah siap (tidak diperlukan di 4 pemain yang otomatis mulai) |
| `roll` / `dadu` / `r` | Mengocok dadu (hanya saat giliran Anda) |
| `chat <pesan>` / `c <pesan>` | Mengirim pesan ke semua pemain |
| `status` / `papan` | Menampilkan papan dan posisi terbaru |
| `help` | Menampilkan bantuan perintah |
| `quit` | Keluar dari permainan |

Contoh chat:

```
> chat semangat semuanya, semoga dapat dadu 6!
[chat 20:14] Andi: semangat semuanya, semoga dapat dadu 6!
```

## Aturan permainan

1. Permainan menampung **2–4 pemain**: 4 pemain otomatis mulai, 2–3 pemain dimulai dengan perintah `start`.
2. Semua pemain mulai di luar papan (kotak 0).
3. Hanya pemain yang sedang mendapat giliran boleh memakai `roll`.
4. Hasil dadu 1–6 menggerakkan token maju sesuai angka.
5. Mendarat di **kaki tangga (T)** → naik ke ujung tangga.
6. Mendarat di **kepala ular (U)** → turun ke ekor ular.
7. Daduan **6 berhak main lagi** (giliran tidak berpindah).
8. Jika hasil gerakan melebihi kotak 100, token **tidak bergerak**.
9. Pemain pertama yang tepat mencapai kotak **100** menjadi pemenang; jika salah satu pemain keluar saat permainan berjalan, pemain lain yang tersisa ditentukan pemenangnya.

Posisi ular & tangga pada papan:

- Tangga: 1→38, 4→14, 9→31, 21→42, 28→84, 36→44, 51→67, 71→91, 80→100
- Ular: 16→6, 47→26, 49→11, 56→53, 62→19, 64→60, 87→24, 93→73, 95→75, 98→78

## Struktur proyek

```
ular_tangga/
├── src/main/java/ular/
│   ├── common/
│   │   ├── Protocol.java      # kata kunci pesan klien-server
│   │   └── Board.java          # papan: posisi ular & tangga
│   ├── server/
│   │   ├── SnakeLadderServer.java  # ServerSocket, terima koneksi
│   │   ├── GameRoom.java           # giliran, dadu, ular/tangga, pemenang, relay chat
│   │   └── ClientHandler.java      # pembaca perintah satu klien
│   └── client/
│       ├── SnakeLadderClient.java  # UI konsol + perintah
│       ├── ClientConnection.java   # koneksi socket klien
│       └── AsciiBoard.java          # gambar papan ASCII
├── src/test/java/ular/test/
│   ├── BotClient.java       # bot otomatis penguji
│   └── SimulateGame.java    # server + 2–4 bot, uji pemenang & chat
├── scripts/                 # script compile/run (bash & bat)
└── README.md
```

## Protokol singkat (pesan teks `PERINTAH|data`)

Klien → server:

- `HELLO|nama`
- `START` (mulai dini bila minimal 2 pemain siap)
- `ROLL`
- `CHAT|teks`
- `QUIT`

Server → klien:

- `WELCOME|index|nama`
- `SYSTEM|teks`
- `TURN|index`
- `DICE|index|nilai`
- `MOVE|index|dari|ke|jenis` (`NORMAL`/`SNAKE`/`LADDER`/`BOUNCE`)
- `STATE|giliran|pos0;pos1;pos2;pos3|nama0;nama1;nama2;nama3`
- `CHAT|nama|teks`
- `WINNER|index|nama`
- `GAMEOVER`

## Simulasi otomatis (pengujian)

Tanpa bermain manual, jalankan server dan sejumlah bot sekaligus. Argumen kedua = jumlah pemain (2–4, default 4):

```bash
bash scripts/compile.sh
bash scripts/run-simulation.sh          # default: port 8899, 4 pemain
bash scripts/run-simulation.sh 8899 2   # uji khusus 2 pemain (mulai lewat perintah start)
bash scripts/run-simulation.sh 8899 3   # uji khusus 3 pemain
```

Keluaran yang diharapkan (contoh 2 pemain):

```
Jumlah pemain                : 2
Permainan mencapai pemenang : true
Klien menerima chat uji     : 2 / 2
SIMULASI LULUS: 2 pemain bermain sampai ada pemenang dan chat tersiarkan ke semua klien.
```

Simulasi membuktikan dua hal: alur permainan (2–4 pemain) sampai ada pemenang, dan pesan chat tersampaikan ke semua klien yang bermain.

## Versi Android (APK)

Folder `android/` berisi proyek Android (Java) yang memakai ulang logika server, papan, dan `ClientConnection` dari `src/main/java`. Fitur: papan 10×10 di layar, tombol **ROLL DADU** (aktif hanya saat giliran), kotak **chat**, mode **Host** (server berjalan di dalam HP) dan **Join** (klien).

**Build APK** (butuh JDK 17 dan Android SDK 36):

```bash
cd android
./gradlew assembleDebug
```

Hasil: `android/app/build/outputs/apk/debug/app-debug.apk` (APK debug sudah ditandatangani debug key sehingga bisa langsung di-install).

**Pasang ke HP**:

- Lewat kabel USB: `adb install -r android/app/build/outputs/apk/debug/app-debug.apk`
- Atau salin file APK ke HP, buka filenya, dan izinkan instalasi dari sumber tidak dikenal.

**Cara main multi-HP (satu jaringan WiFi)**:

1. Satu HP menekan **Buat Server (jadi Host)** — server berjalan di HP itu dan otomatis tergabung sebagai pemain pertama.
2. HP lain mengisi **IP host** (lihat IP WiFi HP host, mis. `192.168.1.20`), port `8888`, dan nama, lalu menekan **Gabung ke Server (Pemain)**.
3. Empat pemain otomatis mulai; untuk 2–3 pemain salah satu menekan **Mulai Main**.
4. Ketik pesan di kotak chat lalu **Kirim**; pesan langsung tampil di semua HP pemain.

Spesifikasi: minSdk 24 (Android 7.0+), targetSdk 36, applicationId `com.maden77.ulartangga`.

## CI (GitHub Actions)

Dua workflow di folder `.github/workflows/`:

- **`android.yml`** (setara template *Android CI*): meng-build APK debug setiap push ke `main`, lalu menyimpannya sebagai artifact bernama `ular-tangga-debug-apk` (unduh di halaman Actions → run terbaru → Artifacts).
- **`java-cli.yml`**: compile `javac` untuk versi CLI, lalu menjalankan simulasi bot 4 pemain dan 2 pemain sebagai uji otomatis.

Bila memakai tombol **Configure** di tab Actions GitHub, pilih template **Android CI** untuk APK. Template *Java with Ant*, *Java with Gradle*, dan *Publish Java Package with Gradle* tidak dipakai: versi CLI memakai `javac` langsung dan bukan pustaka yang dipublikasikan ke Package Registry; *Clojure* tidak relevan.

## Troubleshooting

- **Port sudah dipakai**: ganti port, misalnya `bash scripts/run-server.sh 9000`, dan sesuaikan port di perintah klien.
- **Klien tidak tersambung dari komputer lain**: cek alamat IP server dan pastikan firewall mengizinkan port tersebut.
- **Perintah `roll` ditolak server**: berarti bukan giliran Anda, atau permainan belum dimulai; ketik `start` bila pemain yang terhubung sudah minimal 2, lalu tunggu pesan `>>> GILIRAN ANDA!`.

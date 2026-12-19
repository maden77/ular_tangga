# Ular Tangga — 4 Pemain dengan Fitur Chat

Permainan **Ular Tangga (Snakes and Ladders)** berbasis jaringan sederhana yang ditulis dengan **Java murni (tanpa library eksternal, JDK 8 ke atas)**. Satu server mengatur papan dan giliran sampai **4 pemain** bergabung; setiap pemain berjalan di konsol klien masing-masing, dan dilengkapi **fitur chat antar-pemain** — pesan yang dikirim satu pemain langsung ditampilkan di keempat klien.

## Fitur

- **4 pemain** dalam satu room (server menunggu hingga pemain ke-4 sebelum mulai).
- Papan 100 kotak lengkap dengan **ular dan tangga** klasik.
- **Dadu 1–6**, aturan **dadu 6 main lagi**, dan tidak boleh melebihi kotak 100 (posisi menahan di tempat).
- Giliran berputar otomatis bergantian antar pemain; pemenang adalah yang pertama mencapai kotak **100**.
- **Chat antar-pemain**: perintah `chat <pesan>` disiarkan server ke keempat klien.
- Tampilan **papan ASCII** di konsol beserta posisi tiap pemain (T = kaki tangga, U = kepala ular, angka 1–4 = pemain).
- Mode **simulasi bot** untuk pengujian otomatis tanpa mengetik manual.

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

### 2. Jalankan 4 klien (empat terminal lain)

Jika semua di satu komputer, cukup buka empat terminal terpisah:

```bash
bash scripts/run-client.sh localhost 8888 Andi
bash scripts/run-client.sh localhost 8888 Budi
bash scripts/run-client.sh localhost 8888 Citra
bash scripts/run-client.sh localhost 8888 Dewi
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

Permainan otomatis dimulai setelah **4 klien** terhubung. Sambil menunggu pemain ke-4, pemain sudah bisa mengirim chat.

## Perintah di dalam klien

| Perintah | Keterangan |
|---|---|
| `roll` / `dadu` / `r` | Mengocok dadu (hanya saat giliran Anda) |
| `chat <pesan>` / `c <pesan>` | Mengirim pesan ke keempat pemain |
| `status` / `papan` | Menampilkan papan dan posisi terbaru |
| `help` | Menampilkan bantuan perintah |
| `quit` | Keluar dari permainan |

Contoh chat:

```
> chat semangat semuanya, semoga dapat dadu 6!
[chat 20:14] Andi: semangat semuanya, semoga dapat dadu 6!
```

## Aturan permainan

1. Semua pemain mulai di luar papan (kotak 0).
2. Hanya pemain yang sedang mendapat giliran boleh memakai `roll`.
3. Hasil dadu 1–6 menggerakkan token maju sesuai angka.
4. Mendarat di **kaki tangga (T)** → naik ke ujung tangga.
5. Mendarat di **kepala ular (U)** → turun ke ekor ular.
6. Daduan **6 berhak main lagi** (giliran tidak berpindah).
7. Jika hasil gerakan melebihi kotak 100, token **tidak bergerak**.
8. Pemain pertama yang tepat mencapai kotak **100** menjadi pemenang.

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
│   └── SimulateGame.java    # server + 4 bot, uji pemenang & chat
├── scripts/                 # script compile/run (bash & bat)
└── README.md
```

## Protokol singkat (pesan teks `PERINTAH|data`)

Klien → server:

- `HELLO|nama`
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

Tanpa bermain manual, jalankan server dan 4 bot sekaligus:

```bash
bash scripts/compile.sh
bash scripts/run-simulation.sh        # default port 8899
```

Keluaran yang diharapkan:

```
Permainan mencapai pemenang   : true
Klien menerima chat uji       : 4 / 4
SIMULASI LULUS: 4 pemain bermain sampai ada pemenang dan chat tersiarkan ke semua klien.
```

Simulasi ini membuktikan dua hal: alur permainan 4 pemain sampai ada pemenang, dan pesan chat tersampaikan ke keempat klien.

## Troubleshooting

- **Port sudah dipakai**: ganti port, misalnya `bash scripts/run-server.sh 9000`, dan sesuaikan port di perintah klien.
- **Klien tidak tersambung dari komputer lain**: cek alamat IP server dan pastikan firewall mengizinkan port tersebut.
- **Perintah `roll` ditolak server**: berarti bukan giliran Anda; tunggu pesan `>>> GILIRAN ANDA!`.

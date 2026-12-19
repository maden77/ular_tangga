package ular.common;

/**
 * Daftar kata kunci (protocol) yang dipakai server dan klien.
 * Setiap pesan berupa satu baris teks: "PERINTAH|data|data".
 * Kode diambil sebagai Java murni (tanpa library eksternal), jadi mudah
 * dijalankan dengan JDK apa pun (JDK 8 ke atas).
 */
public final class Protocol {

    private Protocol() {
    }

    /** Maksimal pemain dalam satu room: 4. */
    public static final int MAX_PLAYERS = 4;

    /** Minimal pemain untuk memulai permainan: 2. */
    public static final int MIN_PLAYERS = 2;

    /** Jumlah kotak papan: 1 sampai 100. */
    public static final int BOARD_SIZE = 100;

    // ---------- Klien -> Server ----------

    /** "HELLO|nama"  : mendaftarkan diri saat koneksi dibuat. */
    public static final String HELLO = "HELLO";

    /** "ROLL"         : mengocok dadu pada giliran pemain. */
    public static final String ROLL = "ROLL";

    /** "CHAT|teks"    : mengirim pesan obrolan yang disiarkan ke semua pemain. */
    public static final String CHAT = "CHAT";

    /** "QUIT"         : keluar dari permainan. */
    public static final String QUIT = "QUIT";

    /** "START"        : mulai permainan bila minimal MIN_PLAYERS pemain sudah terhubung. */
    public static final String START = "START";

    // ---------- Server -> Klien ----------

    /** "WELCOME|index|nama" : konfirmasi nomor pemain (0..3). */
    public static final String WELCOME = "WELCOME";

    /** "SYSTEM|teks"        : pesan sistem (informasi, peringatan, dll). */
    public static final String SYSTEM = "SYSTEM";

    /** "TURN|index"         : menandakan giliran jatuh pada pemain index. */
    public static final String TURN = "TURN";

    /** "DICE|index|nilai"   : hasil dadu pemain index = nilai (1..6). */
    public static final String DICE = "DICE";

    /** "MOVE|index|dari|ke|jenis" : jenis: NORMAL, SNAKE, LADDER, BOUNCE. */
    public static final String MOVE = "MOVE";

    /** "STATE|giliran|pos0;pos1;pos2;pos3|nama0;nama1;nama2;nama3" : kondisi papan terbaru. */
    public static final String STATE = "STATE";

    /** "WINNER|index|nama"  : pemain tersebut memenangkan permainan. */
    public static final String WINNER = "WINNER";

    /** "GAMEOVER"           : permainan sudah berakhir. */
    public static final String GAME_OVER = "GAMEOVER";
}

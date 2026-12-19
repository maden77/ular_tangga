package ular.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import ular.client.ClientConnection;
import ular.common.Board;
import ular.common.Protocol;
import ular.server.SnakeLadderServer;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * UI Android untuk Ular Tangga (2–4 pemain, ada chat).
 *
 * Cara pakai:
 *  - Satu HP menekan "Buat Server (jadi Host)" lalu otomatis tergabung sebagai pemain.
 *  - HP lain menekan "Gabung ke Server (Pemain)" dan mengisi IP host (alamat WiFi host).
 *  - Tombol ROLL DADU aktif hanya saat giliran pengguna; kotak chat di bawah papan
 *    mengirim pesan yang terlihat semua pemain.
 *
 * Logika papan, giliran, dadu, dan relay chat memakai ulang paket Java dari
 * src/main/java (server + common + ClientConnection).
 */
public class MainActivity extends Activity {

    private EditText etName, etHost, etPort, etChat;
    private Button btnHost, btnJoin, btnSend, btnRoll, btnStart, btnQuit;
    private TextView tvStatus, tvTurn, tvChat;
    private GridLayout boardGrid;
    private View panelConnect, panelGame;
    private final TextView[] cells = new TextView[101];
    private final Board board = new Board();

    private ClientConnection conn;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private int myIndex = -1;
    private final String[] names = new String[4];
    private final int[] positions = new int[4];
    private int turn = -1;
    private boolean over = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bind();
        buildBoard();

        btnHost.setOnClickListener(v -> hostGame());
        btnJoin.setOnClickListener(v -> joinGame());
        btnSend.setOnClickListener(v -> sendChat());
        btnRoll.setOnClickListener(v -> {
            if (conn != null) conn.sendRoll();
        });
        btnStart.setOnClickListener(v -> {
            if (conn != null) conn.sendStart();
            else postToast("Hubung ke server terlebih dahulu.");
        });
        btnQuit.setOnClickListener(v -> quitGame());
    }

    private void bind() {
        etName = findViewById(R.id.etName);
        etHost = findViewById(R.id.etHost);
        etPort = findViewById(R.id.etPort);
        etChat = findViewById(R.id.etChat);
        btnHost = findViewById(R.id.btnHost);
        btnJoin = findViewById(R.id.btnJoin);
        btnSend = findViewById(R.id.btnSend);
        btnRoll = findViewById(R.id.btnRoll);
        btnStart = findViewById(R.id.btnStart);
        btnQuit = findViewById(R.id.btnQuit);
        tvStatus = findViewById(R.id.tvStatus);
        tvTurn = findViewById(R.id.tvTurn);
        tvChat = findViewById(R.id.tvChat);
        boardGrid = findViewById(R.id.boardGrid);
        panelConnect = findViewById(R.id.panelConnect);
        panelGame = findViewById(R.id.panelGame);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void buildBoard() {
        boardGrid.removeAllViews();
        for (int r = 0; r < 10; r++) {
            int low = (9 - r) * 10 + 1;
            int high = (9 - r) * 10 + 10;
            for (int c = 0; c < 10; c++) {
                int num = (r % 2 == 0) ? high - c : low + c;
                TextView tv = new TextView(this);
                tv.setGravity(Gravity.CENTER);
                tv.setTextSize(9f);
                tv.setPadding(2, 4, 2, 4);
                if (board.hasSnake(num)) {
                    tv.setBackgroundColor(0xFFFFCDD2);
                } else if (board.hasLadder(num)) {
                    tv.setBackgroundColor(0xFFC8E6C9);
                } else {
                    tv.setBackgroundColor(0xFFFFFFFF);
                }
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.columnSpec = GridLayout.spec(c, 1f);
                lp.rowSpec = GridLayout.spec(r, 1f);
                lp.width = 0;
                lp.height = dp(30);
                tv.setLayoutParams(lp);
                tv.setText(String.valueOf(num));
                boardGrid.addView(tv);
                cells[num] = tv;
            }
        }
    }

    private void refreshBoard() {
        for (int num = 1; num <= 100; num++) {
            StringBuilder b = new StringBuilder(String.valueOf(num));
            if (board.hasLadder(num)) b.append("T");
            if (board.hasSnake(num)) b.append("U");
            for (int i = 0; i < 4; i++) {
                if (positions[i] == num) b.append(i + 1);
            }
            cells[num].setText(b.toString());
        }
    }

    // ---------------- Koneksi ----------------

    private String trimmed(EditText e) {
        return e.getText().toString().trim();
    }

    private int portFrom(EditText e, int def) {
        try {
            return Integer.parseInt(trimmed(e));
        } catch (Exception ex) {
            return def;
        }
    }

    private void hostGame() {
        String name = trimmed(etName);
        if (name.isEmpty()) name = "Pemain";
        int port = portFrom(etPort, 8888);
        setStatus("Menyiapkan server di port " + port + " ...");
        final String fName = name;
        final int fPort = port;
        io.execute(() -> {
            Thread t = new Thread(() -> {
                try {
                    new SnakeLadderServer(fPort).run();
                } catch (Exception e) {
                    postToast("Server: " + e.getMessage());
                }
            });
            t.setDaemon(true);
            t.start();
            try {
                Thread.sleep(900);
            } catch (InterruptedException ignored) {
            }
            doConnect("127.0.0.1", fPort, fName);
        });
    }

    private void joinGame() {
        String host = trimmed(etHost);
        if (host.isEmpty()) host = "localhost";
        int port = portFrom(etPort, 8888);
        String name = trimmed(etName);
        if (name.isEmpty()) name = "Pemain";
        setStatus("Menghubungi " + host + ":" + port + " ...");
        final String fHost = host;
        final String fName = name;
        io.execute(() -> doConnect(fHost, port, fName));
    }

    private void doConnect(String host, int port, String name) {
        try {
            ClientConnection c = new ClientConnection(host, port, name, new ClientConnection.Listener() {
                @Override
                public void onMessage(String line) {
                    onLine(line);
                }

                @Override
                public void onDisconnected() {
                    ui.post(() -> append("[sistem] Koneksi terputus dari server."));
                }
            });
            conn = c;
            ui.post(() -> {
                panelConnect.setVisibility(View.GONE);
                panelGame.setVisibility(View.VISIBLE);
                append("[sistem] Terhubung sebagai " + name + ".");
            });
        } catch (Exception e) {
            ui.post(() -> setStatus("Gagal koneksi: " + e.getMessage()));
        }
    }

    // ---------------- Pesan dari server ----------------

    private void onLine(String line) {
        String[] p = line.split("\\|", -1);
        ui.post(() -> handle(p));
    }

    private void handle(String[] p) {
        if (p.length == 0) return;
        switch (p[0]) {
            case Protocol.WELCOME:
                myIndex = Integer.parseInt(p[1]);
                names[myIndex] = p[2];
                append("[sistem] Kamu pemain ke-" + (myIndex + 1) + ": " + p[2]);
                break;
            case Protocol.SYSTEM:
                append("[info] " + (p.length > 1 ? p[1] : ""));
                break;
            case Protocol.TURN:
                turn = Integer.parseInt(p[1]);
                updateTurnUi();
                break;
            case Protocol.DICE: {
                int i = Integer.parseInt(p[1]);
                append("[dadu] " + safeName(i) + " dapat angka " + p[2]);
                break;
            }
            case Protocol.MOVE: {
                int i = Integer.parseInt(p[1]);
                String kind = p.length > 4 ? p[4] : "NORMAL";
                switch (kind) {
                    case "SNAKE":
                        append("   " + safeName(i) + " turun ULAR: " + p[2] + " -> " + p[3]);
                        break;
                    case "LADDER":
                        append("   " + safeName(i) + " naik TANGGA: " + p[2] + " -> " + p[3]);
                        break;
                    case "BOUNCE":
                        append("   " + safeName(i) + " terlalu jauh, tetap di " + p[3]);
                        break;
                    default:
                        append("   " + safeName(i) + " gerak: " + p[2] + " -> " + p[3]);
                }
                break;
            }
            case Protocol.STATE:
                applyState(p);
                refreshBoard();
                updateTurnUi();
                break;
            case Protocol.CHAT:
                append("[" + (p.length > 1 ? p[1] : "?") + "] " + (p.length > 2 ? p[2] : ""));
                break;
            case Protocol.WINNER: {
                over = true;
                String winner = p.length > 2 ? p[2] : safeName(Integer.parseInt(p[1]));
                btnRoll.setEnabled(false);
                new AlertDialog.Builder(this)
                        .setTitle("Pemenang!")
                        .setMessage(winner + " mencapai kotak 100 dan menang!")
                        .setCancelable(false)
                        .setPositiveButton("OK", (d, w) -> d.dismiss())
                        .show();
                break;
            }
            case Protocol.GAME_OVER:
                append("[sistem] Permainan berakhir.");
                break;
            default:
                break;
        }
    }

    private void applyState(String[] p) {
        if (p.length >= 4) {
            String[] pos = p[2].split(";", -1);
            String[] nm = p[3].split(";", -1);
            for (int i = 0; i < 4; i++) {
                if (i < pos.length && !pos[i].equals("-") && !pos[i].isEmpty()) {
                    positions[i] = Integer.parseInt(pos[i]);
                } else {
                    positions[i] = 0;
                }
                if (i < nm.length && !nm[i].equals("-") && !nm[i].isEmpty()) {
                    names[i] = nm[i];
                }
            }
        }
    }

    private String safeName(int i) {
        if (i >= 0 && i < names.length && names[i] != null && !names[i].equals("-")) {
            return names[i];
        }
        return "Pemain-" + (i + 1);
    }

    private void updateTurnUi() {
        btnRoll.setEnabled(!over && myIndex >= 0 && turn == myIndex);
        if (turn == myIndex) {
            tvTurn.setText(">>> GILIRAN ANDA, tekan ROLL DADU");
        } else {
            tvTurn.setText("Giliran: " + safeName(turn));
        }
    }

    // ---------------- Aksi pengguna ----------------

    private void sendChat() {
        String text = trimmed(etChat);
        if (text.isEmpty()) return;
        if (conn != null) conn.sendChat(text);
        etChat.setText("");
    }

    private void quitGame() {
        if (conn != null) conn.sendQuit();
        finishAffinity();
    }

    private void append(String s) {
        tvChat.append(s + "\n");
    }

    private void setStatus(String s) {
        ui.post(() -> tvStatus.setText(s));
    }

    private void postToast(String s) {
        ui.post(() -> Toast.makeText(this, s, Toast.LENGTH_LONG).show());
    }

    @Override
    protected void onDestroy() {
        if (conn != null) conn.close();
        super.onDestroy();
    }
}

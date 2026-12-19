package ular.server;

import ular.common.Board;
import ular.common.Protocol;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Logika satu sesi permainan untuk 2–4 pemain:
 * antrian giliran, dadu 1-6, ular/tangga, aturan dadu 6 main lagi,
 * deteksi pemenang (mencapai kotak 100), dan siaran pesan chat ke semua pemain.
 * Permainan otomatis mulai saat 4 pemain gabung, atau bisa dimulai lebih awal
 * dengan perintah "start" ketika minimal 2 pemain sudah terhubung.
 */
public class GameRoom {

    private final SnakeLadderServer server;
    private final Board board = new Board();
    private final List<ClientHandler> players = new ArrayList<>();
    private final int[] positions = new int[Protocol.MAX_PLAYERS];
    private final Random random = new Random();

    private boolean started = false;
    private boolean finished = false;
    private int turn = 0;

    public GameRoom(SnakeLadderServer server) {
        this.server = server;
    }

    public synchronized boolean isFinished() {
        return finished;
    }

    public synchronized boolean isStarted() {
        return started;
    }

    // ---------------- Pendaftaran pemain ----------------

    public synchronized void addPlayer(ClientHandler handler) {
        int index = players.size();
        handler.setIndex(index);
        players.add(handler);
        handler.send(Protocol.WELCOME + "|" + index + "|" + handler.getName());
        broadcast(Protocol.SYSTEM + "|Pemain " + (index + 1) + "/" + Protocol.MAX_PLAYERS
                + " bergabung: " + handler.getName());
        broadcastState();

        if (players.size() == Protocol.MAX_PLAYERS && !started) {
            startGame();
        } else if (!started) {
            broadcast(Protocol.SYSTEM + "|Jumlah pemain: " + players.size() + "/"
                    + Protocol.MAX_PLAYERS + ". Minimal " + Protocol.MIN_PLAYERS
                    + " untuk mulai. Ketik: start  (atau chat <pesan> sambil menunggu).");
        }
    }

    /** Perintah klien: mulai permainan lebih awal bila minimal 2 pemain sudah siap. */
    public synchronized void handleStart(ClientHandler handler) {
        if (finished) {
            handler.send(Protocol.SYSTEM + "|Permainan sudah selesai. Ketik quit untuk keluar.");
            return;
        }
        if (started) {
            handler.send(Protocol.SYSTEM + "|Permainan sudah berjalan.");
            return;
        }
        if (players.size() < Protocol.MIN_PLAYERS) {
            handler.send(Protocol.SYSTEM + "|Minimal " + Protocol.MIN_PLAYERS
                    + " pemain untuk mulai. Saat ini baru " + players.size() + " pemain.");
            return;
        }
        startGame();
    }

    public synchronized void removePlayer(ClientHandler handler) {
        if (!players.contains(handler)) {
            return;
        }
        broadcast(Protocol.SYSTEM + "|" + handler.getName() + " keluar dari permainan.");

        if (started && !finished) {
            long active = players.stream().filter(ClientHandler::isConnected).count();
            if (active <= 1) {
                finishRemainingAsWinner();
                return;
            }
            ClientHandler current = players.get(turn);
            if (current == null || !current.isConnected()) {
                int next = nextActiveIndex(turn);
                if (next >= 0) {
                    turn = next;
                    sendTurn();
                }
            }
        }
        broadcastState();
    }

    // ---------------- Alur permainan ----------------

    private void startGame() {
        started = true;
        broadcast(Protocol.SYSTEM + "|Permainan DIMULAI dengan " + players.size() + " pemain!");
        broadcast(Protocol.SYSTEM + "|Giliran pertama: " + players.get(0).getName()
                + ". Ketik: roll untuk mengocok dadu.");
        broadcastState();
        turn = 0;
        sendTurn();
    }

    public synchronized void handleRoll(ClientHandler handler) {
        if (finished) {
            handler.send(Protocol.SYSTEM + "|Permainan sudah selesai. Ketik quit untuk keluar.");
            return;
        }
        if (!started) {
            handler.send(Protocol.SYSTEM + "|Permainan belum dimulai. Ketik: start bila minimal "
                    + Protocol.MIN_PLAYERS + " pemain sudah siap; sambil menunggu bisa chat <pesan>.");
            return;
        }
        ClientHandler current = players.get(turn);
        if (handler != current || !handler.isConnected()) {
            handler.send(Protocol.SYSTEM + "|Bukan giliran Anda. Sekarang giliran: " + currentName());
            return;
        }

        int roll = 1 + random.nextInt(6);
        broadcast(Protocol.DICE + "|" + handler.getIndex() + "|" + roll);

        int from = positions[handler.getIndex()];
        int candidate = from + roll;

        // Aturan: tidak boleh melebihi kotak 100; jika lebih, posisi tidak berubah.
        if (candidate > Protocol.BOARD_SIZE) {
            broadcast(Protocol.MOVE + "|" + handler.getIndex() + "|" + from + "|" + from + "|BOUNCE");
            broadcast(Protocol.SYSTEM + "|Daduan " + roll + " membuat " + handler.getName()
                    + " melebihi 100, posisi tetap di " + from + ".");
            advanceTurn(roll == 6);
            broadcastState();
            return;
        }

        int to = candidate;
        broadcast(Protocol.MOVE + "|" + handler.getIndex() + "|" + from + "|" + to + "|NORMAL");

        if (board.hasSnake(to)) {
            int tail = board.destination(to);
            broadcast(Protocol.MOVE + "|" + handler.getIndex() + "|" + to + "|" + tail + "|SNAKE");
            broadcast(Protocol.SYSTEM + "|Aduh, " + handler.getName() + " kena ular di kotak "
                    + to + ", turun ke " + tail + "!");
            to = tail;
        } else if (board.hasLadder(to)) {
            int top = board.destination(to);
            broadcast(Protocol.MOVE + "|" + handler.getIndex() + "|" + to + "|" + top + "|LADDER");
            broadcast(Protocol.SYSTEM + "|Hore, " + handler.getName() + " naik tangga dari kotak "
                    + to + " ke " + top + "!");
            to = top;
        }

        positions[handler.getIndex()] = to;
        broadcastState();

        if (to == Protocol.BOARD_SIZE) {
            finished = true;
            broadcast(Protocol.WINNER + "|" + handler.getIndex() + "|" + handler.getName());
            broadcast(Protocol.GAME_OVER);
            return;
        }

        advanceTurn(roll == 6);
    }

    private void advanceTurn(boolean extraTurn) {
        if (finished) {
            return;
        }
        if (extraTurn) {
            broadcast(Protocol.SYSTEM + "|Daduan 6! " + currentName() + " berhak main lagi.");
        } else {
            int next = nextActiveIndex(turn);
            if (next < 0) {
                finishRemainingAsWinner();
                return;
            }
            turn = next;
        }
        sendTurn();
    }

    private int nextActiveIndex(int from) {
        for (int step = 1; step <= Protocol.MAX_PLAYERS; step++) {
            int i = (from + step) % Protocol.MAX_PLAYERS;
            if (i < players.size() && players.get(i).isConnected()) {
                return i;
            }
        }
        return -1;
    }

    private void sendTurn() {
        if (!finished) {
            broadcast(Protocol.TURN + "|" + turn);
        }
    }

    private String currentName() {
        if (turn >= 0 && turn < players.size() && players.get(turn) != null) {
            return players.get(turn).getName();
        }
        return "-";
    }

    // ---------------- Chat ----------------

    public synchronized void handleChat(ClientHandler handler, String text) {
        String clean = text == null ? "" : text.trim();
        if (clean.isEmpty()) {
            return;
        }
        // Siarkan ke SEMUA pemain termasuk pengirim, sehingga keempat pemain
        // melihat pesan yang sama di jendela chat masing-masing.
        broadcast(Protocol.CHAT + "|" + handler.getName() + "|" + clean);
        System.out.println("[CHAT] " + handler.getName() + ": " + clean);
    }

    // ---------------- Siaran & status ----------------

    private void broadcast(String message) {
        for (ClientHandler p : players) {
            if (p.isConnected()) {
                p.send(message);
            }
        }
    }

    private void broadcastState() {
        StringBuilder pos = new StringBuilder();
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < Protocol.MAX_PLAYERS; i++) {
            if (i > 0) {
                pos.append(';');
                names.append(';');
            }
            if (i < players.size()) {
                pos.append(positions[i]);
                names.append(players.get(i).getName());
            } else {
                pos.append('-');
                names.append('-');
            }
        }
        broadcast(Protocol.STATE + "|" + (started ? turn : -1) + "|" + pos + "|" + names);
    }

    private void finishRemainingAsWinner() {
        finished = true;
        for (ClientHandler p : players) {
            if (p.isConnected()) {
                broadcast(Protocol.WINNER + "|" + p.getIndex() + "|" + p.getName());
                break;
            }
        }
        broadcast(Protocol.GAME_OVER);
    }
}

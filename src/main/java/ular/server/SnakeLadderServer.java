package ular.server;

import ular.common.Protocol;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Server utama Ular Tangga.
 *
 * Cara kerja:
 *  - Membuka ServerSocket (default port 8888).
 *  - Menerima koneksi klien; tiap klien ditangani {@link ClientHandler}.
 *  - Satu {@link GameRoom} menampung maksimal 4 pemain dan mengatur permainan
 *    serta menyiarkan pesan chat antar-pemain.
 *  - Setelah satu permainan selesai, koneksi baru akan masuk ke room baru.
 *
 * Jalankan:  java -cp out ular.server.SnakeLadderServer [port]
 */
public class SnakeLadderServer {

    private final int port;
    private GameRoom room;

    public SnakeLadderServer(int port) {
        this.port = port;
    }

    public static void main(String[] args) throws Exception {
        int port = args.length >= 1 ? Integer.parseInt(args[0]) : 8888;
        new SnakeLadderServer(port).run();
    }

    public void run() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("====================================================");
            System.out.println("   SERVER ULAR TANGGA - 2 s/d 4 PEMAIN (chat aktif)");
            System.out.println("   Port: " + port);
            System.out.println("   Minimal 2 pemain untuk mulai (perintah start).");
            System.out.println("   4 pemain terhubung -> permainan otomatis mulai.");
            System.out.println("====================================================");
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(this, socket);
                handler.start();
                System.out.println("[SERVER] Koneksi masuk dari " + socket.getRemoteSocketAddress());
            }
        }
    }

    /**
     * Dipanggil handler saat menerima HELLO; mengembalikan room aktif.
     * Bila room sebelumnya sudah berjalan/selesai, koneksi baru masuk ke room
     * tunggu baru sehingga satu server bisa melayani beberapa match bergantian.
     */
    public synchronized GameRoom join(ClientHandler handler) {
        if (room == null || room.isFinished() || room.isStarted()) {
            room = new GameRoom(this);
            System.out.println("[SERVER] Room baru dibuat.");
        }
        room.addPlayer(handler);
        return room;
    }
}

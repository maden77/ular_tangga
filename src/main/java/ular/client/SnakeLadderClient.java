package ular.client;

import ular.common.Board;
import ular.common.Protocol;

import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * Klien konsol untuk satu pemain Ular Tangga (2–4 pemain per room).
 *
 * Fitur:
 *  - Menampilkan papan ASCII beserta posisi tiap pemain.
 *  - Mengikuti giliran, hasil dadu, naik tangga, turun ular.
 *  - Kolom chat: perintah "chat <pesan>" dikirim ke server dan ditampilkan
 *    ke semua pemain (fitur obrolan antar-pemain).
 *  - Perintah "start" untuk memulai lebih awal bila minimal 2 pemain sudah siap.
 *
 * Jalankan:
 *   java -cp out ular.client.SnakeLadderClient [host] [port] [nama]
 */
public class SnakeLadderClient {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final ClientConnection connection;
    private final Board board = new Board();
    private final Object printLock = new Object();
    private final Scanner scanner;

    private int myIndex = -1;
    private final String[] names = new String[Protocol.MAX_PLAYERS];
    private final int[] positions = new int[Protocol.MAX_PLAYERS];
    private boolean gameOver = false;

    public static void main(String[] args) throws Exception {
        String host = args.length >= 1 ? args[0] : "localhost";
        int port = args.length >= 2 ? Integer.parseInt(args[1]) : 8888;
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        String name;
        if (args.length >= 3) {
            name = args[2];
        } else {
            System.out.print("Masukkan nama Anda: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                name = "Pemain";
            }
        }
        new SnakeLadderClient(host, port, name, scanner);
    }

    public SnakeLadderClient(String host, int port, String name, Scanner scanner) throws Exception {
        this.scanner = scanner;
        synchronized (printLock) {
            println("====================================================");
            println("   ULAR TANGGA - KLIEN PEMAIN (maks 4 pemain)");
            println("   Terhubung ke " + host + ":" + port + " sebagai " + name);
            println("====================================================");
        }
        this.connection = new ClientConnection(host, port, name, this::onMessage);
        commandLoop();
    }

    // ---------------- Pesan dari server ----------------

    private void onMessage(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length == 0) {
            return;
        }
        switch (p[0]) {
            case Protocol.WELCOME:
                myIndex = Integer.parseInt(p[1]);
                names[myIndex] = p[2];
                println("Selamat datang, " + p[2] + "! Anda pemain ke-" + (myIndex + 1) + "/4.");
                break;
            case Protocol.SYSTEM:
                println("[info] " + (p.length > 1 ? p[1] : ""));
                break;
            case Protocol.TURN: {
                int i = Integer.parseInt(p[1]);
                if (i == myIndex) {
                    println(">>> GILIRAN ANDA! Ketik: roll");
                } else {
                    println(">> Giliran: " + safeName(i));
                }
                break;
            }
            case Protocol.DICE: {
                int i = Integer.parseInt(p[1]);
                int value = Integer.parseInt(p[2]);
                println("Daduan " + safeName(i) + " = " + value);
                break;
            }
            case Protocol.MOVE: {
                int i = Integer.parseInt(p[1]);
                int from = Integer.parseInt(p[2]);
                int to = Integer.parseInt(p[3]);
                String kind = p.length > 4 ? p[4] : "NORMAL";
                switch (kind) {
                    case "SNAKE":
                        println("   " + safeName(i) + " turun ULAR: " + from + " -> " + to);
                        break;
                    case "LADDER":
                        println("   " + safeName(i) + " naik TANGGA: " + from + " -> " + to);
                        break;
                    case "BOUNCE":
                        println("   " + safeName(i) + " terlalu jauh, tetap di kotak " + to);
                        break;
                    default:
                        println("   " + safeName(i) + " bergerak: " + from + " -> " + to);
                }
                break;
            }
            case Protocol.STATE: {
                applyState(p);
                println(AsciiBoard.render(positions, names, board));
                break;
            }
            case Protocol.CHAT: {
                String from = p.length > 1 ? p[1] : "?";
                String text = p.length > 2 ? p[2] : "";
                println("[chat " + LocalTime.now().format(TIME) + "] " + from + ": " + text);
                break;
            }
            case Protocol.WINNER: {
                int i = Integer.parseInt(p[1]);
                String winner = p.length > 2 ? p[2] : safeName(i);
                println("");
                println("****************************************************");
                println("*** PEMENANG: " + winner.toUpperCase() + " (pemain " + (i + 1) + ")! Selamat! ***");
                println("****************************************************");
                gameOver = true;
                break;
            }
            case Protocol.GAME_OVER:
                println("Permainan berakhir. Ketik: quit untuk menutup.");
                break;
            default:
                break;
        }
    }

    private void applyState(String[] p) {
        // STATE|<turn>|<pos0>;pos1;pos2;pos3|<nama0>;...
        if (p.length >= 4) {
            String[] pos = p[2].split(";", -1);
            String[] nm = p[3].split(";", -1);
            for (int i = 0; i < Protocol.MAX_PLAYERS; i++) {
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

    // ---------------- Perintah konsol ----------------

    private void commandLoop() {
        printHelp();
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String cmd = scanner.nextLine().trim();
            if (cmd.isEmpty()) {
                continue;
            }
            String[] parts = cmd.split("\\s+", 2);
            String head = parts[0].toLowerCase();
            switch (head) {
                case "start":
                    connection.sendStart();
                    break;
                case "roll":
                case "dadu":
                case "r":
                    connection.sendRoll();
                    break;
                case "chat":
                case "c":
                case "t":
                    if (parts.length > 1 && !parts[1].isEmpty()) {
                        connection.sendChat(parts[1]);
                    } else {
                        println("Format: chat <pesan>   contoh: chat semangat semua!");
                    }
                    break;
                case "status":
                case "papan":
                    println(AsciiBoard.render(positions, names, board));
                    break;
                case "help":
                case "h":
                    printHelp();
                    break;
                case "quit":
                case "exit":
                case "keluar":
                    connection.sendQuit();
                    println("Terima kasih sudah bermain!");
                    return;
                default:
                    println("Perintah tidak dikenal: " + head);
                    printHelp();
            }
        }
        connection.close();
    }

    private void printHelp() {
        synchronized (printLock) {
            println("Perintah:");
            println("  start           - mulai permainan bila minimal 2 pemain sudah siap");
            println("  roll / dadu      - mengocok dadu (saat giliran Anda)");
            println("  chat <pesan>     - mengobrol ke semua pemain");
            println("  status / papan   - menampilkan papan posisi terbaru");
            println("  help             - menampilkan bantuan ini");
            println("  quit             - keluar dari permainan");
        }
    }

    private void println(String s) {
        synchronized (printLock) {
            System.out.println(s);
        }
    }
}

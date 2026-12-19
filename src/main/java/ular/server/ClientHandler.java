package ular.server;

import ular.common.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Satu koneksi satu pemain. Menjalankan thread pembaca pesan dan meneruskan
 * perintah ke {@link GameRoom}.
 */
public class ClientHandler implements Runnable {

    private final SnakeLadderServer server;
    private final Socket socket;

    private BufferedReader in;
    private PrintWriter out;

    private String name = "Pemain";
    private int index = -1;
    private GameRoom room;
    private volatile boolean connected = true;

    public ClientHandler(SnakeLadderServer server, Socket socket) {
        this.server = server;
        this.socket = socket;
    }

    public void start() {
        Thread t = new Thread(this, "handler-" + socket.getPort());
        t.setDaemon(true);
        t.start();
    }

    public String getName() {
        return name;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public boolean isConnected() {
        return connected;
    }

    public GameRoom getRoom() {
        return room;
    }

    public synchronized void send(String message) {
        if (out != null) {
            out.println(message);
            out.flush();
        }
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            String line;
            while ((line = in.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                int sep = line.indexOf('|');
                String head = sep < 0 ? line.trim() : line.substring(0, sep);
                String body = sep < 0 ? "" : line.substring(sep + 1);

                switch (head) {
                    case Protocol.HELLO:
                        name = sanitizeName(body);
                        room = server.join(this);
                        break;
                    case Protocol.ROLL:
                        if (room != null) {
                            room.handleRoll(this);
                        }
                        break;
                    case Protocol.CHAT:
                        if (room != null) {
                            room.handleChat(this, body);
                        }
                        break;
                    case Protocol.START:
                        if (room != null) {
                            room.handleStart(this);
                        }
                        break;
                    case Protocol.QUIT:
                        return;
                    default:
                        send(Protocol.SYSTEM + "|Perintah tidak dikenal: " + head);
                }
            }
        } catch (IOException e) {
            // Koneksi putus, ditangani di finally.
        } finally {
            connected = false;
            if (room != null) {
                room.removePlayer(this);
            }
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private String sanitizeName(String raw) {
        String n = raw == null ? "" : raw.replace('|', ' ').trim();
        if (n.isEmpty()) {
            n = "Pemain";
        }
        if (n.length() > 20) {
            n = n.substring(0, 20);
        }
        return n;
    }
}

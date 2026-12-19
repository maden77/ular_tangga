package ular.client;

import ular.common.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Koneksi jaringan antara satu klien dan server.
 * Pembacaan pesan berjalan di thread terpisah; pesan diteruskan ke {@link Listener}.
 * Dipakai baik oleh klien manusia maupun oleh bot pada simulasi.
 */
public class ClientConnection {

    public interface Listener {
        void onMessage(String line);

        default void onDisconnected() {
        }
    }

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final Thread reader;
    private volatile boolean open = true;

    public ClientConnection(String host, int port, String name, Listener listener) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

        reader = new Thread(() -> readLoop(listener), "client-reader-" + name);
        reader.setDaemon(true);
        reader.start();

        send(Protocol.HELLO + "|" + name);
    }

    private void readLoop(Listener listener) {
        try {
            String line;
            while (open && (line = in.readLine()) != null) {
                listener.onMessage(line);
            }
        } catch (IOException ignored) {
            // koneksi tertutup
        } finally {
            open = false;
            listener.onDisconnected();
        }
    }

    public synchronized void send(String line) {
        if (open) {
            out.println(line);
        }
    }

    public void sendRoll() {
        send(Protocol.ROLL);
    }

    public void sendStart() {
        send(Protocol.START);
    }

    public void sendChat(String text) {
        send(Protocol.CHAT + "|" + text);
    }

    public void sendQuit() {
        send(Protocol.QUIT);
        close();
    }

    public void close() {
        open = false;
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}

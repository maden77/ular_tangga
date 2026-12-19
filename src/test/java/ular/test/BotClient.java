package ular.test;

import ular.client.ClientConnection;
import ular.common.Protocol;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bot otomatis untuk pengujian: mengocok dadu saat gilirannya tiba,
 * mengirim pesan chat uji, dan menghitung berapa banyak klien yang
 * menerima pesan tersebut (membuktikan fitur chat antar-pemain bekerja).
 */
public class BotClient {

    /** Pesan yang disiarkan satu bot dan harus diterima keempat klien. */
    static final String TEST_CHAT = "Halo semuanya, bot ini siap main di Ular Tangga!";

    /** Jumlah klien yang menerima TEST_CHAT. */
    static final AtomicInteger deliveryCount = new AtomicInteger(0);

    private static final Map<String, Boolean> receivedBy = new ConcurrentHashMap<>();

    private final String name;
    private final CountDownLatch latch;
    private final boolean sendStartOnJoin;
    private ClientConnection conn;
    private int index = -1;
    private int rolls = 0;

    public BotClient(String host, int port, String name, CountDownLatch latch) throws Exception {
        this(host, port, name, latch, false);
    }

    public BotClient(String host, int port, String name, CountDownLatch latch,
                     boolean sendStartOnJoin) throws Exception {
        this.name = name;
        this.latch = latch;
        this.sendStartOnJoin = sendStartOnJoin;
        this.conn = new ClientConnection(host, port, name, this::onMessage);
    }

    public void sendTestChat() {
        conn.sendChat(TEST_CHAT);
    }

    private void onMessage(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length == 0) {
            return;
        }
        switch (p[0]) {
            case Protocol.WELCOME:
                index = Integer.parseInt(p[1]);
                System.out.println("[BOT " + name + "] terdaftar sebagai pemain " + (index + 1));
                if (sendStartOnJoin) {
                    conn.sendStart();
                }
                break;
            case Protocol.TURN:
                int i = Integer.parseInt(p[1]);
                if (i == index) {
                    rolls++;
                    try {
                        Thread.sleep(60 + (int) (Math.random() * 160));
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                    conn.sendRoll();
                    // Sesekali kirim chat, seperti pemain sungguhan.
                    if (rolls % 5 == 0) {
                        conn.sendChat("Giliran " + name + ", doakan dapat dadu bagus ya!");
                    }
                }
                break;
            case Protocol.CHAT:
                String text = p.length >= 3 ? p[2] : "";
                if (TEST_CHAT.equals(text) && receivedBy.putIfAbsent(name, Boolean.TRUE) == null) {
                    deliveryCount.incrementAndGet();
                    System.out.println("[BOT " + name + "] menerima chat uji.");
                }
                break;
            case Protocol.WINNER:
                System.out.println("[BOT " + name + "] pemenang: " + (p.length > 2 ? p[2] : "?"));
                try {
                    Thread.sleep(300);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                latch.countDown();
                break;
            default:
                break;
        }
    }

    public void close() {
        conn.close();
    }
}

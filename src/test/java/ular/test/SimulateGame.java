package ular.test;

import ular.server.SnakeLadderServer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Simulasi tanpa tampilan: menjalankan server + sejumlah bot pemain (2–4)
 * dalam satu proses, sampai salah satu mencapai kotak 100.
 *
 * Verifikasi:
 *  1. Permainan benar-benar menghasilkan pemenang (alur giliran + dadu
 *     + ular/tangga berjalan).
 *  2. Pesan chat uji diterima semua bot (fitur chat antar-pemain).
 *  3. Untuk 2 atau 3 pemain, permainan dim lewat perintah "start"
 *     (minimal 2 pemain); untuk 4 pemain otomatis dimulai server.
 *
 * Jalankan: java -cp out ular.test.SimulateGame [port] [jumlah-pemain]
 * Contoh:   java -cp out ular.test.SimulateGame 8899 2
 */
public class SimulateGame {

    public static void main(String[] args) throws Exception {
        int port = args.length >= 1 ? Integer.parseInt(args[0]) : 8899;
        int playerCount = args.length >= 2 ? Integer.parseInt(args[1]) : 4;
        if (playerCount < 2) {
            playerCount = 2;
        }
        if (playerCount > 4) {
            playerCount = 4;
        }

        Thread serverThread = new Thread(() -> {
            try {
                new SnakeLadderServer(port).run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "server-ular-tangga");
        serverThread.setDaemon(true);
        serverThread.start();
        Thread.sleep(800);

        CountDownLatch latch = new CountDownLatch(1);
        List<BotClient> bots = new ArrayList<>();
        boolean autoStart = playerCount == 4; // 4 pemain otomatis mulai; sisanya pakai perintah start
        for (int i = 0; i < playerCount; i++) {
            bots.add(new BotClient("localhost", port, "Bot-" + (i + 1), latch, !autoStart));
        }

        // Tunggu semua bot terdaftar, lalu kirim chat uji dari Bot-1.
        Thread.sleep(1500);
        System.out.println("[SIM] " + playerCount + " bot terhubung; mengirim chat uji dari Bot-1...");
        bots.get(0).sendTestChat();

        boolean finished = latch.await(90, TimeUnit.SECONDS);
        Thread.sleep(500);

        System.out.println("================ HASIL SIMULASI ================");
        System.out.println("Jumlah pemain                : " + playerCount);
        System.out.println("Permainan mencapai pemenang : " + finished);
        System.out.println("Klien menerima chat uji     : " + BotClient.deliveryCount.get() + " / " + playerCount);

        if (!finished || BotClient.deliveryCount.get() < playerCount) {
            System.out.println("SIMULASI GAGAL.");
            System.exit(1);
        }
        System.out.println("SIMULASI LULUS: " + playerCount
                + " pemain bermain sampai ada pemenang dan chat tersiarkan ke semua klien.");
        System.exit(0);
    }
}

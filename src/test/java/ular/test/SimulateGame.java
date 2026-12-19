package ular.test;

import ular.server.SnakeLadderServer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Simulasi tanpa tampilan: menjalankan server + 4 bot pemain dalam satu
 * proses, sampai salah satu mencapai kotak 100.
 *
 * Verifikasi:
 *  1. Permainan benar-benar menghasilkan pemenang (alur giliran + dadu
 *     + ular/tangga berjalan).
 *  2. Pesan chat uji diterima keempat klien (fitur chat antar-pemain).
 *
 * Jalankan: java -cp out ular.test.SimulateGame [port]
 */
public class SimulateGame {

    public static void main(String[] args) throws Exception {
        int port = args.length >= 1 ? Integer.parseInt(args[0]) : 8899;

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
        for (int i = 0; i < 4; i++) {
            bots.add(new BotClient("localhost", port, "Bot-" + (i + 1), latch));
        }

        // Tunggu keempat bot benar-benar terdaftar, lalu kirim chat uji.
        Thread.sleep(1500);
        System.out.println("[SIM] Keempat bot terhubung; mengirim chat uji dari Bot-1...");
        bots.get(0).sendTestChat();

        boolean finished = latch.await(90, TimeUnit.SECONDS);
        Thread.sleep(500);

        System.out.println("================ HASIL SIMULASI ================");
        System.out.println("Permainan mencapai pemenang   : " + finished);
        System.out.println("Klien menerima chat uji       : " + BotClient.deliveryCount.get() + " / 4");

        if (!finished || BotClient.deliveryCount.get() < 4) {
            System.out.println("SIMULASI GAGAL.");
            System.exit(1);
        }
        System.out.println("SIMULASI LULUS: 4 pemain bermain sampai ada pemenang dan chat tersiarkan ke semua klien.");
        System.exit(0);
    }
}

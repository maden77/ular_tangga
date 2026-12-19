package ular.test

import ular.engine.GameEngine

/**
 * Uji otomatis tanpa UI: jalankan mesin game untuk 4 dan 2 pemain sampai
 * ada pemenang, pastikan pesan chat lokal tersimpan.
 *
 * Jalankan: java -cp out/ular-tangga.jar ular.test.AutomatedTest
 */
object AutomatedTest {

    private const val TWO = 2
    private const val FOUR = 4

    @JvmStatic
    fun main(args: Array<String>) {
        listOf(FOUR, TWO).forEach { n ->
            val engine = GameEngine()
            engine.setup((1..n).map { "Bot-$it" })
            engine.sendChat("Bot-1", "Halo semua, bot ini siap main!")

            var safety = 0
            while (!engine.isOver && safety++ < 10_000) {
                engine.roll()
            }

            check(engine.isOver) { "Jumlah pemain $n tidak menghasilkan pemenang" }
            check(engine.chatLog.isNotEmpty()) { "Log chat kosong untuk $n pemain" }

            println(
                "OK $n pemain -> pemenang ${engine.players[engine.winnerIndex].name}, " +
                "chat ${engine.chatLog.size} pesan, dadu terakhir ${engine.lastDice}"
            )
        }
        println("SEMUA TES LULUS: 2 dan 4 pemain; mesin game + chat lokal bekerja.")
    }
}

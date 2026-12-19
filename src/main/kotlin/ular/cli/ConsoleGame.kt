package ular.cli

import ular.common.Board
import ular.engine.GameEngine
import java.util.Scanner

/**
 * Versi console lokal (tanpa server): 2-4 pemain bergantian di satu terminal,
 * ketik `roll` saat giliran, dan `chat <pesan>` untuk obrolan lokal yang
 * ditampilkan bersama di layar.
 *
 * Jalankan: java -cp out/ular-tangga.jar ular.cli.ConsoleGame
 */
object ConsoleGame {

    @JvmStatic
    fun main(args: Array<String>) {
        val sc = Scanner(System.`in`)
        println("====================================================")
        println("   ULAR TANGGA KOTLIN - 2 s/d 4 PEMAIN (lokal)")
        println("   Tanpa server / tanpa internet. Ada chat lokal.")
        println("====================================================")

        print("Jumlah pemain (2-4): ")
        val count = sc.nextLine().trim().toIntOrNull()
            ?.coerceIn(Board.MIN_PLAYERS, Board.MAX_PLAYERS) ?: Board.MIN_PLAYERS

        val names = (1..count).map { i ->
            print("Nama pemain $i: ")
            val n = sc.nextLine().trim()
            n.ifBlank { "Pemain $i" }
        }

        val engine = GameEngine(Board())
        engine.setup(names)
        println("\nPermainan dimulai! Giliran pertama: ${engine.current().name}")
        println("Perintah: roll | chat <pesan> | status | quit\n")

        while (!engine.isOver) {
            println(AsciiBoard.render(engine.players, engine.board))
            printChat(engine)

            val p = engine.current()
            print("\n[${p.name}] giliran Anda. Ketik perintah > ")
            when (val cmd = sc.nextLine().trim()) {
                "quit", "exit" -> {
                    println("Keluar permainan. Terima kasih sudah bermain!")
                    return
                }
                "roll", "dadu", "r" -> {
                    engine.roll().forEach { println("  * ${it.message}") }
                }
                else -> when {
                    cmd.startsWith("chat", true) || cmd.startsWith("c ", true) -> {
                        val text = cmd.substringAfter(' ').trim()
                        engine.sendChat(p.name, text)
                    }
                    cmd.equals("status", true) -> println(AsciiBoard.render(engine.players, engine.board))
                    cmd.isBlank() -> Unit
                    else -> println("Perintah tidak dikenal: roll | chat <pesan> | status | quit")
                }
            }
        }

        val winner = engine.players[engine.winnerIndex]
        println("\n****************************************************")
        println("*** PEMENANG: ${winner.name.uppercase()}! Selamat! ***")
        println("****************************************************")
    }
}

private fun printChat(engine: GameEngine) {
    if (engine.chatLog.isEmpty()) {
        println("--- Chat: (belum ada pesan) ---")
        return
    }
    println("--- Chat (8 terakhir) ---")
    engine.chatLog.takeLast(8).forEach { println("  ${it.time} [${it.author}]: ${it.text}") }
}

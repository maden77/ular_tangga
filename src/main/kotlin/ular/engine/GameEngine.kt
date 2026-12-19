package ular.engine

import ular.common.Board
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/**
 * Mesin permainan Ular Tangga TANPA SERVER: semua pemain berada di satu
 * proses/perangkat dan bergiliran (hot-seat). Chat hanya dicatat lokal dan
 * ditampilkan bersama di layar yang sama.
 *
 * Aturan:
 *  - dadu 1..6; dadu 6 berhak main lagi.
 *  - melebihi kotak 100 => token tidak bergerak.
 *  - kaki tangga naik, kepala ular turun.
 *  - pemenang = yang pertama tepat di kotak 100.
 */
class GameEngine(val board: Board = Board()) {

    val players = mutableListOf<Player>()
    val chatLog = mutableListOf<ChatMessage>()
    val events = mutableListOf<MoveEvent>()

    var turn = 0
        private set
    var winnerIndex = -1
        private set
    var lastDice = 0
        private set

    val isOver: Boolean get() = winnerIndex >= 0

    fun setup(names: List<String>) {
        players.clear()
        chatLog.clear()
        events.clear()
        names.forEach { players.add(Player(it)) }
        turn = 0
        winnerIndex = -1
        lastDice = 0
    }

    fun current(): Player = players[turn]

    fun positionOf(index: Int): Int = players[index].position

    /** Kirim pesan chat lokal; langsung tersimpan dan dirender UI. */
    fun sendChat(author: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        chatLog.add(ChatMessage(author, clean, time))
    }

    /** Kocok dadu untuk pemain yang sedang giliran. Mengembalikan daftar kejadian. */
    fun roll(): List<MoveEvent> {
        events.clear()
        check(!isOver) { "Permainan sudah selesai." }

        val player = current()
        val dice = Random.nextInt(1, 7)
        lastDice = dice

        val candidate = player.position + dice
        if (candidate > Board.SIZE) {
            events += MoveEvent(
                "BOUNCE", player.position, player.position,
                "Daduan $dice melebihi 100: ${player.name} tetap di kotak ${player.position}"
            )
            advanceTurn(extraTurn = dice == 6)
            return events
        }

        var to = candidate
        events += MoveEvent("NORMAL", player.position, to, "${player.name} bergerak ${player.position} -> $to")

        if (board.hasSnake(to)) {
            val tail = board.destination(to)
            events += MoveEvent("SNAKE", to, tail, "Aduh, ${player.name} kena ular: $to turun ke $tail")
            to = tail
        } else if (board.hasLadder(to)) {
            val top = board.destination(to)
            events += MoveEvent("LADDER", to, top, "Hore, ${player.name} naik tangga: $to ke $top")
            to = top
        }

        player.position = to

        if (to == Board.SIZE) {
            winnerIndex = turn
            events += MoveEvent("WIN", to, to, "${player.name} mencapai kotak 100 dan MENANG!")
            return events
        }

        advanceTurn(extraTurn = dice == 6)
        return events
    }

    private fun advanceTurn(extraTurn: Boolean) {
        if (isOver) return
        if (!extraTurn) {
            turn = (turn + 1) % players.size
        }
    }
}

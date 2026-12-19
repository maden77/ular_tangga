package ular.cli

import ular.common.Board
import ular.engine.Player

/** Render papan ASCII untuk versi console (tanpa server). */
object AsciiBoard {

    fun render(players: List<Player>, board: Board): String {
        val sb = StringBuilder()
        sb.append("+-----------------------------------------------------------+\n")
        for (r in 0 until 10) {
            val low = (9 - r) * 10 + 1
            val high = (9 - r) * 10 + 10
            val row = StringBuilder("| ")
            for (c in 0 until 10) {
                val num = if (r % 2 == 0) high - c else low + c
                row.append(cell(num, players, board))
                if (c < 9) row.append(' ')
            }
            row.append(" |")
            sb.append(row).append('\n')
        }
        sb.append("+-----------------------------------------------------------+\n")
        sb.append("Keterangan: T = kaki tangga (naik), U = kepala ular (turun), angka 1-4 = pemain.\n")
        players.forEachIndexed { i, p -> sb.append("P${i + 1} = ${p.name} (kotak ${p.position})\n") }
        return sb.toString()
    }

    private fun cell(num: Int, players: List<Player>, board: Board): String {
        val tag = when {
            board.hasSnake(num) -> "U"
            board.hasLadder(num) -> "T"
            else -> " "
        }
        val tokens = StringBuilder()
        players.forEachIndexed { i, p -> if (p.position == num) tokens.append(i + 1) }
        return "%2d%-4s".format(num, tag + tokens.toString())
    }
}

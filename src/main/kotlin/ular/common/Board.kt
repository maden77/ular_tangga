package ular.common

/**
 * Papan ular tangga 100 kotak. Tidak ada jaringan: murni data posisi ular & tangga.
 */
class Board {

    val ladders: Map<Int, Int> = mapOf(
        1 to 38, 4 to 14, 9 to 31, 21 to 42, 28 to 84,
        36 to 44, 51 to 67, 71 to 91, 80 to 100
    )

    val snakes: Map<Int, Int> = mapOf(
        16 to 6, 47 to 26, 49 to 11, 56 to 53, 62 to 19,
        64 to 60, 87 to 24, 93 to 73, 95 to 75, 98 to 78
    )

    /** Kotak tujuan setelah kena ular/tangga; jika tidak ada, kembali nomor yang sama. */
    fun destination(cell: Int): Int = snakes[cell] ?: ladders[cell] ?: cell

    fun hasSnake(cell: Int): Boolean = snakes.containsKey(cell)

    fun hasLadder(cell: Int): Boolean = ladders.containsKey(cell)

    companion object {
        const val SIZE = 100
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 4
    }
}

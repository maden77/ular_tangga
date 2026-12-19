package ular.engine

/** Satu pemain lokal (hot-seat): nama + posisi di papan (0 = belum mulai). */
data class Player(val name: String, var position: Int = 0)

/** Satu baris pesan chat lokal yang terlihat di semua pemain di perangkat yang sama. */
data class ChatMessage(val author: String, val text: String, val time: String)

/** Hasil satu gerakan, dipakai UI (console maupun Android) untuk menampilkan riwayat. */
data class MoveEvent(val kind: String, val from: Int, val to: Int, val message: String)

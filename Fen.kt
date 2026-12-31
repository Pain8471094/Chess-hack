package com.chessvision.app

/** Board is 64 chars, index 0 = a8, 63 = h1, '.' = empty. */
data class Position(val board: String, val whiteToMove: Boolean, val castling: String = "-", val ep: String = "-") {
    fun toFen(): String {
        val rows = board.chunked(8).joinToString("/") { r ->
            Regex("\\.+").replace(r) { it.value.length.toString() }
        }
        return "$rows ${if (whiteToMove) "w" else "b"} $castling $ep 0 1"
    }

    /** Returns a problem to show the user, or null. Illegal input can crash Stockfish. */
    fun error(): String? {
        if (board.count { it == 'K' } != 1 || board.count { it == 'k' } != 1) return "Each side needs exactly one king."
        if ((board.take(8) + board.takeLast(8)).any { it == 'p' || it == 'P' }) return "Pawns can't stand on the first or last rank."
        for (white in listOf(true, false)) {
            val own = board.filter { it != '.' && it.isUpperCase() == white }
            if (own.length > 16 || own.count { it.lowercaseChar() == 'p' } > 8) return "Too many pieces for one side."
        }
        if (attacked(board.indexOf(if (whiteToMove) 'k' else 'K'), whiteToMove)) return "The side that just moved is still in check."
        val rights = mapOf('K' to (60 to 63), 'Q' to (60 to 56), 'k' to (4 to 7), 'q' to (4 to 0))
        if (castling != "-" && !castling.all { c ->
                val (king, rook) = rights[c] ?: return "Invalid castling field."
                board[king] == (if (c.isUpperCase()) 'K' else 'k') && board[rook] == (if (c.isUpperCase()) 'R' else 'r')
            }) return "Castling rights don't match the board."
        if (ep != "-" && !Regex(if (whiteToMove) "[a-h]6" else "[a-h]3").matches(ep)) return "Invalid en passant square."
        return null
    }

    private fun attacked(target: Int, byWhite: Boolean): Boolean {
        val tr = target / 8; val tf = target % 8
        fun at(r: Int, f: Int) = if (r in 0..7 && f in 0..7) board[r * 8 + f] else null
        fun piece(c: Char) = if (byWhite) c.uppercaseChar() else c
        val pawnRow = if (byWhite) tr + 1 else tr - 1
        if (at(pawnRow, tf - 1) == piece('p') || at(pawnRow, tf + 1) == piece('p')) return true
        for (dr in -2..2) for (df in -2..2) {
            if (dr * dr + df * df == 5 && at(tr + dr, tf + df) == piece('n')) return true
            if (maxOf(kotlin.math.abs(dr), kotlin.math.abs(df)) == 1 && at(tr + dr, tf + df) == piece('k')) return true
        }
        for (dr in -1..1) for (df in -1..1) {
            if (dr == 0 && df == 0) continue
            var r = tr + dr; var f = tf + df
            while (at(r, f) == '.') { r += dr; f += df }
            val p = at(r, f)
            if (p == piece('q') || p == piece(if (dr == 0 || df == 0) 'r' else 'b')) return true
        }
        return false
    }

    companion object {
        const val START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
        fun parse(fen: String): Position? {
            val p = fen.trim().split(Regex("\\s+"))
            val rows = p[0].split("/")
            if (p.size < 2 || rows.size != 8 || p[1] !in listOf("w", "b")) return null
            val board = rows.map { row ->
                val s = row.map { if (it in '1'..'8') ".".repeat(it - '0') else it.toString() }.joinToString("")
                if (s.length != 8 || s.any { it !in "prnbqkPRNBQK." }) return null
                s
            }.joinToString("")
            return Position(board, p[1] == "w", p.getOrElse(2) { "-" }, p.getOrElse(3) { "-" })
        }
    }
}

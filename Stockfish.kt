package com.chessvision.app.engine

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class Mode(val label: String, val elo: Int?, val moveTimeMs: Int) {
    EASY("Easy", 1320, 200), MEDIUM("Medium", 1700, 500), MEDIUM_HIGH("Med-high", 2200, 1000),
    HIGH("High", 2700, 2000), EXTREME("Extreme", null, 5000)
}

data class Analysis(val best: String = "", val score: String = "", val depth: Int = 0, val pv: String = "")

fun parseInfo(line: String, old: Analysis): Analysis {
    val t = line.split(" ")
    fun after(k: String) = t.indexOf(k).takeIf { it >= 0 }?.let { t.getOrNull(it + 1) }
    val i = t.indexOf("score")
    if (t.firstOrNull() != "info" || i < 0 || i + 2 >= t.size) return old
    val v = t[i + 2].toIntOrNull() ?: return old
    val score = if (t[i + 1] == "mate") "Mate in $v" else "%+.2f".format(v / 100.0)
    return old.copy(score = score, depth = after("depth")?.toIntOrNull() ?: old.depth,
        pv = line.substringAfter(" pv ", old.pv))
}

/** One long-lived process. The binary ships as libstockfish.so so Android allows executing it. */
class Stockfish(private val binary: File) {
    private var process: Process? = null
    private lateinit var out: BufferedWriter
    private lateinit var input: BufferedReader
    private val mutex = Mutex()

    private fun send(s: String) { out.write(s + "\n"); out.flush() }
    private fun read() = input.readLine() ?: error("Stockfish stopped unexpectedly.")
    private fun waitFor(prefix: String) { while (!read().startsWith(prefix)) Unit }

    private fun start() {
        if (process?.isAlive == true) return
        check(binary.exists()) { "Stockfish is missing. See README, step 2." }
        val p = ProcessBuilder(binary.path).redirectErrorStream(true).start()
        process = p
        out = p.outputStream.bufferedWriter(); input = p.inputStream.bufferedReader()
        send("uci"); waitFor("uciok")
    }

    suspend fun analyse(fen: String, mode: Mode, moveTimeMs: Int, threads: Int, hashMb: Int): Analysis =
        mutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    start()
                    send("setoption name Threads value $threads")
                    send("setoption name Hash value $hashMb")
                    send("setoption name UCI_LimitStrength value ${mode.elo != null}")
                    mode.elo?.let { send("setoption name UCI_Elo value $it") }
                    send("isready"); waitFor("readyok")
                    send("position fen $fen")
                    send("go movetime $moveTimeMs")
                    var result = Analysis()
                    var line = read()
                    while (!line.startsWith("bestmove")) { result = parseInfo(line, result); line = read() }
                    result.copy(best = line.split(" ")[1])
                } catch (e: Exception) {
                    close(); throw e
                }
            }
        }

    fun close() { process?.destroy(); process = null }
}

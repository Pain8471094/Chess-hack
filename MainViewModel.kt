package com.chessvision.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chessvision.app.engine.*
import java.io.File
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val engine = Stockfish(File(app.applicationInfo.nativeLibraryDir, "libstockfish.so"))
    var position by mutableStateOf(Position.parse(Position.START)!!); private set
    var mode by mutableStateOf(Mode.MEDIUM); private set
    var seconds by mutableStateOf("0.5")
    var threads by mutableStateOf(1)
    var hashMb by mutableStateOf(32)
    var result by mutableStateOf<Analysis?>(null); private set
    var status by mutableStateOf("Ready"); private set
    var thinking by mutableStateOf(false); private set

    fun update(p: Position) { position = p; result = null; status = "Ready" }
    fun select(m: Mode) { mode = m; seconds = (m.moveTimeMs / 1000.0).toString(); result = null }

    fun analyse() {
        if (thinking) return
        position.error()?.let { status = it; return }
        val ms = ((seconds.toDoubleOrNull() ?: 0.5).coerceIn(0.1, 60.0) * 1000).toInt()
        val asked = position
        val askedMode = mode
        thinking = true; status = "Thinking…"
        viewModelScope.launch {
            runCatching { engine.analyse(asked.toFen(), askedMode, ms, threads, hashMb) }
                .onSuccess {
                    if (asked == position && askedMode == mode) {
                        result = it
                        status = if (it.best == "(none)") "Game over: no legal moves." else "Best move: ${it.best}"
                    } else status = "Position or mode changed. Analyse again."
                }
                .onFailure { status = it.message ?: "Engine error" }
            thinking = false
        }
    }

    override fun onCleared() = engine.close()
}

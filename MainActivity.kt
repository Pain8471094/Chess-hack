package com.chessvision.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chessvision.app.engine.Mode
import com.chessvision.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(darkColorScheme(primary = Color(0xFFB39DFF), background = Color(0xFF17142A))) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Screen(viewModel()) }
            }
        }
    }
}

@Composable
private fun Chips(items: List<Pair<String, Boolean>>, onPick: (Int) -> Unit) =
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { i, (label, on) -> FilterChip(on, { onPick(i) }, { Text(label) }) }
    }

@Composable
private fun Screen(vm: MainViewModel) {
    var brush by remember { mutableStateOf<Char?>(null) }
    var fen by remember(vm.position) { mutableStateOf(vm.position.toFen()) }
    Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ChessVision", style = MaterialTheme.typography.headlineMedium)
        Board(vm.position.board, vm.result?.best) { i ->
            brush?.let { b ->
                val cells = vm.position.board.toCharArray().also { it[i] = b }
                vm.update(vm.position.copy(board = String(cells), castling = "-", ep = "-"))
            }
        }
        Text(vm.status)
        vm.result?.let { Text("Score (side to move) ${it.score}, depth ${it.depth}\n${it.pv}") }
        Button(vm::analyse, enabled = !vm.thinking) { Text("Analyse position") }
        Text("Strength")
        Chips(Mode.entries.map { it.label to (it == vm.mode) }) { vm.select(Mode.entries[it]) }
        OutlinedTextField(vm.seconds, { vm.seconds = it }, label = { Text("Thinking time (seconds)") })
        Text("Threads")
        Chips(listOf(1, 2, 4).map { "$it" to (it == vm.threads) }) { vm.threads = listOf(1, 2, 4)[it] }
        Text("Hash memory")
        Chips(listOf(16, 32, 128, 256).map { "$it MB" to (it == vm.hashMb) }) { vm.hashMb = listOf(16, 32, 128, 256)[it] }
        Text("Edit board: pick a piece, then tap a square")
        val pieces: List<Char?> = listOf(null) + "KQRBNPkqrbnp.".toList()
        Chips(pieces.map { p ->
            val label = when { p == null -> "Off"; p == '.' -> "Erase"
                else -> (if (p.isUpperCase()) "White " else "Black ") + glyph(p) }
            label to (p == brush)
        }) { brush = pieces[it] }
        Chips(listOf("White to move" to vm.position.whiteToMove, "Black to move" to !vm.position.whiteToMove)) {
            vm.update(vm.position.copy(whiteToMove = it == 0, ep = "-"))
        }
        OutlinedTextField(fen, { fen = it }, Modifier.fillMaxWidth(), label = { Text("FEN") })
        OutlinedButton({ Position.parse(fen)?.let(vm::update) ?: run { fen = "Invalid FEN" } }) { Text("Load FEN") }
    }
}

package com.chessvision.app.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.*

fun glyph(p: Char) = "♚♛♜♝♞♟"["kqrbnp".indexOf(p.lowercaseChar())].toString() + "\uFE0E"

@Composable
fun Board(board: String, move: String?, onTap: (Int) -> Unit) {
    Canvas(Modifier.fillMaxWidth().aspectRatio(1f).pointerInput(onTap) {
        detectTapGestures { o ->
            val s = size.width / 8f
            onTap((o.y / s).toInt().coerceIn(0, 7) * 8 + (o.x / s).toInt().coerceIn(0, 7))
        }
    }) {
        val s = size.width / 8
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = s * .82f; textAlign = Paint.Align.CENTER }
        for (i in 0..63) {
            val x = i % 8 * s; val y = i / 8 * s
            drawRect(if ((i / 8 + i % 8) % 2 == 0) Color(0xFFDAD6EA) else Color(0xFF75699E), Offset(x, y), Size(s, s))
            val p = board[i]
            if (p != '.') drawContext.canvas.nativeCanvas.apply {
                val base = y + s * .8f
                paint.style = Paint.Style.FILL
                paint.color = if (p.isUpperCase()) android.graphics.Color.WHITE else android.graphics.Color.BLACK
                drawText(glyph(p), x + s / 2, base, paint)
                paint.style = Paint.Style.STROKE; paint.strokeWidth = 2f
                paint.color = android.graphics.Color.DKGRAY
                drawText(glyph(p), x + s / 2, base, paint)
            }
        }
        if (move != null && move.length >= 4 && move != "(none)") {
            fun centre(f: Char, r: Char) = Offset((f - 'a' + .5f) * s, ('8' - r + .5f) * s)
            val a = centre(move[0], move[1]); val b = centre(move[2], move[3])
            val angle = atan2(b.y - a.y, b.x - a.x)
            fun back(off: Float) = Offset(b.x - s * .4f * cos(angle + off), b.y - s * .4f * sin(angle + off))
            val colour = Color(0xCC2BE38B)
            drawLine(colour, a, back(0f), s * .16f, StrokeCap.Round)
            drawPath(Path().apply {
                moveTo(b.x, b.y); back(.6f).let { lineTo(it.x, it.y) }; back(-.6f).let { lineTo(it.x, it.y) }; close()
            }, colour)
        }
    }
}

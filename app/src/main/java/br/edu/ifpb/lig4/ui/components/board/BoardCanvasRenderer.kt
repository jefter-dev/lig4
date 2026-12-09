package br.edu.ifpb.lig4.ui.components.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.board.BoardView
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.Position
import br.edu.ifpb.lig4.ui.theme.BoardFrameBottom
import br.edu.ifpb.lig4.ui.theme.BoardFrameTop
import br.edu.ifpb.lig4.ui.theme.CpuBlueDark
import br.edu.ifpb.lig4.ui.theme.CpuBlueLight
import br.edu.ifpb.lig4.ui.theme.CpuBluePrimary
import br.edu.ifpb.lig4.ui.theme.EmptySlotColor
import br.edu.ifpb.lig4.ui.theme.HumanRedDark
import br.edu.ifpb.lig4.ui.theme.HumanRedLight
import br.edu.ifpb.lig4.ui.theme.HumanRedPrimary
import br.edu.ifpb.lig4.ui.theme.VictoryGold

private class BoardGeometry(size: Size, paddingPx: Float) {
    private val padding = paddingPx
    private val cellWidth = (size.width - padding * 2f) / Board.COLS
    private val cellHeight = (size.height - padding * 2f) / Board.ROWS

    val slotRadius: Float = minOf(cellWidth, cellHeight) * 0.40f

    fun centerOf(row: Int, col: Int): Offset = Offset(
        x = padding + (col + 0.5f) * cellWidth,
        y = padding + (row + 0.5f) * cellHeight
    )
}

internal fun DrawScope.renderBoardCanvas(
    board: BoardView,
    lastMove: Position?,
    dropFraction: Float,
    winningSet: Set<Position>,
    winningLine: List<Position>,
    winPulse: Float
) {
    val cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
    val geometry = BoardGeometry(size = size, paddingPx = 8.dp.toPx())

    drawBoardSurface(cornerRadius)
    drawEmptySlots(geometry)
    drawPlacedDiscs(board, geometry, lastMove, dropFraction, winningSet, winPulse)
    drawWinningConnection(geometry, winningLine, winPulse)
    drawBoardBorder(cornerRadius)
}

private fun DrawScope.drawBoardSurface(cornerRadius: CornerRadius) {
    drawRoundRect(
        brush = Brush.verticalGradient(colors = listOf(BoardFrameTop, BoardFrameBottom)),
        size = size,
        cornerRadius = cornerRadius
    )
}

private fun DrawScope.drawBoardBorder(cornerRadius: CornerRadius) {
    drawRoundRect(
        color = Color.White.copy(alpha = 0.12f),
        size = size,
        cornerRadius = cornerRadius,
        style = Stroke(width = 2.dp.toPx())
    )
}

private fun DrawScope.drawEmptySlots(geometry: BoardGeometry) {
    val radius = geometry.slotRadius
    // Top inner shadow + lower rim light make cavities look recessed; brushes are built once
    // around the origin and reused for every slot via translate().
    val innerShadow = Brush.verticalGradient(
        colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent),
        startY = -radius,
        endY = radius * 0.25f
    )
    val rimInset = radius * 0.93f
    val rimLight = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.10f)),
        startY = 0f,
        endY = rimInset
    )
    val rimStroke = Stroke(width = 1.5.dp.toPx())

    for (row in 0 until Board.ROWS) {
        for (col in 0 until Board.COLS) {
            val center = geometry.centerOf(row, col)
            translate(left = center.x, top = center.y) {
                drawCircle(color = Color.Black.copy(alpha = 0.55f), radius = radius * 1.05f, center = Offset.Zero)
                drawCircle(color = EmptySlotColor, radius = radius, center = Offset.Zero)
                drawCircle(brush = innerShadow, radius = radius, center = Offset.Zero)
                drawCircle(brush = rimLight, radius = rimInset, center = Offset.Zero, style = rimStroke)
            }
        }
    }
}

private fun DrawScope.drawPlacedDiscs(
    board: BoardView,
    geometry: BoardGeometry,
    lastMove: Position?,
    dropFraction: Float,
    winningSet: Set<Position>,
    winPulse: Float
) {
    for (row in 0 until Board.ROWS) {
        for (col in 0 until Board.COLS) {
            val disc = board.discAt(row, col) ?: continue
            val pos = Position(row, col)
            val target = geometry.centerOf(row, col)

            // Interpolate vertical fall from above the top edge for the latest disc only.
            val currentY = if (pos == lastMove && dropFraction < 1f) {
                val startY = -geometry.slotRadius
                startY + (target.y - startY) * dropFraction
            } else {
                target.y
            }

            drawSingleDisc(
                color = disc.color,
                center = Offset(target.x, currentY),
                radius = geometry.slotRadius,
                isLastMove = (pos == lastMove && dropFraction >= 0.98f),
                isWinningCell = pos in winningSet,
                winPulse = winPulse
            )
        }
    }
}

private fun DrawScope.drawWinningConnection(
    geometry: BoardGeometry,
    winningLine: List<Position>,
    winPulse: Float
) {
    if (winningLine.size < 4) return
    val first = winningLine.first()
    val last = winningLine.last()

    drawLine(
        color = VictoryGold.copy(alpha = winPulse),
        start = geometry.centerOf(first.row, first.col),
        end = geometry.centerOf(last.row, last.col),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSingleDisc(
    color: DiscColor,
    center: Offset,
    radius: Float,
    isLastMove: Boolean,
    isWinningCell: Boolean,
    winPulse: Float
) {
    val (lightColor, baseColor, darkColor) = when (color) {
        DiscColor.RED -> Triple(HumanRedLight, HumanRedPrimary, HumanRedDark)
        DiscColor.BLUE -> Triple(CpuBlueLight, CpuBluePrimary, CpuBlueDark)
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(lightColor, baseColor, darkColor),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )

    drawCircle(
        color = darkColor.copy(alpha = 0.65f),
        radius = radius * 0.72f,
        center = center,
        style = Stroke(width = radius * 0.10f)
    )

    if (isLastMove && !isWinningCell) {
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = radius * 0.18f,
            center = center
        )
    }

    if (isWinningCell) {
        drawCircle(
            color = VictoryGold.copy(alpha = winPulse),
            radius = radius * 0.96f,
            center = center,
            style = Stroke(width = 3.5.dp.toPx())
        )
    }
}

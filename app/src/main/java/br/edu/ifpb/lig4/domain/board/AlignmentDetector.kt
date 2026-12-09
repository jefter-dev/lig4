package br.edu.ifpb.lig4.domain.board

import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.Position

class AlignmentDetector(
    private val connectLength: Int = DEFAULT_CONNECT_LENGTH
) {
    fun findWinningLine(board: BoardView, origin: Position): List<Position>? {
        val targetColor = board.discAt(origin)?.color ?: return null

        for ((dRow, dCol) in AXES) {
            val aligned = collectAxis(board, origin, targetColor, dRow, dCol)
            if (aligned.size >= connectLength) {
                return aligned
            }
        }
        return null
    }

    private fun collectAxis(
        board: BoardView,
        origin: Position,
        color: DiscColor,
        dRow: Int,
        dCol: Int
    ): List<Position> {
        val line = ArrayDeque<Position>()
        line.addLast(origin)

        var r = origin.row + dRow
        var c = origin.col + dCol
        while (board.discAt(r, c)?.color == color) {
            line.addLast(Position(r, c))
            r += dRow
            c += dCol
        }

        r = origin.row - dRow
        c = origin.col - dCol
        while (board.discAt(r, c)?.color == color) {
            line.addFirst(Position(r, c))
            r -= dRow
            c -= dCol
        }

        return line.toList()
    }

    companion object {
        const val DEFAULT_CONNECT_LENGTH = 4

        private val AXES = listOf(
            0 to 1,
            1 to 0,
            1 to 1,
            1 to -1
        )
    }
}

package br.edu.ifpb.lig4.domain.ai

import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.board.BoardView
import br.edu.ifpb.lig4.domain.model.DiscColor
import kotlin.math.max
import kotlin.math.min

class MinimaxStrategy(
    private val maxDepth: Int = DEFAULT_MAX_DEPTH
) : MoveStrategy {

    init {
        require(maxDepth >= 1) { "AI max depth must be at least 1." }
    }

    override fun selectColumn(board: BoardView, aiColor: DiscColor): Int {
        val validCols = board.validColumns()
        require(validCols.isNotEmpty()) { "No columns available to play." }
        if (validCols.size == 1) return validCols.first()

        val opponentColor = aiColor.opponent()
        val grid = encodeBoard(board, aiColor, opponentColor)

        for (col in COLUMN_ORDER) {
            val row = lowestRow(grid, col)
            if (row != -1 && winsAfterDrop(grid, row, col, AI_PIECE)) {
                return col
            }
        }

        for (col in COLUMN_ORDER) {
            val row = lowestRow(grid, col)
            if (row != -1 && winsAfterDrop(grid, row, col, OPPONENT_PIECE)) {
                return col
            }
        }

        var bestCol = COLUMN_ORDER.first { board.canDrop(it) }
        var bestScore = NEG_INF
        var alpha = NEG_INF

        for (col in COLUMN_ORDER) {
            val row = lowestRow(grid, col)
            if (row == -1) continue

            grid[row * COLS + col] = AI_PIECE
            val score = search(
                grid = grid,
                depth = maxDepth - 1,
                alpha = alpha,
                beta = POS_INF,
                maximizingAi = false,
                lastRow = row,
                lastCol = col,
                movesPlayed = board.moveCount + 1
            )
            grid[row * COLS + col] = EMPTY

            if (score > bestScore) {
                bestScore = score
                bestCol = col
            }
            alpha = max(alpha, bestScore)
        }

        return bestCol
    }

    private fun search(
        grid: IntArray,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizingAi: Boolean,
        lastRow: Int,
        lastCol: Int,
        movesPlayed: Int
    ): Int {
        val previousPiece = if (maximizingAi) OPPONENT_PIECE else AI_PIECE
        if (hasFourAligned(grid, lastRow, lastCol, previousPiece)) {
            // Favor faster wins and delay unavoidable losses.
            return if (previousPiece == AI_PIECE) WIN_SCORE + depth else -WIN_SCORE - depth
        }

        if (movesPlayed >= ROWS * COLS) return 0
        if (depth == 0) return evaluatePosition(grid)

        var currentAlpha = alpha
        var currentBeta = beta

        if (maximizingAi) {
            var value = NEG_INF
            for (col in COLUMN_ORDER) {
                val row = lowestRow(grid, col)
                if (row == -1) continue

                grid[row * COLS + col] = AI_PIECE
                val child = search(
                    grid = grid,
                    depth = depth - 1,
                    alpha = currentAlpha,
                    beta = currentBeta,
                    maximizingAi = false,
                    lastRow = row,
                    lastCol = col,
                    movesPlayed = movesPlayed + 1
                )
                grid[row * COLS + col] = EMPTY

                value = max(value, child)
                currentAlpha = max(currentAlpha, value)
                if (currentAlpha >= currentBeta) break
            }
            return value
        } else {
            var value = POS_INF
            for (col in COLUMN_ORDER) {
                val row = lowestRow(grid, col)
                if (row == -1) continue

                grid[row * COLS + col] = OPPONENT_PIECE
                val child = search(
                    grid = grid,
                    depth = depth - 1,
                    alpha = currentAlpha,
                    beta = currentBeta,
                    maximizingAi = true,
                    lastRow = row,
                    lastCol = col,
                    movesPlayed = movesPlayed + 1
                )
                grid[row * COLS + col] = EMPTY

                value = min(value, child)
                currentBeta = min(currentBeta, value)
                if (currentAlpha >= currentBeta) break
            }
            return value
        }
    }

    private fun encodeBoard(
        board: BoardView,
        aiColor: DiscColor,
        opponentColor: DiscColor
    ): IntArray {
        val grid = IntArray(ROWS * COLS)
        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                grid[r * COLS + c] = when (board.discAt(r, c)?.color) {
                    aiColor -> AI_PIECE
                    opponentColor -> OPPONENT_PIECE
                    else -> EMPTY
                }
            }
        }
        return grid
    }

    private fun lowestRow(grid: IntArray, col: Int): Int {
        for (r in (ROWS - 1) downTo 0) {
            if (grid[r * COLS + col] == EMPTY) return r
        }
        return -1
    }

    private fun winsAfterDrop(grid: IntArray, row: Int, col: Int, piece: Int): Boolean {
        grid[row * COLS + col] = piece
        val won = hasFourAligned(grid, row, col, piece)
        grid[row * COLS + col] = EMPTY
        return won
    }

    private fun hasFourAligned(grid: IntArray, row: Int, col: Int, piece: Int): Boolean {
        return countAxis(grid, row, col, 0, 1, piece) >= 4 ||
            countAxis(grid, row, col, 1, 0, piece) >= 4 ||
            countAxis(grid, row, col, 1, 1, piece) >= 4 ||
            countAxis(grid, row, col, 1, -1, piece) >= 4
    }

    private fun countAxis(
        grid: IntArray,
        row: Int,
        col: Int,
        dRow: Int,
        dCol: Int,
        piece: Int
    ): Int {
        var count = 1
        var r = row + dRow
        var c = col + dCol
        while (r in 0 until ROWS && c in 0 until COLS && grid[r * COLS + c] == piece) {
            count++
            r += dRow
            c += dCol
        }
        r = row - dRow
        c = col - dCol
        while (r in 0 until ROWS && c in 0 until COLS && grid[r * COLS + c] == piece) {
            count++
            r -= dRow
            c -= dCol
        }
        return count
    }

    private fun evaluatePosition(grid: IntArray): Int {
        var score = 0
        val centerCol = COLS / 2

        for (r in 0 until ROWS) {
            score += pieceCenterWeight(grid[r * COLS + centerCol], CENTER_COLUMN_BONUS)
            score += pieceCenterWeight(grid[r * COLS + (centerCol - 1)], NEAR_CENTER_BONUS)
            score += pieceCenterWeight(grid[r * COLS + (centerCol + 1)], NEAR_CENTER_BONUS)
        }

        // Scan all 69 four-cell windows (horizontal, vertical, and both diagonals).
        for (r in 0 until ROWS) {
            for (c in 0..(COLS - 4)) {
                val base = r * COLS + c
                score += scoreWindow(grid[base], grid[base + 1], grid[base + 2], grid[base + 3])
            }
        }
        for (c in 0 until COLS) {
            for (r in 0..(ROWS - 4)) {
                score += scoreWindow(
                    grid[r * COLS + c],
                    grid[(r + 1) * COLS + c],
                    grid[(r + 2) * COLS + c],
                    grid[(r + 3) * COLS + c]
                )
            }
        }
        for (r in 0..(ROWS - 4)) {
            for (c in 0..(COLS - 4)) {
                score += scoreWindow(
                    grid[r * COLS + c],
                    grid[(r + 1) * COLS + (c + 1)],
                    grid[(r + 2) * COLS + (c + 2)],
                    grid[(r + 3) * COLS + (c + 3)]
                )
            }
        }
        for (r in 3 until ROWS) {
            for (c in 0..(COLS - 4)) {
                score += scoreWindow(
                    grid[r * COLS + c],
                    grid[(r - 1) * COLS + (c + 1)],
                    grid[(r - 2) * COLS + (c + 2)],
                    grid[(r - 3) * COLS + (c + 3)]
                )
            }
        }

        return score
    }

    private fun pieceCenterWeight(cell: Int, bonus: Int): Int = when (cell) {
        AI_PIECE -> bonus
        OPPONENT_PIECE -> -bonus
        else -> 0
    }

    private fun scoreWindow(a: Int, b: Int, c: Int, d: Int): Int {
        var aiCount = 0
        var oppCount = 0
        var emptyCount = 0

        if (a == AI_PIECE) aiCount++ else if (a == OPPONENT_PIECE) oppCount++ else emptyCount++
        if (b == AI_PIECE) aiCount++ else if (b == OPPONENT_PIECE) oppCount++ else emptyCount++
        if (c == AI_PIECE) aiCount++ else if (c == OPPONENT_PIECE) oppCount++ else emptyCount++
        if (d == AI_PIECE) aiCount++ else if (d == OPPONENT_PIECE) oppCount++ else emptyCount++

        return when {
            aiCount == 4 -> FOUR_WINDOW_SCORE
            aiCount == 3 && emptyCount == 1 -> AI_OPEN_THREE_SCORE
            aiCount == 2 && emptyCount == 2 -> AI_OPEN_TWO_SCORE
            oppCount == 4 -> -FOUR_WINDOW_SCORE
            oppCount == 3 && emptyCount == 1 -> -OPPONENT_OPEN_THREE_PENALTY
            oppCount == 2 && emptyCount == 2 -> -OPPONENT_OPEN_TWO_PENALTY
            else -> 0
        }
    }

    companion object {
        const val DEFAULT_MAX_DEPTH = 6

        private const val EMPTY = 0
        private const val OPPONENT_PIECE = 1
        private const val AI_PIECE = 2

        private const val ROWS = Board.ROWS
        private const val COLS = Board.COLS
        private const val WIN_SCORE = 1_000_000
        private const val POS_INF = Int.MAX_VALUE / 2
        private const val NEG_INF = Int.MIN_VALUE / 2

        // Heuristic weights: opponent threats weigh more than equivalent AI chances, so defense wins ties.
        private const val CENTER_COLUMN_BONUS = 6
        private const val NEAR_CENTER_BONUS = 3
        private const val FOUR_WINDOW_SCORE = 10_000
        private const val AI_OPEN_THREE_SCORE = 60
        private const val AI_OPEN_TWO_SCORE = 12
        private const val OPPONENT_OPEN_THREE_PENALTY = 85
        private const val OPPONENT_OPEN_TWO_PENALTY = 14

        // Center-out ordering maximizes alpha-beta cutoffs.
        private val COLUMN_ORDER = intArrayOf(3, 2, 4, 1, 5, 0, 6)
    }
}

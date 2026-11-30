package br.edu.ifpb.lig4.domain.board

import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.Position

class Board private constructor(
    private val columns: List<Column>,
    moveCount: Int
) {
    constructor() : this(List(COLS) { Column(ROWS) }, 0)

    var moveCount: Int = moveCount
        private set

    fun isFull(): Boolean = moveCount >= TOTAL_CELLS

    fun canDrop(col: Int): Boolean = col in 0 until COLS && !columns[col].isFull()

    fun lowestAvailableRow(col: Int): Int? {
        if (col !in 0 until COLS) return null
        return columns[col].lowestEmptyRow()
    }

    fun validColumns(): List<Int> = (0 until COLS).filter { canDrop(it) }

    fun discAt(row: Int, col: Int): Disc? {
        if (col !in 0 until COLS) return null
        return columns[col].discAt(row)
    }

    fun discAt(position: Position): Disc? = discAt(position.row, position.col)

    fun dropDisc(col: Int, disc: Disc): Position {
        require(col in 0 until COLS) { "Coluna inválida: $col." }
        val row = columns[col].drop(disc)
        moveCount++
        return Position(row, col)
    }

    fun snapshot(): Board = Board(columns.map { it.copy() }, moveCount)

    fun reset() {
        columns.forEach { it.clear() }
        moveCount = 0
    }

    companion object {
        const val ROWS = 6
        const val COLS = 7
        const val TOTAL_CELLS = ROWS * COLS
    }
}

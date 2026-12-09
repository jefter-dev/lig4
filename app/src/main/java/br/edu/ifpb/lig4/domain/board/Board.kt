package br.edu.ifpb.lig4.domain.board

import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.Position

class Board private constructor(
    private val columns: List<Column>,
    moveCount: Int
) : BoardView {
    constructor() : this(List(COLS) { Column(ROWS) }, 0)

    override var moveCount: Int = moveCount
        private set

    override fun isFull(): Boolean = moveCount >= TOTAL_CELLS

    override fun canDrop(col: Int): Boolean = col in 0 until COLS && !columns[col].isFull()

    override fun lowestAvailableRow(col: Int): Int? {
        if (col !in 0 until COLS) return null
        return columns[col].lowestEmptyRow()
    }

    override fun validColumns(): List<Int> = (0 until COLS).filter { canDrop(it) }

    override fun discAt(row: Int, col: Int): Disc? {
        if (col !in 0 until COLS) return null
        return columns[col].discAt(row)
    }

    override fun discAt(position: Position): Disc? = discAt(position.row, position.col)

    fun dropDisc(col: Int, disc: Disc): Position {
        require(col in 0 until COLS) { "Invalid column: $col." }
        val row = columns[col].drop(disc)
        moveCount++
        return Position(row, col)
    }

    override fun snapshot(): Board = Board(columns.map { it.copy() }, moveCount)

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

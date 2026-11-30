package br.edu.ifpb.lig4.domain.board

import br.edu.ifpb.lig4.domain.model.Disc

class Column private constructor(
    private val capacity: Int,
    private val slots: Array<Disc?>
) {
    constructor(capacity: Int = Board.ROWS) : this(capacity, arrayOfNulls(capacity))

    fun isFull(): Boolean = slots[0] != null

    fun lowestEmptyRow(): Int? {
        for (row in (capacity - 1) downTo 0) {
            if (slots[row] == null) return row
        }
        return null
    }

    fun discAt(row: Int): Disc? {
        if (row !in 0 until capacity) return null
        return slots[row]
    }

    fun drop(disc: Disc): Int {
        val targetRow = lowestEmptyRow()
            ?: throw IllegalArgumentException("Não é possível inserir ficha em uma coluna cheia.")
        slots[targetRow] = disc
        return targetRow
    }

    fun copy(): Column = Column(capacity, slots.copyOf())

    fun clear() {
        slots.fill(null)
    }
}

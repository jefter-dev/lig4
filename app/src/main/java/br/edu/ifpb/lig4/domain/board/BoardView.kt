package br.edu.ifpb.lig4.domain.board

import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.Position

interface BoardView {
    val moveCount: Int

    fun isFull(): Boolean

    fun canDrop(col: Int): Boolean

    fun lowestAvailableRow(col: Int): Int?

    fun validColumns(): List<Int>

    fun discAt(row: Int, col: Int): Disc?

    fun discAt(position: Position): Disc?

    fun snapshot(): Board
}

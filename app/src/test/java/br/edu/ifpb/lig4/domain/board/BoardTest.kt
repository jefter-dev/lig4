package br.edu.ifpb.lig4.domain.board

import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTest {

    @Test
    fun `new board has 7 columns, 6 rows, and no moves`() {
        val board = Board()

        assertEquals(6, Board.ROWS)
        assertEquals(7, Board.COLS)
        assertEquals(42, Board.TOTAL_CELLS)
        assertEquals(0, board.moveCount)
        assertEquals((0..6).toList(), board.validColumns())
        assertFalse(board.isFull())
    }

    @Test
    fun `stacks discs from bottom to top in edge columns 0 and 6`() {
        val board = Board()

        for (col in listOf(0, 6)) {
            for (expectedRow in 5 downTo 0) {
                assertEquals(Position(expectedRow, col), board.dropDisc(col, Disc(DiscColor.RED)))
            }
            assertFalse(board.canDrop(col))
            assertNull(board.lowestAvailableRow(col))
        }
        assertEquals(12, board.moveCount)
    }

    @Test
    fun `rejects full and out-of-range columns`() {
        val board = Board()
        repeat(Board.ROWS) { board.dropDisc(3, Disc(DiscColor.RED)) }

        assertThrows(IllegalArgumentException::class.java) { board.dropDisc(3, Disc(DiscColor.BLUE)) }
        assertThrows(IllegalArgumentException::class.java) { board.dropDisc(7, Disc(DiscColor.BLUE)) }
        assertThrows(IllegalArgumentException::class.java) { board.dropDisc(-1, Disc(DiscColor.BLUE)) }
        assertFalse(board.canDrop(7))
        assertNull(board.discAt(0, 7))
        assertEquals(Board.ROWS, board.moveCount)
    }

    @Test
    fun `snapshot isolates subsequent mutations`() {
        val original = Board()
        original.dropDisc(col = 2, disc = Disc(DiscColor.RED))

        val copy = original.snapshot()
        original.dropDisc(col = 2, disc = Disc(DiscColor.BLUE))

        assertEquals(2, original.moveCount)
        assertEquals(1, copy.moveCount)
        assertNull(copy.discAt(row = 4, col = 2))
    }

    @Test
    fun `reports full after 42 moves and reset empties it`() {
        val board = Board()
        for (col in 0 until Board.COLS) {
            repeat(Board.ROWS) { board.dropDisc(col, Disc(DiscColor.BLUE)) }
        }
        assertTrue(board.isFull())
        assertTrue(board.validColumns().isEmpty())

        board.reset()
        assertEquals(0, board.moveCount)
        assertNull(board.discAt(5, 0))
        assertEquals(7, board.validColumns().size)
    }
}

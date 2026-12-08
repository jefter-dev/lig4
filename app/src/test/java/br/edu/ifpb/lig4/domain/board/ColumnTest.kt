package br.edu.ifpb.lig4.domain.board

import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.DiscColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ColumnTest {

    @Test
    fun `drops discs from row 5 up to row 0 until full`() {
        val column = Column()

        for (expectedRow in 5 downTo 0) {
            assertFalse(column.isFull())
            assertEquals(expectedRow, column.lowestEmptyRow())
            assertEquals(expectedRow, column.drop(Disc(DiscColor.RED)))
        }

        assertTrue(column.isFull())
        assertNull(column.lowestEmptyRow())
    }

    @Test
    fun `rejects a drop into a full column`() {
        val column = Column()
        repeat(Board.ROWS) { column.drop(Disc(DiscColor.BLUE)) }

        assertThrows(IllegalArgumentException::class.java) { column.drop(Disc(DiscColor.RED)) }
    }

    @Test
    fun `returns null for rows outside 0 to 5`() {
        val column = Column()
        column.drop(Disc(DiscColor.RED))

        assertEquals(DiscColor.RED, column.discAt(5)?.color)
        assertNull(column.discAt(-1))
        assertNull(column.discAt(6))
    }

    @Test
    fun `copy is isolated and clear empties every slot`() {
        val original = Column()
        original.drop(Disc(DiscColor.RED))

        val copy = original.copy()
        original.drop(Disc(DiscColor.BLUE))
        assertNull(copy.discAt(4))

        original.clear()
        assertEquals(5, original.lowestEmptyRow())
        assertEquals(DiscColor.RED, copy.discAt(5)?.color)
    }
}

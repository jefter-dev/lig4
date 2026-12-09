package br.edu.ifpb.lig4.domain.player

import br.edu.ifpb.lig4.domain.ai.MoveStrategy
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.DiscColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerTest {

    @Test
    fun `players have fixed colors and start with 21 discs`() {
        val human = HumanPlayer()
        val cpu = CpuPlayer(strategy = MoveStrategy { _, _ -> 0 })

        assertEquals(DiscColor.RED, human.color)
        assertEquals(DiscColor.BLUE, cpu.color)
        assertEquals("Human", human.name)
        assertEquals("CPU", cpu.name)
        assertEquals(21, human.remainingDiscs)
        assertEquals(21, cpu.remainingDiscs)
    }

    @Test
    fun `consuming every disc empties the stock and further consumption fails`() {
        val human = HumanPlayer()

        repeat(21) { assertEquals(Disc(DiscColor.RED), human.consumeDisc()) }

        assertFalse(human.hasDiscs())
        assertEquals(0, human.remainingDiscs)
        assertThrows(IllegalStateException::class.java) { human.consumeDisc() }

        human.resetDiscs()
        assertTrue(human.hasDiscs())
        assertEquals(21, human.remainingDiscs)
    }

    @Test
    fun `cpu player asks its strategy using an isolated board snapshot`() {
        val board = Board()
        var received: Any? = null
        val cpu = CpuPlayer(strategy = MoveStrategy { snapshot, color ->
            received = snapshot
            assertEquals(DiscColor.BLUE, color)
            (snapshot as Board).dropDisc(0, Disc(DiscColor.BLUE))
            4
        })

        assertEquals(4, cpu.chooseColumn(board))
        assertNotSame(board, received)
        assertEquals(0, board.moveCount)
    }
}

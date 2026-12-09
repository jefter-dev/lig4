package br.edu.ifpb.lig4.domain.match

import br.edu.ifpb.lig4.domain.ai.MoveStrategy
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.Position
import br.edu.ifpb.lig4.domain.player.CpuPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchTest {

    private fun matchWithCpuColumns(vararg columns: Int): Match {
        val script = ArrayDeque(columns.toList())
        return Match(cpuPlayer = CpuPlayer(strategy = MoveStrategy { _, _ -> script.removeFirst() }))
    }

    @Test
    fun `starts empty with 21 discs per player and red to move`() {
        val match = matchWithCpuColumns()

        assertEquals(0, match.board.moveCount)
        assertEquals(21, match.humanRemainingDiscs)
        assertEquals(21, match.cpuRemainingDiscs)
        assertEquals(MatchState.InProgress(DiscColor.RED), match.state)
    }

    @Test
    fun `enforces turn order, detects a full 42-move draw, and resets cleanly`() {
        val match = matchWithCpuColumns(
            1, 1, 1, 6, 6, 6, 0, 0, 0,
            3, 3, 3, 2, 2, 2,
            5, 5, 5, 4, 4, 4
        )
        val humanColumns = listOf(
            6, 6, 6, 0, 0, 0, 1, 1, 1,
            2, 2, 2, 3, 3, 3,
            4, 4, 4, 5, 5, 5
        )

        // Out-of-turn CPU attempt before the human plays must be ignored.
        assertEquals(MatchState.InProgress(DiscColor.RED), match.playCpuTurn())
        assertEquals(0, match.board.moveCount)

        for (i in humanColumns.indices) {
            assertTrue(match.playHumanTurn(humanColumns[i]) is MatchState.InProgress)
            val afterCpu = match.playCpuTurn()
            if (i < humanColumns.lastIndex) {
                assertEquals(MatchState.InProgress(DiscColor.RED), afterCpu)
            } else {
                assertEquals(MatchState.Draw, afterCpu)
            }
        }

        assertEquals(42, match.board.moveCount)
        assertEquals(0, match.humanRemainingDiscs)
        assertEquals(0, match.cpuRemainingDiscs)

        match.reset()
        assertEquals(0, match.board.moveCount)
        assertEquals(21, match.humanRemainingDiscs)
        assertEquals(21, match.cpuRemainingDiscs)
        assertNull(match.lastMove)
        assertEquals(MatchState.InProgress(DiscColor.RED), match.state)
    }

    @Test
    fun `ignores every move after the match is finished`() {
        val match = matchWithCpuColumns(6, 6, 6)
        listOf(0, 1, 2).forEach { col ->
            match.playHumanTurn(col)
            match.playCpuTurn()
        }

        val won = match.playHumanTurn(3)
        assertTrue(won is MatchState.Won)
        assertEquals(DiscColor.RED, (won as MatchState.Won).winner)

        assertEquals(won, match.playHumanTurn(4))
        assertEquals(won, match.playCpuTurn())
        assertEquals(7, match.board.moveCount)
        assertEquals(17, match.humanRemainingDiscs)
    }

    @Test
    fun `cpu applies a precomputed column and falls back when it is full`() {
        val match = matchWithCpuColumns()

        match.playHumanTurn(0)
        match.playCpuTurn(precomputedColumn = 5)
        assertEquals(Position(5, 5), match.lastMove)
        assertEquals(DiscColor.BLUE, match.board.discAt(5, 5)?.color)

        // Alternate colors in column 3 until it is full, without forming a vertical line.
        repeat(3) {
            match.playHumanTurn(3)
            match.playCpuTurn(precomputedColumn = 3)
        }
        assertTrue(!match.board.canDrop(3))

        match.playHumanTurn(6)
        match.playCpuTurn(precomputedColumn = 3)
        assertEquals(Position(4, 0), match.lastMove)
    }
}

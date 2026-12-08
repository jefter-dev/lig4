package br.edu.ifpb.lig4.domain.ai

import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.match.Match
import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.player.CpuPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MinimaxStrategyTest {

    private val strategy = MinimaxStrategy(maxDepth = 6)

    @Test
    fun `selects immediate horizontal, vertical, and diagonal winning moves`() {
        val horizontal = Board().apply {
            dropDisc(0, Disc(DiscColor.BLUE))
            dropDisc(1, Disc(DiscColor.BLUE))
            dropDisc(2, Disc(DiscColor.BLUE))
        }
        assertEquals(3, strategy.selectColumn(horizontal, DiscColor.BLUE))

        val vertical = Board().apply {
            repeat(3) { dropDisc(5, Disc(DiscColor.BLUE)) }
        }
        assertEquals(5, strategy.selectColumn(vertical, DiscColor.BLUE))

        val diagonal = Board().apply {
            dropDisc(0, Disc(DiscColor.BLUE))
            dropDisc(1, Disc(DiscColor.RED))
            dropDisc(1, Disc(DiscColor.BLUE))
            repeat(2) { dropDisc(2, Disc(DiscColor.RED)) }
            dropDisc(2, Disc(DiscColor.BLUE))
            repeat(3) { dropDisc(3, Disc(DiscColor.RED)) }
        }
        assertEquals(3, strategy.selectColumn(diagonal, DiscColor.BLUE))
    }

    @Test
    fun `blocks immediate human horizontal and vertical threats`() {
        val verticalThreat = Board().apply {
            repeat(3) { dropDisc(4, Disc(DiscColor.RED)) }
        }
        assertEquals(4, strategy.selectColumn(verticalThreat, DiscColor.BLUE))

        val horizontalThreat = Board().apply {
            dropDisc(1, Disc(DiscColor.RED))
            dropDisc(2, Disc(DiscColor.RED))
            dropDisc(3, Disc(DiscColor.RED))
        }
        assertTrue(strategy.selectColumn(horizontalThreat, DiscColor.BLUE) in setOf(0, 4))
    }

    @Test
    fun `selects every move in under 100 ms across full matches`() {
        val rng = Random(11)
        var slowestMoveMs = 0L
        val match = Match(cpuPlayer = CpuPlayer(strategy = MoveStrategy { board, color ->
            val start = System.nanoTime()
            strategy.selectColumn(board, color).also {
                slowestMoveMs = maxOf(slowestMoveMs, (System.nanoTime() - start) / 1_000_000)
            }
        }))

        repeat(5) {
            while (match.state is MatchState.InProgress) {
                match.playHumanTurn(match.board.validColumns().random(rng))
                match.playCpuTurn()
            }
            match.reset()
        }

        assertTrue("slowest CPU move took ${slowestMoveMs}ms", slowestMoveMs < 100)
    }

    @Test
    fun `prefers center column on opening board`() {
        val emptyBoard = Board()
        assertEquals(3, strategy.selectColumn(emptyBoard, DiscColor.BLUE))
    }

    @Test
    fun `never selects full columns and integrates with CpuPlayer inside Match`() {
        val nearlyFull = Board()
        for (col in listOf(0, 1, 2, 3, 4, 5)) {
            repeat(Board.ROWS) { idx ->
                val color = if (idx % 2 == 0) DiscColor.RED else DiscColor.BLUE
                nearlyFull.dropDisc(col, Disc(color))
            }
        }
        assertEquals(6, strategy.selectColumn(nearlyFull, DiscColor.BLUE))

        val match = Match(cpuPlayer = CpuPlayer(strategy = strategy))
        match.playHumanTurn(3)
        val stateAfterCpu = match.playCpuTurn()

        assertEquals(MatchState.InProgress(DiscColor.RED), stateAfterCpu)
        assertEquals(2, match.board.moveCount)
        assertEquals(20, match.cpuPlayer.remainingDiscs)
    }
}

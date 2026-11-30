package br.edu.ifpb.lig4.domain

import br.edu.ifpb.lig4.domain.ai.MoveStrategy
import br.edu.ifpb.lig4.domain.board.AlignmentDetector
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.match.Match
import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.Position
import br.edu.ifpb.lig4.domain.model.ScoreBoard
import br.edu.ifpb.lig4.domain.player.CpuPlayer
import br.edu.ifpb.lig4.domain.player.HumanPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainEngineTest {

    @Test
    fun `initial match has empty 7x6 board, 21 discs per player, and starts with red`() {
        val match = Match(cpuPlayer = CpuPlayer(strategy = MoveStrategy { _, _ -> 0 }))

        assertEquals(6, Board.ROWS)
        assertEquals(7, Board.COLS)
        assertEquals(42, Board.TOTAL_CELLS)
        assertEquals(0, match.board.moveCount)
        assertEquals(21, match.humanPlayer.remainingDiscs)
        assertEquals(21, match.cpuPlayer.remainingDiscs)
        assertEquals(MatchState.InProgress(DiscColor.RED), match.state)
    }

    @Test
    fun `board stacks discs from bottom to top and rejects full or invalid columns`() {
        val board = Board()

        for (expectedRow in 5 downTo 0) {
            val pos = board.dropDisc(col = 3, disc = Disc(DiscColor.RED))
            assertEquals(Position(expectedRow, 3), pos)
        }

        assertFalse(board.canDrop(3))
        assertNull(board.lowestAvailableRow(3))

        var fullColumnRejected = false
        try {
            board.dropDisc(col = 3, disc = Disc(DiscColor.BLUE))
        } catch (_: IllegalArgumentException) {
            fullColumnRejected = true
        }
        assertTrue(fullColumnRejected)

        var outOfBoundsRejected = false
        try {
            board.dropDisc(col = 7, disc = Disc(DiscColor.RED))
        } catch (_: IllegalArgumentException) {
            outOfBoundsRejected = true
        }
        assertTrue(outOfBoundsRejected)
    }

    @Test
    fun `board snapshot isolates subsequent mutations`() {
        val original = Board()
        original.dropDisc(col = 2, disc = Disc(DiscColor.RED))

        val copy = original.snapshot()
        original.dropDisc(col = 2, disc = Disc(DiscColor.BLUE))

        assertEquals(2, original.moveCount)
        assertEquals(1, copy.moveCount)
        assertNull(copy.discAt(row = 4, col = 2))
    }

    @Test
    fun `detector identifies horizontal, vertical, and both diagonal wins`() {
        val detector = AlignmentDetector()

        // Horizontal win on row 5, cols 0..3
        val horizontalBoard = Board()
        horizontalBoard.dropDisc(0, Disc(DiscColor.RED))
        horizontalBoard.dropDisc(1, Disc(DiscColor.RED))
        horizontalBoard.dropDisc(2, Disc(DiscColor.RED))
        val hLast = horizontalBoard.dropDisc(3, Disc(DiscColor.RED))
        val hLine = detector.findWinningLine(horizontalBoard, hLast)
        assertEquals(
            listOf(Position(5, 0), Position(5, 1), Position(5, 2), Position(5, 3)),
            hLine
        )

        // Vertical win on col 4, rows 5..2
        val verticalBoard = Board()
        repeat(3) { verticalBoard.dropDisc(4, Disc(DiscColor.BLUE)) }
        val vLast = verticalBoard.dropDisc(4, Disc(DiscColor.BLUE))
        val vLine = detector.findWinningLine(verticalBoard, vLast)
        assertEquals(4, vLine?.size)

        // Secondary diagonal (/) win: (5,0), (4,1), (3,2), (2,3)
        val ascBoard = Board()
        ascBoard.dropDisc(0, Disc(DiscColor.RED))
        ascBoard.dropDisc(1, Disc(DiscColor.BLUE))
        ascBoard.dropDisc(1, Disc(DiscColor.RED))
        repeat(2) { ascBoard.dropDisc(2, Disc(DiscColor.BLUE)) }
        ascBoard.dropDisc(2, Disc(DiscColor.RED))
        repeat(3) { ascBoard.dropDisc(3, Disc(DiscColor.BLUE)) }
        val ascLast = ascBoard.dropDisc(3, Disc(DiscColor.RED))
        assertEquals(4, detector.findWinningLine(ascBoard, ascLast)?.size)

        // Main diagonal (\) win: (2,0), (3,1), (4,2), (5,3)
        val descBoard = Board()
        repeat(3) { descBoard.dropDisc(0, Disc(DiscColor.RED)) }
        descBoard.dropDisc(0, Disc(DiscColor.BLUE))
        repeat(2) { descBoard.dropDisc(1, Disc(DiscColor.RED)) }
        descBoard.dropDisc(1, Disc(DiscColor.BLUE))
        descBoard.dropDisc(2, Disc(DiscColor.RED))
        descBoard.dropDisc(2, Disc(DiscColor.BLUE))
        val descLast = descBoard.dropDisc(3, Disc(DiscColor.BLUE))
        assertEquals(4, detector.findWinningLine(descBoard, descLast)?.size)
    }

    @Test
    fun `detector returns all aligned positions when connecting 5 discs`() {
        val board = Board()
        val detector = AlignmentDetector()

        board.dropDisc(1, Disc(DiscColor.RED))
        board.dropDisc(2, Disc(DiscColor.RED))
        board.dropDisc(4, Disc(DiscColor.RED))
        board.dropDisc(5, Disc(DiscColor.RED))
        val bridgeMove = board.dropDisc(3, Disc(DiscColor.RED))

        val line = detector.findWinningLine(board, bridgeMove)
        assertEquals(5, line?.size)
    }

    @Test
    fun `match enforces turn order, detects full 42-move draw, and resets cleanly`() {
        val scriptedCpuColumns = ArrayDeque(
            listOf(
                1, 1, 1, 6, 6, 6, 0, 0, 0,
                3, 3, 3, 2, 2, 2,
                5, 5, 5, 4, 4, 4
            )
        )
        val scriptedHumanColumns = listOf(
            6, 6, 6, 0, 0, 0, 1, 1, 1,
            2, 2, 2, 3, 3, 3,
            4, 4, 4, 5, 5, 5
        )

        val match = Match(
            cpuPlayer = CpuPlayer(strategy = MoveStrategy { _, _ -> scriptedCpuColumns.removeFirst() })
        )

        // Out-of-turn CPU attempt before human plays must be ignored
        assertEquals(MatchState.InProgress(DiscColor.RED), match.playCpuTurn())
        assertEquals(0, match.board.moveCount)

        for (i in scriptedHumanColumns.indices) {
            val afterHuman = match.playHumanTurn(scriptedHumanColumns[i])
            assertTrue(afterHuman is MatchState.InProgress)
            val afterCpu = match.playCpuTurn()
            if (i < scriptedHumanColumns.lastIndex) {
                assertEquals(MatchState.InProgress(DiscColor.RED), afterCpu)
            } else {
                assertEquals(MatchState.Draw, afterCpu)
            }
        }

        assertEquals(42, match.board.moveCount)
        assertEquals(0, match.humanPlayer.remainingDiscs)
        assertEquals(0, match.cpuPlayer.remainingDiscs)

        match.reset()
        assertEquals(0, match.board.moveCount)
        assertEquals(21, match.humanPlayer.remainingDiscs)
        assertEquals(21, match.cpuPlayer.remainingDiscs)
        assertNull(match.lastMove)
        assertEquals(MatchState.InProgress(DiscColor.RED), match.state)
    }

    @Test
    fun `scoreboard records wins and draws immutably`() {
        val initial = ScoreBoard()
        val updated = initial
            .recordWin(DiscColor.RED)
            .recordWin(DiscColor.RED)
            .recordWin(DiscColor.BLUE)
            .recordDraw()

        assertEquals(ScoreBoard(0, 0, 0), initial)
        assertEquals(ScoreBoard(humanWins = 2, cpuWins = 1, draws = 1), updated)
    }
}

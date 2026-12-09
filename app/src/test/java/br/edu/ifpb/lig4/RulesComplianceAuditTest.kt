package br.edu.ifpb.lig4

import br.edu.ifpb.lig4.data.repository.ScoreRepository
import br.edu.ifpb.lig4.domain.ai.MinimaxStrategy
import br.edu.ifpb.lig4.domain.ai.MoveStrategy
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.board.BoardView
import br.edu.ifpb.lig4.domain.match.Match
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.ScoreBoard
import br.edu.ifpb.lig4.domain.player.CpuPlayer
import br.edu.ifpb.lig4.ui.state.MatchViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RulesComplianceAuditTest {

    private data class Outcome(var humanWins: Int = 0, var cpuWins: Int = 0, var draws: Int = 0, var winsOnLastCell: Int = 0)

    // Independent referee: brute-force scan of all 4-cell windows, sharing no code with AlignmentDetector.
    private fun refereeHasFour(board: BoardView, color: DiscColor): Boolean {
        val dirs = listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)
        for (r in 0 until Board.ROWS) for (c in 0 until Board.COLS) for ((dr, dc) in dirs) {
            if ((0 until 4).all { k -> board.discAt(r + dr * k, c + dc * k)?.color == color }) return true
        }
        return false
    }

    private fun discsInColumn(board: BoardView, col: Int): Int =
        (0 until Board.ROWS).count { board.discAt(it, col) != null }

    private fun playAuditedGame(match: Match, rng: Random, outcome: Outcome) {
        var expectedTurn = DiscColor.RED
        var humanMoves = 0
        var cpuMoves = 0

        while (match.state is MatchState.InProgress) {
            assertEquals(MatchState.InProgress(expectedTurn), match.state)
            val before = match.board.snapshot()

            val result = if (expectedTurn == DiscColor.RED) {
                val col = before.validColumns().random(rng)
                match.playHumanTurn(col).also { humanMoves++ }
            } else {
                match.playCpuTurn().also { cpuMoves++ }
            }

            val placed = match.lastMove!!
            assertEquals(before.moveCount + 1, match.board.moveCount)
            assertEquals(expectedTurn, match.board.discAt(placed)?.color)
            assertEquals("gravity", Board.ROWS - 1 - discsInColumn(before, placed.col), placed.row)
            assertEquals(Board.ROWS - 1 - discsInColumn(match.board, placed.col) + 1, placed.row)
            assertEquals(21 - humanMoves, match.humanRemainingDiscs)
            assertEquals(21 - cpuMoves, match.cpuRemainingDiscs)

            when {
                refereeHasFour(match.board, expectedTurn) -> {
                    assertTrue("expected Won but was $result", result is MatchState.Won)
                    result as MatchState.Won
                    assertEquals(expectedTurn, result.winner)
                    assertTrue(result.winningCells.size >= 4)
                    assertTrue(placed in result.winningCells)
                    assertTrue(result.winningCells.all { match.board.discAt(it)?.color == expectedTurn })
                    if (expectedTurn == DiscColor.RED) outcome.humanWins++ else outcome.cpuWins++
                    if (match.board.moveCount == Board.TOTAL_CELLS) outcome.winsOnLastCell++
                }
                match.board.moveCount == Board.TOTAL_CELLS -> {
                    assertEquals(MatchState.Draw, result)
                    outcome.draws++
                }
                else -> assertEquals(MatchState.InProgress(expectedTurn.opponent()), result)
            }
            assertTrue(!refereeHasFour(match.board, expectedTurn.opponent()))
            expectedTurn = expectedTurn.opponent()
        }

        val finalState = match.state
        val finalMoves = match.board.moveCount
        match.board.validColumns().forEach { assertEquals(finalState, match.playHumanTurn(it)) }
        assertEquals(finalState, match.playCpuTurn())
        assertEquals(finalMoves, match.board.moveCount)
    }

    @Test
    fun `random games obey gravity, alternation, disc budget, and terminal rules`() {
        val rng = Random(42)
        val outcome = Outcome()
        val match = Match(cpuPlayer = CpuPlayer(MoveStrategy { b, _ -> b.validColumns().random(rng) }))

        repeat(50_000) {
            playAuditedGame(match, rng, outcome)
            match.reset()
            assertEquals(MatchState.InProgress(DiscColor.RED), match.state)
        }

        println("AUDIT random-vs-random: $outcome")
        assertTrue(outcome.draws > 0)
        assertTrue(outcome.winsOnLastCell > 0)
    }

    @Test
    fun `minimax cpu always plays legal moves and is hard to beat`() {
        val rng = Random(7)
        val outcome = Outcome()
        var slowestMoveMs = 0L
        val minimax = MinimaxStrategy()
        val match = Match(cpuPlayer = CpuPlayer(MoveStrategy { b, color ->
            val start = System.nanoTime()
            minimax.selectColumn(b, color).also {
                slowestMoveMs = maxOf(slowestMoveMs, (System.nanoTime() - start) / 1_000_000)
                assertTrue(b.canDrop(it))
            }
        }))

        repeat(30) {
            playAuditedGame(match, rng, outcome)
            match.reset()
        }

        println("AUDIT random-human-vs-minimax: $outcome, slowest CPU move ${slowestMoveMs}ms")
        assertEquals(30, outcome.cpuWins)
    }

    @Test
    fun `view model keeps an exact, persisted scoreboard across many matches`() {
        val stored = object : ScoreRepository {
            var value = ScoreBoard()
            override fun load() = value
            override fun save(scoreBoard: ScoreBoard) { value = scoreBoard }
            override fun clear() { value = ScoreBoard() }
        }
        val rng = Random(3)
        val vm = MatchViewModel(
            scoreRepository = stored,
            moveStrategy = MoveStrategy { b, _ -> b.validColumns().random(rng) },
            aiDispatcher = Dispatchers.Unconfined,
            cpuVisualDelayMs = 0L,
            customScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        )
        val expected = Outcome()

        repeat(2_000) {
            while (vm.uiState.value.matchState is MatchState.InProgress) {
                vm.onSelectColumn(vm.uiState.value.boardSnapshot.validColumns().random(rng))
            }
            val state = vm.uiState.value
            when (val result = state.matchState) {
                is MatchState.Won -> if (result.winner == DiscColor.RED) expected.humanWins++ else expected.cpuWins++
                MatchState.Draw -> expected.draws++
                is MatchState.InProgress -> error("unreachable")
            }
            assertTrue(state.showEndDialog)
            val score = ScoreBoard(expected.humanWins, expected.cpuWins, expected.draws)
            assertEquals(score, state.scoreBoard)
            assertEquals(score, stored.value)
            vm.startNewMatch()
        }

        println("AUDIT view-model scoreboard: ${vm.uiState.value.scoreBoard}")
    }
}

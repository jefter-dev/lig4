package br.edu.ifpb.lig4.ui.state

import br.edu.ifpb.lig4.data.repository.ScoreRepository
import br.edu.ifpb.lig4.domain.ai.MoveStrategy
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.ScoreBoard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchViewModelTest {

    private class FakeScoreRepository(
        initial: ScoreBoard = ScoreBoard()
    ) : ScoreRepository {
        var stored: ScoreBoard = initial
            private set

        override fun load(): ScoreBoard = stored

        override fun save(scoreBoard: ScoreBoard) {
            stored = scoreBoard
        }

        override fun clear() {
            stored = ScoreBoard()
        }
    }

    private fun createViewModel(
        repo: ScoreRepository = FakeScoreRepository(),
        strategy: MoveStrategy = MoveStrategy { _, _ -> 6 }
    ): MatchViewModel {
        return MatchViewModel(
            scoreRepository = repo,
            moveStrategy = strategy,
            aiDispatcher = Dispatchers.Unconfined,
            cpuVisualDelayMs = 0L,
            customScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        )
    }

    @Test
    fun `initial state loads persisted score and starts on human red turn`() {
        val repo = FakeScoreRepository(ScoreBoard(humanWins = 3, cpuWins = 2, draws = 1))
        val vm = createViewModel(repo = repo)

        val state = vm.uiState.value
        assertEquals(MatchState.InProgress(DiscColor.RED), state.matchState)
        assertEquals(21, state.humanRemainingDiscs)
        assertEquals(21, state.cpuRemainingDiscs)
        assertEquals(ScoreBoard(3, 2, 1), state.scoreBoard)
        assertTrue(state.canHumanInteract)
    }

    @Test
    fun `valid human move triggers cpu response and updates remaining discs`() {
        val vm = createViewModel(strategy = MoveStrategy { _, _ -> 4 })

        vm.onSelectColumn(2)

        val state = vm.uiState.value
        assertEquals(MatchState.InProgress(DiscColor.RED), state.matchState)
        assertEquals(2, state.boardSnapshot.moveCount)
        assertEquals(20, state.humanRemainingDiscs)
        assertEquals(20, state.cpuRemainingDiscs)
        assertEquals(DiscColor.RED, state.boardSnapshot.discAt(5, 2)?.color)
        assertEquals(DiscColor.BLUE, state.boardSnapshot.discAt(5, 4)?.color)
        assertFalse(state.isCpuThinking)
    }

    @Test
    fun `winning match persists score, opens dialog, and resets match while preserving score`() {
        val repo = FakeScoreRepository()
        val vm = createViewModel(
            repo = repo,
            strategy = MoveStrategy { _, _ -> 6 }
        )

        vm.onSelectColumn(0)
        vm.onSelectColumn(1)
        vm.onSelectColumn(2)
        vm.onSelectColumn(3)

        val wonState = vm.uiState.value
        assertTrue(wonState.matchState is MatchState.Won)
        assertEquals(DiscColor.RED, (wonState.matchState as MatchState.Won).winner)
        assertEquals(ScoreBoard(humanWins = 1, cpuWins = 0, draws = 0), wonState.scoreBoard)
        assertEquals(ScoreBoard(humanWins = 1, cpuWins = 0, draws = 0), repo.stored)
        assertTrue(wonState.showEndDialog)

        vm.dismissEndDialog()
        assertFalse(vm.uiState.value.showEndDialog)

        vm.startNewMatch()
        val restarted = vm.uiState.value
        assertEquals(0, restarted.boardSnapshot.moveCount)
        assertEquals(21, restarted.humanRemainingDiscs)
        assertEquals(21, restarted.cpuRemainingDiscs)
        assertNull(restarted.lastMove)
        assertEquals(ScoreBoard(humanWins = 1, cpuWins = 0, draws = 0), restarted.scoreBoard)

        vm.resetScoreBoard()
        assertEquals(ScoreBoard(), vm.uiState.value.scoreBoard)
        assertEquals(ScoreBoard(), repo.stored)
    }

    @Test
    fun `cancelling reset dialog keeps persisted score intact`() {
        val repo = FakeScoreRepository(ScoreBoard(humanWins = 2, cpuWins = 1, draws = 1))
        val vm = createViewModel(repo = repo)

        vm.requestResetScore()
        assertTrue(vm.uiState.value.showResetDialog)

        vm.dismissResetDialog()
        val state = vm.uiState.value
        assertFalse(state.showResetDialog)
        assertEquals(ScoreBoard(2, 1, 1), state.scoreBoard)
        assertEquals(ScoreBoard(2, 1, 1), repo.stored)
    }

    @Test
    fun `confirming reset dialog clears score and closes dialog`() {
        val repo = FakeScoreRepository(ScoreBoard(humanWins = 2, cpuWins = 1, draws = 1))
        val vm = createViewModel(repo = repo)

        vm.requestResetScore()
        vm.resetScoreBoard()

        val state = vm.uiState.value
        assertFalse(state.showResetDialog)
        assertEquals(ScoreBoard(), state.scoreBoard)
        assertEquals(ScoreBoard(), repo.stored)
    }

    @Test
    fun `new match closes end dialog and preserves score`() {
        val vm = createViewModel(strategy = MoveStrategy { _, _ -> 6 })

        repeat(4) { col -> vm.onSelectColumn(col) }
        assertTrue(vm.uiState.value.showEndDialog)

        vm.startNewMatch()
        val state = vm.uiState.value
        assertFalse(state.showEndDialog)
        assertEquals(MatchState.InProgress(DiscColor.RED), state.matchState)
        assertEquals(ScoreBoard(humanWins = 1), state.scoreBoard)
        assertTrue(state.canHumanInteract)
    }
}

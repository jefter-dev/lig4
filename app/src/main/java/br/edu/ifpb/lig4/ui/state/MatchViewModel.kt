package br.edu.ifpb.lig4.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifpb.lig4.data.repository.ScoreRepository
import br.edu.ifpb.lig4.domain.ai.MinimaxStrategy
import br.edu.ifpb.lig4.domain.ai.MoveStrategy
import br.edu.ifpb.lig4.domain.match.Match
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.ScoreBoard
import br.edu.ifpb.lig4.domain.player.CpuPlayer
import br.edu.ifpb.lig4.domain.player.HumanPlayer
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MatchViewModel(
    private val scoreRepository: ScoreRepository,
    private val moveStrategy: MoveStrategy = MinimaxStrategy(),
    private val aiDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val cpuVisualDelayMs: Long = DEFAULT_CPU_DELAY_MS,
    private val customScope: CoroutineScope? = null
) : ViewModel() {

    private var precomputedCpuColumn: Int? = null

    private val match = Match(
        humanPlayer = HumanPlayer(),
        cpuPlayer = CpuPlayer(
            strategy = MoveStrategy { board, aiColor ->
                precomputedCpuColumn ?: moveStrategy.selectColumn(board, aiColor)
            }
        )
    )

    private val activeScope: CoroutineScope
        get() = customScope ?: viewModelScope

    private val _uiState = MutableStateFlow(
        MatchUiState(
            boardSnapshot = match.board.snapshot(),
            matchState = match.state,
            scoreBoard = scoreRepository.load()
        )
    )
    val uiState: StateFlow<MatchUiState> = _uiState.asStateFlow()

    private var cpuTurnJob: Job? = null

    fun onSelectColumn(col: Int) {
        if (!_uiState.value.canHumanInteract) return
        if (!match.board.canDrop(col)) return

        val nextState = match.playHumanTurn(col)
        syncStateAfterMove(nextState)

        if (nextState == MatchState.InProgress(DiscColor.BLUE)) {
            scheduleCpuTurn()
        }
    }

    fun startNewMatch() {
        cpuTurnJob?.cancel()
        precomputedCpuColumn = null
        match.reset()
        _uiState.update { current ->
            current.copy(
                boardSnapshot = match.board.snapshot(),
                matchState = match.state,
                lastMove = null,
                moveSequence = current.moveSequence + 1L,
                humanRemainingDiscs = match.humanPlayer.remainingDiscs,
                cpuRemainingDiscs = match.cpuPlayer.remainingDiscs,
                isCpuThinking = false,
                showEndDialog = false
            )
        }
    }

    fun dismissEndDialog() {
        _uiState.update { it.copy(showEndDialog = false) }
    }

    fun requestResetScore() {
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetDialog() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun resetScoreBoard() {
        scoreRepository.clear()
        _uiState.update { it.copy(scoreBoard = ScoreBoard(), showResetDialog = false) }
    }

    private fun scheduleCpuTurn() {
        cpuTurnJob?.cancel()
        _uiState.update { it.copy(isCpuThinking = true) }
        val snapshotForAi = match.board.snapshot()

        cpuTurnJob = activeScope.launch {
            if (cpuVisualDelayMs > 0L) {
                delay(cpuVisualDelayMs)
            }

            // Compute AI decision off-thread on an isolated snapshot to prevent state races.
            val chosenCol = withContext(aiDispatcher) {
                moveStrategy.selectColumn(snapshotForAi, DiscColor.BLUE)
            }

            if (match.state == MatchState.InProgress(DiscColor.BLUE)) {
                precomputedCpuColumn = chosenCol
                val nextState = match.playCpuTurn()
                precomputedCpuColumn = null
                syncStateAfterMove(nextState)
            } else {
                _uiState.update { it.copy(isCpuThinking = false) }
            }
        }
    }

    private fun syncStateAfterMove(nextState: MatchState) {
        val updatedScore = when (nextState) {
            is MatchState.Won -> {
                val next = _uiState.value.scoreBoard.recordWin(nextState.winner)
                scoreRepository.save(next)
                next
            }
            MatchState.Draw -> {
                val next = _uiState.value.scoreBoard.recordDraw()
                scoreRepository.save(next)
                next
            }
            is MatchState.InProgress -> _uiState.value.scoreBoard
        }

        val ended = nextState !is MatchState.InProgress

        _uiState.update { current ->
            current.copy(
                boardSnapshot = match.board.snapshot(),
                matchState = nextState,
                lastMove = match.lastMove,
                moveSequence = current.moveSequence + 1L,
                humanRemainingDiscs = match.humanPlayer.remainingDiscs,
                cpuRemainingDiscs = match.cpuPlayer.remainingDiscs,
                isCpuThinking = false,
                scoreBoard = updatedScore,
                showEndDialog = ended
            )
        }
    }

    class Factory(
        private val scoreRepository: ScoreRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MatchViewModel(scoreRepository = scoreRepository) as T
        }
    }

    companion object {
        private const val DEFAULT_CPU_DELAY_MS = 420L
    }
}

package br.edu.ifpb.lig4.ui.state

import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.board.BoardView
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.Position
import br.edu.ifpb.lig4.domain.model.ScoreBoard
import br.edu.ifpb.lig4.domain.player.Player

data class MatchUiState(
    val boardSnapshot: BoardView = Board(),
    val matchState: MatchState = MatchState.InProgress(DiscColor.RED),
    val lastMove: Position? = null,
    val moveSequence: Long = 0L,
    val humanRemainingDiscs: Int = Player.INITIAL_DISCS,
    val cpuRemainingDiscs: Int = Player.INITIAL_DISCS,
    val isCpuThinking: Boolean = false,
    val scoreBoard: ScoreBoard = ScoreBoard(),
    val showEndDialog: Boolean = false,
    val showResetDialog: Boolean = false
) {
    val canHumanInteract: Boolean
        get() = !isCpuThinking &&
            matchState is MatchState.InProgress &&
            matchState.currentTurn == DiscColor.RED
}

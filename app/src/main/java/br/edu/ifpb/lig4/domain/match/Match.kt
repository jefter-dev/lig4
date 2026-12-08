package br.edu.ifpb.lig4.domain.match

import br.edu.ifpb.lig4.domain.board.AlignmentDetector
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.board.BoardView
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.Position
import br.edu.ifpb.lig4.domain.player.CpuPlayer
import br.edu.ifpb.lig4.domain.player.HumanPlayer
import br.edu.ifpb.lig4.domain.player.Player

class Match(
    private val humanPlayer: HumanPlayer = HumanPlayer(),
    private val cpuPlayer: CpuPlayer,
    private val detector: AlignmentDetector = AlignmentDetector()
) {
    private val _board = Board()
    val board: BoardView get() = _board

    val humanRemainingDiscs: Int get() = humanPlayer.remainingDiscs
    val cpuRemainingDiscs: Int get() = cpuPlayer.remainingDiscs

    var state: MatchState = MatchState.InProgress(DiscColor.RED)
        private set

    var lastMove: Position? = null
        private set

    fun playHumanTurn(col: Int): MatchState {
        if (state != MatchState.InProgress(DiscColor.RED)) return state
        if (!board.canDrop(col) || !humanPlayer.hasDiscs()) return state

        return executeTurn(humanPlayer, col)
    }

    fun playCpuTurn(precomputedColumn: Int? = null): MatchState {
        if (state != MatchState.InProgress(DiscColor.BLUE)) return state
        if (!cpuPlayer.hasDiscs() || board.isFull()) return state

        val chosenCol = precomputedColumn ?: cpuPlayer.chooseColumn(board)
        val validCol = if (board.canDrop(chosenCol)) {
            chosenCol
        } else {
            board.validColumns().firstOrNull() ?: return state
        }

        return executeTurn(cpuPlayer, validCol)
    }

    fun reset() {
        _board.reset()
        humanPlayer.resetDiscs()
        cpuPlayer.resetDiscs()
        lastMove = null
        state = MatchState.InProgress(DiscColor.RED)
    }

    private fun executeTurn(player: Player, col: Int): MatchState {
        val placedAt = _board.dropDisc(col, player.consumeDisc())
        lastMove = placedAt

        val winningLine = detector.findWinningLine(board, placedAt)
        state = when {
            winningLine != null -> MatchState.Won(winner = player.color, winningCells = winningLine)
            board.isFull() -> MatchState.Draw
            else -> MatchState.InProgress(currentTurn = player.color.opponent())
        }
        return state
    }
}

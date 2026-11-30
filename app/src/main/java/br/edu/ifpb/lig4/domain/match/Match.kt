package br.edu.ifpb.lig4.domain.match

import br.edu.ifpb.lig4.domain.board.AlignmentDetector
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.Position
import br.edu.ifpb.lig4.domain.player.CpuPlayer
import br.edu.ifpb.lig4.domain.player.HumanPlayer
import br.edu.ifpb.lig4.domain.player.Player

class Match(
    val humanPlayer: HumanPlayer = HumanPlayer(),
    val cpuPlayer: CpuPlayer,
    private val detector: AlignmentDetector = AlignmentDetector()
) {
    val board: Board = Board()

    var state: MatchState = MatchState.InProgress(DiscColor.RED)
        private set

    var lastMove: Position? = null
        private set

    fun playHumanTurn(col: Int): MatchState {
        if (state != MatchState.InProgress(DiscColor.RED)) return state
        if (!board.canDrop(col) || !humanPlayer.hasDiscs()) return state

        return executeTurn(humanPlayer, col)
    }

    fun playCpuTurn(): MatchState {
        if (state != MatchState.InProgress(DiscColor.BLUE)) return state
        if (!cpuPlayer.hasDiscs() || board.isFull()) return state

        val chosenCol = cpuPlayer.chooseColumn(board)
        val validCol = if (board.canDrop(chosenCol)) {
            chosenCol
        } else {
            board.validColumns().firstOrNull() ?: return state
        }

        return executeTurn(cpuPlayer, validCol)
    }

    fun reset() {
        board.reset()
        humanPlayer.resetDiscs()
        cpuPlayer.resetDiscs()
        lastMove = null
        state = MatchState.InProgress(DiscColor.RED)
    }

    private fun executeTurn(player: Player, col: Int): MatchState {
        val placedAt = board.dropDisc(col, player.consumeDisc())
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

package br.edu.ifpb.lig4.domain.player

import br.edu.ifpb.lig4.domain.ai.MoveStrategy
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.model.DiscColor

class CpuPlayer(
    private val strategy: MoveStrategy,
    name: String = "CPU"
) : Player(name = name, color = DiscColor.BLUE) {

    fun chooseColumn(board: Board): Int {
        return strategy.selectColumn(board.snapshot(), color)
    }
}

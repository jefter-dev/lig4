package br.edu.ifpb.lig4.domain.ai

import br.edu.ifpb.lig4.domain.board.BoardView
import br.edu.ifpb.lig4.domain.model.DiscColor

fun interface MoveStrategy {
    fun selectColumn(board: BoardView, aiColor: DiscColor): Int
}

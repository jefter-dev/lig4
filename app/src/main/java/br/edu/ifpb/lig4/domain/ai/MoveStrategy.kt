package br.edu.ifpb.lig4.domain.ai

import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.model.DiscColor

fun interface MoveStrategy {
    fun selectColumn(board: Board, aiColor: DiscColor): Int
}

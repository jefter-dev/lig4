package br.edu.ifpb.lig4.ui.components.board

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.board.BoardView

@Composable
fun BoardTouchOverlay(
    board: BoardView,
    canHumanInteract: Boolean,
    onSelectColumn: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        for (col in 0 until Board.COLS) {
            val enabled = canHumanInteract && board.canDrop(col)
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics {
                        contentDescription = "Coluna ${col + 1}"
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        onClick = { onSelectColumn(col) }
                    )
            )
        }
    }
}

package br.edu.ifpb.lig4.ui.components.board

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.ui.theme.HumanRedLight
import br.edu.ifpb.lig4.ui.theme.HumanRedPrimary

@Composable
fun ColumnSelectorBar(
    board: Board,
    canHumanInteract: Boolean,
    onSelectColumn: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        for (col in 0 until Board.COLS) {
            val colAvailable = canHumanInteract && board.canDrop(col)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (colAvailable) HumanRedPrimary.copy(alpha = 0.18f)
                        else Color.Transparent
                    )
                    .clickable(
                        enabled = colAvailable,
                        role = Role.Button,
                        onClick = { onSelectColumn(col) }
                    )
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "▼ ${col + 1}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (colAvailable) HumanRedLight else Color(0xFF475569)
                )
            }
        }
    }
}

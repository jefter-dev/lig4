package br.edu.ifpb.lig4.ui.components.hud

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpb.lig4.ui.theme.DeepBackground
import br.edu.ifpb.lig4.ui.theme.HumanRedPrimary
import br.edu.ifpb.lig4.ui.theme.Lig4Theme
import br.edu.ifpb.lig4.ui.theme.OutlineSubtle
import br.edu.ifpb.lig4.ui.theme.TextMuted

@Composable
fun ActionFooter(
    onNewMatch: () -> Unit,
    onResetScore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onNewMatch,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = HumanRedPrimary,
                contentColor = Color.White
            )
        ) {
            Text(text = "Nova Partida", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onResetScore,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            shape = shape,
            border = BorderStroke(1.dp, OutlineSubtle),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted)
        ) {
            Text(text = "Zerar Placar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1120)
@Composable
private fun ActionFooterPreview() {
    Lig4Theme {
        Box(modifier = Modifier.background(DeepBackground).padding(16.dp)) {
            ActionFooter(onNewMatch = {}, onResetScore = {})
        }
    }
}

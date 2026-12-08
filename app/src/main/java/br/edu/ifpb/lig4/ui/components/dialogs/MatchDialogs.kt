package br.edu.ifpb.lig4.ui.components.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.ScoreBoard
import br.edu.ifpb.lig4.ui.theme.CpuBlueLight
import br.edu.ifpb.lig4.ui.theme.HumanRedLight
import br.edu.ifpb.lig4.ui.theme.HumanRedPrimary
import br.edu.ifpb.lig4.ui.theme.SurfaceElevated
import br.edu.ifpb.lig4.ui.theme.SurfaceSlate
import br.edu.ifpb.lig4.ui.theme.TextMuted
import br.edu.ifpb.lig4.ui.theme.TextPrimary
import br.edu.ifpb.lig4.ui.theme.VictoryGold
import br.edu.ifpb.lig4.ui.theme.VictoryGreen

private data class EndDialogContent(
    val title: String,
    val message: String,
    val accent: Color
)

@Composable
fun MatchEndDialog(
    result: MatchState,
    scoreBoard: ScoreBoard,
    onPlayAgain: () -> Unit,
    onViewBoard: () -> Unit
) {
    val content = endDialogContentFor(result) ?: return

    AlertDialog(
        onDismissRequest = onViewBoard,
        containerColor = SurfaceElevated,
        titleContentColor = content.accent,
        textContentColor = TextPrimary,
        title = {
            Text(text = content.title, fontSize = 24.sp, fontWeight = FontWeight.Black)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = content.message, fontSize = 15.sp)
                ScoreSummary(scoreBoard = scoreBoard)
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = HumanRedPrimary,
                    contentColor = Color.White
                )
            ) {
                Text(text = "Jogar Novamente", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onViewBoard) {
                Text(text = "Ver Tabuleiro", color = TextMuted)
            }
        }
    )
}

@Composable
fun ResetScoreDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        titleContentColor = TextPrimary,
        textContentColor = TextMuted,
        title = {
            Text(text = "Zerar placar?", fontWeight = FontWeight.Bold)
        },
        text = {
            Text(
                text = "Todas as vitórias e empates salvos serão apagados permanentemente. " +
                    "A partida em andamento não será afetada."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = HumanRedPrimary,
                    contentColor = Color.White
                )
            ) {
                Text(text = "Zerar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar", color = TextMuted)
            }
        }
    )
}

@Composable
private fun ScoreSummary(scoreBoard: ScoreBoard) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceSlate)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ScoreSummaryItem(label = "Você", value = scoreBoard.humanWins, color = HumanRedLight)
        ScoreSummaryItem(label = "Empates", value = scoreBoard.draws, color = VictoryGold)
        ScoreSummaryItem(label = "CPU", value = scoreBoard.cpuWins, color = CpuBlueLight)
    }
}

@Composable
private fun ScoreSummaryItem(label: String, value: Int, color: Color) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(text = value.toString(), color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}

private fun endDialogContentFor(result: MatchState): EndDialogContent? = when (result) {
    is MatchState.Won -> when (result.winner) {
        DiscColor.RED -> EndDialogContent(
            title = "Vitória!",
            message = "Parabéns! Você alinhou ${result.winningCells.size} fichas vermelhas e venceu a CPU.",
            accent = VictoryGreen
        )
        DiscColor.BLUE -> EndDialogContent(
            title = "Derrota",
            message = "A CPU alinhou ${result.winningCells.size} fichas azuis. Que tal uma revanche?",
            accent = CpuBlueLight
        )
    }
    MatchState.Draw -> EndDialogContent(
        title = "Empate",
        message = "Todos os 42 espaços foram preenchidos sem que ninguém alinhasse 4 fichas.",
        accent = VictoryGold
    )
    is MatchState.InProgress -> null
}

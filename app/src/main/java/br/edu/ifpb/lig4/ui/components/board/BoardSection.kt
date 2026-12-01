package br.edu.ifpb.lig4.ui.components.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import br.edu.ifpb.lig4.domain.board.Board
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.Position

@Composable
fun BoardSection(
    board: Board,
    matchState: MatchState,
    lastMove: Position?,
    moveSequence: Long,
    canHumanInteract: Boolean,
    onSelectColumn: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val dropProgress = remember { Animatable(1f) }
    LaunchedEffect(moveSequence) {
        if (lastMove != null) {
            dropProgress.snapTo(0f)
            dropProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "winPulse")
    val winPulse by pulseTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winPulseAlpha"
    )

    val winningLine = remember(matchState) {
        if (matchState is MatchState.Won) matchState.winningCells else emptyList()
    }
    val winningSet = remember(winningLine) { winningLine.toSet() }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ColumnSelectorBar(
            board = board,
            canHumanInteract = canHumanInteract,
            onSelectColumn = onSelectColumn
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(7f / 6f)
                .clip(RoundedCornerShape(20.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                renderBoardCanvas(
                    board = board,
                    lastMove = lastMove,
                    dropFraction = dropProgress.value,
                    winningSet = winningSet,
                    winningLine = winningLine,
                    winPulse = winPulse
                )
            }

            BoardTouchOverlay(
                board = board,
                canHumanInteract = canHumanInteract,
                onSelectColumn = onSelectColumn
            )
        }
    }
}

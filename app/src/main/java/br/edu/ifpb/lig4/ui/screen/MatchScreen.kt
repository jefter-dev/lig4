package br.edu.ifpb.lig4.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.ui.components.board.BoardSection
import br.edu.ifpb.lig4.ui.components.dialogs.MatchEndDialog
import br.edu.ifpb.lig4.ui.components.dialogs.ResetScoreDialog
import br.edu.ifpb.lig4.ui.components.hud.ActionFooter
import br.edu.ifpb.lig4.ui.components.hud.ScoreHeader
import br.edu.ifpb.lig4.ui.components.hud.TurnBanner
import br.edu.ifpb.lig4.ui.state.MatchViewModel
import br.edu.ifpb.lig4.ui.theme.DeepBackground
import kotlinx.coroutines.delay

// Lets the final disc land and the winning line pulse before the modal covers the board.
private const val END_DIALOG_DELAY_MS = 900L

@Composable
fun MatchScreen(viewModel: MatchViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val contentModifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxWidth()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DeepBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
        ) {
            ScoreHeader(
                scoreBoard = state.scoreBoard,
                humanRemainingDiscs = state.humanRemainingDiscs,
                cpuRemainingDiscs = state.cpuRemainingDiscs,
                matchState = state.matchState,
                modifier = contentModifier
            )
            TurnBanner(
                matchState = state.matchState,
                isCpuThinking = state.isCpuThinking,
                modifier = contentModifier
            )
            BoardSection(
                board = state.boardSnapshot,
                matchState = state.matchState,
                lastMove = state.lastMove,
                moveSequence = state.moveSequence,
                canHumanInteract = state.canHumanInteract,
                onSelectColumn = viewModel::onSelectColumn,
                modifier = contentModifier
            )
            ActionFooter(
                onNewMatch = viewModel::startNewMatch,
                onResetScore = viewModel::requestResetScore,
                modifier = contentModifier
            )
        }
    }

    var endDialogVisible by remember { mutableStateOf(false) }
    LaunchedEffect(state.showEndDialog) {
        endDialogVisible = false
        if (state.showEndDialog) {
            delay(END_DIALOG_DELAY_MS)
            endDialogVisible = true
        }
    }

    val result = state.matchState
    if (endDialogVisible && state.showEndDialog && result is MatchState.Finished) {
        MatchEndDialog(
            result = result,
            scoreBoard = state.scoreBoard,
            onPlayAgain = viewModel::startNewMatch,
            onViewBoard = viewModel::dismissEndDialog
        )
    }

    if (state.showResetDialog) {
        ResetScoreDialog(
            onConfirm = viewModel::resetScoreBoard,
            onDismiss = viewModel::dismissResetDialog
        )
    }
}

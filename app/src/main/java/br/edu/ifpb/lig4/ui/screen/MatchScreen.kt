package br.edu.ifpb.lig4.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.ifpb.lig4.ui.components.board.BoardSection
import br.edu.ifpb.lig4.ui.state.MatchViewModel
import br.edu.ifpb.lig4.ui.theme.DeepBackground

@Composable
fun MatchScreen(viewModel: MatchViewModel) {
    val state by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DeepBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BoardSection(
                board = state.boardSnapshot,
                matchState = state.matchState,
                lastMove = state.lastMove,
                moveSequence = state.moveSequence,
                canHumanInteract = state.canHumanInteract,
                onSelectColumn = viewModel::onSelectColumn,
                modifier = Modifier.widthIn(max = 520.dp)
            )
        }
    }
}

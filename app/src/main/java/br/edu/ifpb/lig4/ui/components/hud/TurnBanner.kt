package br.edu.ifpb.lig4.ui.components.hud

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.ui.theme.CpuBlueLight
import br.edu.ifpb.lig4.ui.theme.CpuBluePrimary
import br.edu.ifpb.lig4.ui.theme.DeepBackground
import br.edu.ifpb.lig4.ui.theme.HumanRedPrimary
import br.edu.ifpb.lig4.ui.theme.Lig4Theme
import br.edu.ifpb.lig4.ui.theme.SurfaceSlate
import br.edu.ifpb.lig4.ui.theme.TextMuted
import br.edu.ifpb.lig4.ui.theme.TextPrimary
import br.edu.ifpb.lig4.ui.theme.VictoryGold
import br.edu.ifpb.lig4.ui.theme.VictoryGreen

private data class BannerMessage(
    val title: String,
    val subtitle: String,
    val accent: Color,
    val showProgress: Boolean = false
)

@Composable
fun TurnBanner(
    matchState: MatchState,
    isCpuThinking: Boolean,
    modifier: Modifier = Modifier
) {
    val message = bannerMessageFor(matchState, isCpuThinking)
    val accent by animateColorAsState(targetValue = message.accent, label = "turnBannerAccent")
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceSlate)
            .border(1.5.dp, accent.copy(alpha = 0.7f), shape)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
            if (message.showProgress) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = accent,
                    strokeWidth = 2.dp
                )
            } else {
                DiscIndicator(color = accent, size = 16.dp)
            }
        }
        Column {
            // Single-line texts keep the banner height constant across turns, avoiding layout jumps.
            Text(
                text = message.title,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = message.subtitle,
                color = TextMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun bannerMessageFor(matchState: MatchState, isCpuThinking: Boolean): BannerMessage =
    when (matchState) {
        is MatchState.Won -> when (matchState.winner) {
            DiscColor.RED -> BannerMessage(
                title = "Você venceu!",
                subtitle = "${matchState.winningCells.size} fichas vermelhas alinhadas",
                accent = VictoryGreen
            )
            DiscColor.BLUE -> BannerMessage(
                title = "A CPU venceu!",
                subtitle = "${matchState.winningCells.size} fichas azuis alinhadas",
                accent = CpuBlueLight
            )
        }
        MatchState.Draw -> BannerMessage(
            title = "Empate!",
            subtitle = "Tabuleiro completo, sem vencedor",
            accent = VictoryGold
        )
        is MatchState.InProgress ->
            if (isCpuThinking || matchState.currentTurn == DiscColor.BLUE) {
                BannerMessage(
                    title = "Vez da CPU",
                    subtitle = "Calculando a jogada…",
                    accent = CpuBluePrimary,
                    showProgress = true
                )
            } else {
                BannerMessage(
                    title = "Sua vez",
                    subtitle = "Escolha uma coluna",
                    accent = HumanRedPrimary
                )
            }
    }

@Preview(showBackground = true, backgroundColor = 0xFF0B1120)
@Composable
private fun TurnBannerPreview() {
    Lig4Theme {
        Column(
            modifier = Modifier
                .background(DeepBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TurnBanner(matchState = MatchState.InProgress(DiscColor.RED), isCpuThinking = false)
            TurnBanner(matchState = MatchState.InProgress(DiscColor.BLUE), isCpuThinking = true)
            TurnBanner(matchState = MatchState.Draw, isCpuThinking = false)
        }
    }
}

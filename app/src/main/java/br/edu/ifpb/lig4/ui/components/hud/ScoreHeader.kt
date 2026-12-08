package br.edu.ifpb.lig4.ui.components.hud

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.MatchState
import br.edu.ifpb.lig4.domain.model.ScoreBoard
import br.edu.ifpb.lig4.ui.theme.CpuBlueLight
import br.edu.ifpb.lig4.ui.theme.CpuBluePrimary
import br.edu.ifpb.lig4.ui.theme.DeepBackground
import br.edu.ifpb.lig4.ui.theme.HumanRedLight
import br.edu.ifpb.lig4.ui.theme.HumanRedPrimary
import br.edu.ifpb.lig4.ui.theme.Lig4Theme
import br.edu.ifpb.lig4.ui.theme.OutlineSubtle
import br.edu.ifpb.lig4.ui.theme.SurfaceSlate
import br.edu.ifpb.lig4.ui.theme.TextMuted
import br.edu.ifpb.lig4.ui.theme.TextPrimary
import br.edu.ifpb.lig4.ui.theme.VictoryGold
import br.edu.ifpb.lig4.ui.theme.VictoryGreen

private enum class CardEmphasis { NONE, ACTIVE_TURN, WINNER }

@Composable
fun ScoreHeader(
    scoreBoard: ScoreBoard,
    humanRemainingDiscs: Int,
    cpuRemainingDiscs: Int,
    matchState: MatchState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HeaderTitle()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceSlate),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerScore(
                label = "VOCÊ",
                wins = scoreBoard.humanWins,
                remainingDiscs = humanRemainingDiscs,
                accent = HumanRedPrimary,
                accentLight = HumanRedLight,
                winnerColor = VictoryGreen,
                emphasis = emphasisFor(DiscColor.RED, matchState),
                mirrored = false,
                modifier = Modifier.weight(1f)
            )
            DrawsScore(
                draws = scoreBoard.draws,
                highlighted = matchState == MatchState.Draw
            )
            PlayerScore(
                label = "CPU",
                wins = scoreBoard.cpuWins,
                remainingDiscs = cpuRemainingDiscs,
                accent = CpuBluePrimary,
                accentLight = CpuBlueLight,
                winnerColor = CpuBlueLight,
                emphasis = emphasisFor(DiscColor.BLUE, matchState),
                mirrored = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
internal fun DiscIndicator(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .background(
                brush = Brush.radialGradient(listOf(lerp(color, Color.White, 0.35f), color)),
                shape = CircleShape
            )
    )
}

@Composable
private fun HeaderTitle() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DiscIndicator(color = HumanRedPrimary, size = 10.dp)
        Text(
            text = "LIG 4",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 3.sp
        )
        DiscIndicator(color = CpuBluePrimary, size = 10.dp)
    }
}

@Composable
private fun PlayerScore(
    label: String,
    wins: Int,
    remainingDiscs: Int,
    accent: Color,
    accentLight: Color,
    winnerColor: Color,
    emphasis: CardEmphasis,
    mirrored: Boolean,
    modifier: Modifier = Modifier
) {
    // Indicator keeps a fixed height and only animates color/width, so the strip never resizes.
    val indicatorColor by animateColorAsState(
        targetValue = when (emphasis) {
            CardEmphasis.NONE -> Color.Transparent
            CardEmphasis.ACTIVE_TURN -> accent
            CardEmphasis.WINNER -> winnerColor
        },
        label = "${label}IndicatorColor"
    )
    val indicatorWidth by animateFloatAsState(
        targetValue = if (emphasis == CardEmphasis.NONE) 0f else 1f,
        label = "${label}IndicatorWidth"
    )
    val discsText = remainingDiscsLabel(remainingDiscs)

    Column(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = "$label: $wins ${if (wins == 1) "vitória" else "vitórias"}, $discsText"
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (mirrored) {
                WinsCount(wins)
                PlayerLabel(label, discsText, accent, accentLight, alignEnd = true)
            } else {
                PlayerLabel(label, discsText, accent, accentLight, alignEnd = false)
                WinsCount(wins)
            }
        }
        Box(
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .padding(bottom = 6.dp)
                .fillMaxWidth(indicatorWidth)
                .height(3.dp)
                .clip(CircleShape)
                .background(indicatorColor)
        )
    }
}

@Composable
private fun PlayerLabel(
    label: String,
    discsText: String,
    accent: Color,
    accentLight: Color,
    alignEnd: Boolean
) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!alignEnd) DiscIndicator(color = accent, size = 8.dp)
            Text(
                text = label,
                color = accentLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                maxLines = 1
            )
            if (alignEnd) DiscIndicator(color = accent, size = 8.dp)
        }
        Text(
            text = discsText,
            color = TextMuted,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun WinsCount(wins: Int) {
    Text(
        text = wins.toString(),
        color = TextPrimary,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1
    )
}

@Composable
private fun DrawsScore(draws: Int, highlighted: Boolean) {
    val valueColor by animateColorAsState(
        targetValue = if (highlighted) VictoryGold else TextPrimary,
        label = "drawsValueColor"
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        VerticalDivider()
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .clearAndSetSemantics { contentDescription = "Empates: $draws" },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = draws.toString(),
                color = valueColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "EMPATES",
                color = VictoryGold.copy(alpha = 0.8f),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                maxLines = 1
            )
        }
        VerticalDivider()
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(OutlineSubtle)
    )
}

private fun emphasisFor(color: DiscColor, state: MatchState): CardEmphasis = when (state) {
    is MatchState.InProgress -> if (state.currentTurn == color) CardEmphasis.ACTIVE_TURN else CardEmphasis.NONE
    is MatchState.Won -> if (state.winner == color) CardEmphasis.WINNER else CardEmphasis.NONE
    MatchState.Draw -> CardEmphasis.NONE
}

private fun remainingDiscsLabel(count: Int): String = if (count == 1) "1 ficha" else "$count fichas"

@Preview(showBackground = true, backgroundColor = 0xFF0B1120)
@Composable
private fun ScoreHeaderPreview() {
    Lig4Theme {
        Box(modifier = Modifier.background(DeepBackground).padding(16.dp)) {
            ScoreHeader(
                scoreBoard = ScoreBoard(humanWins = 3, cpuWins = 5, draws = 1),
                humanRemainingDiscs = 17,
                cpuRemainingDiscs = 18,
                matchState = MatchState.InProgress(DiscColor.RED)
            )
        }
    }
}

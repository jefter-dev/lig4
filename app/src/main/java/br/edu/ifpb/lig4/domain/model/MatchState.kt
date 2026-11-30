package br.edu.ifpb.lig4.domain.model

sealed interface MatchState {
    data class InProgress(val currentTurn: DiscColor) : MatchState
    data class Won(val winner: DiscColor, val winningCells: List<Position>) : MatchState
    data object Draw : MatchState
}

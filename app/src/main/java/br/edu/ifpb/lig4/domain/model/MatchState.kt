package br.edu.ifpb.lig4.domain.model

sealed interface MatchState {
    data class InProgress(val currentTurn: DiscColor) : MatchState

    sealed interface Finished : MatchState

    data class Won(val winner: DiscColor, val winningCells: List<Position>) : Finished
    data object Draw : Finished
}

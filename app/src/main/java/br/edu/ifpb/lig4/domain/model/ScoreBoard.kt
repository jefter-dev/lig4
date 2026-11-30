package br.edu.ifpb.lig4.domain.model

data class ScoreBoard(
    val humanWins: Int = 0,
    val cpuWins: Int = 0,
    val draws: Int = 0
) {
    fun recordWin(color: DiscColor): ScoreBoard = when (color) {
        DiscColor.RED -> copy(humanWins = humanWins + 1)
        DiscColor.BLUE -> copy(cpuWins = cpuWins + 1)
    }

    fun recordDraw(): ScoreBoard = copy(draws = draws + 1)
}

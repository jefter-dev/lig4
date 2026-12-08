package br.edu.ifpb.lig4.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreBoardTest {

    @Test
    fun `records wins and draws immutably`() {
        val initial = ScoreBoard()
        val updated = initial
            .recordWin(DiscColor.RED)
            .recordWin(DiscColor.RED)
            .recordWin(DiscColor.BLUE)
            .recordDraw()

        assertEquals(ScoreBoard(0, 0, 0), initial)
        assertEquals(ScoreBoard(humanWins = 2, cpuWins = 1, draws = 1), updated)
    }
}

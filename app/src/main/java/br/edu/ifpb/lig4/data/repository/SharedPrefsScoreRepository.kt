package br.edu.ifpb.lig4.data.repository

import android.content.Context
import androidx.core.content.edit
import br.edu.ifpb.lig4.domain.model.ScoreBoard

class SharedPrefsScoreRepository(context: Context) : ScoreRepository {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): ScoreBoard {
        return ScoreBoard(
            humanWins = prefs.getInt(KEY_HUMAN_WINS, 0),
            cpuWins = prefs.getInt(KEY_CPU_WINS, 0),
            draws = prefs.getInt(KEY_DRAWS, 0)
        )
    }

    override fun save(scoreBoard: ScoreBoard) {
        prefs.edit {
            putInt(KEY_HUMAN_WINS, scoreBoard.humanWins)
            putInt(KEY_CPU_WINS, scoreBoard.cpuWins)
            putInt(KEY_DRAWS, scoreBoard.draws)
        }
    }

    override fun clear() {
        prefs.edit { clear() }
    }

    companion object {
        private const val PREFS_NAME = "lig4_scoreboard_prefs"
        private const val KEY_HUMAN_WINS = "human_wins"
        private const val KEY_CPU_WINS = "cpu_wins"
        private const val KEY_DRAWS = "draws"
    }
}

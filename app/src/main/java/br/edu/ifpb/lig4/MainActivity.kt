package br.edu.ifpb.lig4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifpb.lig4.data.repository.SharedPrefsScoreRepository
import br.edu.ifpb.lig4.ui.screen.MatchScreen
import br.edu.ifpb.lig4.ui.state.MatchViewModel
import br.edu.ifpb.lig4.ui.theme.Lig4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val scoreRepository = SharedPrefsScoreRepository(applicationContext)

        setContent {
            Lig4Theme {
                val matchViewModel: MatchViewModel = viewModel(
                    factory = MatchViewModel.Factory(scoreRepository)
                )
                MatchScreen(viewModel = matchViewModel)
            }
        }
    }
}

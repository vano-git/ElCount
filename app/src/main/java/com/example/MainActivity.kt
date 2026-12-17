package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PrefsMatchStorage
import com.example.ui.ScoreboardScreen
import com.example.ui.theme.EmtiazShomarTheme
import com.example.viewmodel.ScoreboardViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    val storage = PrefsMatchStorage(applicationContext)
    setContent {
      EmtiazShomarTheme {
        val scoreboardViewModel: ScoreboardViewModel =
          viewModel(factory = ScoreboardViewModel.Factory(storage))
        ScoreboardScreen(viewModel = scoreboardViewModel)
      }
    }
  }
}

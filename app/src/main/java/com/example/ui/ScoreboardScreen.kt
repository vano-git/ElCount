package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.GamePhase
import com.example.model.ScoreboardUiState
import com.example.ui.components.ActiveScoreboardTable
import com.example.ui.components.EditRoundDialog
import com.example.ui.components.ResetConfirmDialog
import com.example.ui.components.SetupTableSection
import com.example.ui.components.WinnerCelebrationDialog
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TeamOneAccent
import com.example.ui.theme.TeamTwoAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.toPersianDigits
import com.example.viewmodel.ScoreboardViewModel

@Composable
fun ScoreboardScreen(viewModel: ScoreboardViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  if (state.phase != GamePhase.SETUP) {
    BackHandler { viewModel.requestNewGameSetup() }
  }

  val defaultOne = stringResource(R.string.group_one_default)
  val defaultTwo = stringResource(R.string.group_two_default)

  Scaffold(
    containerColor = ObsidianBackground,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(ObsidianBackground)
          .drawBehind {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(TeamOneAccent.copy(alpha = 0.08f), ObsidianBackground.copy(alpha = 0f)),
                  center = Offset(size.width * 0.15f, size.height * 0.05f),
                  radius = size.width * 0.7f,
                )
            )
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(TeamTwoAccent.copy(alpha = 0.07f), ObsidianBackground.copy(alpha = 0f)),
                  center = Offset(size.width * 0.85f, size.height * 0.12f),
                  radius = size.width * 0.65f,
                )
            )
          }
          .padding(innerPadding)
          .imePadding(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        TopMinimalHeader(
          state = state,
          onRematch = viewModel::rematch,
          onRequestNewGame = viewModel::requestNewGameSetup,
        )

        AnimatedContent(
          targetState = state.phase == GamePhase.SETUP,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "phase_transition",
          modifier = Modifier.fillMaxWidth().weight(1f),
        ) { isSetup ->
          if (isSetup) {
            Box(
              modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            ) {
              SetupTableSection(
                state = state,
                onGroupOneNameChange = viewModel::onGroupOneNameChange,
                onGroupTwoNameChange = viewModel::onGroupTwoNameChange,
                onSwapGroupNames = viewModel::swapGroupNames,
                onTargetScoreChange = viewModel::onTargetScoreInputChange,
                onSelectPresetTarget = viewModel::selectPresetTarget,
                onStartGame = {
                  viewModel.startGame(
                    defaultGroupOne = defaultOne,
                    defaultGroupTwo = defaultTwo,
                  )
                },
              )
            }
          } else {
            ActiveScoreboardTable(
              state = state,
              onRoundInputOneChange = viewModel::onRoundInputOneChange,
              onRoundInputTwoChange = viewModel::onRoundInputTwoChange,
              onSubmitRound = viewModel::submitRound,
              onRoundClick = viewModel::openEditRound,
              onShowWinnerModal = viewModel::showWinnerModal,
              onRematch = viewModel::rematch,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }
    }
  }

  if (state.showWinnerDialog && state.phase == GamePhase.FINISHED) {
    WinnerCelebrationDialog(
      state = state,
      onRematch = viewModel::rematch,
      onNewGame = viewModel::confirmNewGameSetup,
      onContinueTiebreaker = viewModel::continueTiebreaker,
      onDismiss = viewModel::dismissWinnerModal,
    )
  }

  state.editingRound?.let { round ->
    EditRoundDialog(
      round = round,
      groupOneName = state.groupOneName.ifBlank { defaultOne },
      groupTwoName = state.groupTwoName.ifBlank { defaultTwo },
      onSave = { s1, s2 -> viewModel.updateRound(round.roundNumber, s1, s2) },
      onDelete = { viewModel.deleteRound(round.roundNumber) },
      onDismiss = viewModel::dismissEditRound,
    )
  }

  if (state.showResetConfirm) {
    ResetConfirmDialog(
      onConfirm = viewModel::confirmNewGameSetup,
      onDismiss = viewModel::dismissResetConfirm,
    )
  }
}

@Composable
private fun TopMinimalHeader(
  state: ScoreboardUiState,
  onRematch: () -> Unit,
  onRequestNewGame: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
      )
      Text(
        text = stringResource(R.string.app_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
    }

    if (state.phase != GamePhase.SETUP) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ObsidianSurfaceElevated,
          border = BorderStroke(1.dp, ObsidianBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_flag_target),
              contentDescription = null,
              tint = TeamOneAccent,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = stringResource(R.string.target_badge, state.targetScore.toPersianDigits()),
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
            )
          }
        }

        IconButton(
          onClick = onRematch,
          modifier = Modifier.testTag("header_rematch_button"),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_restart),
            contentDescription = stringResource(R.string.rematch),
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ObsidianSurfaceElevated,
          border = BorderStroke(1.dp, ObsidianBorder),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onRequestNewGame)
              .testTag("header_new_game_button"),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.new_game),
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
            )
          }
        }
      }
    }
  }
}

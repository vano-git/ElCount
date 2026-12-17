package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.ScoreRound
import com.example.model.ScoreboardUiState
import com.example.model.WinnerResult
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TeamOneAccent
import com.example.ui.theme.TeamTwoAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.VictoryGoldSoft
import com.example.util.formatSignedPersian
import com.example.util.toPersianDigits
import kotlin.math.abs

@Composable
fun WinnerCelebrationDialog(
  state: ScoreboardUiState,
  onRematch: () -> Unit,
  onNewGame: () -> Unit,
  onContinueTiebreaker: () -> Unit,
  onDismiss: () -> Unit,
) {
  val isTie = state.winnerResult == WinnerResult.TIE
  val winnerName =
    when (state.winnerResult) {
      WinnerResult.GROUP_ONE -> state.groupOneName
      WinnerResult.GROUP_TWO -> state.groupTwoName
      else -> ""
    }
  val lead = abs(state.groupOneTotal - state.groupTwoTotal)

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = MaterialTheme.shapes.extraLarge,
      color = ObsidianSurface,
      border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.5f)),
      modifier = Modifier.fillMaxWidth().testTag("winner_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(
          modifier = Modifier.size(60.dp).clip(CircleShape).background(VictoryGoldSoft),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_trophy),
            contentDescription = null,
            tint = VictoryGold,
            modifier = Modifier.size(32.dp),
          )
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text =
              if (isTie) stringResource(R.string.tie_title)
              else stringResource(R.string.winner_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = VictoryGold,
            textAlign = TextAlign.Center,
          )
          Text(
            text =
              if (isTie)
                stringResource(R.string.tie_subtitle, state.targetScore.toPersianDigits())
              else
                stringResource(
                  R.string.winner_subtitle,
                  winnerName,
                  state.targetScore.toPersianDigits(),
                ),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
          )
        }

        Surface(
          shape = MaterialTheme.shapes.large,
          color = ObsidianSurfaceElevated,
          border = BorderStroke(1.dp, ObsidianBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FinalScoreStat(
              name = state.groupOneName,
              score = state.groupOneTotal,
              accent = TeamOneAccent,
              isWinner = state.winnerResult == WinnerResult.GROUP_ONE,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "—",
              style = MaterialTheme.typography.titleLarge,
              color = TextMuted,
            )
            FinalScoreStat(
              name = state.groupTwoName,
              score = state.groupTwoTotal,
              accent = TeamTwoAccent,
              isWinner = state.winnerResult == WinnerResult.GROUP_TWO,
              modifier = Modifier.weight(1f),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.rounds_played, state.rounds.size.toPersianDigits()),
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
          )
          if (!isTie && lead > 0) {
            Text(
              text = "  •  ${stringResource(R.string.points_lead, lead.toPersianDigits())}",
              style = MaterialTheme.typography.labelMedium,
              color = TextMuted,
            )
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (isTie) {
            Button(
              onClick = onContinueTiebreaker,
              shape = MaterialTheme.shapes.medium,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = VictoryGold,
                  contentColor = ObsidianBackground,
                ),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tiebreaker_button"),
            ) {
              Text(
                text = stringResource(R.string.play_tiebreaker),
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Button(
            onClick = onRematch,
            shape = MaterialTheme.shapes.medium,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = TeamOneAccent,
                contentColor = ObsidianBackground,
              ),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dialog_rematch_button"),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_restart),
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.rematch),
              fontWeight = FontWeight.Bold,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onNewGame,
              shape = MaterialTheme.shapes.medium,
              border = BorderStroke(1.dp, ObsidianBorder),
              modifier = Modifier.weight(1f).height(48.dp).testTag("dialog_new_game_button"),
            ) {
              Text(
                text = stringResource(R.string.new_game),
                color = TextPrimary,
              )
            }
            TextButton(
              onClick = onDismiss,
              modifier = Modifier.weight(1f).height(48.dp).testTag("dialog_dismiss_button"),
            ) {
              Text(
                text = stringResource(R.string.dismiss_banner),
                color = TextSecondary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FinalScoreStat(
  name: String,
  score: Int,
  accent: Color,
  isWinner: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = name,
      style = MaterialTheme.typography.labelLarge,
      color = TextSecondary,
      maxLines = 1,
    )
    Text(
      text = formatSignedPersian(score),
      style = MaterialTheme.typography.headlineLarge,
      fontWeight = FontWeight.Bold,
      color = if (isWinner) VictoryGold else accent,
    )
  }
}

@Composable
fun EditRoundDialog(
  round: ScoreRound,
  groupOneName: String,
  groupTwoName: String,
  onSave: (Int, Int) -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  var scoreOne by remember(round) { mutableIntStateOf(round.groupOneScore) }
  var scoreTwo by remember(round) { mutableIntStateOf(round.groupTwoScore) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Text(
        text = stringResource(R.string.edit_round_title, round.roundNumber.toPersianDigits()),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = groupOneName,
            style = MaterialTheme.typography.labelMedium,
            color = TeamOneAccent,
          )
          SignedRoundScoreWheel(
            value = scoreOne,
            onValueChange = { scoreOne = it },
            accentColor = TeamOneAccent,
            testTag = "edit_round_one_wheel",
            modifier = Modifier.fillMaxWidth(),
          )
        }
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = groupTwoName,
            style = MaterialTheme.typography.labelMedium,
            color = TeamTwoAccent,
          )
          SignedRoundScoreWheel(
            value = scoreTwo,
            onValueChange = { scoreTwo = it },
            accentColor = TeamTwoAccent,
            testTag = "edit_round_two_wheel",
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(scoreOne, scoreTwo) },
        colors =
          ButtonDefaults.buttonColors(
            containerColor = TeamOneAccent,
            contentColor = ObsidianBackground,
          ),
        modifier = Modifier.testTag("save_edit_round_button"),
      ) {
        Text(text = stringResource(R.string.save_changes), fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_round_button"),
        ) {
          Text(text = stringResource(R.string.delete_round), color = ErrorRose)
        }
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("cancel_edit_round_button"),
        ) {
          Text(text = stringResource(R.string.cancel), color = TextSecondary)
        }
      }
    },
  )
}

@Composable
fun ResetConfirmDialog(
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Text(
        text = stringResource(R.string.reset_confirm_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.reset_confirm_message),
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = ErrorRose,
            contentColor = ObsidianBackground,
          ),
        modifier = Modifier.testTag("confirm_reset_button"),
      ) {
        Text(text = stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("cancel_reset_button"),
      ) {
        Text(text = stringResource(R.string.cancel), color = TextSecondary)
      }
    },
  )
}

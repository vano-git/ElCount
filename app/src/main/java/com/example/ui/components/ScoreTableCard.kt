package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GamePhase
import com.example.model.ScoreRound
import com.example.model.ScoreboardUiState
import com.example.model.WinnerResult
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TeamOneAccent
import com.example.ui.theme.TeamOneSoft
import com.example.ui.theme.TeamTwoAccent
import com.example.ui.theme.TeamTwoSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.VictoryGoldSoft
import com.example.util.formatSignedPersian
import com.example.util.toPersianDigits

@Composable
fun ActiveScoreboardTable(
  state: ScoreboardUiState,
  onRoundInputOneChange: (String) -> Unit,
  onRoundInputTwoChange: (String) -> Unit,
  onSubmitRound: () -> Unit,
  onRoundClick: (ScoreRound) -> Unit,
  onShowWinnerModal: () -> Unit,
  onRematch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val focusManager = LocalFocusManager.current

  LaunchedEffect(state.rounds.size) {
    if (state.rounds.isNotEmpty()) {
      listState.animateScrollToItem(state.rounds.lastIndex)
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Winner Banner when finished
    AnimatedVisibility(visible = state.phase == GamePhase.FINISHED) {
      WinnerBanner(
        state = state,
        onShowDetails = onShowWinnerModal,
        onRematch = onRematch,
      )
    }

    // Main Minimal Table Card
    Surface(
      shape = MaterialTheme.shapes.large,
      color = ObsidianSurface,
      border = BorderStroke(1.dp, ObsidianBorder),
      modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Table Columns Header with Totals & Progress
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.width(56.dp)
                .fillMaxHeight()
                .background(ObsidianSurfaceElevated)
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.round_column_header),
              style = MaterialTheme.typography.labelMedium,
              color = TextMuted,
            )
          }

          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

          TeamScoreHeaderColumn(
            name = state.groupOneName,
            total = state.groupOneTotal,
            target = state.targetScore,
            accentColor = TeamOneAccent,
            softColor = TeamOneSoft,
            isWinner = state.winnerResult == WinnerResult.GROUP_ONE,
            isLeading = state.leadingGroup == WinnerResult.GROUP_ONE,
            isTied = state.winnerResult == WinnerResult.TIE,
            modifier = Modifier.weight(1f),
          )

          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

          TeamScoreHeaderColumn(
            name = state.groupTwoName,
            total = state.groupTwoTotal,
            target = state.targetScore,
            accentColor = TeamTwoAccent,
            softColor = TeamTwoSoft,
            isWinner = state.winnerResult == WinnerResult.GROUP_TWO,
            isLeading = state.leadingGroup == WinnerResult.GROUP_TWO,
            isTied = state.winnerResult == WinnerResult.TIE,
            modifier = Modifier.weight(1f),
          )
        }

        HorizontalDivider(thickness = 1.dp, color = ObsidianBorder)

        // Scrollable Round Rows
        if (state.rounds.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = stringResource(R.string.empty_rounds_title),
                style = MaterialTheme.typography.titleSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
              )
              Text(
                text = stringResource(R.string.empty_rounds_hint),
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 360.dp),
          ) {
            items(
              items = state.rounds,
              key = { it.roundNumber },
            ) { round ->
              RoundTableRow(
                round = round,
                isAlternate = round.roundNumber % 2 == 0,
                onClick = { onRoundClick(round) },
              )
              HorizontalDivider(thickness = 1.dp, color = ObsidianBorder.copy(alpha = 0.6f))
            }
          }
        }

        // Active Round Input Row inside the Table (visible while PLAYING)
        if (state.phase == GamePhase.PLAYING) {
          if (state.rounds.isEmpty()) {
            HorizontalDivider(thickness = 1.dp, color = ObsidianBorder)
          }

          Column(
            modifier = Modifier.fillMaxWidth().background(ObsidianSurfaceElevated),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier.width(56.dp).padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = (state.rounds.size + 1).toPersianDigits(),
                  style = MaterialTheme.typography.labelLarge,
                  color = TeamOneAccent,
                  fontWeight = FontWeight.Bold,
                )
              }

              VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

              RoundScoreCellInput(
                value = state.roundInputOne,
                accentColor = TeamOneAccent,
                onValueChange = onRoundInputOneChange,
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                  ),
                keyboardActions =
                  KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                testTag = "round_score_one_input",
                modifier = Modifier.weight(1f),
              )

              VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

              RoundScoreCellInput(
                value = state.roundInputTwo,
                accentColor = TeamTwoAccent,
                onValueChange = onRoundInputTwoChange,
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                  ),
                keyboardActions = KeyboardActions(onDone = { onSubmitRound() }),
                testTag = "round_score_two_input",
                modifier = Modifier.weight(1f),
              )
            }

            AnimatedVisibility(visible = state.roundErrorResId != null) {
              state.roundErrorResId?.let { errorRes ->
                Text(
                  text = stringResource(errorRes),
                  style = MaterialTheme.typography.bodySmall,
                  color = ErrorRose,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                )
              }
            }

            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
              Button(
                onClick = onSubmitRound,
                shape = MaterialTheme.shapes.medium,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = TeamOneAccent,
                    contentColor = ObsidianBackground,
                  ),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_round_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text =
                    "${stringResource(R.string.add_round)} (${stringResource(R.string.round_label, (state.rounds.size + 1).toPersianDigits())})",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        // Table Total Footer Row
        HorizontalDivider(thickness = 1.dp, color = ObsidianBorder)
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .height(IntrinsicSize.Min)
              .background(ObsidianSurfaceHigh.copy(alpha = 0.65f)),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier.width(56.dp).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.total_label),
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
              textAlign = TextAlign.Center,
            )
          }

          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

          Box(
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = formatSignedPersian(state.groupOneTotal),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = TeamOneAccent,
              modifier = Modifier.testTag("group_one_total_footer"),
            )
          }

          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

          Box(
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = formatSignedPersian(state.groupTwoTotal),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = TeamTwoAccent,
              modifier = Modifier.testTag("group_two_total_footer"),
            )
          }
        }
      }
    }

    if (state.rounds.isNotEmpty()) {
      Text(
        text = stringResource(R.string.tap_row_hint),
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun TeamScoreHeaderColumn(
  name: String,
  total: Int,
  target: Int,
  accentColor: Color,
  softColor: Color,
  isWinner: Boolean,
  isLeading: Boolean,
  isTied: Boolean,
  modifier: Modifier = Modifier,
) {
  val progress by
    animateFloatAsState(
      targetValue = if (target > 0) (total.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f,
      animationSpec = tween(durationMillis = 320),
      label = "team_progress",
    )
  val remaining = (target - total).coerceAtLeast(0)

  val headerBg =
    when {
      isWinner -> softColor.copy(alpha = 0.7f)
      else -> ObsidianSurfaceElevated
    }

  Column(
    modifier = modifier.fillMaxHeight().background(headerBg),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(if (isWinner) 4.dp else 3.dp)
          .background(if (isWinner) VictoryGold else accentColor)
    )
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (isWinner) {
          Icon(
            painter = painterResource(R.drawable.ic_crown),
            contentDescription = stringResource(R.string.winner_badge),
            tint = VictoryGold,
            modifier = Modifier.size(16.dp),
          )
        }
        Text(
          text = name,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Text(
        text = formatSignedPersian(total),
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
        color = if (isWinner) VictoryGold else accentColor,
      )

      LinearProgressIndicator(
        progress = { progress },
        color = if (isWinner) VictoryGold else accentColor,
        trackColor = ObsidianSurfaceHigh,
        strokeCap = StrokeCap.Round,
        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
      )

      val statusLabel =
        when {
          isWinner -> stringResource(R.string.winner_badge)
          isTied -> stringResource(R.string.tied_badge)
          remaining == 0 -> stringResource(R.string.reached_target)
          isLeading ->
            "${stringResource(R.string.leading_badge)} · ${stringResource(R.string.remaining_to_win, remaining.toPersianDigits())}"
          else -> stringResource(R.string.remaining_to_win, remaining.toPersianDigits())
        }

      Text(
        text = statusLabel,
        style = MaterialTheme.typography.labelSmall,
        color =
          when {
            isWinner -> VictoryGold
            isLeading -> accentColor
            else -> TextMuted
          },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun RoundTableRow(
  round: ScoreRound,
  isAlternate: Boolean,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .height(IntrinsicSize.Min)
        .heightIn(min = 48.dp)
        .background(if (isAlternate) ObsidianSurfaceElevated.copy(alpha = 0.45f) else ObsidianSurface)
        .clickable(onClick = onClick)
        .testTag("round_row_${round.roundNumber}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.width(56.dp).fillMaxHeight().padding(vertical = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = round.roundNumber.toPersianDigits(),
        style = MaterialTheme.typography.labelLarge,
        color = TextMuted,
      )
    }

    VerticalDivider(thickness = 1.dp, color = ObsidianBorder.copy(alpha = 0.7f))

    Box(
      modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = 12.dp, horizontal = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = formatSignedPersian(round.groupOneScore),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
        color = if (round.groupOneScore < 0) ErrorRose else TextPrimary,
      )
    }

    VerticalDivider(thickness = 1.dp, color = ObsidianBorder.copy(alpha = 0.7f))

    Box(
      modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = 12.dp, horizontal = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = formatSignedPersian(round.groupTwoScore),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
        color = if (round.groupTwoScore < 0) ErrorRose else TextPrimary,
      )
    }
  }
}

@Composable
private fun RoundScoreCellInput(
  value: String,
  accentColor: Color,
  onValueChange: (String) -> Unit,
  keyboardOptions: KeyboardOptions,
  keyboardActions: KeyboardActions,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.padding(horizontal = 8.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = MaterialTheme.shapes.small,
      color = ObsidianSurface,
      border = BorderStroke(1.dp, ObsidianBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      BasicTextField(
        value = value.toPersianDigits(),
        onValueChange = onValueChange,
        singleLine = true,
        textStyle =
          MaterialTheme.typography.titleMedium.copy(
            color = TextPrimary,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
          ),
        cursorBrush = SolidColor(accentColor),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 11.dp)
            .testTag(testTag),
        decorationBox = { innerTextField ->
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (value.isEmpty()) {
              Text(
                text = stringResource(R.string.score_input_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
              )
            }
            innerTextField()
          }
        },
      )
    }
  }
}

@Composable
private fun WinnerBanner(
  state: ScoreboardUiState,
  onShowDetails: () -> Unit,
  onRematch: () -> Unit,
) {
  val isTie = state.winnerResult == WinnerResult.TIE
  val winnerName =
    when (state.winnerResult) {
      WinnerResult.GROUP_ONE -> state.groupOneName
      WinnerResult.GROUP_TWO -> state.groupTwoName
      else -> ""
    }

  Surface(
    shape = MaterialTheme.shapes.large,
    color = VictoryGoldSoft,
    border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.55f)),
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.large)
        .clickable(onClick = onShowDetails)
        .testTag("winner_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        painter = painterResource(R.drawable.ic_trophy),
        contentDescription = null,
        tint = VictoryGold,
        modifier = Modifier.size(28.dp),
      )

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text =
            if (isTie) stringResource(R.string.tie_title)
            else stringResource(R.string.winner_title),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = VictoryGold,
        )
        Text(
          text =
            if (isTie) stringResource(R.string.tie_subtitle, state.targetScore.toPersianDigits())
            else
              stringResource(
                R.string.winner_subtitle,
                winnerName,
                state.targetScore.toPersianDigits(),
              ),
          style = MaterialTheme.typography.bodySmall,
          color = TextPrimary,
        )
      }

      Surface(
        shape = MaterialTheme.shapes.small,
        color = VictoryGold,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onRematch)
            .testTag("banner_rematch_button"),
      ) {
        Box(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.new_game),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = ObsidianBackground,
          )
        }
      }
    }
  }
}

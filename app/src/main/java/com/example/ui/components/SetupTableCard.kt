package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ScoreboardUiState
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ErrorRoseSoft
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
import com.example.util.toPersianDigits

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupTableSection(
  state: ScoreboardUiState,
  onGroupOneNameChange: (String) -> Unit,
  onGroupTwoNameChange: (String) -> Unit,
  onSwapGroupNames: () -> Unit,
  onTargetScoreChange: (String) -> Unit,
  onSelectPresetTarget: (Int) -> Unit,
  onStartGame: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val defaultGroupOne = stringResource(R.string.group_one_default)
  val defaultGroupTwo = stringResource(R.string.group_two_default)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = stringResource(R.string.setup_card_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
      Text(
        text = stringResource(R.string.setup_card_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    }

    // Modern minimal table with 2 editable group columns + round preview row
    Surface(
      shape = MaterialTheme.shapes.large,
      color = ObsidianSurface,
      border = BorderStroke(1.dp, ObsidianBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Table Header Row: Round column | Group 1 column | Swap | Group 2 column
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.width(56.dp)
                .fillMaxHeight()
                .background(ObsidianSurfaceElevated)
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.round_column_header),
              style = MaterialTheme.typography.labelMedium,
              color = TextMuted,
            )
          }

          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

          GroupHeaderInputCell(
            label = stringResource(R.string.group_one_label),
            value = state.groupOneName,
            placeholder = defaultGroupOne,
            accentColor = TeamOneAccent,
            onValueChange = onGroupOneNameChange,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions =
              KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
            testTag = "group_one_input",
            modifier = Modifier.weight(1f),
          )

          Box(
            modifier = Modifier.fillMaxHeight().background(ObsidianSurfaceElevated),
            contentAlignment = Alignment.Center,
          ) {
            VerticalDivider(thickness = 1.dp, color = ObsidianBorder)
            IconButton(
              onClick = onSwapGroupNames,
              modifier = Modifier.testTag("swap_groups_button"),
            ) {
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .clip(CircleShape)
                    .background(ObsidianSurfaceHigh)
                    .border(1.dp, ObsidianBorder, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  painter = painterResource(R.drawable.ic_swap),
                  contentDescription = stringResource(R.string.swap_groups),
                  tint = TextSecondary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }

          GroupHeaderInputCell(
            label = stringResource(R.string.group_two_label),
            value = state.groupTwoName,
            placeholder = defaultGroupTwo,
            accentColor = TeamTwoAccent,
            onValueChange = onGroupTwoNameChange,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions =
              KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
            testTag = "group_two_input",
            modifier = Modifier.weight(1f),
          )
        }

        HorizontalDivider(thickness = 1.dp, color = ObsidianBorder)

        // Minimal preview row showing how rounds will look inside the same table
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier.width(56.dp).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = 1.toPersianDigits(),
              style = MaterialTheme.typography.labelLarge,
              color = TextMuted,
            )
          }
          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)
          Box(
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = 0.toPersianDigits(),
              style = MaterialTheme.typography.titleMedium,
              color = TextMuted.copy(alpha = 0.55f),
            )
          }
          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)
          Box(
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = 0.toPersianDigits(),
              style = MaterialTheme.typography.titleMedium,
              color = TextMuted.copy(alpha = 0.55f),
            )
          }
        }
      }
    }

    // Target Final Score card
    Surface(
      shape = MaterialTheme.shapes.large,
      color = ObsidianSurface,
      border = BorderStroke(1.dp, ObsidianBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_flag_target),
            contentDescription = null,
            tint = TeamOneAccent,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.target_score_label),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
        }

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = ObsidianSurfaceElevated,
          border = BorderStroke(1.dp, ObsidianBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          BasicTextField(
            value = state.targetScoreInput.toPersianDigits(),
            onValueChange = onTargetScoreChange,
            singleLine = true,
            textStyle =
              MaterialTheme.typography.headlineMedium.copy(
                color = TextPrimary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
              ),
            cursorBrush = SolidColor(TeamOneAccent),
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
              ),
            keyboardActions = KeyboardActions(onDone = { onStartGame() }),
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("target_score_input"),
            decorationBox = { innerTextField ->
              Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (state.targetScoreInput.isEmpty()) {
                  Text(
                    text = stringResource(R.string.target_score_hint),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextMuted,
                  )
                }
                innerTextField()
              }
            },
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.quick_targets_label),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          val presets = listOf(50, 100, 150, 300, 500, 1000)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            presets.forEach { preset ->
              val selected = state.targetScoreInput == preset.toString()
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) TeamOneSoft else ObsidianSurfaceElevated,
                border =
                  BorderStroke(
                    width = 1.dp,
                    color = if (selected) TeamOneAccent else ObsidianBorder,
                  ),
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectPresetTarget(preset) }
                    .testTag("preset_target_$preset"),
              ) {
                Box(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = preset.toPersianDigits(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) TeamOneAccent else TextSecondary,
                  )
                }
              }
            }
          }
        }
      }
    }

    AnimatedVisibility(visible = state.setupErrorResId != null) {
      state.setupErrorResId?.let { errorId ->
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = ErrorRoseSoft,
          border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(errorId),
            style = MaterialTheme.typography.bodyMedium,
            color = ErrorRose,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }
    }

    Button(
      onClick = onStartGame,
      shape = MaterialTheme.shapes.medium,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = TeamOneAccent,
          contentColor = ObsidianBackground,
        ),
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("start_game_button"),
    ) {
      Icon(
        imageVector = Icons.Filled.PlayArrow,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.start_game),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun GroupHeaderInputCell(
  label: String,
  value: String,
  placeholder: String,
  accentColor: Color,
  onValueChange: (String) -> Unit,
  keyboardOptions: KeyboardOptions,
  keyboardActions: KeyboardActions,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.background(ObsidianSurfaceElevated),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(accentColor))
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = accentColor,
      )
      Surface(
        shape = MaterialTheme.shapes.small,
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        BasicTextField(
          value = value,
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
              .padding(horizontal = 8.dp, vertical = 10.dp)
              .testTag(testTag),
          decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
              if (value.isEmpty()) {
                Text(
                  text = placeholder,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextMuted,
                  textAlign = TextAlign.Center,
                )
              }
              innerTextField()
            }
          },
        )
      }
    }
  }
}

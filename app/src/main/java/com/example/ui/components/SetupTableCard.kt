package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DEFAULT_ANIMAL_NAMES
import com.example.model.ScoreboardUiState
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ErrorRoseSoft
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TeamOneAccent
import com.example.ui.theme.TeamTwoAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.toPersianDigits

@Composable
fun SetupTableSection(
  state: ScoreboardUiState,
  onGroupOneAnimalSelect: (String) -> Unit,
  onGroupTwoAnimalSelect: (String) -> Unit,
  onSwapGroupNames: () -> Unit,
  onTargetScoreChange: (Int) -> Unit,
  onStartGame: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = stringResource(R.string.setup_card_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
      Text(
        text = stringResource(R.string.setup_card_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
    }

    // Minimal 2-column table with scrollable animal wheels (20 default animals)
    Surface(
      shape = MaterialTheme.shapes.large,
      color = ObsidianSurface,
      border = BorderStroke(1.dp, ObsidianBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Minimal table column headers
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.width(52.dp)
                .fillMaxHeight()
                .background(ObsidianSurfaceElevated)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.round_column_header),
              style = MaterialTheme.typography.labelMedium,
              color = TextMuted,
            )
          }

          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

          Column(
            modifier = Modifier.weight(1f).background(ObsidianSurfaceElevated),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(TeamOneAccent))
            Text(
              text = stringResource(R.string.group_one_label),
              style = MaterialTheme.typography.labelMedium,
              color = TeamOneAccent,
              modifier = Modifier.padding(vertical = 10.dp),
            )
          }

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
                  Modifier.size(28.dp)
                    .clip(CircleShape)
                    .background(ObsidianSurfaceHigh)
                    .border(1.dp, ObsidianBorder, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  painter = painterResource(R.drawable.ic_swap),
                  contentDescription = stringResource(R.string.swap_groups),
                  tint = TextSecondary,
                  modifier = Modifier.size(15.dp),
                )
              }
            }
          }

          Column(
            modifier = Modifier.weight(1f).background(ObsidianSurfaceElevated),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(TeamTwoAccent))
            Text(
              text = stringResource(R.string.group_two_label),
              style = MaterialTheme.typography.labelMedium,
              color = TeamTwoAccent,
              modifier = Modifier.padding(vertical = 10.dp),
            )
          }
        }

        HorizontalDivider(thickness = 1.dp, color = ObsidianBorder)

        // Animal Name Scrollable Wheels Row
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier.width(52.dp).fillMaxHeight(),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = 1.toPersianDigits(),
              style = MaterialTheme.typography.labelLarge,
              color = TextMuted.copy(alpha = 0.6f),
            )
          }

          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

          Box(
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            AnimalWheelCell(
              selectedAnimal = state.groupOneName,
              onSelectAnimal = onGroupOneAnimalSelect,
              accentColor = TeamOneAccent,
              testTag = "group_one_animal_wheel",
            )
          }

          VerticalDivider(thickness = 1.dp, color = ObsidianBorder)

          Box(
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            AnimalWheelCell(
              selectedAnimal = state.groupTwoName,
              onSelectAnimal = onGroupTwoAnimalSelect,
              accentColor = TeamTwoAccent,
              testTag = "group_two_animal_wheel",
            )
          }
        }
      }
    }

    // Minimal Target Final Score Scroll Picker Card (no presets, no keyboard)
    Surface(
      shape = MaterialTheme.shapes.large,
      color = ObsidianSurface,
      border = BorderStroke(1.dp, ObsidianBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_flag_target),
              contentDescription = null,
              tint = TeamOneAccent,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.target_score_label),
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )
          }

          Text(
            text =
              stringResource(
                R.string.selected_target_value,
                state.setupTargetScore.toPersianDigits(),
              ),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TeamOneAccent,
            modifier = Modifier.testTag("selected_target_label"),
          )
        }

        MultiDigitTargetWheelPicker(
          value = state.setupTargetScore,
          onValueChange = onTargetScoreChange,
          accentColor = TeamOneAccent,
        )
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
            style = MaterialTheme.typography.bodySmall,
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
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("start_game_button"),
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
private fun AnimalWheelCell(
  selectedAnimal: String,
  onSelectAnimal: (String) -> Unit,
  accentColor: Color,
  testTag: String,
) {
  val selectedIndex = DEFAULT_ANIMAL_NAMES.indexOf(selectedAnimal).coerceAtLeast(0)
  MinimalWheelPicker(
    items = DEFAULT_ANIMAL_NAMES,
    selectedIndex = selectedIndex,
    onSelectedIndexChange = { idx ->
      DEFAULT_ANIMAL_NAMES.getOrNull(idx)?.let(onSelectAnimal)
    },
    labelProvider = { it },
    accentColor = accentColor,
    itemHeight = 40.dp,
    visibleCount = 3,
    selectedTextStyle = MaterialTheme.typography.titleMedium,
    unselectedTextStyle = MaterialTheme.typography.bodySmall,
    testTag = testTag,
    modifier = Modifier.fillMaxWidth(),
  )
}

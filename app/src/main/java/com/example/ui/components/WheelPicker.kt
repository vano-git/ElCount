package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.MAX_ROUND_SCORE
import com.example.model.MIN_ROUND_SCORE
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.formatSignedPersian
import com.example.util.toPersianDigits
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> MinimalWheelPicker(
  items: List<T>,
  selectedIndex: Int,
  onSelectedIndexChange: (Int) -> Unit,
  labelProvider: (T) -> String,
  modifier: Modifier = Modifier,
  accentColor: Color = TextPrimary,
  itemHeight: Dp = 42.dp,
  visibleCount: Int = 3,
  selectedTextStyle: TextStyle = MaterialTheme.typography.titleLarge,
  unselectedTextStyle: TextStyle = MaterialTheme.typography.bodyMedium,
  itemColorProvider: ((T, Boolean) -> Color)? = null,
  testTag: String = "wheel_picker",
) {
  val safeSelectedIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
  val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeSelectedIndex)
  val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
  val coroutineScope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current
  val currentOnSelect by rememberUpdatedState(onSelectedIndexChange)

  val centerIndex by remember {
    derivedStateOf {
      val layoutInfo = listState.layoutInfo
      val visible = layoutInfo.visibleItemsInfo
      if (visible.isEmpty()) {
        safeSelectedIndex
      } else {
        val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
        visible.minByOrNull { item ->
          abs((item.offset + item.size / 2) - viewportCenter)
        }?.index ?: safeSelectedIndex
      }
    }
  }

  LaunchedEffect(listState) {
    snapshotFlow { centerIndex }
      .distinctUntilChanged()
      .collect { idx ->
        if (idx in items.indices) {
          if (listState.isScrollInProgress) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          }
          currentOnSelect(idx)
        }
      }
  }

  LaunchedEffect(safeSelectedIndex) {
    if (!listState.isScrollInProgress && centerIndex != safeSelectedIndex && safeSelectedIndex in items.indices) {
      listState.animateScrollToItem(safeSelectedIndex)
    }
  }

  val totalHeight = itemHeight * visibleCount
  val verticalPadding = itemHeight * ((visibleCount - 1) / 2)

  Box(
    modifier = modifier.height(totalHeight),
    contentAlignment = Alignment.Center,
  ) {
    // Minimal centered indicator band
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = ObsidianSurfaceHigh.copy(alpha = 0.55f),
      border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth().height(itemHeight),
    ) {}

    LazyColumn(
      state = listState,
      flingBehavior = snapFlingBehavior,
      contentPadding = PaddingValues(vertical = verticalPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth().height(totalHeight).testTag(testTag),
    ) {
      itemsIndexed(items) { index, item ->
        val isCentered = index == centerIndex
        val distance = abs(index - centerIndex)
        val alpha =
          when (distance) {
            0 -> 1f
            1 -> 0.42f
            else -> 0.18f
          }
        val textColor =
          itemColorProvider?.invoke(item, isCentered)
            ?: if (isCentered) accentColor else TextMuted

        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(itemHeight)
              .clip(RoundedCornerShape(8.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
              ) {
                coroutineScope.launch { listState.animateScrollToItem(index) }
              }
              .alpha(alpha),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = labelProvider(item),
            style = if (isCentered) selectedTextStyle else unselectedTextStyle,
            fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Normal,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
        }
      }
    }
  }
}

@Composable
fun MultiDigitTargetWheelPicker(
  value: Int,
  onValueChange: (Int) -> Unit,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val clamped = value.coerceIn(0, 9999)
  val thousands = (clamped / 1000) % 10
  val hundreds = (clamped / 100) % 10
  val tens = (clamped / 10) % 10
  val ones = clamped % 10
  val digits = remember { (0..9).toList() }

  // Numbers are always ordered left-to-right (thousands -> hundreds -> tens -> ones)
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Row(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MinimalWheelPicker(
        items = digits,
        selectedIndex = thousands,
        onSelectedIndexChange = { newT ->
          onValueChange(newT * 1000 + hundreds * 100 + tens * 10 + ones)
        },
        labelProvider = { it.toPersianDigits() },
        accentColor = accentColor,
        itemHeight = 40.dp,
        visibleCount = 3,
        testTag = "target_thousands_wheel",
        modifier = Modifier.weight(1f),
      )
      MinimalWheelPicker(
        items = digits,
        selectedIndex = hundreds,
        onSelectedIndexChange = { newH ->
          onValueChange(thousands * 1000 + newH * 100 + tens * 10 + ones)
        },
        labelProvider = { it.toPersianDigits() },
        accentColor = accentColor,
        itemHeight = 40.dp,
        visibleCount = 3,
        testTag = "target_hundreds_wheel",
        modifier = Modifier.weight(1f),
      )
      MinimalWheelPicker(
        items = digits,
        selectedIndex = tens,
        onSelectedIndexChange = { newTen ->
          onValueChange(thousands * 1000 + hundreds * 100 + newTen * 10 + ones)
        },
        labelProvider = { it.toPersianDigits() },
        accentColor = accentColor,
        itemHeight = 40.dp,
        visibleCount = 3,
        testTag = "target_tens_wheel",
        modifier = Modifier.weight(1f),
      )
      MinimalWheelPicker(
        items = digits,
        selectedIndex = ones,
        onSelectedIndexChange = { newOne ->
          onValueChange(thousands * 1000 + hundreds * 100 + tens * 10 + newOne)
        },
        labelProvider = { it.toPersianDigits() },
        accentColor = accentColor,
        itemHeight = 40.dp,
        visibleCount = 3,
        testTag = "target_ones_wheel",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
fun SignedRoundScoreWheel(
  value: Int,
  onValueChange: (Int) -> Unit,
  accentColor: Color,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val scores = remember { (MIN_ROUND_SCORE..MAX_ROUND_SCORE).toList() }
  val selectedIndex = (value.coerceIn(MIN_ROUND_SCORE, MAX_ROUND_SCORE) - MIN_ROUND_SCORE)

  MinimalWheelPicker(
    items = scores,
    selectedIndex = selectedIndex,
    onSelectedIndexChange = { idx ->
      val nextValue = scores.getOrNull(idx) ?: 0
      onValueChange(nextValue)
    },
    labelProvider = { formatSignedPersian(it) },
    accentColor = accentColor,
    itemHeight = 38.dp,
    visibleCount = 3,
    selectedTextStyle = MaterialTheme.typography.titleLarge,
    unselectedTextStyle = MaterialTheme.typography.bodyMedium,
    itemColorProvider = { score, isCentered ->
      when {
        !isCentered -> TextMuted
        score < 0 -> ErrorRose
        score == 0 -> TextPrimary.copy(alpha = 0.75f)
        else -> accentColor
      }
    },
    testTag = testTag,
    modifier = modifier,
  )
}

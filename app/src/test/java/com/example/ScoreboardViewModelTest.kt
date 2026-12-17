package com.example

import com.example.data.InMemoryMatchStorage
import com.example.model.GamePhase
import com.example.model.WinnerResult
import com.example.util.parseScoreInput
import com.example.util.toPersianDigits
import com.example.viewmodel.ScoreboardViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreboardViewModelTest {

  @Test
  fun persianAndEnglishDigitsParseCorrectly() {
    assertEquals(125, parseScoreInput("۱۲۵"))
    assertEquals(-30, parseScoreInput("-۳۰"))
    assertEquals(-15, parseScoreInput("−15"))
    assertEquals("۲۴۰", 240.toPersianDigits())
    assertNull(parseScoreInput(""))
  }

  @Test
  fun gameFlowDeclaresWinnerWhenTargetScoreReached() {
    val vm = ScoreboardViewModel(InMemoryMatchStorage())
    vm.onGroupOneNameChange("شیرها")
    vm.onGroupTwoNameChange("عقاب‌ها")
    vm.onTargetScoreInputChange("۱۰۰")
    vm.startGame("گروه اول", "گروه دوم")

    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)

    vm.onRoundInputOneChange("۶۰")
    vm.onRoundInputTwoChange("۴۵")
    vm.submitRound()

    assertEquals(60, vm.uiState.value.groupOneTotal)
    assertEquals(45, vm.uiState.value.groupTwoTotal)
    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)

    vm.onRoundInputOneChange("۴۵")
    vm.onRoundInputTwoChange("۳۰")
    vm.submitRound()

    assertEquals(105, vm.uiState.value.groupOneTotal)
    assertEquals(75, vm.uiState.value.groupTwoTotal)
    assertEquals(GamePhase.FINISHED, vm.uiState.value.phase)
    assertEquals(WinnerResult.GROUP_ONE, vm.uiState.value.winnerResult)
    assertTrue(vm.uiState.value.showWinnerDialog)
  }

  @Test
  fun tieAtTargetAllowsTiebreakerAndResolvesWinner() {
    val vm = ScoreboardViewModel(InMemoryMatchStorage())
    vm.onTargetScoreInputChange("50")
    vm.startGame("گروه اول", "گروه دوم")

    vm.onRoundInputOneChange("50")
    vm.onRoundInputTwoChange("50")
    vm.submitRound()

    assertEquals(GamePhase.FINISHED, vm.uiState.value.phase)
    assertEquals(WinnerResult.TIE, vm.uiState.value.winnerResult)

    vm.continueTiebreaker()
    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)

    vm.onRoundInputOneChange("5")
    vm.onRoundInputTwoChange("10")
    vm.submitRound()

    assertEquals(GamePhase.FINISHED, vm.uiState.value.phase)
    assertEquals(WinnerResult.GROUP_TWO, vm.uiState.value.winnerResult)
  }

  @Test
  fun editAndDeleteRoundRecalculatesWinnerAndRenamesRounds() {
    val vm = ScoreboardViewModel(InMemoryMatchStorage())
    vm.onTargetScoreInputChange("100")
    vm.startGame("گروه اول", "گروه دوم")

    vm.onRoundInputOneChange("40")
    vm.onRoundInputTwoChange("20")
    vm.submitRound()

    vm.onRoundInputOneChange("70")
    vm.onRoundInputTwoChange("10")
    vm.submitRound()

    assertEquals(GamePhase.FINISHED, vm.uiState.value.phase)

    // Reduce round 2 score so total drops below 100
    assertTrue(vm.updateRound(roundNumber = 2, scoreOneRaw = "30", scoreTwoRaw = "10"))
    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)
    assertEquals(70, vm.uiState.value.groupOneTotal)
    assertFalse(vm.uiState.value.showWinnerDialog)

    // Delete round 1 and verify round numbering shifts cleanly
    vm.deleteRound(roundNumber = 1)
    assertEquals(1, vm.uiState.value.rounds.size)
    assertEquals(1, vm.uiState.value.rounds.first().roundNumber)
    assertEquals(30, vm.uiState.value.groupOneTotal)
  }
}

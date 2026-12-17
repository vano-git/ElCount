package com.example

import com.example.data.InMemoryMatchStorage
import com.example.model.DEFAULT_ANIMAL_NAMES
import com.example.model.GamePhase
import com.example.model.WinnerResult
import com.example.util.formatSignedPersian
import com.example.util.toPersianDigits
import com.example.viewmodel.ScoreboardViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreboardViewModelTest {

  @Test
  fun hasExactlyTwentyDistinctDefaultAnimals() {
    assertEquals(20, DEFAULT_ANIMAL_NAMES.size)
    assertEquals(20, DEFAULT_ANIMAL_NAMES.distinct().size)
  }

  @Test
  fun persianFormattingWorksForPositiveAndNegativeNumbers() {
    assertEquals("۲۴۰", 240.toPersianDigits())
    assertEquals("−۳۰", formatSignedPersian(-30))
    assertEquals("۰", formatSignedPersian(0))
  }

  @Test
  fun gameFlowSelectsAnimalsAndDeclaresWinnerWhenTargetReached() {
    val vm = ScoreboardViewModel(InMemoryMatchStorage())
    vm.onGroupOneAnimalSelect("ببر")
    vm.onGroupTwoAnimalSelect("کوسه")
    vm.onTargetScoreChange(100)
    vm.startGame()

    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)
    assertEquals("ببر", vm.uiState.value.groupOneName)
    assertEquals("کوسه", vm.uiState.value.groupTwoName)

    vm.onRoundScoreOneChange(60)
    vm.onRoundScoreTwoChange(45)
    vm.submitRound()

    assertEquals(60, vm.uiState.value.groupOneTotal)
    assertEquals(45, vm.uiState.value.groupTwoTotal)
    assertEquals(0, vm.uiState.value.roundScoreOne)
    assertEquals(0, vm.uiState.value.roundScoreTwo)
    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)

    vm.onRoundScoreOneChange(45)
    vm.onRoundScoreTwoChange(30)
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
    vm.onTargetScoreChange(50)
    vm.startGame()

    vm.onRoundScoreOneChange(50)
    vm.onRoundScoreTwoChange(50)
    vm.submitRound()

    assertEquals(GamePhase.FINISHED, vm.uiState.value.phase)
    assertEquals(WinnerResult.TIE, vm.uiState.value.winnerResult)

    vm.continueTiebreaker()
    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)

    vm.onRoundScoreOneChange(5)
    vm.onRoundScoreTwoChange(10)
    vm.submitRound()

    assertEquals(GamePhase.FINISHED, vm.uiState.value.phase)
    assertEquals(WinnerResult.GROUP_TWO, vm.uiState.value.winnerResult)
  }

  @Test
  fun editAndDeleteRoundRecalculatesWinnerAndRenumbersRounds() {
    val vm = ScoreboardViewModel(InMemoryMatchStorage())
    vm.onTargetScoreChange(100)
    vm.startGame()

    vm.onRoundScoreOneChange(40)
    vm.onRoundScoreTwoChange(20)
    vm.submitRound()

    vm.onRoundScoreOneChange(70)
    vm.onRoundScoreTwoChange(10)
    vm.submitRound()

    assertEquals(GamePhase.FINISHED, vm.uiState.value.phase)

    vm.updateRound(roundNumber = 2, scoreOne = 30, scoreTwo = 10)
    assertEquals(GamePhase.PLAYING, vm.uiState.value.phase)
    assertEquals(70, vm.uiState.value.groupOneTotal)
    assertFalse(vm.uiState.value.showWinnerDialog)

    vm.deleteRound(roundNumber = 1)
    assertEquals(1, vm.uiState.value.rounds.size)
    assertEquals(1, vm.uiState.value.rounds.first().roundNumber)
    assertEquals(30, vm.uiState.value.groupOneTotal)
  }
}

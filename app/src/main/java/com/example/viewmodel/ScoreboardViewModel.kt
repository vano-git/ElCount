package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.R
import com.example.data.InMemoryMatchStorage
import com.example.data.MatchStorage
import com.example.model.DEFAULT_ANIMAL_NAMES
import com.example.model.GamePhase
import com.example.model.MAX_ROUND_SCORE
import com.example.model.MIN_ROUND_SCORE
import com.example.model.SavedMatchData
import com.example.model.ScoreRound
import com.example.model.ScoreboardUiState
import com.example.model.WinnerResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ScoreboardViewModel(
  private val storage: MatchStorage = InMemoryMatchStorage(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(initialStateFromStorage())
  val uiState: StateFlow<ScoreboardUiState> = _uiState.asStateFlow()

  private fun initialStateFromStorage(): ScoreboardUiState {
    val saved = storage.load()
    val g1Name =
      saved.groupOneName.takeIf { it in DEFAULT_ANIMAL_NAMES } ?: DEFAULT_ANIMAL_NAMES[0]
    val g2Name =
      saved.groupTwoName.takeIf { it in DEFAULT_ANIMAL_NAMES } ?: DEFAULT_ANIMAL_NAMES[7]
    val target = saved.targetScore.coerceIn(1, 9999)
    val g1Total = saved.rounds.sumOf { it.groupOneScore }
    val g2Total = saved.rounds.sumOf { it.groupTwoScore }
    val winner =
      ScoreboardUiState.computeWinner(
        groupOneTotal = g1Total,
        groupTwoTotal = g2Total,
        targetScore = target,
        allowTiebreaker = saved.allowTiebreaker,
      )
    val resolvedPhase =
      if (saved.phase == GamePhase.SETUP) {
        GamePhase.SETUP
      } else if (winner != WinnerResult.NONE) {
        GamePhase.FINISHED
      } else {
        GamePhase.PLAYING
      }
    return ScoreboardUiState(
      phase = resolvedPhase,
      groupOneName = g1Name,
      groupTwoName = g2Name,
      setupTargetScore = target,
      targetScore = target,
      rounds = saved.rounds,
      allowTiebreaker = saved.allowTiebreaker,
      showWinnerDialog = resolvedPhase == GamePhase.FINISHED,
    )
  }

  private fun persist(state: ScoreboardUiState) {
    storage.save(
      SavedMatchData(
        phase = state.phase,
        groupOneName = state.groupOneName,
        groupTwoName = state.groupTwoName,
        targetScore = state.targetScore,
        rounds = state.rounds,
        allowTiebreaker = state.allowTiebreaker,
      )
    )
  }

  fun onGroupOneAnimalSelect(animal: String) {
    if (animal !in DEFAULT_ANIMAL_NAMES) return
    _uiState.update { state ->
      val next = state.copy(groupOneName = animal, setupErrorResId = null)
      persist(next)
      next
    }
  }

  fun onGroupTwoAnimalSelect(animal: String) {
    if (animal !in DEFAULT_ANIMAL_NAMES) return
    _uiState.update { state ->
      val next = state.copy(groupTwoName = animal, setupErrorResId = null)
      persist(next)
      next
    }
  }

  fun swapGroupNames() {
    _uiState.update { state ->
      val next =
        state.copy(
          groupOneName = state.groupTwoName,
          groupTwoName = state.groupOneName,
        )
      persist(next)
      next
    }
  }

  fun onTargetScoreChange(target: Int) {
    val clamped = target.coerceIn(0, 9999)
    _uiState.update { state ->
      state.copy(setupTargetScore = clamped, setupErrorResId = null)
    }
  }

  fun startGame() {
    val current = _uiState.value
    if (current.setupTargetScore <= 0) {
      _uiState.update { it.copy(setupErrorResId = R.string.error_invalid_target) }
      return
    }

    _uiState.update { state ->
      val next =
        state.copy(
          phase = GamePhase.PLAYING,
          targetScore = state.setupTargetScore,
          rounds = emptyList(),
          roundScoreOne = 0,
          roundScoreTwo = 0,
          setupErrorResId = null,
          roundErrorResId = null,
          showWinnerDialog = false,
          allowTiebreaker = false,
        )
      persist(next)
      next
    }
  }

  fun onRoundScoreOneChange(score: Int) {
    val clamped = score.coerceIn(MIN_ROUND_SCORE, MAX_ROUND_SCORE)
    _uiState.update { it.copy(roundScoreOne = clamped, roundErrorResId = null) }
  }

  fun onRoundScoreTwoChange(score: Int) {
    val clamped = score.coerceIn(MIN_ROUND_SCORE, MAX_ROUND_SCORE)
    _uiState.update { it.copy(roundScoreTwo = clamped, roundErrorResId = null) }
  }

  fun submitRound() {
    val current = _uiState.value
    if (current.phase != GamePhase.PLAYING) return

    if (current.roundScoreOne == 0 && current.roundScoreTwo == 0) {
      _uiState.update { it.copy(roundErrorResId = R.string.error_empty_round) }
      return
    }

    val newRound =
      ScoreRound(
        roundNumber = current.rounds.size + 1,
        groupOneScore = current.roundScoreOne,
        groupTwoScore = current.roundScoreTwo,
      )
    val updatedRounds = current.rounds + newRound
    val g1Total = updatedRounds.sumOf { it.groupOneScore }
    val g2Total = updatedRounds.sumOf { it.groupTwoScore }
    val winner =
      ScoreboardUiState.computeWinner(
        groupOneTotal = g1Total,
        groupTwoTotal = g2Total,
        targetScore = current.targetScore,
        allowTiebreaker = current.allowTiebreaker,
      )
    val nextPhase = if (winner != WinnerResult.NONE) GamePhase.FINISHED else GamePhase.PLAYING

    _uiState.update { state ->
      val next =
        state.copy(
          phase = nextPhase,
          rounds = updatedRounds,
          roundScoreOne = 0,
          roundScoreTwo = 0,
          roundErrorResId = null,
          showWinnerDialog = nextPhase == GamePhase.FINISHED,
        )
      persist(next)
      next
    }
  }

  fun openEditRound(round: ScoreRound) {
    _uiState.update { it.copy(editingRound = round) }
  }

  fun dismissEditRound() {
    _uiState.update { it.copy(editingRound = null) }
  }

  fun updateRound(roundNumber: Int, scoreOne: Int, scoreTwo: Int) {
    val s1 = scoreOne.coerceIn(MIN_ROUND_SCORE, MAX_ROUND_SCORE)
    val s2 = scoreTwo.coerceIn(MIN_ROUND_SCORE, MAX_ROUND_SCORE)
    _uiState.update { state ->
      val updatedRounds =
        state.rounds.map { round ->
          if (round.roundNumber == roundNumber) {
            round.copy(groupOneScore = s1, groupTwoScore = s2)
          } else {
            round
          }
        }
      recalculatePhaseAndPersist(state.copy(rounds = updatedRounds, editingRound = null))
    }
  }

  fun deleteRound(roundNumber: Int) {
    _uiState.update { state ->
      val filtered =
        state.rounds
          .filterNot { it.roundNumber == roundNumber }
          .mapIndexed { index, round -> round.copy(roundNumber = index + 1) }
      recalculatePhaseAndPersist(state.copy(rounds = filtered, editingRound = null))
    }
  }

  private fun recalculatePhaseAndPersist(state: ScoreboardUiState): ScoreboardUiState {
    val g1Total = state.rounds.sumOf { it.groupOneScore }
    val g2Total = state.rounds.sumOf { it.groupTwoScore }
    val winner =
      ScoreboardUiState.computeWinner(
        groupOneTotal = g1Total,
        groupTwoTotal = g2Total,
        targetScore = state.targetScore,
        allowTiebreaker = state.allowTiebreaker,
      )
    val nextPhase = if (winner != WinnerResult.NONE) GamePhase.FINISHED else GamePhase.PLAYING
    val next =
      state.copy(
        phase = nextPhase,
        showWinnerDialog = nextPhase == GamePhase.FINISHED,
      )
    persist(next)
    return next
  }

  fun continueTiebreaker() {
    _uiState.update { state ->
      val next =
        state.copy(
          phase = GamePhase.PLAYING,
          allowTiebreaker = true,
          showWinnerDialog = false,
        )
      persist(next)
      next
    }
  }

  fun showWinnerModal() {
    _uiState.update { it.copy(showWinnerDialog = true) }
  }

  fun dismissWinnerModal() {
    _uiState.update { it.copy(showWinnerDialog = false) }
  }

  fun rematch() {
    _uiState.update { state ->
      val next =
        state.copy(
          phase = GamePhase.PLAYING,
          rounds = emptyList(),
          roundScoreOne = 0,
          roundScoreTwo = 0,
          roundErrorResId = null,
          editingRound = null,
          showWinnerDialog = false,
          showResetConfirm = false,
          allowTiebreaker = false,
        )
      persist(next)
      next
    }
  }

  fun requestNewGameSetup() {
    val current = _uiState.value
    if (current.rounds.isNotEmpty() && current.phase == GamePhase.PLAYING) {
      _uiState.update { it.copy(showResetConfirm = true) }
    } else {
      confirmNewGameSetup()
    }
  }

  fun dismissResetConfirm() {
    _uiState.update { it.copy(showResetConfirm = false) }
  }

  fun confirmNewGameSetup() {
    _uiState.update { state ->
      val next =
        state.copy(
          phase = GamePhase.SETUP,
          setupTargetScore = state.targetScore,
          rounds = emptyList(),
          roundScoreOne = 0,
          roundScoreTwo = 0,
          setupErrorResId = null,
          roundErrorResId = null,
          editingRound = null,
          showWinnerDialog = false,
          showResetConfirm = false,
          allowTiebreaker = false,
        )
      persist(next)
      next
    }
  }

  class Factory(private val storage: MatchStorage) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ScoreboardViewModel(storage) as T
    }
  }
}

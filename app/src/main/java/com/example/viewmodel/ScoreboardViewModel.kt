package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.R
import com.example.data.InMemoryMatchStorage
import com.example.data.MatchStorage
import com.example.model.GamePhase
import com.example.model.SavedMatchData
import com.example.model.ScoreRound
import com.example.model.ScoreboardUiState
import com.example.model.WinnerResult
import com.example.util.normalizeDigits
import com.example.util.parseScoreInput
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
    val g1Total = saved.rounds.sumOf { it.groupOneScore }
    val g2Total = saved.rounds.sumOf { it.groupTwoScore }
    val winner =
      ScoreboardUiState.computeWinner(
        groupOneTotal = g1Total,
        groupTwoTotal = g2Total,
        targetScore = saved.targetScore,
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
      groupOneName = saved.groupOneName,
      groupTwoName = saved.groupTwoName,
      targetScoreInput = saved.targetScore.toString(),
      targetScore = saved.targetScore,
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

  fun onGroupOneNameChange(value: String) {
    _uiState.update { state ->
      val next = state.copy(groupOneName = value.take(28), setupErrorResId = null)
      persist(next)
      next
    }
  }

  fun onGroupTwoNameChange(value: String) {
    _uiState.update { state ->
      val next = state.copy(groupTwoName = value.take(28), setupErrorResId = null)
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

  fun onTargetScoreInputChange(value: String) {
    val sanitized = value.normalizeDigits().filter { it.isDigit() }.take(6)
    _uiState.update { state ->
      state.copy(targetScoreInput = sanitized, setupErrorResId = null)
    }
  }

  fun selectPresetTarget(target: Int) {
    _uiState.update { state ->
      state.copy(targetScoreInput = target.toString(), setupErrorResId = null)
    }
  }

  fun startGame(defaultGroupOne: String, defaultGroupTwo: String) {
    val current = _uiState.value
    val parsedTarget = parseScoreInput(current.targetScoreInput)
    if (parsedTarget == null || parsedTarget <= 0) {
      _uiState.update { it.copy(setupErrorResId = R.string.error_invalid_target) }
      return
    }

    val resolvedOne = current.groupOneName.trim().ifEmpty { defaultGroupOne }
    val resolvedTwo = current.groupTwoName.trim().ifEmpty { defaultGroupTwo }

    _uiState.update { state ->
      val next =
        state.copy(
          phase = GamePhase.PLAYING,
          groupOneName = resolvedOne,
          groupTwoName = resolvedTwo,
          targetScore = parsedTarget,
          rounds = emptyList(),
          roundInputOne = "",
          roundInputTwo = "",
          setupErrorResId = null,
          roundErrorResId = null,
          showWinnerDialog = false,
          allowTiebreaker = false,
        )
      persist(next)
      next
    }
  }

  fun onRoundInputOneChange(value: String) {
    val filtered = sanitizeSignedScoreInput(value)
    _uiState.update { it.copy(roundInputOne = filtered, roundErrorResId = null) }
  }

  fun onRoundInputTwoChange(value: String) {
    val filtered = sanitizeSignedScoreInput(value)
    _uiState.update { it.copy(roundInputTwo = filtered, roundErrorResId = null) }
  }

  fun submitRound() {
    val current = _uiState.value
    if (current.phase != GamePhase.PLAYING) return

    val rawOne = current.roundInputOne.trim()
    val rawTwo = current.roundInputTwo.trim()
    if (rawOne.isEmpty() && rawTwo.isEmpty()) {
      _uiState.update { it.copy(roundErrorResId = R.string.error_empty_round) }
      return
    }

    val scoreOne = if (rawOne.isEmpty()) 0 else parseScoreInput(rawOne)
    val scoreTwo = if (rawTwo.isEmpty()) 0 else parseScoreInput(rawTwo)
    if (scoreOne == null || scoreTwo == null) {
      _uiState.update { it.copy(roundErrorResId = R.string.error_invalid_score) }
      return
    }

    val newRound =
      ScoreRound(
        roundNumber = current.rounds.size + 1,
        groupOneScore = scoreOne,
        groupTwoScore = scoreTwo,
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
          roundInputOne = "",
          roundInputTwo = "",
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

  fun updateRound(roundNumber: Int, scoreOneRaw: String, scoreTwoRaw: String): Boolean {
    val scoreOne = if (scoreOneRaw.trim().isEmpty()) 0 else parseScoreInput(scoreOneRaw)
    val scoreTwo = if (scoreTwoRaw.trim().isEmpty()) 0 else parseScoreInput(scoreTwoRaw)
    if (scoreOne == null || scoreTwo == null) {
      return false
    }

    _uiState.update { state ->
      val updatedRounds =
        state.rounds.map { round ->
          if (round.roundNumber == roundNumber) {
            round.copy(groupOneScore = scoreOne, groupTwoScore = scoreTwo)
          } else {
            round
          }
        }
      recalculatePhaseAndPersist(state.copy(rounds = updatedRounds, editingRound = null))
    }
    return true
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
          roundInputOne = "",
          roundInputTwo = "",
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
          rounds = emptyList(),
          roundInputOne = "",
          roundInputTwo = "",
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

  private fun sanitizeSignedScoreInput(raw: String): String {
    val normalized = raw.normalizeDigits()
    val sb = StringBuilder()
    normalized.forEachIndexed { index, ch ->
      when {
        ch.isDigit() && sb.length < 6 -> sb.append(ch)
        ch == '-' && index == 0 && sb.isEmpty() -> sb.append('-')
      }
    }
    return sb.toString()
  }

  class Factory(private val storage: MatchStorage) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ScoreboardViewModel(storage) as T
    }
  }
}

package com.example.model

val DEFAULT_ANIMAL_NAMES: List<String> =
  listOf(
    "شیر",
    "ببر",
    "پلنگ",
    "یوز",
    "گرگ",
    "روباه",
    "خرس",
    "عقاب",
    "شاهین",
    "جغد",
    "کوسه",
    "دلفین",
    "نهنگ",
    "اسب",
    "گوزن",
    "فیل",
    "پاندا",
    "پنگوئن",
    "عقرب",
    "طوطی",
  )

const val MIN_ROUND_SCORE = -100
const val MAX_ROUND_SCORE = 500

enum class GamePhase {
  SETUP,
  PLAYING,
  FINISHED,
}

enum class WinnerResult {
  NONE,
  GROUP_ONE,
  GROUP_TWO,
  TIE,
}

data class ScoreRound(
  val roundNumber: Int,
  val groupOneScore: Int,
  val groupTwoScore: Int,
)

data class SavedMatchData(
  val phase: GamePhase = GamePhase.SETUP,
  val groupOneName: String = DEFAULT_ANIMAL_NAMES[0],
  val groupTwoName: String = DEFAULT_ANIMAL_NAMES[7],
  val targetScore: Int = 100,
  val rounds: List<ScoreRound> = emptyList(),
  val allowTiebreaker: Boolean = false,
)

data class ScoreboardUiState(
  val phase: GamePhase = GamePhase.SETUP,
  val groupOneName: String = DEFAULT_ANIMAL_NAMES[0],
  val groupTwoName: String = DEFAULT_ANIMAL_NAMES[7],
  val setupTargetScore: Int = 100,
  val targetScore: Int = 100,
  val rounds: List<ScoreRound> = emptyList(),
  val roundScoreOne: Int = 0,
  val roundScoreTwo: Int = 0,
  val setupErrorResId: Int? = null,
  val roundErrorResId: Int? = null,
  val editingRound: ScoreRound? = null,
  val showWinnerDialog: Boolean = false,
  val showResetConfirm: Boolean = false,
  val allowTiebreaker: Boolean = false,
) {
  val groupOneTotal: Int
    get() = rounds.sumOf { it.groupOneScore }

  val groupTwoTotal: Int
    get() = rounds.sumOf { it.groupTwoScore }

  val winnerResult: WinnerResult
    get() =
      computeWinner(
        groupOneTotal = groupOneTotal,
        groupTwoTotal = groupTwoTotal,
        targetScore = targetScore,
        allowTiebreaker = allowTiebreaker,
      )

  val leadingGroup: WinnerResult
    get() =
      when {
        groupOneTotal > groupTwoTotal -> WinnerResult.GROUP_ONE
        groupTwoTotal > groupOneTotal -> WinnerResult.GROUP_TWO
        rounds.isNotEmpty() -> WinnerResult.TIE
        else -> WinnerResult.NONE
      }

  companion object {
    fun computeWinner(
      groupOneTotal: Int,
      groupTwoTotal: Int,
      targetScore: Int,
      allowTiebreaker: Boolean,
    ): WinnerResult {
      if (targetScore <= 0) return WinnerResult.NONE
      val g1Reached = groupOneTotal >= targetScore
      val g2Reached = groupTwoTotal >= targetScore
      if (!g1Reached && !g2Reached) return WinnerResult.NONE

      return when {
        groupOneTotal > groupTwoTotal -> WinnerResult.GROUP_ONE
        groupTwoTotal > groupOneTotal -> WinnerResult.GROUP_TWO
        allowTiebreaker -> WinnerResult.NONE
        else -> WinnerResult.TIE
      }
    }
  }
}

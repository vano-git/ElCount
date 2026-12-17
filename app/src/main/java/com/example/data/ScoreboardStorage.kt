package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.GamePhase
import com.example.model.SavedMatchData
import com.example.model.ScoreRound
import org.json.JSONArray
import org.json.JSONObject

interface MatchStorage {
  fun load(): SavedMatchData
  fun save(data: SavedMatchData)
  fun clear()
}

class PrefsMatchStorage(context: Context) : MatchStorage {
  private val prefs: SharedPreferences =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  override fun load(): SavedMatchData {
    val raw = prefs.getString(KEY_MATCH, null) ?: return SavedMatchData()
    return try {
      val json = JSONObject(raw)
      val phaseName = json.optString("phase", GamePhase.SETUP.name)
      val phase = runCatching { GamePhase.valueOf(phaseName) }.getOrDefault(GamePhase.SETUP)
      val groupOneName = json.optString("groupOneName", "")
      val groupTwoName = json.optString("groupTwoName", "")
      val targetScore = json.optInt("targetScore", 100).coerceAtLeast(1)
      val allowTiebreaker = json.optBoolean("allowTiebreaker", false)
      val roundsJson = json.optJSONArray("rounds") ?: JSONArray()
      val rounds = buildList {
        for (i in 0 until roundsJson.length()) {
          val item = roundsJson.optJSONObject(i) ?: continue
          add(
            ScoreRound(
              roundNumber = i + 1,
              groupOneScore = item.optInt("g1", 0),
              groupTwoScore = item.optInt("g2", 0),
            )
          )
        }
      }
      SavedMatchData(
        phase = phase,
        groupOneName = groupOneName,
        groupTwoName = groupTwoName,
        targetScore = targetScore,
        rounds = rounds,
        allowTiebreaker = allowTiebreaker,
      )
    } catch (_: Exception) {
      SavedMatchData()
    }
  }

  override fun save(data: SavedMatchData) {
    val roundsArray = JSONArray()
    data.rounds.forEach { round ->
      roundsArray.put(
        JSONObject().apply {
          put("g1", round.groupOneScore)
          put("g2", round.groupTwoScore)
        }
      )
    }
    val root =
      JSONObject().apply {
        put("phase", data.phase.name)
        put("groupOneName", data.groupOneName)
        put("groupTwoName", data.groupTwoName)
        put("targetScore", data.targetScore)
        put("allowTiebreaker", data.allowTiebreaker)
        put("rounds", roundsArray)
      }
    prefs.edit().putString(KEY_MATCH, root.toString()).apply()
  }

  override fun clear() {
    prefs.edit().remove(KEY_MATCH).apply()
  }

  private companion object {
    const val PREFS_NAME = "emtiaz_shomar_match_prefs"
    const val KEY_MATCH = "active_match_json"
  }
}

class InMemoryMatchStorage : MatchStorage {
  private var data: SavedMatchData = SavedMatchData()

  override fun load(): SavedMatchData = data

  override fun save(data: SavedMatchData) {
    this.data = data
  }

  override fun clear() {
    this.data = SavedMatchData()
  }
}

package com.sregfenterprises.corruptchairman.season

import android.util.Log
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import kotlinx.coroutines.flow.first

class SeasonTransitionManager(
    private val clubRepository: ClubRepository,
    private val fixtureRepository: FixtureRepository,
    private val calendar: GameCalendarManager
) {

    /**
     * SINGLE ENTRY POINT
     * Call ONCE when season ends
     */
    suspend fun endSeasonAndTransition() {
        Log.e("SEASON", "==============================")
        Log.e("SEASON", "🚨 ENDING SEASON 🚨")
        Log.e("SEASON", "==============================")

        // 1️⃣ Reset club season stats
        resetClubSeasonStats()

        // 2️⃣ Remove old fixtures
        clearFixtures()

        // 3️⃣ Reset calendar to preseason start
        resetCalendarForNewSeason()

        // 4️⃣ Fixture generation intentionally deferred
        Log.w("SEASON", "⚠️ Fixture generation not yet wired")

        Log.e("SEASON", "✅ SEASON TRANSITION COMPLETE")
    }

    private suspend fun resetClubSeasonStats() {
        Log.d("SEASON", "Resetting club season stats")

        val clubs = clubRepository.getAllClubs().first()

        clubs.forEach { club ->
            club.played = 0
            club.won = 0
            club.drawn = 0
            club.lost = 0
            club.goalsFor = 0
            club.goalsAgainst = 0
            club.points = 0
        }

        clubRepository.updateClubs(clubs)

        Log.d("SEASON", "Club stats reset complete")
    }

    private suspend fun clearFixtures() {
        Log.d("SEASON", "Deleting all fixtures")
        fixtureRepository.deleteAllFixtures()
    }

    private fun resetCalendarForNewSeason() {
        Log.d("SEASON", "Resetting calendar using GameCalendarManager")

        // ✅ ONLY method that actually exists
        calendar.resetSeason()
    }
}

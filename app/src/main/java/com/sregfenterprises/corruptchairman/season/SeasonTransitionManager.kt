package com.sregfenterprises.corruptchairman.season

import android.util.Log
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.leaguetables.LeagueTableGenerator
import kotlinx.coroutines.flow.first

class SeasonTransitionManager(
    private val clubRepository: ClubRepository,
    private val fixtureRepository: FixtureRepository,
    private val calendar: GameCalendarManager
) {

    /**
     * SINGLE ENTRY POINT
     * Called once at season end
     */
    suspend fun endSeasonAndTransition() {
        Log.e("SEASON", "==============================")
        Log.e("SEASON", "🚨 ENDING SEASON 🚨")
        Log.e("SEASON", "==============================")

        // 1️⃣ Promotions & relegations
        handlePromotionsAndRelegations()

        // 2️⃣ Clear fixtures
        clearFixtures()

        // 3️⃣ Reset calendar to preseason
        resetCalendarForNewSeason()

        // 4️⃣ Generate new season fixtures
        generateNewFixtures()

        Log.e("SEASON", "✅ SEASON TRANSITION COMPLETE")
    }

    private suspend fun handlePromotionsAndRelegations() {
        Log.d("SEASON", "Applying promotions and relegations...")

        // Load all clubs
        val clubs = clubRepository.getAllClubs().first()

        // Reset seasonal stats
        clubs.forEach { club ->
            club.played = 0
            club.won = 0
            club.drawn = 0
            club.lost = 0
            club.goalsFor = 0
            club.goalsAgainst = 0
            club.points = 0
        }

        // TODO: Implement real promotion/relegation logic using LeagueTableGenerator
        // Example: top 2 clubs promoted, bottom 2 relegated

        clubRepository.updateClubs(clubs)

        Log.d("SEASON", "Promotions & relegations applied")
    }

    private suspend fun clearFixtures() {
        Log.d("SEASON", "Clearing all fixtures")
        fixtureRepository.deleteAllFixtures()
    }

    private fun resetCalendarForNewSeason() {
        Log.d("SEASON", "Resetting calendar to preseason start")
        calendar.resetSeason() // ✅ updated to match GameCalendarManager
    }

    private suspend fun generateNewFixtures() {
        Log.d("SEASON", "Generating new season fixtures")
        // TODO: Implement fixture generation logic here
        // Example: fixtureRepository.generateFixturesForSeason(nextSeason)
    }
}

package com.sregfenterprises.corruptchairman.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Fixture
import com.sregfenterprises.corruptchairman.model.FixtureSimulator
import com.sregfenterprises.corruptchairman.season.SeasonTransitionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class LeagueFixturesViewModel(
    private val fixtureRepository: FixtureRepository,
    private val calendar: GameCalendarManager,
    private val seasonTransitionManager: SeasonTransitionManager // NEW: manage season transitions
) : ViewModel() {

    private val _allFixtures = MutableStateFlow<List<Fixture>>(emptyList())
    val allFixtures: StateFlow<List<Fixture>> = _allFixtures

    private val _isSimulating = MutableStateFlow(false)
    val isSimulating: StateFlow<Boolean> get() = _isSimulating

    private val _seasonEnded = MutableStateFlow(false)
    val seasonEnded: StateFlow<Boolean> = _seasonEnded

    init {
        loadAllFixtures()
    }

    fun loadAllFixtures() {
        viewModelScope.launch {
            val fixtures = fixtureRepository.getAllFixtures().first()
            _allFixtures.value = fixtures.sortedBy { it.date }

            Log.d("SEASON_DEBUG", "==============================")
            Log.d("SEASON_DEBUG", "TOTAL FIXTURES LOADED = ${fixtures.size}")
            Log.d("SEASON_DEBUG", "EARLIEST FIXTURE = ${fixtures.minByOrNull { it.date }?.date}")
            Log.d("SEASON_DEBUG", "LATEST FIXTURE = ${fixtures.maxByOrNull { it.date }?.date}")
            Log.d("SEASON_DEBUG", "==============================")
        }
    }

    fun simulateTodayFixtures() {
        viewModelScope.launch {
            if (_isSimulating.value || _seasonEnded.value) {
                Log.d("SEASON_DEBUG", "Simulation blocked – season already ended or running")
                return@launch
            }

            _isSimulating.value = true
            val today = calendar.getCurrentDate()
            Log.d("SEASON_DEBUG", "TODAY = $today")

            val todaysFixtures = _allFixtures.value.filter { !it.played && it.date == today }
            Log.d("SEASON_DEBUG", "UNPLAYED FIXTURES TODAY = ${todaysFixtures.size}")

            // Simulate today's fixtures
            val simulated = FixtureSimulator.simulateFixtures(todaysFixtures)
            simulated.forEach { fixtureRepository.updateFixture(it) }

            // Reload all fixtures to update state
            val refreshed = fixtureRepository.getAllFixtures().first()
            _allFixtures.value = refreshed.sortedBy { it.date }

            val unplayed = refreshed.filter { !it.played }
            val latestFixtureDate = refreshed.maxByOrNull { it.date }?.date
            Log.d("SEASON_DEBUG", "UNPLAYED FIXTURES TOTAL = ${unplayed.size}")
            Log.d("SEASON_DEBUG", "LATEST FIXTURE DATE = $latestFixtureDate")
            Log.d("SEASON_DEBUG", "CURRENT MONTH = ${today.month}")

            val shouldEnd = shouldEndSeason(refreshed, today)
            Log.d("SEASON_DEBUG", "SHOULD END SEASON = $shouldEnd")

            if (shouldEnd) {
                Log.e("SEASON_DEBUG", "🛑🛑🛑 SEASON END CONFIRMED 🛑🛑🛑")
                _seasonEnded.value = true
                _isSimulating.value = false

                // 🚀 Trigger full season transition
                viewModelScope.launch {
                    seasonTransitionManager.endSeasonAndTransition()
                    // Reload fixtures after new season is generated
                    loadAllFixtures()
                    _seasonEnded.value = false
                }

                return@launch
            }

            // Only advance day if season NOT ended
            calendar.advanceDay {}
            _isSimulating.value = false
        }
    }

    private fun shouldEndSeason(
        allFixtures: List<Fixture>,
        currentDate: LocalDate
    ): Boolean {
        val allPlayed = allFixtures.all { it.played }
        val isJuneOrLater = currentDate.monthValue >= 6
        Log.d("SEASON_DEBUG", "CHECK -> allPlayed=$allPlayed | isJuneOrLater=$isJuneOrLater")
        return allPlayed && isJuneOrLater
    }

    /**
     * Reset the season manually (optional helper)
     */
    fun resetSeason() {
        _seasonEnded.value = false
        calendar.resetSeason()
        loadAllFixtures()
    }
}

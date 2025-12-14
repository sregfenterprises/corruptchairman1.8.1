package com.sregfenterprises.corruptchairman.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Fixture
import com.sregfenterprises.corruptchairman.model.FixtureSimulator
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LeagueFixturesViewModel(
    private val fixtureRepository: FixtureRepository,
    private val calendar: GameCalendarManager
) : ViewModel() {

    private val _allFixtures = MutableStateFlow<List<Fixture>>(emptyList())
    val allFixtures: StateFlow<List<Fixture>> = _allFixtures

    // Track if simulation is running
    private val _isSimulating = MutableStateFlow(false)
    val isSimulating: StateFlow<Boolean> get() = _isSimulating

    fun loadAllFixtures() {
        viewModelScope.launch {
            val fixtures = fixtureRepository.getAllFixtures().first()
            _allFixtures.value = fixtures.sortedBy { it.date }

            Log.d("LeagueSim", "Loaded fixtures count = ${fixtures.size}")
        }
    }

    fun simulateTodayFixtures() {
        viewModelScope.launch {
            if (_isSimulating.value) return@launch
            _isSimulating.value = true

            val today = calendar.currentDate.value
            Log.d("LeagueSim", "Today = $today")
            Log.d("LeagueSim", "Total fixtures loaded = ${_allFixtures.value.size}")

            _allFixtures.value.forEach {
                Log.d(
                    "LeagueSim",
                    "Fixture id=${it.id} date=${it.date} played=${it.played}"
                )
            }

            val todaysFixtures = _allFixtures.value.filter {
                !it.played && it.date == today
            }

            Log.d("LeagueSim", "Fixtures matching today = ${todaysFixtures.size}")

            val simulated = FixtureSimulator.simulateFixtures(todaysFixtures)
            simulated.forEach { fixtureRepository.updateFixture(it) }

            // Refresh state after simulation
            _allFixtures.value =
                fixtureRepository.getAllFixtures().first().sortedBy { it.date }

            calendar.advanceDay()
            _isSimulating.value = false
        }
    }
}

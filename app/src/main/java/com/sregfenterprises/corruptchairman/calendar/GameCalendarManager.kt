package com.sregfenterprises.corruptchairman.calendar

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.DayOfWeek
import java.time.LocalDate

class GameCalendarManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("game_calendar", Context.MODE_PRIVATE)
    private val KEY_WEEK = "current_week"
    private val KEY_DATE = "current_date"

    // Season starts on Saturday 2nd August 2025
    private val SEASON_START_DATE = LocalDate.of(2025, 8, 2)
    private val FIRST_MATCH_DATE = LocalDate.of(2025, 9, 6) // real season start (not used yet)

    // Reactive state
    private val _currentWeek: MutableStateFlow<Int>
    val currentWeek: StateFlow<Int> get() = _currentWeek

    private val _currentDate: MutableStateFlow<LocalDate>
    val currentDate: StateFlow<LocalDate> get() = _currentDate

    init {
        val savedWeek = prefs.getInt(KEY_WEEK, 0)
        val savedDateStr = prefs.getString(KEY_DATE, null)
        val savedDate = savedDateStr?.let { LocalDate.parse(it) } ?: SEASON_START_DATE

        _currentWeek = MutableStateFlow(savedWeek)
        _currentDate = MutableStateFlow(savedDate)
    }

    fun initialize() {
        if (!prefs.contains(KEY_WEEK) || !prefs.contains(KEY_DATE)) {
            _currentWeek.value = 0
            _currentDate.value = SEASON_START_DATE
            save()
        }
    }

    fun getCurrentWeek(): Int = _currentWeek.value
    fun getCurrentDate(): LocalDate = _currentDate.value

    /**
     * ✔ Advances the calendar by 1 day
     * ✔ Emits a callback so game logic can react
     * ✔ Week logic intentionally left untouched
     */
    fun advanceDay(onDayAdvanced: (LocalDate) -> Unit) {
        val nextDay = _currentDate.value.plusDays(1)

        _currentDate.value = nextDay

        // Week increases ON Saturdays (do not change yet)
        if (nextDay.dayOfWeek == DayOfWeek.SATURDAY) {
            _currentWeek.value += 0
        }

        save()

        // 🔔 Notify game logic
        onDayAdvanced(nextDay)
    }

    /**
     * Reset calendar to start of new season (used in SeasonTransitionManager)
     */
    fun resetForNewSeason() {
        _currentWeek.value = 0
        _currentDate.value = SEASON_START_DATE
        save()
    }

    fun resetSeason() {
        _currentWeek.value = 0
        _currentDate.value = SEASON_START_DATE
        save()
    }

    private fun save() {
        prefs.edit()
            .putInt(KEY_WEEK, _currentWeek.value)
            .putString(KEY_DATE, _currentDate.value.toString())
            .apply()
    }
}

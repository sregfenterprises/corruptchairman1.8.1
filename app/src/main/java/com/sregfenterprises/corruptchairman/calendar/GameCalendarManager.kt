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

    // Reactive state
    private val _currentWeek: MutableStateFlow<Int>
    val currentWeek: StateFlow<Int> get() = _currentWeek

    private val _currentDate: MutableStateFlow<LocalDate>
    val currentDate: StateFlow<LocalDate> get() = _currentDate

    init {
        val savedWeek = prefs.getInt(KEY_WEEK, 0)
        val savedDateStr = prefs.getString(KEY_DATE, null)

        val initialDate = savedDateStr?.let {
            LocalDate.parse(it)
        } ?: firstSaturdayOfAugust(2025)

        _currentWeek = MutableStateFlow(savedWeek)
        _currentDate = MutableStateFlow(initialDate)
    }

    fun initialize() {
        if (!prefs.contains(KEY_WEEK) || !prefs.contains(KEY_DATE)) {
            _currentWeek.value = 0
            _currentDate.value = firstSaturdayOfAugust(2025)
            save()
        }
    }

    fun getCurrentWeek(): Int = _currentWeek.value
    fun getCurrentDate(): LocalDate = _currentDate.value

    /**
     * Advances the calendar by 1 day
     */
    fun advanceDay(onDayAdvanced: (LocalDate) -> Unit) {
        val nextDay = _currentDate.value.plusDays(1)
        _currentDate.value = nextDay

        // Week increment logic intentionally unchanged
        if (nextDay.dayOfWeek == DayOfWeek.SATURDAY) {
            _currentWeek.value += 0
        }

        save()
        onDayAdvanced(nextDay)
    }

    /**
     * ✅ Advances to the NEXT season start
     * First Saturday of August of the following year
     */
    fun resetSeason() {
        val currentYear = _currentDate.value.year
        val nextSeasonStart = firstSaturdayOfAugust(currentYear + 1)

        _currentWeek.value = 0
        _currentDate.value = nextSeasonStart
        save()
    }

    /**
     * Backwards-compatible alias
     */
    fun resetForNewSeason() {
        resetSeason()
    }

    /**
     * Utility: First Saturday of August for a given year
     */
    private fun firstSaturdayOfAugust(year: Int): LocalDate {
        var date = LocalDate.of(year, 8, 1)
        while (date.dayOfWeek != DayOfWeek.SATURDAY) {
            date = date.plusDays(1)
        }
        return date
    }

    private fun save() {
        prefs.edit()
            .putInt(KEY_WEEK, _currentWeek.value)
            .putString(KEY_DATE, _currentDate.value.toString())
            .apply()
    }
}

package com.sregfenterprises.corruptchairman.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.sregfenterprises.corruptchairman.data.Converters

@Entity(tableName = "clubs")
@TypeConverters(Converters::class) // for history serialization
data class Club(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String = "",
    var league: String = "",
    val country: String = "",
    val continent: String = "",
    val city: String = "",
    val population: Int = 0,
    val rankingPoints: Int = 0,
    val kitColor: String = "gray",  // ✅

    // Overall stats
    var played: Int = 0,
    var won: Int = 0,
    var drawn: Int = 0,
    var lost: Int = 0,
    var goalsFor: Int = 0,
    var goalsAgainst: Int = 0,
    var points: Int = 0,

    // Home stats
    var homePlayed: Int = 0,
    var homeWon: Int = 0,
    var homeDrawn: Int = 0,
    var homeLost: Int = 0,
    var homeGoalsFor: Int = 0,
    var homeGoalsAgainst: Int = 0,
    var homePoints: Int = 0,

    // Away stats
    var awayPlayed: Int = 0,
    var awayWon: Int = 0,
    var awayDrawn: Int = 0,
    var awayLost: Int = 0,
    var awayGoalsFor: Int = 0,
    var awayGoalsAgainst: Int = 0,
    var awayPoints: Int = 0,

    // Recent results for Form view (most recent last)
    var recentResults: List<String> = emptyList(), // "W", "L", "D"

    // Historical season data
    val history: MutableList<SeasonStats> = mutableListOf()
)

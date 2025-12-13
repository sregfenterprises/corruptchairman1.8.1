package com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.leaguetables

import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture

object LeagueTableGenerator {

    /**
     * Generates a league table from a list of fixtures.
     * If `clubs` is provided, stats are applied to them.
     * Otherwise, clubs are dynamically created from fixture teams.
     *
     * Sorting order: Points → Goal Difference → Goals For → Name
     * Supports Overall, Home, and Away points sorting.
     */
    fun updateLeagueTable(
        fixtures: List<Fixture>,
        clubs: List<Club>? = null,
        mode: LeagueMode = LeagueMode.OVERALL
    ): List<Club> {

        // Build or reuse clubs list
        val leagueClubs = clubs?.map { it.copy() } ?: run {
            fixtures.flatMap { listOf(it.homeTeam, it.awayTeam) }
                .distinct()
                .map { Club(name = it) }
        }

        // Reset all stats
        leagueClubs.forEach { club ->
            // Overall
            club.played = 0
            club.won = 0
            club.drawn = 0
            club.lost = 0
            club.goalsFor = 0
            club.goalsAgainst = 0
            club.points = 0

            // Home
            club.homePlayed = 0
            club.homeWon = 0
            club.homeDrawn = 0
            club.homeLost = 0
            club.homeGoalsFor = 0
            club.homeGoalsAgainst = 0
            club.homePoints = 0

            // Away
            club.awayPlayed = 0
            club.awayWon = 0
            club.awayDrawn = 0
            club.awayLost = 0
            club.awayGoalsFor = 0
            club.awayGoalsAgainst = 0
            club.awayPoints = 0

            // Recent results
            club.recentResults = emptyList()
        }

        // Apply only played fixtures
        fixtures.filter { it.homeGoals != null && it.awayGoals != null }
            .forEach { fixture ->
                val home = leagueClubs.find { it.name == fixture.homeTeam } ?: return@forEach
                val away = leagueClubs.find { it.name == fixture.awayTeam } ?: return@forEach

                val homeGoals = fixture.homeGoals!!
                val awayGoals = fixture.awayGoals!!

                // Overall
                home.played++
                away.played++
                home.goalsFor += homeGoals
                home.goalsAgainst += awayGoals
                away.goalsFor += awayGoals
                away.goalsAgainst += homeGoals

                // Home / Away
                home.homePlayed++
                home.homeGoalsFor += homeGoals
                home.homeGoalsAgainst += awayGoals

                away.awayPlayed++
                away.awayGoalsFor += awayGoals
                away.awayGoalsAgainst += homeGoals

                when {
                    homeGoals > awayGoals -> {
                        home.won++
                        home.points += 3
                        away.lost++

                        home.homeWon++
                        home.homePoints += 3
                        away.awayLost++
                    }
                    homeGoals < awayGoals -> {
                        away.won++
                        away.points += 3
                        home.lost++

                        away.awayWon++
                        away.awayPoints += 3
                        home.homeLost++
                    }
                    else -> {
                        home.drawn++
                        away.drawn++
                        home.points++
                        away.points++

                        home.homeDrawn++
                        home.homePoints++
                        away.awayDrawn++
                        away.awayPoints++
                    }
                }

                // Recent results
                home.recentResults = home.recentResults + listOf(
                    if (homeGoals > awayGoals) "W" else if (homeGoals < awayGoals) "L" else "D"
                )
                away.recentResults = away.recentResults + listOf(
                    if (awayGoals > homeGoals) "W" else if (awayGoals < homeGoals) "L" else "D"
                )
            }

        // Sorting
        return leagueClubs.sortedWith(
            compareByDescending<Club> {
                when (mode) {
                    LeagueMode.OVERALL -> it.points
                    LeagueMode.HOME -> it.homePoints
                    LeagueMode.AWAY -> it.awayPoints
                }
            }
                .thenByDescending {
                    when (mode) {
                        LeagueMode.OVERALL -> it.goalsFor - it.goalsAgainst
                        LeagueMode.HOME -> it.homeGoalsFor - it.homeGoalsAgainst
                        LeagueMode.AWAY -> it.awayGoalsFor - it.awayGoalsAgainst
                    }
                }
                .thenByDescending {
                    when (mode) {
                        LeagueMode.OVERALL -> it.goalsFor
                        LeagueMode.HOME -> it.homeGoalsFor
                        LeagueMode.AWAY -> it.awayGoalsFor
                    }
                }
                .thenBy { it.name }
        )
    }
}

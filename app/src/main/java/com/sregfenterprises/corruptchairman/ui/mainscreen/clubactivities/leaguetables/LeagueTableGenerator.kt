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

        // Apply only played fixtures (ignore null scores)
        fixtures.filter { it.homeGoals != null && it.awayGoals != null }
            .forEach { fixture ->
                val home = leagueClubs.find { it.name == fixture.homeTeam } ?: return@forEach
                val away = leagueClubs.find { it.name == fixture.awayTeam } ?: return@forEach

                val homeGoals = fixture.homeGoals!!
                val awayGoals = fixture.awayGoals!!

                // Overall stats
                home.played += 1
                away.played += 1
                home.goalsFor += homeGoals
                home.goalsAgainst += awayGoals
                away.goalsFor += awayGoals
                away.goalsAgainst += homeGoals

                // Home/Away stats
                home.homePlayed += 1
                home.homeGoalsFor += homeGoals
                home.homeGoalsAgainst += awayGoals

                away.awayPlayed += 1
                away.awayGoalsFor += awayGoals
                away.awayGoalsAgainst += homeGoals

                // Points & W/D/L
                when {
                    homeGoals > awayGoals -> {
                        // Overall
                        home.won += 1
                        home.points += 3
                        away.lost += 1

                        // Home/Away
                        home.homeWon += 1
                        home.homePoints += 3
                        away.awayLost += 1
                        away.awayPoints += 0
                    }
                    homeGoals < awayGoals -> {
                        // Overall
                        away.won += 1
                        away.points += 3
                        home.lost += 1

                        // Home/Away
                        away.awayWon += 1
                        away.awayPoints += 3
                        home.homeLost += 1
                        home.homePoints += 0
                    }
                    else -> {
                        // Overall
                        home.drawn += 1
                        home.points += 1
                        away.drawn += 1
                        away.points += 1

                        // Home/Away
                        home.homeDrawn += 1
                        home.homePoints += 1
                        away.awayDrawn += 1
                        away.awayPoints += 1
                    }
                }

                // Recent results (most recent last)
                home.recentResults = home.recentResults + listOf(
                    if (homeGoals > awayGoals) "W" else if (homeGoals < awayGoals) "L" else "D"
                )
                away.recentResults = away.recentResults + listOf(
                    if (awayGoals > homeGoals) "W" else if (awayGoals < homeGoals) "L" else "D"
                )
            }

        // Sorting key based on mode
        return leagueClubs.sortedWith(
            compareByDescending<Club> {
                when (mode) {
                    LeagueMode.OVERALL -> it.points
                    LeagueMode.HOME -> it.homePoints
                    LeagueMode.AWAY -> it.awayPoints
                    LeagueMode.FORM -> it.points
                }
            }
                .thenByDescending {
                    when (mode) {
                        LeagueMode.OVERALL -> it.goalsFor - it.goalsAgainst
                        LeagueMode.HOME -> it.homeGoalsFor - it.homeGoalsAgainst
                        LeagueMode.AWAY -> it.awayGoalsFor - it.awayGoalsAgainst
                        LeagueMode.FORM -> it.goalsFor - it.goalsAgainst
                    }
                }
                .thenByDescending {
                    when (mode) {
                        LeagueMode.OVERALL -> it.goalsFor
                        LeagueMode.HOME -> it.homeGoalsFor
                        LeagueMode.AWAY -> it.awayGoalsFor
                        LeagueMode.FORM -> it.goalsFor
                    }
                }
                .thenBy { it.name }
        )
    }
}


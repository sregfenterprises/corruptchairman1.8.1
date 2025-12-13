package com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.leaguetables

import android.app.Activity
import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture

private const val TAG = "LEAGUE_TABLE_SCREEN"

enum class LeagueMode { OVERALL, HOME, AWAY, FORM }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LeagueTableScreen(
    leagueName: String,
    fixtureRepository: FixtureRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    LaunchedEffect(Unit) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, view)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val trimmedLeague = leagueName.trim()

    var fixtures by remember { mutableStateOf<List<Fixture>>(emptyList()) }
    var leagueTable by remember { mutableStateOf<List<Club>>(emptyList()) }
    var selectedMode by remember { mutableStateOf(LeagueMode.OVERALL) }

    var clubsFromFixtures by remember { mutableStateOf<List<Club>>(emptyList()) }

    // Fetch fixtures once
    LaunchedEffect(trimmedLeague) {
        fixtureRepository.getFixturesByLeague(trimmedLeague).collect { list ->
            fixtures = list
            if (list.isNotEmpty()) {
                clubsFromFixtures = list
                    .flatMap { listOf(it.homeTeam, it.awayTeam) }
                    .distinct()
                    .map { name -> Club(name = name) }

                leagueTable = LeagueTableGenerator.updateLeagueTable(
                    fixtures = list,
                    clubs = clubsFromFixtures,
                    mode = selectedMode
                )
            } else {
                leagueTable = emptyList()
            }
        }
    }

    // Recalculate table when mode changes
    LaunchedEffect(selectedMode, fixtures) {
        if (fixtures.isNotEmpty()) {
            leagueTable = LeagueTableGenerator.updateLeagueTable(
                fixtures = fixtures,
                clubs = clubsFromFixtures,
                mode = selectedMode
            )
        }
    }

    Row(modifier = Modifier.fillMaxSize().padding(if (isLandscape) 8.dp else 16.dp)) {

        // ------------------------
        // League Table Column
        // ------------------------
        Column(modifier = Modifier.weight(1f)) {

            Text(
                leagueName,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(16.dp))

            if (leagueTable.isEmpty()) {
                Text("No fixtures found.")
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {

                    // STICKY HEADER
                    if (isLandscape) {
                        stickyHeader {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .shadow(2.dp)
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Pos", modifier = Modifier.width(32.dp))
                                Text("Club", modifier = Modifier.weight(1f))
                                Text("P", modifier = Modifier.width(28.dp))
                                Text("W", modifier = Modifier.width(28.dp))
                                Text("D", modifier = Modifier.width(28.dp))
                                Text("L", modifier = Modifier.width(28.dp))
                                Text("GF", modifier = Modifier.width(32.dp))
                                Text("GA", modifier = Modifier.width(32.dp))
                                Text("GD", modifier = Modifier.width(32.dp))
                                Text("Pts", modifier = Modifier.width(40.dp))
                                if (selectedMode == LeagueMode.FORM) Text("Form", modifier = Modifier.width(100.dp))
                            }
                        }
                    } else {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Pos", modifier = Modifier.width(32.dp))
                                Text("Club", modifier = Modifier.weight(1f))
                                Text("P", modifier = Modifier.width(28.dp))
                                Text("Pts", modifier = Modifier.width(40.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    itemsIndexed(leagueTable) { index, club ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${index + 1}", modifier = Modifier.width(32.dp))
                            Text(club.name, modifier = Modifier.weight(1f))

                            // Filtered stats based on selected mode
                            val played = when (selectedMode) {
                                LeagueMode.OVERALL -> club.played
                                LeagueMode.HOME -> club.homePlayed
                                LeagueMode.AWAY -> club.awayPlayed
                                LeagueMode.FORM -> club.played
                            }

                            val won = when (selectedMode) {
                                LeagueMode.OVERALL -> club.won
                                LeagueMode.HOME -> club.homeWon
                                LeagueMode.AWAY -> club.awayWon
                                LeagueMode.FORM -> club.won
                            }

                            val drawn = when (selectedMode) {
                                LeagueMode.OVERALL -> club.drawn
                                LeagueMode.HOME -> club.homeDrawn
                                LeagueMode.AWAY -> club.awayDrawn
                                LeagueMode.FORM -> club.drawn
                            }

                            val lost = when (selectedMode) {
                                LeagueMode.OVERALL -> club.lost
                                LeagueMode.HOME -> club.homeLost
                                LeagueMode.AWAY -> club.awayLost
                                LeagueMode.FORM -> club.lost
                            }

                            val goalsFor = when (selectedMode) {
                                LeagueMode.OVERALL -> club.goalsFor
                                LeagueMode.HOME -> club.homeGoalsFor
                                LeagueMode.AWAY -> club.awayGoalsFor
                                LeagueMode.FORM -> club.goalsFor
                            }

                            val goalsAgainst = when (selectedMode) {
                                LeagueMode.OVERALL -> club.goalsAgainst
                                LeagueMode.HOME -> club.homeGoalsAgainst
                                LeagueMode.AWAY -> club.awayGoalsAgainst
                                LeagueMode.FORM -> club.goalsAgainst
                            }

                            val points = when (selectedMode) {
                                LeagueMode.OVERALL -> club.points
                                LeagueMode.HOME -> club.homePoints
                                LeagueMode.AWAY -> club.awayPoints
                                LeagueMode.FORM -> club.points
                            }

                            Text("$played", modifier = Modifier.width(28.dp))

                            if (isLandscape) {
                                Text("$won", modifier = Modifier.width(28.dp))
                                Text("$drawn", modifier = Modifier.width(28.dp))
                                Text("$lost", modifier = Modifier.width(28.dp))
                                Text("$goalsFor", modifier = Modifier.width(32.dp))
                                Text("$goalsAgainst", modifier = Modifier.width(32.dp))
                                Text("${goalsFor - goalsAgainst}", modifier = Modifier.width(32.dp))
                            }

                            Text("$points", modifier = Modifier.width(40.dp))

                            if (selectedMode == LeagueMode.FORM) {
                                Row(
                                    modifier = Modifier.width(100.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    club.recentResults.forEach { result ->
                                        val (bgColor, textColor, letter) = when (result) {
                                            "W" -> Triple(Color.Green, Color.Black, "W")
                                            "L" -> Triple(Color.Red, Color.Black, "L")
                                            "D" -> Triple(Color.Gray, Color.Black, "D")
                                            else -> Triple(Color.Transparent, Color.Black, "")
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(bgColor)
                                                .padding(2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(letter, color = textColor, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(Modifier.width(2.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back")
            }
        }

        // ------------------------
        // Right-side Mode Selector
        // ------------------------
        Column(
            modifier = Modifier
                .width(100.dp)
                .fillMaxHeight()
                .padding(start = 8.dp),
            verticalArrangement = Arrangement.Top
        ) {
            LeagueMode.values().forEach { mode ->
                Button(
                    onClick = { selectedMode = mode },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(mode.name.capitalize())
                }
            }
        }
    }
}

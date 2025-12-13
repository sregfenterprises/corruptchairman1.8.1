package com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.leaguetables

import android.app.Activity
import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi // <-- REQUIRED
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@OptIn(ExperimentalFoundationApi::class) // <-- REQUIRED FOR stickyHeader
@Composable
fun LeagueTableScreen(
    leagueName: String,
    fixtureRepository: FixtureRepository,
    onBack: () -> Unit
) {
    // --- FULL SCREEN MODE ---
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
    // ------------------------

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val trimmedLeague = leagueName.trim()

    var fixtures by remember { mutableStateOf<List<Fixture>>(emptyList()) }
    var leagueTable by remember { mutableStateOf<List<Club>>(emptyList()) }

    LaunchedEffect(trimmedLeague) {
        fixtureRepository.getFixturesByLeague(trimmedLeague).collect { list ->
            fixtures = list

            if (list.isNotEmpty()) {
                val clubsFromFixtures = list
                    .flatMap { listOf(it.homeTeam, it.awayTeam) }
                    .distinct()
                    .map { name -> Club(name = name) }

                leagueTable = LeagueTableGenerator.updateLeagueTable(
                    fixtures = list,
                    clubs = clubsFromFixtures
                )
            } else {
                leagueTable = emptyList()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isLandscape) 8.dp else 16.dp)
    ) {

        Text(
            leagueName,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        if (leagueTable.isEmpty()) {
            Text("No fixtures found.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                // ============================================================
                // STICKY HEADER (LANDSCAPE ONLY) WITH BACKGROUND & SHADOW
                // ============================================================
                if (isLandscape) {
                    stickyHeader {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface) // solid background
                                .shadow(2.dp) // subtle shadow for readability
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
                // ============================================================

                itemsIndexed(leagueTable) { index, club ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${index + 1}", modifier = Modifier.width(32.dp))
                        Text(club.name, modifier = Modifier.weight(1f))
                        Text("${club.played}", modifier = Modifier.width(28.dp))

                        if (isLandscape) {
                            Text("${club.won}", modifier = Modifier.width(28.dp))
                            Text("${club.drawn}", modifier = Modifier.width(28.dp))
                            Text("${club.lost}", modifier = Modifier.width(28.dp))
                            Text("${club.goalsFor}", modifier = Modifier.width(32.dp))
                            Text("${club.goalsAgainst}", modifier = Modifier.width(32.dp))
                            Text("${club.goalsFor - club.goalsAgainst}", modifier = Modifier.width(32.dp))
                        }

                        Text("${club.points}", modifier = Modifier.width(40.dp))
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
}

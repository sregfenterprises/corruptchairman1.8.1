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
import androidx.compose.foundation.layout.Arrangement

enum class LeagueMode { OVERALL, HOME, AWAY }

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

    var fixtures by remember { mutableStateOf<List<Fixture>>(emptyList()) }
    var leagueTable by remember { mutableStateOf<List<Club>>(emptyList()) }
    var selectedMode by remember { mutableStateOf(LeagueMode.OVERALL) }
    var clubsFromFixtures by remember { mutableStateOf<List<Club>>(emptyList()) }

    LaunchedEffect(leagueName) {
        fixtureRepository.getFixturesByLeague(leagueName.trim()).collect { list ->
            fixtures = list
            clubsFromFixtures = list
                .flatMap { listOf(it.homeTeam, it.awayTeam) }
                .distinct()
                .map { Club(name = it) }

            leagueTable = LeagueTableGenerator.updateLeagueTable(
                fixtures = fixtures,
                clubs = clubsFromFixtures,
                mode = selectedMode
            )
        }
    }

    LaunchedEffect(selectedMode, fixtures) {
        if (fixtures.isNotEmpty()) {
            leagueTable = LeagueTableGenerator.updateLeagueTable(
                fixtures = fixtures,
                clubs = clubsFromFixtures,
                mode = selectedMode
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isLandscape) 8.dp else 16.dp)
    ) {

        // ------------------------
        // League Table
        // ------------------------
        Column(modifier = Modifier.weight(1f)) {

            Text(leagueName, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {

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
                            Text("Form", modifier = Modifier.width(160.dp))
                        }
                    }
                }

                itemsIndexed(leagueTable) { index, club ->

                    val formResults = club.recentResults.takeLast(6) // last 6 results

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${index + 1}", modifier = Modifier.width(32.dp))
                        Text(club.name, modifier = Modifier.weight(1f))

                        val played = when (selectedMode) {
                            LeagueMode.OVERALL -> club.played
                            LeagueMode.HOME -> club.homePlayed
                            LeagueMode.AWAY -> club.awayPlayed
                        }

                        val points = when (selectedMode) {
                            LeagueMode.OVERALL -> club.points
                            LeagueMode.HOME -> club.homePoints
                            LeagueMode.AWAY -> club.awayPoints
                        }

                        Text("$played", modifier = Modifier.width(28.dp))

                        if (isLandscape) {
                            Text("${club.won}", modifier = Modifier.width(28.dp))
                            Text("${club.drawn}", modifier = Modifier.width(28.dp))
                            Text("${club.lost}", modifier = Modifier.width(28.dp))
                            Text("${club.goalsFor}", modifier = Modifier.width(32.dp))
                            Text("${club.goalsAgainst}", modifier = Modifier.width(32.dp))
                            Text("${club.goalsFor - club.goalsAgainst}", modifier = Modifier.width(32.dp))
                        }

                        Text("$points", modifier = Modifier.width(40.dp))

                        if (isLandscape) {
                            Row(
                                modifier = Modifier.width(160.dp),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                formResults.forEach {
                                    val (bg, txt) = when (it) {
                                        "W" -> Color.Green to "W"
                                        "D" -> Color.Gray to "D"
                                        "L" -> Color.Red to "L"
                                        else -> Color.Transparent to ""
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(txt, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Spacer(Modifier.width(4.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back")
            }
        }

        // ------------------------
        // Mode Selector (Landscape)
        // ------------------------
        if (isLandscape) {
            Column(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight()
                    .padding(start = 16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(Modifier.height(40.dp)) // shift buttons slightly lower
                Button(onClick = { selectedMode = LeagueMode.OVERALL }) { Text("Overall") }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { selectedMode = LeagueMode.HOME }) { Text("Home") }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { selectedMode = LeagueMode.AWAY }) { Text("Away") }
            }
        }
    }
}

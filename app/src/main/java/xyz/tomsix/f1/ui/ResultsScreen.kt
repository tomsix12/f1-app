package xyz.tomsix.f1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import xyz.tomsix.f1.data.DriverStanding
import xyz.tomsix.f1.data.F1Data
import xyz.tomsix.f1.data.Flags
import xyz.tomsix.f1.data.Format
import xyz.tomsix.f1.data.QualiResult
import xyz.tomsix.f1.data.Race
import xyz.tomsix.f1.data.RaceResult
import xyz.tomsix.f1.data.TeamColors
import xyz.tomsix.f1.data.TeamStanding
import xyz.tomsix.f1.data.pointsText
import java.time.ZoneId

@Composable
fun ResultsScreen(
    data: F1Data,
    settings: Settings,
    zone: ZoneId,
    onOpenDriver: (String) -> Unit,
    contentPadding: PaddingValues,
    sub: String,
    onSub: (String) -> Unit,
    round: Int?,
    onRound: (Int) -> Unit,
) {
    when (sub) {
        "Drivers" -> DriversTab(data, settings, contentPadding, sub, onSub, onOpenDriver)
        "Teams" -> TeamsTab(data, settings, contentPadding, sub, onSub)
        else -> RacesTab(data, settings, zone, contentPadding, sub, onSub, onOpenDriver, round, onRound)
    }
}

@Composable
private fun ResultsHeader(data: F1Data, sub: String, onSub: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "${data.season} season".uppercase(),
            color = LocalF1.current.text3,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.3.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Results",
            color = LocalF1.current.text,
            fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            letterSpacing = (-1.1).sp,
            lineHeight = 30.sp,
        )
        Spacer(Modifier.height(14.dp))
        Segmented(
            options = listOf("Races", "Drivers", "Teams"),
            selected = sub,
            onSelect = onSub,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private data class SheetRow(
    val pos: Int,
    val code: String,
    val driver: String,
    val teamId: String,
    val team: String,
    val values: List<String>,
    val points: String? = null,
)

@Composable
private fun RacesTab(
    data: F1Data,
    settings: Settings,
    zone: ZoneId,
    contentPadding: PaddingValues,
    sub: String,
    onSub: (String) -> Unit,
    onOpenDriver: (String) -> Unit,
    chosenRound: Int?,
    onRound: (Int) -> Unit,
) {
    val defaultRound = if (data.latestRound > 0) data.latestRound else data.races.firstOrNull()?.round ?: 0
    val selectedRound = chosenRound ?: defaultRound
    var pickerOpen by remember { mutableStateOf(false) }
    val race = data.race(selectedRound) ?: data.races.lastOrNull()
    if (race == null) {
        EmptyNote("No races in the calendar.")
        return
    }
    val hasRace = data.results[race.round].orEmpty().isNotEmpty()
    val hasQuali = data.qualifying[race.round].orEmpty().isNotEmpty()
    var sheet by remember(selectedRound) {
        mutableStateOf(if (!hasRace && hasQuali) "Quali" else "Race")
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = contentPadding,
    ) {
        item { ResultsHeader(data, sub, onSub) }
        item { Spacer(Modifier.height(18.dp)) }

        item {
            PickerButton(race, open = pickerOpen) { pickerOpen = true }
        }
        item { Spacer(Modifier.height(12.dp)) }

        item {
            Sheet(
                data = data,
                race = race,
                sheet = sheet,
                onSheet = { sheet = it },
                onOpenDriver = onOpenDriver,
            )
        }

        item {
            Spacer(Modifier.height(18.dp))
            SourceNote("Race calendar on Formula1.com")
            Spacer(Modifier.height(18.dp))
        }
    }

    if (pickerOpen) {
        RacePicker(data, selectedRound) {
            onRound(it)
            pickerOpen = false
        }
    }
}

@Composable
private fun PickerButton(race: Race, open: Boolean, onClick: () -> Unit) {
    val c = LocalF1.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(c.surface)
            .border(1.dp, if (open) c.primary else c.line, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Flag(Flags.of(race.country), 20.sp.value)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Grand Prix",
                color = c.text3,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
            Text(
                race.name.removeSuffix(" Grand Prix"),
                color = c.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = c.text3, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun RacePicker(data: F1Data, selectedRound: Int, onPick: (Int) -> Unit) {
    val c = LocalF1.current
    val races = remember(data.races) { data.races.sortedByDescending { it.round } }
    Dialog(onDismissRequest = { onPick(selectedRound) }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp),
            shape = RoundedCornerShape(24.dp),
            color = c.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, c.line),
        ) {
            Column(Modifier.padding(10.dp)) {
                LazyColumn(Modifier.heightIn(max = 600.dp)) {
                    items(races, key = { it.round }) { race ->
                        val active = race.round == selectedRound
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) c.primaryContainer else Color.Transparent)
                                .clickable { onPick(race.round) }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Flag(Flags.of(race.country), 18.sp.value)
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    race.name,
                                    color = if (active) c.onPrimaryContainer else c.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "Round ${race.round} · ${Format.date(race.date)}",
                                    color = if (active) c.onPrimaryContainer.copy(alpha = 0.78f) else c.text3,
                                    fontSize = 11.5.sp,
                                )
                            }
                            if (active) {
                                CheckBadge(true, c.onPrimaryContainer)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Sheet(
    data: F1Data,
    race: Race,
    sheet: String,
    onSheet: (String) -> Unit,
    onOpenDriver: (String) -> Unit,
) {
    val c = LocalF1.current
    val sprintResults = data.sprints[race.round].orEmpty()
    val qualiResults = data.qualifying[race.round].orEmpty()
    val options = buildList {
        add("Race")
        add("Grid")
        if (sprintResults.isNotEmpty()) add("Sprint")
        if (qualiResults.isNotEmpty()) add("Quali")
    }
    val active = if (sheet in options) sheet else "Race"
    val bestQuali = remember(qualiResults) {
        qualiResults.associate { it.code to it.q3.ifBlank { it.q2 }.ifBlank { it.q1 } }
    }
    val rows = when (active) {
        "Sprint" -> sprintResults.map { it.toSheetRow() }
        "Grid" -> data.results[race.round].orEmpty()
            .filter { it.grid > 0 }
            .sortedBy { it.grid }
            .map { it.toSheetRow(grid = true, bestQuali[it.code].orEmpty()) }
        "Quali" -> qualiResults.map { it.toSheetRow() }
        else -> data.results[race.round].orEmpty().map { it.toSheetRow() }
    }
    val title = when (active) {
        "Sprint" -> "Sprint result"
        "Grid" -> "Starting grid"
        "Quali" -> "Qualifying"
        else -> "Race result"
    }
    val headers = when (active) {
        "Grid" -> listOf("GRID", "DRIVER", "QUALIFYING", "")
        "Quali" -> listOf("POS", "DRIVER", "Q1", "Q2", "Q3")
        else -> listOf("POS", "DRIVER", "TIME / RETIRED")
    }
    val valueWidths = when (active) {
        "Quali" -> listOf(48.dp, 48.dp, 48.dp)
        "Grid" -> listOf(58.dp, 50.dp)
        else -> listOf(90.dp)
    }
    val showPoints = active == "Race" || active == "Sprint"
    val dense = active == "Quali"

    CardSurface(modifier = Modifier.fillMaxWidth(), radius = 24.dp) {
        Column {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)) {
                Text(title, color = c.text, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                if (options.size > 1) {
                    Segmented(
                        options = options,
                        selected = active,
                        onSelect = onSheet,
                        modifier = Modifier.fillMaxWidth(),
                        compact = true,
                    )
                }
            }
            if (rows.isEmpty()) {
                EmptyNote("Classification not available yet.")
            } else {
                SheetHeader(headers, valueWidths, showPoints, dense)
                Column(Modifier.padding(horizontal = 8.dp)) {
                    rows.forEach { row ->
                        ResultRow(row, valueWidths, showPoints, dense, onOpenDriver)
                        Spacer(Modifier.height(6.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun SheetHeader(
    headers: List<String>,
    valueWidths: List<Dp>,
    showPoints: Boolean,
    dense: Boolean,
) {
    val c = LocalF1.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 14.dp, top = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            headers[0],
            color = c.text3,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
            modifier = Modifier.width(if (dense) 24.dp else 28.dp),
        )
        Spacer(Modifier.width(if (dense) 6.dp else 7.dp))
        Spacer(Modifier.width(if (dense) 30.dp else 34.dp))
        Spacer(Modifier.width(if (dense) 6.dp else 7.dp))
        Text(
            headers[1],
            color = c.text3,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
            modifier = Modifier.weight(1f),
        )
        headers.drop(2).forEachIndexed { index, label ->
            if (index > 0) Spacer(Modifier.width(6.dp))
            Text(
                label,
                color = c.text3,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.width(valueWidths.getOrNull(index) ?: 48.dp),
            )
        }
        if (showPoints) {
            Spacer(Modifier.width(8.dp))
            Text(
                "PTS",
                color = c.text3,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.width(28.dp),
            )
        }
    }
}

@Composable
private fun ResultRow(
    row: SheetRow,
    valueWidths: List<Dp>,
    showPoints: Boolean,
    dense: Boolean,
    onOpenDriver: (String) -> Unit,
) {
    val c = LocalF1.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(c.surface)
            .border(1.dp, c.line, RoundedCornerShape(18.dp))
            .clickable { onOpenDriver(row.code) }
            .padding(start = 12.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MedalPosition(row.pos, size = if (dense) 24.dp else 28.dp, fontSize = if (dense) 10f else 10.5f)
        Spacer(Modifier.width(if (dense) 6.dp else 7.dp))
        DriverAvatar(row.code, if (dense) 30.dp else 34.dp)
        Spacer(Modifier.width(if (dense) 6.dp else 7.dp))
        Column(Modifier.weight(1f)) {
            Text(
                shortDriverName(row.driver),
                color = c.text,
                fontSize = if (dense) 12.5.sp else 13.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                TeamColors.name(row.teamId, row.team),
                color = c.text3,
                fontSize = if (dense) 10.sp else 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        row.values.forEachIndexed { index, value ->
            if (index > 0) Spacer(Modifier.width(6.dp))
            Text(
                value,
                color = c.text2,
                fontSize = if (dense) 10.sp else 11.sp,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.width(valueWidths.getOrNull(index) ?: 48.dp),
            )
        }
        if (showPoints) {
            Spacer(Modifier.width(8.dp))
            Text(
                row.points.orEmpty(),
                color = c.text,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.End,
                modifier = Modifier.width(30.dp),
            )
        }
    }
}

private fun RaceResult.toSheetRow(grid: Boolean = false, qualiTime: String = ""): SheetRow {
    val raceValue = time.ifBlank { status }.ifBlank { "—" }
    return if (grid) {
        SheetRow(
            pos = this.grid,
            code = code,
            driver = driver,
            teamId = teamId,
            team = team,
            values = listOf(qualiTime.ifBlank { "—" }, status.ifBlank { raceValue }),
        )
    } else {
        SheetRow(
            pos = pos,
            code = code,
            driver = driver,
            teamId = teamId,
            team = team,
            values = listOf(raceValue),
            points = points.pointsText(),
        )
    }
}

private fun QualiResult.toSheetRow(): SheetRow = SheetRow(
    pos = pos,
    code = code,
    driver = driver,
    teamId = teamId,
    team = team,
    values = listOf(q1.ifBlank { "—" }, q2.ifBlank { "—" }, q3.ifBlank { "—" }),
)

private fun shortDriverName(name: String): String = Format.shortName(name)

private fun winsText(wins: Int): String = if (wins == 1) "1 win" else "$wins wins"

@Composable
private fun DriverRow(
    driver: DriverStanding,
    maxPoints: Double,
    favorite: Boolean,
    onClick: () -> Unit,
) {
    val c = LocalF1.current
    val teamColor = Color(TeamColors.of(driver.teamId, c.dark))
    val fraction = (driver.points / maxPoints.coerceAtLeast(1.0)).toFloat()
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .drawBehind {
                drawRect(
                    color = c.text.copy(alpha = 0.06f),
                    size = Size(size.width * fraction.coerceIn(0.015f, 1f), size.height),
                )
            }
            .border(1.dp, if (favorite) c.primary else c.line, shape)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        MedalPosition(driver.pos, size = 28.dp, fontSize = 10.5f)
        Box(
            Modifier
                .width(3.dp)
                .height(22.dp)
                .clip(CircleShape)
                .background(teamColor),
        )
        DriverAvatar(driver.code, 34.dp)
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    shortDriverName(driver.name),
                    color = c.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    driver.code,
                    color = c.text3,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(c.surface2)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                )
                if (favorite) {
                    Icon(StarIcon, contentDescription = "Favourite", tint = c.primary, modifier = Modifier.size(12.dp))
                }
            }
            Text(
                "${TeamColors.name(driver.teamId, driver.team)} · ${winsText(driver.wins)}",
                color = c.text3,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                driver.points.pointsText(),
                color = c.text,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
            )
            Text("PTS", color = c.text3, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        }
    }
}

@Composable
private fun DriversTab(
    data: F1Data,
    settings: Settings,
    contentPadding: PaddingValues,
    sub: String,
    onSub: (String) -> Unit,
    onOpenDriver: (String) -> Unit,
) {
    val c = LocalF1.current
    val maxPoints = data.drivers.maxOfOrNull { it.points } ?: 1.0

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = contentPadding,
    ) {
        item { ResultsHeader(data, sub, onSub) }
        item { Spacer(Modifier.height(18.dp)) }
        item {
            Text(
                "${data.drivers.size} drivers",
                color = c.text3,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        item { Spacer(Modifier.height(10.dp)) }
        items(data.drivers, key = { it.code }) { driver ->
            DriverRow(driver, maxPoints, settings.favDriver == driver.code) {
                onOpenDriver(driver.code)
            }
            Spacer(Modifier.height(7.dp))
        }
        item {
            Spacer(Modifier.height(12.dp))
            SourceNote("Full drivers' results on Formula1.com")
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun TeamsTab(
    data: F1Data,
    settings: Settings,
    contentPadding: PaddingValues,
    sub: String,
    onSub: (String) -> Unit,
) {
    val c = LocalF1.current
    val maxPoints = data.teams.maxOfOrNull { it.points } ?: 1.0
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = contentPadding,
    ) {
        item { ResultsHeader(data, sub, onSub) }
        item { Spacer(Modifier.height(18.dp)) }
        item {
            Text("${data.teams.size} teams", color = c.text3, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
        }
        item { Spacer(Modifier.height(10.dp)) }
        items(data.teams, key = { it.id }) { team ->
            TeamRow(data, team, maxPoints, settings.favTeam == team.id)
            Spacer(Modifier.height(7.dp))
        }
        item {
            Spacer(Modifier.height(12.dp))
            SourceNote("Full constructors' results on Formula1.com")
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun TeamRow(data: F1Data, team: TeamStanding, maxPoints: Double, favorite: Boolean) {
    val c = LocalF1.current
    val teamColor = Color(TeamColors.of(team.id, c.dark))
    val fraction = (team.points / maxPoints.coerceAtLeast(1.0)).toFloat()
    val shape = RoundedCornerShape(18.dp)
    val lineup = data.drivers.filter { it.teamId == team.id }.map { it.code }.filter { it.isNotBlank() }.joinToString(" · ")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .drawBehind {
                drawRect(
                    color = c.text.copy(alpha = 0.06f),
                    size = Size(size.width * fraction.coerceIn(0.015f, 1f), size.height),
                )
            }
            .border(1.dp, if (favorite) c.primary else c.line, shape)
            .padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        MedalPosition(team.pos, size = 28.dp, fontSize = 10.5f)
        Box(
            Modifier
                .width(3.dp)
                .height(22.dp)
                .clip(CircleShape)
                .background(teamColor),
        )
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    TeamColors.name(team.id, team.name),
                    color = c.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (favorite) {
                    Icon(StarIcon, contentDescription = "Favourite", tint = c.primary, modifier = Modifier.size(12.dp))
                }
            }
            Text(
                winsText(team.wins) + if (lineup.isBlank()) "" else " $lineup",
                color = c.text3,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                team.points.pointsText(),
                color = c.text,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
            )
            Text("PTS", color = c.text3, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        }
    }
}

@Composable
private fun SourceNote(label: String) {
    val c = LocalF1.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .border(1.dp, c.line, RoundedCornerShape(999.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(label, color = c.text2, fontSize = 11.5.sp)
        }
    }
}

/* ------------------------------------------------------------ driver page -- */

@Composable
fun DriverProfileScreen(
    data: F1Data,
    code: String,
    settings: Settings,
    sub: String,
    onSub: (String) -> Unit,
    onOpenRace: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val c = LocalF1.current
    val driver = data.driver(code)
    if (driver == null) {
        EmptyNote("Driver not found.")
        return
    }
    val teamColor = Color(TeamColors.of(driver.teamId, c.dark))
    val results = data.results.values.flatten().filter { it.code == code }
    val sprints = data.sprints.values.flatten().filter { it.code == code }
    val starts = results.count { it.didEnter() }
    val wins = results.count { it.pos == 1 && !it.isDnf() && !it.isDns() }
    val podiums = results.count { it.pos in 1..3 && !it.isDnf() && !it.isDns() }
    val poles = data.poles.values.count { it == code }
    val top10 = results.count { it.pos in 1..10 && !it.isDnf() && !it.isDns() }
    val fastestLaps = results.count { it.fastestLap }
    val dnfs = results.count { it.isDnf() }
    val racePoints = results.sumOf { it.points }
    val sprintStarts = sprints.count { it.didEnter() }
    val sprintWins = sprints.count { it.pos == 1 && !it.isDnf() && !it.isDns() }
    val sprintPodiums = sprints.count { it.pos in 1..3 && !it.isDnf() && !it.isDns() }
    val sprintPoints = sprints.sumOf { it.points }
    val first = driver.name.split(" ").dropLast(1).joinToString(" ")
    val last = driver.name.split(" ").last()
    val fav = settings.favDriver == code
    val stats = listOf(
        "Season position" to ordinal(driver.pos),
        "Season points" to driver.points.pointsText(),
        "Grand Prix races" to starts.toString(),
        "Grand Prix points" to racePoints.pointsText(),
        "Grand Prix wins" to wins.toString(),
        "Grand Prix podiums" to podiums.toString(),
        "Grand Prix poles" to poles.toString(),
        "Grand Prix top 10s" to top10.toString(),
        "Fastest laps" to fastestLaps.toString(),
        "DNFs" to dnfs.toString(),
        "Sprint races" to sprintStarts.toString(),
        "Sprint points" to sprintPoints.pointsText(),
        "Sprint wins" to sprintWins.toString(),
        "Sprint podiums" to sprintPodiums.toString(),
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 20.dp, bottom = 120.dp),
    ) {
        item {
            Column {
                ResultsHeader(data, sub, onSub)
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircleIconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to results",
                            tint = c.text2,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        "Results / Driver".uppercase(),
                        color = c.text3,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.weight(1f),
                    )
                    CircleIconButton(
                        onClick = { settings.chooseFavDriver(if (fav) "" else code) },
                        active = fav,
                    ) {
                        Icon(
                            StarIcon,
                            contentDescription = if (fav) "Remove favourite driver" else "Set as favourite driver",
                            tint = if (fav) c.primary else c.text3,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(lerp(c.surface, teamColor, 0.30f), c.surface),
                            ),
                        )
                        .border(
                            1.dp,
                            teamColor.copy(alpha = 0.45f),
                            RoundedCornerShape(24.dp),
                        ),
                ) {
                    Text(
                        text = driver.number.ifBlank { "—" },
                        color = c.text.copy(alpha = 0.16f),
                        fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 118.sp,
                        letterSpacing = (-7).sp,
                        style = TextStyle(drawStyle = Stroke(width = 2f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 0.dp, end = 18.dp),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                    ) {
                        Text(
                            (if (driver.pos > 0) "P${driver.pos} · " else "") + driver.points.pointsText() + " PTS",
                            color = c.primary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                        )
                        if (first.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(first, color = c.text2, fontSize = 17.sp, fontStyle = FontStyle.Italic)
                        }
                        Text(
                            last.uppercase(),
                            color = c.text,
                            fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 38.sp,
                            letterSpacing = (-1.7).sp,
                            lineHeight = 36.sp,
                        )
                        Spacer(Modifier.height(7.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Flag(Flags.of(driver.nationality), 15.sp.value)
                            Text(driver.nationality, color = c.text2, fontSize = 11.5.sp)
                            Text("·", color = c.text3, fontSize = 11.5.sp)
                            Text(TeamColors.name(driver.teamId, driver.team), color = c.text2, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            if (driver.number.isNotBlank()) {
                                Text("·", color = c.text3, fontSize = 11.5.sp)
                                Text("#${driver.number}", color = c.text2, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        val bmp = remember(code) { loadDriverImage(code, hero = true) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(208.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (bmp != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = bmp,
                                    contentDescription = driver.name,
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(208.dp),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(width = 150.dp, height = 208.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(c.surface2),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        driver.name.split(" ").take(2).joinToString("") { it.take(1) },
                                        color = c.text2,
                                        fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 42.sp,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                ProfileSection {
                    SectionHead("Statistics", "${data.season} season")
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        stats.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                pair.forEach { (label, value) ->
                                    StatCard(label, value, Modifier.weight(1f))
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                ProfileSection {
                    SectionHead("Season results", "Race by race")
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.dp, Color.Transparent)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("POS", color = c.text3, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, modifier = Modifier.width(38.dp))
                        Text("GRAND PRIX", color = c.text3, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, modifier = Modifier.weight(1f))
                        Text("PTS", color = c.text3, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                    }
                    Spacer(Modifier.height(2.dp))
                    data.races.sortedBy { it.round }.forEach { race ->
                        val result = data.results[race.round]?.firstOrNull { it.code == code }
                        if (result != null) {
                            SeasonResultRow(race, result) { onOpenRace(race.round) }
                            Spacer(Modifier.height(2.dp))
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "Portrait: Formula1.com · Season results on Formula1.com",
                    color = c.text3,
                    fontSize = 10.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun CircleIconButton(
    onClick: () -> Unit,
    active: Boolean = false,
    content: @Composable () -> Unit,
) {
    val c = LocalF1.current
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (active) c.primaryContainer else c.surface)
            .border(1.dp, if (active) c.primary.copy(alpha = 0.55f) else c.line, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun ProfileSection(content: @Composable () -> Unit) {
    val c = LocalF1.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(c.surface)
            .border(1.dp, c.line, RoundedCornerShape(22.dp))
            .padding(14.dp),
    ) { Column { content() } }
}

@Composable
private fun SectionHead(title: String, trailing: String) {
    val c = LocalF1.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            title,
            color = c.text,
            fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            letterSpacing = (-0.4).sp,
        )
        Text(
            trailing.uppercase(),
            color = c.text3,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
        )
    }
}

private fun ordinal(value: Int): String {
    val mod10 = value % 10
    val mod100 = value % 100
    val suffix = when {
        mod10 == 1 && mod100 != 11 -> "st"
        mod10 == 2 && mod100 != 12 -> "nd"
        mod10 == 3 && mod100 != 13 -> "rd"
        else -> "th"
    }
    return "$value$suffix"
}

private fun RaceResult.isDns(): Boolean {
    val s = status.lowercase()
    return s.contains("did not start") || s.contains("withdrawn") ||
        s.contains("did not qualify") || s.contains("107%")
}

private fun RaceResult.didEnter(): Boolean {
    val s = status.lowercase()
    return !(s.contains("did not qualify") || s.contains("107%") || s.contains("withdrawn"))
}

private fun RaceResult.isDnf(): Boolean {
    if (isDns()) return false
    val classified = Regex("^(\\+\\d+ lap|lapped|finished)", RegexOption.IGNORE_CASE)
    return !classified.containsMatchIn(status)
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier) {
    val c = LocalF1.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface2)
            .padding(horizontal = 9.dp, vertical = 9.dp),
    ) {
        Text(
            label,
            color = c.text3,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.1.sp,
            lineHeight = 11.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            value,
            color = c.text,
            fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.4).sp,
        )
    }
}

@Composable
private fun SeasonResultRow(race: Race, result: RaceResult, onClick: () -> Unit) {
    val c = LocalF1.current
    val dns = result.isDns()
    val dnf = result.isDnf()
    val out = dns || dnf
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(38.dp)) {
            if (out) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        if (dns) "DNS" else "DNF",
                        color = c.text3,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                    )
                }
            } else {
                MedalPosition(result.pos, size = 28.dp, fontSize = 11.5f)
            }
        }
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Flag(Flags.of(race.country), 14.sp.value)
            Text(
                race.name.removeSuffix(" Grand Prix").trim(),
                color = c.text,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = if (result == null) "—" else result.points.pointsText(),
            color = c.text,
            fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp),
        )
    }
}

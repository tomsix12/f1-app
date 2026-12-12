package xyz.tomsix.f1.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.tomsix.f1.data.F1Data
import xyz.tomsix.f1.data.Flags
import xyz.tomsix.f1.data.Format
import xyz.tomsix.f1.data.Race
import xyz.tomsix.f1.data.Session
import xyz.tomsix.f1.data.TeamColors
import xyz.tomsix.f1.data.Winner
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

@Composable
fun ScheduleScreen(data: F1Data, zone: ZoneId, contentPadding: PaddingValues) {
    val c = LocalF1.current
    val now = Instant.now()
    val nextRace = data.races.firstOrNull { it.start.isAfter(now) }
    val upcoming = data.races.filter { it.start.isAfter(now) }
    val completed = data.races.filterNot { it.start.isAfter(now) }
    var expanded by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Hero(data, nextRace, zone)
        }

        item {
            Spacer(Modifier.height(28.dp))
            SectionTitle("Race calendar")
            Spacer(Modifier.height(16.dp))
        }

        if (upcoming.isNotEmpty()) {
            item {
                SectionHeading("Upcoming races", upcoming.size.toString())
                Spacer(Modifier.height(8.dp))
            }
            items(upcoming, key = { "up-${it.round}" }) { race ->
                RaceCard(race, zone, expanded == race.round) {
                    expanded = if (expanded == race.round) null else race.round
                }
                Spacer(Modifier.height(8.dp))
            }
            item { Spacer(Modifier.height(22.dp)) }
        }

        if (completed.isNotEmpty()) {
            item {
                SectionHeading("Completed races", completed.size.toString())
                Spacer(Modifier.height(8.dp))
            }
            items(completed, key = { "done-${it.round}" }) { race ->
                RaceCard(race, zone, expanded == race.round) {
                    expanded = if (expanded == race.round) null else race.round
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        item {
            Spacer(Modifier.height(28.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Unofficial fan project. Not affiliated with Formula 1, the FIA or any team. Live data from Jolpica F1.",
                    color = c.text3,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = Format.updated(data.fetchedAt, zone),
                    color = c.text3,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val c = LocalF1.current
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        color = c.text,
        style = MaterialTheme.typography.displaySmall,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun rememberCountdownNow(): Instant {
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Instant.now()
            delay(1000)
        }
    }
    return now
}

@Composable
private fun Hero(data: F1Data, nextRace: Race?, zone: ZoneId) {
    val c = LocalF1.current
    CardSurface(modifier = Modifier.fillMaxWidth(), radius = 24.dp) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (nextRace != null) {
                UpcomingHero(nextRace, zone)
            } else {
                SeasonCompleteHero(data, zone)
            }
        }
    }
}

@Composable
private fun SeasonCompleteHero(data: F1Data, zone: ZoneId) {
    val c = LocalF1.current
    val champion = data.drivers.firstOrNull()
    val constructor = data.teams.firstOrNull()
    val lastWinner = data.races.lastOrNull { it.winner != null }?.winner

    Pill("Season complete", c.surface2, c.text2, border = c.line)
    Spacer(Modifier.height(10.dp))
    Text(
        text = "That's a wrap",
        color = c.text,
        style = MaterialTheme.typography.displayLarge,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Every round of the ${data.season} season has a result. Here is how it ended.",
        color = c.text2,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(16.dp))
    HeroStat("Drivers' champion", champion?.name?.let { Format.shortName(it) } ?: "—")
    Spacer(Modifier.height(8.dp))
    HeroStat("Constructors' champion", constructor?.name ?: "—")
    Spacer(Modifier.height(8.dp))
    HeroStat("Last winner", lastWinner?.driver?.let { Format.shortName(it) } ?: "—")
}

@Composable
private fun HeroStat(label: String, value: String) {
    val c = LocalF1.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface2)
            .border(1.dp, c.line, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Label(label)
        Spacer(Modifier.height(3.dp))
        Text(value, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun UpcomingHero(race: Race, zone: ZoneId) {
    val c = LocalF1.current
    val now = rememberCountdownNow()
    var weekendOpen by remember(race.round) { mutableStateOf(true) }
    val nextSession = race.sessions.firstOrNull { it.start.isAfter(now) }

    Pill("Round ${race.round}", c.surface2, c.text2, border = c.line)
    Spacer(Modifier.height(10.dp))
    Text(
        text = race.name,
        color = c.text,
        style = MaterialTheme.typography.displayLarge,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = listOf(race.circuit, race.city, race.country).filter { it.isNotBlank() }.joinToString(" · "),
        color = c.text2,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(12.dp))

    Countdown(race.start, now)
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Label("Lights out")
        Text(
            "${Format.longDate(race.date)} · ${Format.time(race.start, zone)}",
            color = c.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }

    Spacer(Modifier.height(16.dp))
    Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { weekendOpen = !weekendOpen }
            .padding(top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Weekend schedule",
            color = c.text3,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.3.sp,
        )
        Chevron(weekendOpen, if (weekendOpen) c.primary else c.text3, Modifier.size(16.dp))
    }
    AnimatedVisibility(
        visible = weekendOpen,
        enter = expandVertically(tween(280)) + fadeIn(tween(220)),
        exit = shrinkVertically(tween(220)) + fadeOut(tween(160)),
    ) {
        Sessions(race.sessions, zone, nextSession?.start)
    }
}

@Composable
private fun Countdown(target: Instant, now: Instant) {
    val c = LocalF1.current
    val duration = Duration.between(now, target).let { if (it.isNegative) Duration.ZERO else it }
    val days = duration.toDays()
    val hours = duration.toHours() % 24
    val minutes = duration.toMinutes() % 60
    val seconds = duration.seconds % 60

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CountdownUnit(days.toString().padStart(2, '0'), "Days", Modifier.weight(1f))
        CountdownUnit(hours.toString().padStart(2, '0'), "Hours", Modifier.weight(1f))
        CountdownUnit(minutes.toString().padStart(2, '0'), "Mins", Modifier.weight(1f))
        CountdownUnit(seconds.toString().padStart(2, '0'), "Secs", Modifier.weight(1f))
    }
}

@Composable
private fun CountdownUnit(value: String, label: String, modifier: Modifier) {
    val c = LocalF1.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(c.surface2)
            .border(1.dp, c.line, RoundedCornerShape(11.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = if (c.dark) c.primary else c.text,
            fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            letterSpacing = (-1).sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label.uppercase(),
            color = c.text3,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
    }
}

@Composable
private fun RaceCard(race: Race, zone: ZoneId, open: Boolean, onToggle: () -> Unit) {
    val c = LocalF1.current
    val teamColor = Color(TeamColors.of(race.winner?.teamId ?: "", c.dark))
    CardSurface(
        modifier = Modifier.fillMaxWidth(),
        radius = 24.dp,
        border = if (open) c.primary.copy(alpha = 0.45f) else c.line,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = race.round.toString().padStart(2, '0'),
                    color = c.text3,
                    fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    letterSpacing = (-0.8).sp,
                    modifier = Modifier.width(34.dp),
                )
                Flag(Flags.of(race.country))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(
                            text = race.name,
                            color = c.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (race.sprint) {
                            Pill("Sprint", c.primaryContainer, c.onPrimaryContainer, fontSize = 8f, letterSpacing = 1f)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${Format.range(race.weekFrom, race.date)} · ${race.sessions.size} sessions",
                        color = c.text3,
                        fontSize = 12.sp,
                    )
                }
                Chevron(open, if (open) c.primary else c.text3)
            }

            AnimatedVisibility(
                visible = open,
                enter = expandVertically(tween(300)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(220)) + fadeOut(tween(150)),
            ) {
                Column(Modifier.padding(horizontal = 14.dp)) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Sessions", color = c.text3, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
                        Text(Format.date(race.date), color = c.text3, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Sessions(race.sessions, zone, race.sessions.firstOrNull { it.start.isAfter(Instant.now()) }?.start)
                    if (race.winner != null) {
                        WinnerRow(race.winner, teamColor)
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, c.line, RoundedCornerShape(12.dp))
                                .padding(horizontal = 13.dp, vertical = 10.dp),
                        ) {
                            Text("Not raced yet", color = c.text3, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun WinnerRow(winner: Winner, teamColor: Color) {
    val c = LocalF1.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(4.dp)
                .height(34.dp)
                .clip(CircleShape)
                .background(teamColor),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Winner", color = c.text3, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                Text(Format.shortName(winner.driver), color = c.text, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                listOf(winner.team, winner.result).filter { it.isNotBlank() }.joinToString(" · "),
                color = c.text3,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Sessions(sessions: List<Session>, zone: ZoneId, nextStart: Instant?) {
    val c = LocalF1.current
    Column {
        sessions.forEachIndexed { index, session ->
            val isNext = session.start == nextStart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isNext) c.primary.copy(alpha = 0.09f) else Color.Transparent)
                    .padding(
                        horizontal = if (isNext) 8.dp else 2.dp,
                        vertical = 8.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val date = session.start.atZone(zone).toLocalDate()
                Column(Modifier.width(44.dp)) {
                    Text(Format.weekday(date), color = c.text2, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    Text(Format.dayMonth(date), color = c.text3, fontSize = 10.sp)
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = session.name,
                        color = c.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isNext) {
                        Pill("Next", c.primary, c.onPrimary, fontSize = 8f, letterSpacing = 0.8f)
                    }
                }
                Text(
                    text = "${session.minutes} min",
                    color = c.text3,
                    fontSize = 9.5.sp,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.width(42.dp),
                )
                Text(
                    text = Format.time(session.start, zone),
                    color = c.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(44.dp),
                )
            }
            if (index != sessions.lastIndex) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
            }
        }
    }
}

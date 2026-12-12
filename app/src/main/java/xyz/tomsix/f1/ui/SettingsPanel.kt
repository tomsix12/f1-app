package xyz.tomsix.f1.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.tomsix.f1.data.F1Data
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SettingsOverlay(
    settings: Settings,
    data: F1Data,
    zone: ZoneId,
    onClose: () -> Unit,
) {
    val c = LocalF1.current
    Box(modifier = Modifier.fillMaxSize().imePadding()) {
        Scrim(onClose)
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(start = 12.dp, end = 12.dp, top = 63.dp, bottom = 24.dp)
                .widthIn(max = 375.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .shadow(24.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = c.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, c.line),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Settings", color = c.text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close settings", tint = c.text3, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))

                SettingsGroup("Theme") {
                    Segmented(
                        options = listOf("System", "Light", "Dark"),
                        selected = settings.mode.replaceFirstChar { it.uppercase() },
                        onSelect = { settings.chooseMode(it.lowercase()) },
                        modifier = Modifier.fillMaxWidth(),
                        icons = mapOf(
                            "System" to MonitorIcon,
                            "Light" to SunIcon,
                            "Dark" to MoonIcon,
                        ),
                    )
                }

                SettingsGroup("Accent") {
                    val accents = Accents.all
                    accents.chunked(4).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { accent ->
                                val swatch = accent.light.primary
                                val selected = settings.accent == accent.id
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(c.surface2)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) swatch else c.line,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clickable { settings.chooseAccent(accent.id) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(swatch),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = accent.label,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            if (row.size < 4) {
                                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                SettingsGroup("Time zone") {
                    TimeZonePicker(settings, zone)
                }

                SettingsGroup("Favourites") {
                    FavoriteSelect(
                        label = "Driver",
                        value = settings.favDriver,
                        empty = "No favourite driver",
                        options = data.drivers.map { it.code to it.name },
                    ) { settings.chooseFavDriver(it) }
                    Spacer(Modifier.height(10.dp))
                    FavoriteSelect(
                        label = "Team",
                        value = settings.favTeam,
                        empty = "No favourite team",
                        options = data.teams.map { it.id to it.name },
                    ) { settings.chooseFavTeam(it) }
                }

                SettingsGroup("Typeface") {
                    Segmented(
                        options = listOf("Sans", "Serif", "Mono"),
                        selected = settings.font.replaceFirstChar { it.uppercase() },
                        onSelect = { settings.chooseFont(it.lowercase()) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "Preferences are stored on this device only.",
                    color = c.text3,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(label: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Label(label)
        Spacer(Modifier.height(8.dp))
        content()
        Spacer(Modifier.height(18.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimeZonePicker(settings: Settings, zone: ZoneId) {
    val c = LocalF1.current
    var query by remember { mutableStateOf("") }
    val now = Instant.now()
    val resultsRequester = remember { BringIntoViewRequester() }

    LaunchedEffect(query) {
        if (query.isNotBlank()) {
            delay(180)
            resultsRequester.bringIntoView()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface2)
            .border(1.dp, c.line, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(ClockIcon, contentDescription = null, tint = c.text3, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (settings.zone == "system") "System · ${cityName(ZoneId.systemDefault())}" else cityName(zone),
                color = c.text,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "Now ${now.atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH))} · ${offsetLabel(zone)}",
                color = c.text3,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (settings.zone != "system") {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, c.line, RoundedCornerShape(999.dp))
                    .clickable { settings.chooseZone("system") }
                    .padding(horizontal = 11.dp, vertical = 5.dp),
            ) {
                Text("System", color = c.text2, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2)
            .border(1.dp, c.line, RoundedCornerShape(12.dp))
            .padding(start = 12.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(GlobeIcon, contentDescription = null, tint = c.text3, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(9.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Search capital city", color = c.text3, fontSize = 12.5.sp)
            }
            androidx.compose.foundation.text.BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = c.text, fontSize = 12.5.sp),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(c.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (query.isNotBlank()) {
        val matches = remember(query) {
            ZoneId.getAvailableZoneIds()
                .asSequence()
                .filter { it.contains("/") }
                .map { it to cityName(ZoneId.of(it)) }
                .filter { (id, city) -> city.contains(query, true) || id.contains(query, true) }
                .take(40)
                .toList()
        }
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .bringIntoViewRequester(resultsRequester)
                .fillMaxWidth()
                .heightIn(max = 220.dp)
                .verticalScroll(rememberScrollState())
                .clip(RoundedCornerShape(14.dp))
                .background(c.surface2)
                .border(1.dp, c.line, RoundedCornerShape(14.dp))
                .padding(4.dp),
        ) {
            if (matches.isEmpty()) {
                Text("No time zone found.", color = c.text3, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
            }
            matches.forEach { (id, city) ->
                val z = runCatching { ZoneId.of(id) }.getOrDefault(zone)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            settings.chooseZone(id)
                            query = ""
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(city, color = c.text, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(id.replace('_', ' '), color = c.text3, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            now.atZone(z).format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)),
                            color = c.text2,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(offsetLabel(z), color = c.text3, fontSize = 10.sp)
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(8.dp))
    Text("Every race time follows this zone.", color = c.text3, fontSize = 11.sp)
}

private fun cityName(zone: ZoneId): String =
    zone.id.substringAfterLast('/').replace('_', ' ')

private fun offsetLabel(zone: ZoneId): String {
    val total = zone.rules.getOffset(Instant.now()).totalSeconds
    val sign = if (total >= 0) "+" else "−"
    val hours = kotlin.math.abs(total) / 3600
    val minutes = (kotlin.math.abs(total) % 3600) / 60
    return if (minutes == 0) "UTC$sign$hours" else "UTC$sign$hours:${minutes.toString().padStart(2, '0')}"
}

@Composable
private fun FavoriteSelect(
    label: String,
    value: String,
    empty: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
) {
    val c = LocalF1.current
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Text(label, color = c.text2, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surface2)
                    .border(1.dp, c.line, RoundedCornerShape(12.dp))
                    .clickable { open = true }
                    .padding(start = 14.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    options.firstOrNull { it.first == value }?.second ?: empty,
                    color = c.text,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = c.text3, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(
                expanded = open,
                onDismissRequest = { open = false },
                modifier = Modifier.heightIn(max = 320.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = c.surface,
                tonalElevation = 0.dp,
                shadowElevation = 18.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, c.line),
            ) {
                DropdownMenuItem(
                    text = { Text(empty, fontSize = 13.sp, color = c.text3) },
                    onClick = {
                        onSelect("")
                        open = false
                    },
                )
                options.forEach { (id, name) ->
                    val selected = id == value
                    DropdownMenuItem(
                        text = {
                            Text(
                                name,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) c.primary else c.text,
                            )
                        },
                        onClick = {
                            onSelect(id)
                            open = false
                        },
                    )
                }
            }
        }
    }
}

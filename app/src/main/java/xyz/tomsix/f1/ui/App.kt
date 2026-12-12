package xyz.tomsix.f1.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import xyz.tomsix.f1.data.F1Data
import xyz.tomsix.f1.data.F1Repository
import xyz.tomsix.f1.data.TeamColors
import java.time.ZoneId

@Composable
fun F1App() {
    val context = LocalContext.current
    val settings = remember { Settings(context) }
    val dark = settings.isDark()
    val view = LocalView.current

    SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark
    }

    F1Theme(dark = dark, accentId = settings.accent, font = settings.font) {
        var data by remember { mutableStateOf<F1Data?>(null) }
        var error by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(Unit) {
            runCatching { F1Repository.load(context) }
                .onSuccess { data = it }
                .onFailure { error = it.message ?: "Could not load the F1 data." }
        }

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalF1.current.bg),
        ) {
            when {
                error != null -> CenteredMessage("Something went wrong.", error!!)
                data == null -> LoadingScreen()
                else -> MainContent(data!!, settings, dark)
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    val c = LocalF1.current
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = c.primary, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(14.dp))
        Text("Loading the next race…", color = c.text3, fontSize = 14.sp)
    }
}

@Composable
private fun CenteredMessage(title: String, detail: String) {
    val c = LocalF1.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, color = c.text, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(detail, color = c.text3, fontSize = 13.sp)
    }
}

@Composable
private fun MainContent(data: F1Data, settings: Settings, dark: Boolean) {
    val c = LocalF1.current
    var screen by remember { mutableStateOf("Schedule") }
    var resultsSub by remember { mutableStateOf("Races") }
    var racesRound by remember { mutableStateOf<Int?>(null) }
    var driverCode by remember { mutableStateOf<String?>(null) }
    var settingsOpen by remember { mutableStateOf(false) }
    val zone = remember(settings.zone) {
        if (settings.zone == "system") ZoneId.systemDefault()
        else runCatching { ZoneId.of(settings.zone) }.getOrDefault(ZoneId.systemDefault())
    }

    BackHandler(enabled = settingsOpen) { settingsOpen = false }
    BackHandler(enabled = driverCode != null && !settingsOpen) { driverCode = null }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            AppHeader(
                season = data.season,
                settingsOpen = settingsOpen,
                onSettings = { settingsOpen = !settingsOpen },
            )
            Box(Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .align(Alignment.TopCenter),
                ) {
                    val code = driverCode
                    if (code != null) {
                        DriverProfileScreen(
                            data = data,
                            code = code,
                            settings = settings,
                            sub = resultsSub,
                            onSub = {
                                resultsSub = it
                                driverCode = null
                            },
                            onOpenRace = { round ->
                                resultsSub = "Races"
                                racesRound = round
                                driverCode = null
                            },
                            onBack = { driverCode = null },
                        )
                    } else {
                        val padding = PaddingValues(start = 12.dp, end = 12.dp, top = 20.dp, bottom = 120.dp)
                        val onSub: (String) -> Unit = { resultsSub = it }
                        when (screen) {
                            "Results" -> ResultsScreen(
                                data = data,
                                settings = settings,
                                zone = zone,
                                onOpenDriver = { driverCode = it },
                                contentPadding = padding,
                                sub = resultsSub,
                                onSub = onSub,
                                round = racesRound,
                                onRound = { racesRound = it },
                            )
                            else -> ScheduleScreen(data, zone, padding)
                        }
                    }
                }
            }
        }

        BottomNav(
            selected = screen,
            onSelect = {
                driverCode = null
                screen = it
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
        )

        AnimatedVisibility(
            visible = settingsOpen,
            enter = fadeIn(tween(260)) + slideInHorizontally(tween(320)) { it / 8 },
            exit = fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 10 },
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                SettingsOverlay(settings, data, zone) { settingsOpen = false }
            }
        }
    }
}

@Composable
private fun AppHeader(season: String, settingsOpen: Boolean, onSettings: () -> Unit) {
    val c = LocalF1.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(c.bg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "F1 Calendar",
                    color = c.text,
                    fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    letterSpacing = (-0.3).sp,
                )
                Text(
                    "$season Season",
                    color = c.text3,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                )
            }
            IconButton42(onClick = onSettings, active = settingsOpen) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", modifier = Modifier.size(20.dp))
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
    }
}

@Composable
private fun BottomNav(selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalF1.current
    val items = listOf(
        Triple("Schedule", CalendarIcon, "Schedule"),
        Triple("Results", TrophyIcon, "Results"),
    )

    Box(modifier = modifier.widthIn(max = 420.dp).fillMaxWidth().padding(horizontal = 12.dp)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(22.dp, RoundedCornerShape(999.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(c.surface2)
                .border(1.dp, c.line, RoundedCornerShape(999.dp)),
        ) {
            val gap = 2.dp
            val inner = maxWidth - 8.dp
            val itemWidth = (inner - gap) / 2
            val index = if (selected == "Results") 1 else 0
            val offset by animateDpAsState(
                targetValue = 4.dp + (itemWidth + gap) * index,
                animationSpec = tween(420),
                label = "navOffset",
            )
            Box(
                modifier = Modifier
                    .offset(x = offset, y = 4.dp)
                    .width(itemWidth)
                    .height(50.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(c.primary),
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                items.forEach { (label, icon, key) ->
                    val active = selected == key
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelect(key) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (active) c.onPrimary else c.text2,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            label,
                            color = if (active) c.onPrimary else c.text2,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

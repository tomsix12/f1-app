package xyz.tomsix.f1.ui

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class AccentColors(
    val primary: Color,
    val onPrimary: Color,
    val container: Color,
    val onContainer: Color,
)

data class F1Palette(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val line: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val dark: Boolean,
)

val LocalF1 = staticCompositionLocalOf {
    F1Palette(
        bg = Color(0xFF0B0B0C), surface = Color(0xFF141416), surface2 = Color(0xFF1E1E21),
        surface3 = Color(0xFF29292D), text = Color(0xFFFAFAFB), text2 = Color(0xFFC6C6CA),
        text3 = Color(0xFF8E8E94), line = Color(0xFF2E2E32), primary = Color(0xFFFFB4AB),
        onPrimary = Color(0xFF690005), primaryContainer = Color(0xFF93000A),
        onPrimaryContainer = Color(0xFFFFDAD6), dark = true,
    )
}

data class AccentDefinition(
    val id: String,
    val label: String,
    val light: AccentColors,
    val dark: AccentColors,
)

private fun accent(
    id: String,
    label: String,
    lp: Long, lop: Long, lc: Long, loc: Long,
    dp: Long, dop: Long, dc: Long, doc: Long,
) = AccentDefinition(
    id = id,
    label = label,
    light = AccentColors(Color(lp), Color(lop), Color(lc), Color(loc)),
    dark = AccentColors(Color(dp), Color(dop), Color(dc), Color(doc)),
)

object Accents {
    val all = listOf(
        accent("red", "Red", 0xFFD32F2F, 0xFFFFFFFF, 0xFFFFDAD6, 0xFF410002, 0xFFFFB4AB, 0xFF690005, 0xFF93000A, 0xFFFFDAD6),
        accent("blue", "Blue", 0xFF1565C0, 0xFFFFFFFF, 0xFFD6E3FF, 0xFF001B3E, 0xFFA9C7FF, 0xFF003063, 0xFF00468B, 0xFFD6E3FF),
        accent("green", "Green", 0xFF2E7D32, 0xFFFFFFFF, 0xFFC8E6C9, 0xFF002105, 0xFF8FD694, 0xFF00390F, 0xFF00531B, 0xFFC8E6C9),
        accent("teal", "Teal", 0xFF00695C, 0xFFFFFFFF, 0xFFB2DFDB, 0xFF00201C, 0xFF6FD8C8, 0xFF00382F, 0xFF005144, 0xFFB2DFDB),
        accent("amber", "Amber", 0xFF8A4F00, 0xFFFFFFFF, 0xFFFFE0B2, 0xFF2B1700, 0xFFFFB95C, 0xFF4A2800, 0xFF6A3B00, 0xFFFFE0B2),
        accent("pink", "Pink", 0xFFB0005C, 0xFFFFFFFF, 0xFFFFD9E2, 0xFF3E001D, 0xFFFFB1C8, 0xFF64002F, 0xFF8E0046, 0xFFFFD9E2),
        accent("violet", "Violet", 0xFF6A3DB8, 0xFFFFFFFF, 0xFFEADDFF, 0xFF23005C, 0xFFD0BCFF, 0xFF3A1D71, 0xFF513A87, 0xFFEADDFF),
        accent("graphite", "Graphite", 0xFF2E2E32, 0xFFFFFFFF, 0xFFE4E4E7, 0xFF1B1B1E, 0xFFE4E4E7, 0xFF1B1B1E, 0xFF3C3C40, 0xFFE4E4E7),
    )

    fun byId(id: String): AccentDefinition = all.firstOrNull { it.id == id } ?: all.first()
}

/** Reads the same preference keys the web dashboard uses. */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("f1.prefs", Context.MODE_PRIVATE)

    var mode by mutableStateOf(prefs.getString("f1.mode", "dark") ?: "dark")
        private set
    var accent by mutableStateOf(prefs.getString("f1.accent", "red") ?: "red")
        private set
    var font by mutableStateOf(prefs.getString("f1.font", "sans") ?: "sans")
        private set
    var zone by mutableStateOf(prefs.getString("f1.timezone", "system") ?: "system")
        private set
    var favDriver by mutableStateOf(prefs.getString("f1.fav.driver", "") ?: "")
        private set
    var favTeam by mutableStateOf(prefs.getString("f1.fav.team", "") ?: "")
        private set

    fun chooseMode(value: String) { mode = value; prefs.edit().putString("f1.mode", value).apply() }
    fun chooseAccent(value: String) { accent = value; prefs.edit().putString("f1.accent", value).apply() }
    fun chooseFont(value: String) { font = value; prefs.edit().putString("f1.font", value).apply() }
    fun chooseZone(value: String) { zone = value; prefs.edit().putString("f1.timezone", value).apply() }
    fun chooseFavDriver(value: String) { favDriver = value; prefs.edit().putString("f1.fav.driver", value).apply() }
    fun chooseFavTeam(value: String) { favTeam = value; prefs.edit().putString("f1.fav.team", value).apply() }
}

/** Derives the effective light/dark mode, following the system when asked to. */
@Composable
fun Settings.isDark(): Boolean = when (mode) {
    "light" -> false
    "dark" -> true
    else -> isSystemInDarkTheme()
}

private fun bodyFont(font: String): FontFamily = when (font) {
    "serif" -> FontFamily.Serif
    "mono" -> FontFamily.Monospace
    else -> FontFamily.SansSerif
}

private fun typography(font: String): Typography {
    val family = bodyFont(font)
    val display = family
    return Typography(
        displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, lineHeight = 36.sp, letterSpacing = (-1.2).sp),
        displayMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 31.sp, letterSpacing = (-1.0).sp),
        displaySmall = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 27.sp, letterSpacing = (-0.8).sp),
        headlineLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 25.sp, letterSpacing = (-0.6).sp),
        headlineMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, lineHeight = 23.sp, letterSpacing = (-0.5).sp),
        titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 22.sp, letterSpacing = (-0.3).sp),
        titleMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, letterSpacing = (-0.2).sp),
        titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 19.sp),
        bodyLarge = TextStyle(fontFamily = family, fontSize = 14.sp, lineHeight = 21.sp),
        bodyMedium = TextStyle(fontFamily = family, fontSize = 13.sp, lineHeight = 19.sp),
        bodySmall = TextStyle(fontFamily = family, fontSize = 12.sp, lineHeight = 17.sp),
        labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 17.sp),
        labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.4.sp),
        labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 9.5.sp, lineHeight = 12.sp, letterSpacing = 1.1.sp),
    )
}

@Composable
fun F1Theme(
    dark: Boolean,
    accentId: String,
    font: String,
    content: @Composable () -> Unit,
) {
    val accent = Accents.byId(accentId).let { if (dark) it.dark else it.light }
    val palette = if (dark) {
        F1Palette(
            bg = Color(0xFF0B0B0C), surface = Color(0xFF141416), surface2 = Color(0xFF1E1E21),
            surface3 = Color(0xFF29292D), text = Color(0xFFFAFAFB), text2 = Color(0xFFC6C6CA),
            text3 = Color(0xFF8E8E94), line = Color(0xFF2E2E32),
            primary = accent.primary, onPrimary = accent.onPrimary,
            primaryContainer = accent.container, onPrimaryContainer = accent.onContainer,
            dark = true,
        )
    } else {
        F1Palette(
            bg = Color(0xFFF6F6F7), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFEFEFF1),
            surface3 = Color(0xFFE4E4E7), text = Color(0xFF0B0B0C), text2 = Color(0xFF3C3C40),
            text3 = Color(0xFF68686E), line = Color(0xFFDDDDE0),
            primary = accent.primary, onPrimary = accent.onPrimary,
            primaryContainer = accent.container, onPrimaryContainer = accent.onContainer,
            dark = false,
        )
    }

    CompositionLocalProvider(LocalF1 provides palette) {
        MaterialTheme(
            colorScheme = if (dark) {
                darkColorScheme(
                    primary = palette.primary, onPrimary = palette.onPrimary,
                    primaryContainer = palette.primaryContainer, onPrimaryContainer = palette.onPrimaryContainer,
                    background = palette.bg, onBackground = palette.text,
                    surface = palette.surface, onSurface = palette.text,
                    surfaceVariant = palette.surface2, onSurfaceVariant = palette.text2,
                    outline = palette.line,
                )
            } else {
                lightColorScheme(
                    primary = palette.primary, onPrimary = palette.onPrimary,
                    primaryContainer = palette.primaryContainer, onPrimaryContainer = palette.onPrimaryContainer,
                    background = palette.bg, onBackground = palette.text,
                    surface = palette.surface, onSurface = palette.text,
                    surfaceVariant = palette.surface2, onSurfaceVariant = palette.text2,
                    outline = palette.line,
                )
            },
            typography = typography(font),
            content = content,
        )
    }
}

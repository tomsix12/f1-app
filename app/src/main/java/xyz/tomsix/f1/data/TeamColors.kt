package xyz.tomsix.f1.data

/** Team identity colours copied from the web dashboard, dark and light variants. */
object TeamColors {
    private val dark = mapOf(
        "mercedes" to 0xFF2EE6D0,
        "ferrari" to 0xFFFF2D3D,
        "red_bull" to 0xFF5B7BFF,
        "mclaren" to 0xFFFF8C1A,
        "rb" to 0xFF7E9DFF,
        "racing_bulls" to 0xFF7E9DFF,
        "alphatauri" to 0xFF7E9DFF,
        "alpine" to 0xFF2A9BE0,
        "haas" to 0xFFC4C8CC,
        "audi" to 0xFFE0334A,
        "sauber" to 0xFFE0334A,
        "kick_sauber" to 0xFFE0334A,
        "williams" to 0xFF6FD0FF,
        "aston_martin" to 0xFF3DD6A0,
        "cadillac" to 0xFFF2C84B,
    )

    private val light = mapOf(
        "mercedes" to 0xFF00857A,
        "ferrari" to 0xFFC8001C,
        "red_bull" to 0xFF1E3FD6,
        "mclaren" to 0xFFC75000,
        "rb" to 0xFF2A4FD0,
        "racing_bulls" to 0xFF2A4FD0,
        "alphatauri" to 0xFF2A4FD0,
        "alpine" to 0xFF0B5C8F,
        "haas" to 0xFF5F6368,
        "audi" to 0xFFA3122A,
        "sauber" to 0xFFA3122A,
        "kick_sauber" to 0xFFA3122A,
        "williams" to 0xFF0077B6,
        "aston_martin" to 0xFF0B7A55,
        "cadillac" to 0xFFA67C00,
    )

    fun of(id: String, darkTheme: Boolean): Long =
        (if (darkTheme) dark else light)[id] ?: if (darkTheme) 0xFFC4C8CC else 0xFF5F6368

    val displayNames = mapOf(
        "red_bull" to "Red Bull Racing",
        "rb" to "Racing Bulls",
        "haas" to "Haas",
        "alpine" to "Alpine",
        "cadillac" to "Cadillac",
        "aston_martin" to "Aston Martin",
        "audi" to "Audi",
    )

    fun name(id: String, fallback: String): String = displayNames[id] ?: fallback
}

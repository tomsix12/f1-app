package xyz.tomsix.f1.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Format {
    private val monthDay = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
    private val dayMonth = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
    private val weekday = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
    private val dayFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
    private val longFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)

    fun range(from: LocalDate, to: LocalDate): String {
        val sameMonth = from.month == to.month && from.year == to.year
        return if (sameMonth) {
            "${from.dayOfMonth}–${to.dayOfMonth} ${to.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }}"
        } else {
            "${from.format(dayMonth)} – ${to.format(dayMonth)}"
        }
    }

    /** "Andrea Kimi Antonelli" becomes "A. Antonelli" on phone layouts. */
    fun shortName(name: String): String {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        if (parts.size < 2) return name.trim()
        return "${parts.first().first()}. ${parts.last()}"
    }

    fun date(date: LocalDate): String = date.format(dayMonth)
    fun weekday(date: LocalDate): String = date.format(weekday).uppercase(Locale.ENGLISH)
    fun dayMonth(date: LocalDate): String = date.format(dayFmt)
    fun longDate(date: LocalDate): String = date.format(longFmt)
    fun time(instant: Instant, zone: ZoneId): String = instant.atZone(zone).format(timeFmt)
    fun time(instant: Instant): String = instant.atZone(ZoneId.systemDefault()).format(timeFmt)

    fun updated(fetchedAt: String, zone: ZoneId): String = runCatching {
        val instant = Instant.parse(fetchedAt)
        "Last updated ${instant.atZone(zone).format(DateTimeFormatter.ofPattern("EEE d MMM yyyy, HH:mm z", Locale.ENGLISH))}"
    }.getOrDefault("Last updated from the bundled snapshot")
}

/** Country → emoji flag used in the calendar and result cards. */
object Flags {
    private val map = mapOf(
        "Australia" to "🇦🇺",
        "China" to "🇨🇳",
        "Japan" to "🇯🇵",
        "USA" to "🇺🇸",
        "United States" to "🇺🇸",
        "Canada" to "🇨🇦",
        "Monaco" to "🇲🇨",
        "Spain" to "🇪🇸",
        "Austria" to "🇦🇹",
        "UK" to "🇬🇧",
        "United Kingdom" to "🇬🇧",
        "Belgium" to "🇧🇪",
        "Hungary" to "🇭🇺",
        "Netherlands" to "🇳🇱",
        "Italy" to "🇮🇹",
        "Azerbaijan" to "🇦🇿",
        "Bahrain" to "🇧🇭",
        "Singapore" to "🇸🇬",
        "Malaysia" to "🇲🇾",
        "Mexico" to "🇲🇽",
        "Brazil" to "🇧🇷",
        "Qatar" to "🇶🇦",
        "UAE" to "🇦🇪",
        "United Arab Emirates" to "🇦🇪",
        "Saudi Arabia" to "🇸🇦",
    )

    fun of(country: String): String = map[country] ?: nationalities[country] ?: "🏁"

    private val nationalities = mapOf(
        "Italian" to "🇮🇹",
        "Dutch" to "🇳🇱",
        "British" to "🇬🇧",
        "Monegasque" to "🇲🇨",
        "Australian" to "🇦🇺",
        "French" to "🇫🇷",
        "New Zealander" to "🇳🇿",
        "Argentine" to "🇦🇷",
        "Brazilian" to "🇧🇷",
        "German" to "🇩🇪",
        "Spanish" to "🇪🇸",
        "Thai" to "🇹🇭",
        "Japanese" to "🇯🇵",
        "Canadian" to "🇨🇦",
        "Finnish" to "🇫🇮",
        "Mexican" to "🇲🇽",
        "Chinese" to "🇨🇳",
        "Danish" to "🇩🇰",
        "American" to "🇺🇸",
        "Swiss" to "🇨🇭",
        "Austrian" to "🇦🇹",
        "Belgian" to "🇧🇪",
        "Polish" to "🇵🇱",
        "Swedish" to "🇸🇪",
    )
}

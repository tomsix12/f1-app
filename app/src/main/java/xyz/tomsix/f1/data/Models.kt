package xyz.tomsix.f1.data

import java.time.Instant
import java.time.LocalDate

data class Session(
    val name: String,
    val type: String,
    val start: Instant,
    val minutes: Int,
)

data class Winner(
    val driver: String,
    val code: String,
    val teamId: String,
    val team: String,
    val result: String,
)

data class Race(
    val round: Int,
    val name: String,
    val circuit: String,
    val city: String,
    val country: String,
    val date: LocalDate,
    val start: Instant,
    val weekFrom: LocalDate,
    val sprint: Boolean,
    val sessions: List<Session>,
    val winner: Winner?,
)

data class DriverStanding(
    val pos: Int,
    val name: String,
    val code: String,
    val teamId: String,
    val team: String,
    val points: Double,
    val wins: Int,
    val number: String,
    val nationality: String,
)

data class TeamStanding(
    val pos: Int,
    val id: String,
    val name: String,
    val points: Double,
    val wins: Int,
)

data class RaceResult(
    val pos: Int,
    val code: String,
    val driver: String,
    val teamId: String,
    val team: String,
    val grid: Int,
    val laps: Int,
    val status: String,
    val time: String,
    val points: Double,
    val fastestLap: Boolean,
    val fastestLapTime: String,
    val fastestLapLap: Int,
)

data class QualiResult(
    val pos: Int,
    val code: String,
    val driver: String,
    val teamId: String,
    val team: String,
    val q1: String,
    val q2: String,
    val q3: String,
)

data class F1Data(
    val season: String,
    val fetchedAt: String,
    val races: List<Race>,
    val drivers: List<DriverStanding>,
    val teams: List<TeamStanding>,
    val results: Map<Int, List<RaceResult>>,
    val sprints: Map<Int, List<RaceResult>>,
    val qualifying: Map<Int, List<QualiResult>>,
    val poles: Map<Int, String>,
) {
    val latestRound: Int get() = races.maxOfOrNull { it.round } ?: 0

    fun race(round: Int): Race? = races.firstOrNull { it.round == round }

    fun driver(code: String): DriverStanding? = drivers.firstOrNull { it.code == code }
}

fun Double.pointsText(): String =
    if (this % 1.0 == 0.0) toInt().toString() else String.format(java.util.Locale.US, "%.1f", this)

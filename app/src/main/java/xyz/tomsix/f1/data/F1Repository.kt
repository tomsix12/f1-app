package xyz.tomsix.f1.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate

object F1Repository {

    suspend fun load(context: Context): F1Data = withContext(Dispatchers.IO) {
        val data = JSONObject(context.assets.open("data.json").bufferedReader().use { it.readText() })
        val details = JSONObject(context.assets.open("details.json").bufferedReader().use { it.readText() })
        parse(data, details)
    }

    private fun parse(data: JSONObject, details: JSONObject): F1Data {
        val races = data.getJSONArray("races").mapObjects(::parseRace)
        val drivers = data.getJSONArray("drivers").mapObjects(::parseDriver)
        val teams = data.getJSONArray("teams").mapObjects(::parseTeam)

        return F1Data(
            season = data.optString("season", "2026"),
            fetchedAt = data.optString("fetchedAt", ""),
            races = races,
            drivers = drivers,
            teams = teams,
            results = parseResultMap(details.optJSONObject("races")),
            sprints = parseResultMap(details.optJSONObject("sprints")),
            qualifying = parseQualiMap(details.optJSONObject("qualifying")),
            poles = parsePoles(details.optJSONObject("poles")),
        )
    }

    private fun parseRace(o: JSONObject): Race {
        val date = LocalDate.parse(o.getString("date"))
        val start = runCatching { Instant.parse(o.getString("start")) }
            .getOrElse { runCatching { Instant.parse(o.getString("time").let { "${o.getString("date")}T$it" }) }.getOrElse { date.atStartOfDay().toInstant(java.time.ZoneOffset.UTC) } }
        val weekFrom = o.optString("weekFrom", o.getString("date")).let { runCatching { LocalDate.parse(it) }.getOrDefault(date) }
        val sessions = o.optJSONArray("sessions")?.mapObjects { s ->
            Session(
                name = s.getString("name"),
                type = s.optString("type", "practice"),
                start = Instant.parse(s.getString("start")),
                minutes = s.optInt("minutes", 60),
            )
        } ?: emptyList()
        val winner = o.optJSONObject("winner")?.let {
            Winner(
                driver = it.optString("driver"),
                code = it.optString("code"),
                teamId = it.optString("teamId"),
                team = it.optString("team"),
                result = it.optString("result"),
            )
        }
        return Race(
            round = o.getInt("round"),
            name = o.getString("name"),
            circuit = o.optString("circuit"),
            city = o.optString("city"),
            country = o.optString("country"),
            date = date,
            start = start,
            weekFrom = weekFrom,
            sprint = o.optBoolean("sprint", false),
            sessions = sessions,
            winner = winner,
        )
    }

    private fun parseDriver(o: JSONObject) = DriverStanding(
        pos = o.getInt("pos"),
        name = o.getString("name"),
        code = o.getString("code"),
        teamId = o.optString("teamId"),
        team = o.optString("team"),
        points = o.optDouble("points", 0.0),
        wins = o.optInt("wins", 0),
        number = o.optString("number"),
        nationality = o.optString("nationality"),
    )

    private fun parseTeam(o: JSONObject) = TeamStanding(
        pos = o.getInt("pos"),
        id = o.getString("id"),
        name = o.getString("name"),
        points = o.optDouble("points", 0.0),
        wins = o.optInt("wins", 0),
    )

    private fun parseResultMap(obj: JSONObject?): Map<Int, List<RaceResult>> {
        if (obj == null) return emptyMap()
        return obj.keys().asSequence().associate { key ->
            key.toInt() to obj.getJSONArray(key).mapObjects { r ->
                RaceResult(
                    pos = r.getInt("pos"),
                    code = r.optString("code"),
                    driver = r.optString("driver"),
                    teamId = r.optString("teamId"),
                    team = r.optString("team"),
                    grid = r.optInt("grid", 0),
                    laps = r.optInt("laps", 0),
                    status = r.optString("status"),
                    time = r.optString("time"),
                    points = r.optDouble("points", 0.0),
                    fastestLap = r.optBoolean("fastestLap", false),
                    fastestLapTime = r.optString("fastestLapTime"),
                    fastestLapLap = r.optInt("fastestLapLap", 0),
                )
            }
        }
    }

    private fun parseQualiMap(obj: JSONObject?): Map<Int, List<QualiResult>> {
        if (obj == null) return emptyMap()
        return obj.keys().asSequence().associate { key ->
            key.toInt() to obj.getJSONArray(key).mapObjects { q ->
                QualiResult(
                    pos = q.getInt("pos"),
                    code = q.optString("code"),
                    driver = q.optString("driver"),
                    teamId = q.optString("teamId"),
                    team = q.optString("team"),
                    q1 = q.optString("q1"),
                    q2 = q.optString("q2"),
                    q3 = q.optString("q3"),
                )
            }
        }
    }

    private fun parsePoles(obj: JSONObject?): Map<Int, String> {
        if (obj == null) return emptyMap()
        return obj.keys().asSequence().associate { key -> key.toInt() to obj.optString(key) }
    }
}

private inline fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
    (0 until length()).map { transform(getJSONObject(it)) }

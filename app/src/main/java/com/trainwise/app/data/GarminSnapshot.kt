package com.trainwise.app.data

import com.trainwise.app.model.*
import java.time.LocalDate
import org.json.JSONObject
import kotlin.math.roundToInt

/** Offline snapshot format. No credentials, network access or personal fixture data. */
internal object GarminSnapshot {
    private fun JSONObject.number(k: String): Double? =
        (opt(k) as? Number)?.toDouble()?.takeIf { it.isFinite() }
    private fun JSONObject.integer(k: String): Int? = number(k)?.roundToInt()
    private fun JSONObject.str(k: String): String? = (opt(k) as? String)?.takeIf { it.isNotBlank() }
    private fun JSONObject.date(k: String): String = LocalDate.parse(getString(k)).toString()
    private fun HealthDay.recovery(): Recovery? { return Recovery(
        hrv ?: return null, restingHr ?: return null, sleepScore ?: return null,
        bodyBatteryHigh ?: return null, stress ?: return null
    ) }
    fun apply(raw: String, base: AppState, today: LocalDate = LocalDate.now()): AppState {
        val o = JSONObject(raw)
        require(o.getString("format") == "endurance-garmin-snapshot" && o.getInt("schemaVersion") == 1)
        require(o.getString("source") == "Garmin")
        val from = LocalDate.parse(o.date("dateFrom"))
        val to = LocalDate.parse(o.date("dateTo"))
        require(!from.isAfter(to) && !to.isAfter(today))
        fun dateWithin(x: JSONObject): String = x.date("date").also {
            val d = LocalDate.parse(it)
            require(!d.isBefore(from) && !d.isAfter(to))
        }
        val dailyArray = o.getJSONArray("daily")
        val activityArray = o.getJSONArray("workouts")
        require(dailyArray.length() in 1..366 && activityArray.length() <= 1000)
        val days = (0 until dailyArray.length()).map { i ->
            val d = dailyArray.getJSONObject(i)
            HealthDay(dateWithin(d), d.integer("hrv")?.takeIf{it>0}, d.integer("restingHr")?.takeIf{it>0},
                d.integer("sleepScore"), d.integer("sleepSeconds")?.takeIf{it in 0..86400},
                d.integer("stress"), d.integer("bodyBatteryHigh"), d.integer("bodyBatteryLow"),
                d.integer("bodyBatterySample")?.takeIf{it in 0..100}, d.str("bodyBatterySampleLocal"), d.optBoolean("partial"))
        }.sortedBy { it.date }
        require(days.map { it.date }.distinct().size == days.size)
        val dayMap = days.associateBy { it.date }
        val workouts = (0 until activityArray.length()).map { i ->
            val a = activityArray.getJSONObject(i)
            val date = dateWithin(a)
            val duration = a.number("minutes") ?: error("Missing duration")
            require(duration > 0 && duration <= 1440)
            val id = a.getString("id").also { require(it.isNotBlank()) }
            val type = a.getString("type")
            require(type in setOf("run","strength","tennis","yoga","bike","swim","other"))
            Workout(id=id, date=date, type=type, workoutKind=a.optString("workoutKind",type),
                title=a.getString("title").take(200), minutes=duration,
                distanceKm=a.number("distanceKm")?.takeIf{it>=0}, avgPace=a.str("avgPace"),
                avgPaceSec=a.integer("avgPaceSec"), firstKmPaceSec=a.integer("firstKmPaceSec"),
                avgHr=a.integer("avgHr"), maxHr=a.integer("maxHr"), hrDriftPct=a.number("hrDriftPct"),
                paceCv=a.number("paceCv"), cadenceSpm=a.integer("cadenceSpm"), rpe=a.integer("rpe"),
                trainingEffect=a.number("trainingEffect"), trainingLoad=a.number("trainingLoad"),
                highHrPct=a.number("highHrPct"), highHrThreshold=a.integer("highHrThreshold"),
                weeklyRunKm=a.number("weeklyRunKm"), totalReps=a.integer("totalReps"),
                recoveryBefore=dayMap[date]?.recovery(),
                recoveryNextDay=dayMap[LocalDate.parse(date).plusDays(1).toString()]?.recovery(),
                device=a.optString("device").take(100), detailNote=a.str("detailNote"))
        }.distinctBy { it.id }.sortedByDescending { it.date }
        val prior = days.filter { it.date < today.toString() }.takeLast(28)
        val current = dayMap[today.toString()]
        fun avg(v: List<Int>): Int? = if (v.isEmpty()) null else v.average().roundToInt()
        val sleep = prior.mapNotNull { it.sleepSeconds }
        // Historical snapshots are never treated as today's readings.
        return base.copy(baselineHrv=avg(prior.mapNotNull{it.hrv}),
            baselineRestingHr=avg(prior.mapNotNull{it.restingHr}),
            baselineSleepHours=if(sleep.isEmpty()) null else sleep.average()/3600.0,
            todayHrv=current?.hrv, todayRestingHr=current?.restingHr,
            todaySleepHours=current?.sleepSeconds?.div(3600.0),
            todayBodyBattery=current?.bodyBatterySample, todayStress=current?.stress,
            workouts=workouts, daily=days, snapshotDate=days.lastOrNull()?.date)
    }
}

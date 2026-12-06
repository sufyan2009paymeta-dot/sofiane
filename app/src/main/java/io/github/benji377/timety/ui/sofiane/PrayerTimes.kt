package io.github.benji377.timety.ui.sofiane

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** One prayer with its local time. [nameKey] is "fajr", "dhuhr", "asr", "maghrib" or "isha". */
data class Prayer(val nameKey: String, val time: LocalTime)

/**
 * Offline prayer times from the standard solar formulas (same maths as PrayTimes.org).
 * Defaults follow the Moroccan ministry method: Fajr 19 deg, Isha 17 deg, Dhuhr +5 min,
 * Maghrib +5 min, standard Asr. Times are approximate (about a minute or two).
 */
object PrayerTimes {
    const val CASABLANCA_LAT = 33.5731
    const val CASABLANCA_LNG = -7.5898

    private fun rad(d: Double) = d * PI / 180.0
    private fun deg(r: Double) = r * 180.0 / PI
    private fun fix(a: Double, b: Double): Double { val r = a - b * Math.floor(a / b); return r }

    private fun julian(date: LocalDate): Double {
        var y = date.year; var m = date.monthValue; val d = date.dayOfMonth
        if (m <= 2) { y -= 1; m += 12 }
        val a = y / 100
        val b = 2 - a + a / 4
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + d + b - 1524.5
    }

    /** The five prayers (no sunrise). */
    fun forDate(date: LocalDate, lat: Double = CASABLANCA_LAT, lng: Double = CASABLANCA_LNG, zone: ZoneId = ZoneId.systemDefault()): List<Prayer> =
        sixTimes(date, lat, lng, zone).filter { it.nameKey != "sunrise" }

    /** Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha. */
    fun sixTimes(
        date: LocalDate,
        lat: Double = CASABLANCA_LAT,
        lng: Double = CASABLANCA_LNG,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<Prayer> {
        val jd = julian(date) - lng / (15.0 * 24.0)
        val d = jd - 2451545.0
        val g = rad(fix(357.529 + 0.98560028 * d, 360.0))
        val q = fix(280.459 + 0.98564736 * d, 360.0)
        val l = rad(fix(q + 1.915 * sin(g) + 0.020 * sin(2 * g), 360.0))
        val e = rad(23.439 - 0.00000036 * d)
        val ra = fix(deg(atan2(cos(e) * sin(l), cos(l))) / 15.0, 24.0)
        val decl = asin(sin(e) * sin(l))
        val eqt = q / 15.0 - ra
        val offsetHours = zone.rules.getOffset(LocalDateTime.of(date, LocalTime.NOON)).totalSeconds / 3600.0
        val noon = fix(12.0 - eqt, 24.0) - lng / 15.0 + offsetHours

        fun angleTime(angleDeg: Double, ccw: Boolean): Double {
            val latR = rad(lat)
            val c = (-sin(rad(angleDeg)) - sin(decl) * sin(latR)) / (cos(decl) * cos(latR))
            val t = deg(acos(c.coerceIn(-1.0, 1.0))) / 15.0
            return noon + if (ccw) -t else t
        }
        val asrAngle = -deg(atan(1.0 / (1.0 + tan(abs(rad(lat) - decl)))))
        val fajr = angleTime(19.0, true)
        val sunrise = angleTime(0.833, true)
        val sunset = angleTime(0.833, false)
        val dhuhr = noon + 5.0 / 60.0
        val asr = angleTime(asrAngle, false)
        val maghrib = sunset + 5.0 / 60.0
        val isha = angleTime(17.0, false)

        fun lt(h: Double): LocalTime {
            val mins = Math.round(fix(h, 24.0) * 60.0).toInt()
            return LocalTime.of((mins / 60) % 24, mins % 60)
        }
        return listOf(
            Prayer("fajr", lt(fajr)), Prayer("sunrise", lt(sunrise)), Prayer("dhuhr", lt(dhuhr)), Prayer("asr", lt(asr)),
            Prayer("maghrib", lt(maghrib)), Prayer("isha", lt(isha)),
        )
    }

    /** The next prayer after [now] today, or tomorrow's Fajr. Second value is the target date-time. */
    fun next(now: LocalDateTime): Pair<Prayer, LocalDateTime> {
        val today = forDate(now.toLocalDate())
        today.firstOrNull { now.toLocalTime().isBefore(it.time) }?.let { return it to now.toLocalDate().atTime(it.time) }
        val tomorrow = now.toLocalDate().plusDays(1)
        val fajr = forDate(tomorrow).first()
        return fajr to tomorrow.atTime(fajr.time)
    }
}

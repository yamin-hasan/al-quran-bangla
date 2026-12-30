package com.alquran.bangla.apple.utils

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.floor

data class DayPrayers(
    val sahriEnd: Date,
    val fajr: Date,
    val sunrise: Date,
    val ishraq: Date,
    val diprohor: Date,
    val zuhr: Date,
    val asr: Date,
    val sunset: Date,
    val maghrib: Date,
    val isha: Date
)

object PrayerTimeHelper {

    fun calculate(lat: Double, lon: Double, madhabStr: String, date: Date = Date()): DayPrayers {
        val coordinates = Coordinates(lat, lon)
        val params = CalculationMethod.KARACHI.parameters
        params.madhab = if (madhabStr == "shafi") Madhab.SHAFI else Madhab.HANAFI
        val components = DateComponents.from(date)
        val pt = PrayerTimes(coordinates, components, params)

        val sahriEnd = Date(pt.fajr.time - 6 * 60 * 1000L)
        val ishraq = Date(pt.sunrise.time + 15 * 60 * 1000L)
        val diprohor = Date(pt.dhuhr.time - 10 * 60 * 1000L)
        val sunset = Date(pt.maghrib.time - 3 * 60 * 1000L)

        return DayPrayers(
            sahriEnd = sahriEnd,
            fajr = pt.fajr,
            sunrise = pt.sunrise,
            ishraq = ishraq,
            diprohor = diprohor,
            zuhr = pt.dhuhr,
            asr = pt.asr,
            sunset = sunset,
            maghrib = pt.maghrib,
            isha = pt.isha
        )
    }

    fun formatTime(date: Date, isBangla: Boolean): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.ENGLISH)
        val str = sdf.format(date)
        return FontHelper.toBanglaDigits(str, isBangla)
    }

    fun getOfflineHijriDate(offsetDays: Int, isBangla: Boolean): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, offsetDays)
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)

        val jd = floor(365.25 * (if (m <= 2) y - 1 else y) + 4716) +
            floor(30.6001 * (if (m <= 2) m + 13 else m + 1)) + d +
            (2 - floor((if (m <= 2) y - 1 else y) / 100.0) + floor(floor((if (m <= 2) y - 1 else y) / 100.0) / 4.0)) - 1524.5

        val l = floor(jd - 1948439.5).toLong() + 10632
        val n = floor((l - 1) / 10631.0).toLong()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0) * floor((50 * l2) / 17719.0) +
            floor(l2 / 5670.0) * floor((43 * l2) / 15238.0)).toLong()
        val l3 = l2 - (floor((30 - j) / 15.0) * floor((17719 * j) / 50.0) +
            floor(j / 16.0) * floor((15238 * j) / 43.0)).toLong() + 29
        val hMonth = floor((24 * l3) / 709.0).toInt().coerceIn(1, 12)
        val hDay = (l3 - floor((709 * hMonth) / 24.0).toLong()).toInt().coerceIn(1, 30)
        val hYear = (30 * n + j - 30).toInt()

        val monthsBn = arrayOf("মুহররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ")
        val monthsEn = arrayOf("Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Shaban", "Ramadan", "Shawwal", "Dhul Qadah", "Dhul Hijjah")

        val raw = if (isBangla) "$hDay ${monthsBn[hMonth - 1]} $hYear" else "$hDay ${monthsEn[hMonth - 1]} $hYear AH"
        return FontHelper.toBanglaDigits(raw, isBangla)
    }
}

package com.kyansoftco.instore.ordering.core.ui.util

import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.Calendar
import java.util.Locale
import java.util.Locale.Builder

/**
 * Accurate Gregorian → Jalali (Persian) calendar converter and formatter.
 * Based on the "jalaali" algorithm (uses the real 33-year Persian leap-year cycle).
 */
object JalaliCalendarConverter {

    private val MONTH_NAMES = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    private val PERSIAN_LOCALE: Locale = Builder().setLanguage("fa").build()

    // Persian calendar leap-year breakpoints — valid for Jalali years -61..3177
    private val BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
        1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
    )

    // Matches the date part of ISO strings like "2027-11-11T00:00:00", "2027-11-11", "2027-11-11T00:00:00Z"
    private val ISO_DATE_REGEX = Regex("""^\s*(\d{4})-(\d{2})-(\d{2})""")

    private data class JalCalResult(val leap: Int, val gy: Int, val march: Int)

    /**
     * Converts Gregorian Date (year, month 1-12, day 1-31) to Jalali Date.
     * @return Triple(year, month 1-12, day 1-31)
     */
    fun toJalali(gYear: Int, gMonth: Int, gDay: Int): Triple<Int, Int, Int> {
        val jdn = g2d(gYear, gMonth, gDay)
        val (gy, _, _) = d2g(jdn)
        var jy = gy - 621
        var r = jalCal(jy)
        var jdn1f = g2d(r.gy, 3, r.march)
        var k = jdn - jdn1f

        if (k < 0) {
            jy -= 1
            r = jalCal(jy)
            jdn1f = g2d(r.gy, 3, r.march)
            k = jdn - jdn1f
        }

        val jm: Int
        val jd: Int
        if (k <= 185) {
            jm = 1 + k / 31
            jd = k % 31 + 1
        } else {
            val k2 = k - 186
            jm = 7 + k2 / 30
            jd = k2 % 30 + 1
        }

        return Triple(jy, jm, jd)
    }

    // -------------------------------------------------------------------------
    // Formatting Helper Functions
    // -------------------------------------------------------------------------

    /**
     * Formats [Calendar] to short Persian Date with month name (e.g., "۳۱ شهریور").
     * Used for Live Header components.
     */
    fun getPersianDate(cal: Calendar): String {
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val (_, jm, jd) = toJalali(gYear, gMonth, gDay)
        val dayFa = String.format(PERSIAN_LOCALE, "%d", jd)
        val monthName = MONTH_NAMES.getOrElse(jm - 1) { "" }

        return "$dayFa $monthName"
    }

    /**
     * Formats an ISO-8601 date/date-time string (e.g. "2027-11-11T00:00:00")
     * to a short Jalali "day monthName" string (e.g. "۲۰ آبان").
     */
    fun formatIsoToPersianDayMonth(
        isoDateTime: String?,
        persianDigits: Boolean = true,
    ): String {
        if (isoDateTime.isNullOrBlank()) return ""

        val match = ISO_DATE_REGEX.find(isoDateTime) ?: return ""
        val (yStr, mStr, dStr) = match.destructured
        val gYear = yStr.toInt()
        val gMonth = mStr.toInt()
        val gDay = dStr.toInt()

        if (gMonth !in 1..12 || gDay !in 1..31) return ""

        val (_, jm, jd) = toJalali(gYear, gMonth, gDay)
        val monthName = MONTH_NAMES.getOrElse(jm - 1) { return "" }
        val dayText = if (persianDigits) String.format(PERSIAN_LOCALE, "%d", jd) else jd.toString()

        return "$dayText $monthName"
    }

    /**
     * Formats an ISO-8601 date/date-time string to "yyyy/MM/dd ساعت HH:mm" in Jalali (ASCII digits),
     * matching OrderDetailScreen. Falls back to "yyyy/MM/dd" when time part is missing.
     */
    fun formatIsoToJalaliDateTime(isoDateTime: String?): String {
        val raw = isoDateTime?.trim().orEmpty()
        if (raw.isEmpty()) return ""

        val localDateTime = runCatching {
            OffsetDateTime.parse(raw).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
        }.recoverCatching {
            Instant.parse(raw).atZone(ZoneId.systemDefault()).toLocalDateTime()
        }.recoverCatching {
            LocalDateTime.parse(raw)
        }.getOrNull()

        if (localDateTime != null) {
            val (jy, jm, jd) = toJalali(
                gYear = localDateTime.year,
                gMonth = localDateTime.monthValue,
                gDay = localDateTime.dayOfMonth,
            )
            return String.format(
                Locale.US,
                "%04d/%02d/%02d ساعت %02d:%02d",
                jy,
                jm,
                jd,
                localDateTime.hour,
                localDateTime.minute,
            )
        }

        val match = ISO_DATE_REGEX.find(raw) ?: return ""
        val (y, m, d) = match.destructured
        val gYear = y.toIntOrNull() ?: return ""
        val gMonth = m.toIntOrNull()?.takeIf { it in 1..12 } ?: return ""
        val gDay = d.toIntOrNull()?.takeIf { it in 1..31 } ?: return ""

        val (jy, jm, jd) = toJalali(gYear, gMonth, gDay)
        return String.format(Locale.US, "%04d/%02d/%02d", jy, jm, jd)
    }

    /**
     * Formats timestamp (millis) to "HH:mm - yyyy/MM/dd" in Persian/Jalali format.
     * Used for Order History and Timestamps.
     */
    fun formatJalaliTimestamp(timestamp: Long): String {
        if (timestamp <= 0) return ""

        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val (jy, jm, jd) = toJalali(
            gYear = calendar.get(Calendar.YEAR),
            gMonth = calendar.get(Calendar.MONTH) + 1,
            gDay = calendar.get(Calendar.DAY_OF_MONTH),
        )

        return String.format(
            PERSIAN_LOCALE,
            "%02d:%02d - %04d/%02d/%02d",
            hour,
            minute,
            jy,
            jm,
            jd,
        )
    }

    // -------------------------------------------------------------------------
    // Internal Core Math (Jalaali Algorithm)
    // -------------------------------------------------------------------------

    private fun jalCal(jy: Int): JalCalResult {
        var jp = BREAKS[0]
        var leapJ = -14
        var jump = 0
        for (i in 1 until BREAKS.size) {
            val jm = BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        var n = jy - jp
        leapJ += (n / 33) * 8 + (n % 33 + 3) / 4
        if (jump % 33 == 4 && jump - n == 4) leapJ += 1

        val gy = jy + 621
        val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG

        if (jump - n < 6) n = n - jump + (jump / 33) * 33
        var leap = ((n + 1) % 33 - 1) % 4
        if (leap == -1) leap = 4

        return JalCalResult(leap, gy, march)
    }

    private fun g2d(gy: Int, gm: Int, gd: Int): Int {
        val part1 = (gy + (gm - 8) / 6 + 100100) * 1461 / 4
        val part2 = (153 * ((gm + 9) % 12) + 2) / 5
        var d = part1 + part2 + gd - 34840408
        d -= (gy + 100100 + (gm - 8) / 6) / 100 * 3 / 4
        d += 752
        return d
    }

    private fun d2g(jdn: Int): Triple<Int, Int, Int> {
        var j = 4 * jdn + 139361631
        j += (4 * jdn + 183187720) / 146097 * 3 / 4 * 4 - 3908
        val i = (j % 1461) / 4 * 5 + 308
        val gd = (i % 153) / 5 + 1
        val gm = (i / 153) % 12 + 1
        val gy = j / 1461 - 100100 + (8 - gm) / 6
        return Triple(gy, gm, gd)
    }
}

package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

data class JalaliDate(val year: Int, val month: Int, val day: Int) {
    val monthNameFa: String
        get() = when (month) {
            1 -> "فروردین"
            2 -> "اردیبهشت"
            3 -> "خرداد"
            4 -> "تیر"
            5 -> "مرداد"
            6 -> "شهریور"
            7 -> "مهر"
            8 -> "آبان"
            9 -> "آذر"
            10 -> "دی"
            11 -> "بهمن"
            12 -> "اسفند"
            else -> ""
        }

    fun formatFull(): String =
        PersianUtils.toPersianDigits("$day $monthNameFa $year")

    fun formatShort(): String =
        PersianUtils.toPersianDigits("$day $monthNameFa")

    fun formatNumericShort(): String =
        PersianUtils.toPersianDigits("$month/$day")
}

data class DurationParts(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long
)

object PersianUtils {

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPersianDigits(value: Int): String = toPersianDigits(value.toString())
    fun toPersianDigits(value: Long): String = toPersianDigits(value.toString())

    fun toLatinDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = persianDigits.indexOf(ch)
            if (idx >= 0) sb.append(('0' + idx)) else sb.append(ch)
        }
        return sb.toString()
    }

    fun formatAmount(value: Double): String {
        val rounded = if (abs(value - value.toLong()) < 0.001) {
            value.toLong().toString()
        } else {
            val symbols = DecimalFormatSymbols(Locale.US)
            DecimalFormat("0.##", symbols).format(value)
        }
        return toPersianDigits(rounded)
    }

    fun formatToman(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = '٬'
        }
        val formatted = DecimalFormat("#,###", symbols).format(amount.coerceAtLeast(0L))
        return "${toPersianDigits(formatted)} تومان"
    }

    fun formatTomanCompact(amount: Long): String {
        val safe = amount.coerceAtLeast(0L)
        return when {
            safe >= 1_000_000_000L -> "${formatAmount(safe / 1_000_000_000.0)} میلیارد"
            safe >= 1_000_000L -> "${formatAmount(safe / 1_000_000.0)} میلیون"
            safe >= 1_000L -> "${formatAmount(safe / 1_000.0)} هزار"
            else -> toPersianDigits(safe)
        }
    }

    fun splitDuration(totalSeconds: Long): DurationParts {
        val safe = totalSeconds.coerceAtLeast(0L)
        val days = safe / 86_400L
        val hours = (safe % 86_400L) / 3_600L
        val minutes = (safe % 3_600L) / 60L
        val seconds = safe % 60L
        return DurationParts(days, hours, minutes, seconds)
    }

    fun formatDurationReadable(totalSeconds: Long): String {
        val parts = splitDuration(totalSeconds)
        return when {
            parts.days > 0 && parts.hours > 0 ->
                "${toPersianDigits(parts.days)} روز و ${toPersianDigits(parts.hours)} ساعت"
            parts.days > 0 ->
                "${toPersianDigits(parts.days)} روز"
            parts.hours > 0 ->
                "${toPersianDigits(parts.hours)} ساعت و ${toPersianDigits(parts.minutes)} دقیقه"
            parts.minutes > 0 ->
                "${toPersianDigits(parts.minutes)} دقیقه"
            else ->
                "${toPersianDigits(parts.seconds)} ثانیه"
        }
    }

    fun formatTimerMmSs(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val min = safe / 60L
        val sec = safe % 60L
        return toPersianDigits(String.format(Locale.US, "%02d:%02d", min, sec))
    }

    fun currentEpochDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val offsetMillis = cal.timeZone.getOffset(cal.timeInMillis)
        return (cal.timeInMillis + offsetMillis) / TimeUnit.DAYS.toMillis(1)
    }

    fun epochDayFromMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val offsetMillis = cal.timeZone.getOffset(millis)
        return (millis + offsetMillis) / TimeUnit.DAYS.toMillis(1)
    }

    fun jalaliFromEpochDay(epochDay: Long): JalaliDate {
        val cal = Calendar.getInstance().apply {
            val utcMidday = epochDay * TimeUnit.DAYS.toMillis(1) + TimeUnit.HOURS.toMillis(12)
            val offset = timeZone.getOffset(utcMidday)
            timeInMillis = utcMidday - offset
        }
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun jalaliFromMillis(millis: Long): JalaliDate {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatTimeOfDay(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val h = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        return toPersianDigits(String.format(Locale.US, "%02d:%02d", h, m))
    }

    fun moodLabel(score: Int): String = when (score) {
        1 -> "سخت و خسته"
        2 -> "بی‌حوصله"
        3 -> "معمولی"
        4 -> "خوب و امیدوار"
        5 -> "عالی و پرانرژی"
        else -> "معمولی"
    }

    fun greetingForHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "صبح بخیر"
            in 12..16 -> "ظهر بخیر"
            in 17..20 -> "عصر بخیر"
            else -> "شب آرام"
        }
    }

    /**
     * Standard arithmetic Gregorian-to-Jalali (Solar Hijri) converter.
     */
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }
}

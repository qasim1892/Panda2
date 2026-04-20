package com.au.formpanda.extensions

import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.DISPLAY_DATE_FORMAT
import com.au.formpanda.utils.Utils.DISPLAY_DATE_TIME_FORMAT
import com.au.formpanda.utils.Utils.INPUT_DATE_FORMAT
import com.au.formpanda.utils.Utils.YY_MM_DD_FORMAT
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun getFormattedDateRange(): Pair<String, String> {
    val dateFormat = SimpleDateFormat(YY_MM_DD_FORMAT, Locale.ENGLISH)
    val startDate = Calendar.getInstance().apply {
        add(Calendar.MONTH, -6)
    }
    val formattedStartDate = dateFormat.format(startDate.time)

    val endDate = Calendar.getInstance().apply {
        add(Calendar.MONTH, 6)
    }
    val formattedEndDate = dateFormat.format(endDate.time)

    return Pair(formattedStartDate, formattedEndDate)
}

fun convertDatesToDisplayFormat(
    startDate: String, endDate: String, inputFormat: String, outputFormat: String
): Pair<String, String> {
    val inputDateFormat = SimpleDateFormat(inputFormat, Locale.US)
    val outputDateFormat = SimpleDateFormat(outputFormat, Locale.US)

    return try {
        val formattedStartDate =
            inputDateFormat.parse(startDate)?.let { outputDateFormat.format(it) }
                ?: throw IllegalArgumentException("Invalid start date")
        val formattedEndDate = inputDateFormat.parse(endDate)?.let { outputDateFormat.format(it) }
            ?: throw IllegalArgumentException("Invalid end date")

        formattedStartDate to formattedEndDate
    } catch (ex: Exception) {
        logCrashlytics(
            throwable = ex,
            tag = "convertDatesToDisplayFormat",
            message = "Invalid date format:${ex.message}"
        )
        throw IllegalArgumentException("Invalid date format: ${ex.message}")
    }
}

fun Date.formatWithTimeZone(pattern: String = DISPLAY_DATE_TIME_FORMAT): String {
    return try {
        val formatter = DateTimeFormatter.ofPattern(pattern, Locale.US)
        val zoneId = ZoneId.systemDefault()
        val zonedDateTime = this.toInstant().atZone(zoneId)
        val timeZoneAbbreviation = zoneId.toString().toShortTimeZoneAbbreviation()
        "${zonedDateTime.format(formatter)} $timeZoneAbbreviation"
    } catch (ex: Exception) {
        ex.printStackTrace()
        logCrashlytics(
            throwable = ex,
            tag = "formatWithTimeZone",
            message = "formatWithTimeZone error: ${ex.message}"
        )
        Utils.NA
    }
}

//below android version O
fun getCurrentDateTimeWithTimeZone(pattern: String = DISPLAY_DATE_TIME_FORMAT): String {
    return try {
        val calendar = Calendar.getInstance()
        val timeZone = calendar.timeZone
        val formatter = SimpleDateFormat(pattern, Locale.US)
        val formattedDate = formatter.format(calendar.time)
        val timeZoneAbbreviation = timeZone.id.toShortTimeZoneAbbreviation()

        "$formattedDate $timeZoneAbbreviation"
    } catch (e: Exception) {
        e.printStackTrace()
        "N/A"
    }
}

fun String.toShortTimeZoneAbbreviation(): String {
    val timeZone = TimeZone.getTimeZone(this)
    val isDST = timeZone.inDaylightTime(Date())
    return when (this) {
        "Asia/Karachi" -> "PKT"
        "Australia/Sydney", "Australia/Melbourne", "Australia/Hobart" -> if (isDST) "AEDT" else "AEST"
        "Australia/Brisbane" -> "AEST" // No DST
        "Australia/Adelaide" -> if (isDST) "ACDT" else "ACST"
        "Australia/Darwin" -> "ACST" // No DST
        "Australia/Perth" -> "AWST" // No DST
        else -> timeZone.getDisplayName(isDST, TimeZone.SHORT)
    }
}

fun Long.getCurrentDateTime(outputFormat: String = INPUT_DATE_FORMAT): String {
    val currentDate = Date(this)
    val dateFormat = SimpleDateFormat(outputFormat, Locale.US)
    return dateFormat.format(currentDate)
}

fun String.convertDateFormat(
    outputFormat: String, inputDate: String = DISPLAY_DATE_TIME_FORMAT
): String? {
    val inputDateFormat = SimpleDateFormat(inputDate, Locale.US)
    val outputDateFormat = SimpleDateFormat(outputFormat, Locale.US)
    val date: Date? = inputDateFormat.parse(this)
    return date?.let { outputDateFormat.format(it) }
}

fun Date.formatDate(outputFormat: String): String {
    return SimpleDateFormat(outputFormat, Locale.US).format(this)
}

fun String.toDateOrNull(format: String = DISPLAY_DATE_FORMAT): Date? {
    return try {
        SimpleDateFormat(format, Locale.US).apply {
            isLenient = false
        }.parse(this)
    } catch (_: Exception) {
        null
    }
}

fun Date.stripTime(): Date {
    return Calendar.getInstance().apply {
        time = this@stripTime
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time
}
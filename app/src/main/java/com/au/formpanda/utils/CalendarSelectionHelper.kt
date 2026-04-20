package com.au.formpanda.utils

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import com.au.formpanda.extensions.logCrashlytics
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import kotlin.LazyThreadSafetyMode.NONE

@RequiresApi(Build.VERSION_CODES.O)
data class DateSelection(val startDate: LocalDate? = null, val endDate: LocalDate? = null) {
    val daysBetween by lazy(NONE) {
        if (startDate == null || endDate == null) null else {
            ChronoUnit.DAYS.between(startDate, endDate)
        }
    }
}
@SuppressLint("NewApi")
fun String.toLocalDate(format: String = Utils.YY_MM_DD_FORMAT): LocalDate? {
    return try {
        val formatter = DateTimeFormatter.ofPattern(format)
        LocalDate.parse(this, formatter)
    } catch (@SuppressLint("NewApi") ex: DateTimeParseException) {
        logCrashlytics(
            throwable = ex,
            tag = "toLocalDate",
            message = "toLocalDate converting failed"
        )
        null
    }
}
@RequiresApi(Build.VERSION_CODES.O)
val rangeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern(Utils.DISPLAY_DATE_FORMAT)

object ContinuousSelectionHelper {
    @RequiresApi(Build.VERSION_CODES.O)
    fun getSelection(
        clickedDate: LocalDate,
        dateSelection: DateSelection,
    ): DateSelection {
        val (selectionStartDate, selectionEndDate) = dateSelection
        return if (selectionStartDate != null) {
            if (clickedDate < selectionStartDate || selectionEndDate != null) {
                DateSelection(startDate = clickedDate, endDate = null)
            } else if (clickedDate != selectionStartDate) {
                DateSelection(startDate = selectionStartDate, endDate = clickedDate)
            } else {
                DateSelection(startDate = clickedDate, endDate = null)
            }
        } else {
            DateSelection(startDate = clickedDate, endDate = null)
        }
    }
}

/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.extensions

import android.app.DatePickerDialog
import androidx.fragment.app.Fragment
import com.au.formpanda.utils.Utils.DISPLAY_DATE_FORMAT
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun Fragment.showDatePicker(
    selectedDate: String?,
    isExpiryDate: Boolean = false,
    onDateSelected: (Date) -> Unit
) {
    val calendar = Calendar.getInstance()

    if (!selectedDate.isNullOrEmpty()) {
        val dateFormat = SimpleDateFormat(DISPLAY_DATE_FORMAT, Locale.ENGLISH)
        val date = dateFormat.parse(selectedDate)
        date?.let {
            calendar.time = it
        }
    }

    val year = calendar[Calendar.YEAR]
    val month = calendar[Calendar.MONTH]
    val day = calendar[Calendar.DAY_OF_MONTH]

    val datePickerDialog = DatePickerDialog(
        requireContext(), com.au.formpanda.R.style.CustomDatePickerDialog,
        { _, yearSelected, monthOfYear, dayOfMonth ->
            calendar.set(yearSelected, monthOfYear, dayOfMonth)
            val selected = calendar.time
            onDateSelected(selected)
        }, year, month, day
    )

    if (isExpiryDate) {
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
    }

    datePickerDialog.show()
}

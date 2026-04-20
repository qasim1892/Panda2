/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.home.ui

import android.annotation.SuppressLint
import android.app.Dialog
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.view.children
import androidx.navigation.fragment.navArgs
import com.au.formpanda.R
import com.au.formpanda.base.BaseDialogFragment
import com.au.formpanda.databinding.FragmentDateRangePickerBinding
import com.au.formpanda.databinding.LayoutDaysBinding
import com.au.formpanda.extensions.displayText
import com.au.formpanda.extensions.formatDate
import com.au.formpanda.extensions.getDrawableCompat
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setTextColorRes
import com.au.formpanda.extensions.stripTime
import com.au.formpanda.extensions.toDate
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.extensions.visible
import com.au.formpanda.utils.ContinuousSelectionHelper.getSelection
import com.au.formpanda.utils.DateSelection
import com.au.formpanda.utils.Utils.YY_MM_DD_FORMAT
import com.au.formpanda.utils.Utils.dateRangeSelectors
import com.au.formpanda.utils.rangeFormatter
import com.au.formpanda.utils.toLocalDate
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.nextMonth
import com.kizitonwose.calendar.core.previousMonth
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import java.time.LocalDate
import java.time.YearMonth
import java.util.Calendar
import java.util.Date


class DateRangePickerFragment :
    BaseDialogFragment<FragmentDateRangePickerBinding>(layoutId=R.layout.fragment_date_range_picker) {

    @RequiresApi(Build.VERSION_CODES.O)
    private var selection = DateSelection()

    @SuppressLint("NewApi")
    private val today = LocalDate.now()
    private var startDate: String? = ""
    private var endDate: String? = ""
    private val args: DateRangePickerFragmentArgs by navArgs()
    override fun init() {
        startDate = args.startDate
        endDate = args.endDate
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBind() {
        val daysOfWeek = daysOfWeek()
        selectChipByDateRange(startDateStr = startDate, endDateStr = endDate)
        binding?.apply {
            val chips = listOf(chipToday, chipWeek, chipMonth)
            chips.forEach { chip ->
                chip.setOnClickListener {
                    chips.forEach { it.isChecked = false }
                    chip.isChecked = true
                    when (chip.id) {
                        R.id.chip_today -> {
                            val today = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.time
                            onDateRangeSelected(today, today)
                        }

                        R.id.chip_week -> {
                            val calendar = Calendar.getInstance()
                            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                            val start = calendar.time.stripTime()
                            calendar.add(Calendar.DAY_OF_MONTH, 6)
                            val end = calendar.time.stripTime()
                            onDateRangeSelected(start, end)
                        }

                        R.id.chip_month -> {
                            val calendar = Calendar.getInstance()
                            calendar.set(Calendar.DAY_OF_MONTH, 1)
                            val start = calendar.time.stripTime()
                            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                            val end = calendar.time.stripTime()
                            onDateRangeSelected(start, end)
                        }
                    }
                }
            }
            legendLayout.rootView.children.forEachIndexed { index, child ->
                (child as TextView).apply {
                    text = daysOfWeek[index].displayText()
                    setTextColorRes(R.color.grey_4e)
                }
            }
            imgNextMonth.setOnClickListener {
                calendarView.findFirstVisibleMonth()?.let {
                    calendarView.smoothScrollToMonth(it.yearMonth.nextMonth)
                }
            }
            imgPreviousMonth.setOnClickListener {
                calendarView.findFirstVisibleMonth()?.let {
                    calendarView.smoothScrollToMonth(it.yearMonth.previousMonth)
                }
            }
            configureBinders()
            val currentMonth = YearMonth.now()
            val startMonth = currentMonth.minusMonths(200)
            val endMonth = currentMonth.plusMonths(200)
            calendarView.setup(startMonth, endMonth, daysOfWeek.first())
            calendarView.scrollToMonth(currentMonth)

            applyButton.setOnClickListener click@{
                val start = selection.startDate ?: startDate
                val end = selection.endDate ?: selection.startDate ?: endDate
                dateRangeSelectors?.invoke(start.toString(), end.toString())
                dismiss()
            }
            cancelButton.setOnClickListener click@{
                dismiss()
            }
            bindSummaryViews()
        }
    }

    private fun selectChipByDateRange(startDateStr: String?, endDateStr: String?) {
        val startDate = startDateStr?.toDate(YY_MM_DD_FORMAT)?.stripTime()
        val endDate = endDateStr?.toDate(YY_MM_DD_FORMAT)?.stripTime()

        val today = Date().stripTime()

        // Week: Monday to Sunday
        val weekCalendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        val weekStart = weekCalendar.time.stripTime()

        weekCalendar.add(Calendar.DAY_OF_MONTH, 6)
        val weekEnd = weekCalendar.time.stripTime()
        // Month: 1st to last day
        val monthCalendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val monthStart = monthCalendar.time.stripTime()

        monthCalendar.set(Calendar.DAY_OF_MONTH, monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        val monthEnd = monthCalendar.time.stripTime()

        binding?.apply {
            chipToday.isChecked = isRange(startDate, endDate, today, today)
            chipWeek.isChecked = isRange(startDate, endDate, weekStart, weekEnd)
            chipMonth.isChecked = isRange(startDate, endDate, monthStart, monthEnd)
        }
    }

    fun isRange(start: Date?, end: Date?, targetStart: Date?, targetEnd: Date?) =
        start?.stripTime() == targetStart?.stripTime() &&
                end?.stripTime() == targetEnd?.stripTime()
    private fun onDateRangeSelected(startDate: Date, endDate: Date) {
        val startStr = startDate.formatDate(outputFormat = YY_MM_DD_FORMAT)
        val endStr = endDate.formatDate(outputFormat = YY_MM_DD_FORMAT)
        dateRangeSelectors?.invoke(startStr, endStr)
        dismiss()
    }

    override fun setupObservers() = Unit

    @RequiresApi(Build.VERSION_CODES.O)
    private fun bindSummaryViews() {
        binding?.apply {
            tvStartDate.apply {
                text = if (selection.startDate != null) {
                    rangeFormatter.format(selection.startDate)
                } else {
                    rangeFormatter.format(startDate?.toLocalDate())
                }
            }

            tvEndDate.apply {
                text = if (selection.endDate != null) {
                    rangeFormatter.format(selection.endDate)
                } else {
                    rangeFormatter.format(endDate?.toLocalDate())
                }
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.setDimAmount(0.8f)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun configureBinders() {
        val clipLevelHalf = 5000
        val ctx = requireContext()
        val rangeStartBackground = ctx.getDrawableCompat(R.drawable.date_selected_bg_start).also {
            it.level = clipLevelHalf
        }
        val rangeEndBackground = ctx.getDrawableCompat(R.drawable.date_selected_bg_end).also {
            it.level = clipLevelHalf
        }
        val rangeMiddleBackground = ctx.getDrawableCompat(R.drawable.date_selected_bg_middle)
        val singleBackground = ctx.getDrawableCompat(R.drawable.date_selected_single_selected_bg)

        @RequiresApi(Build.VERSION_CODES.O)
        class DayViewContainer(view: View) : ViewContainer(view) {
            lateinit var day: CalendarDay
            val binding = LayoutDaysBinding.bind(view)

            init {
                view.setOnClickListener {
                    if (day.position == DayPosition.MonthDate || (day.date == today || day.date.isAfter(
                            today
                        ))
                    ) {
                        selection = getSelection(
                            clickedDate = day.date,
                            dateSelection = selection,
                        )
                        this@DateRangePickerFragment.binding!!.calendarView.notifyCalendarChanged()
                        bindSummaryViews()
                    }
                }
            }
        }

        binding!!.calendarView.monthScrollListener = { month ->
            binding!!.tvMonth.setSafeText(month.yearMonth.displayText())
        }

        binding!!.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun create(view: View) = DayViewContainer(view)

            @RequiresApi(Build.VERSION_CODES.O)
            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                val textView = container.binding.tvDays
                val roundBgView = container.binding.calendarDateRoundBackgroundView
                val continuousBgView = container.binding.calendarDateBackgroundView
                textView.setSafeText(data.date.dayOfMonth.toStringOrEmpty())
                roundBgView.invisible()
                continuousBgView.invisible()
                when {
                    selection.startDate == null && (data.date >= startDate?.toLocalDate() && data.date <= endDate?.toLocalDate()) -> {
                        textView.setTextColorRes(R.color.grey_344)
                        continuousBgView.applyBackground(rangeMiddleBackground)
                    }
                }
                val (startDate, endDate) = selection
                when (data.position) {
                    DayPosition.MonthDate -> {
                        textView.setSafeText(data.date.dayOfMonth.toStringOrEmpty())
                        when {
                            startDate == data.date && endDate == null -> {
                                textView.setTextColorRes(R.color.white)
                                roundBgView.applyBackground(singleBackground)
                            }

                            data.date == startDate -> {
                                textView.setTextColorRes(R.color.white)
                                continuousBgView.applyBackground(rangeStartBackground)
                                roundBgView.applyBackground(singleBackground)
                            }

                            startDate != null && endDate != null && (data.date > startDate && data.date < endDate) -> {
                                textView.setTextColorRes(R.color.grey_344)
                                continuousBgView.applyBackground(rangeMiddleBackground)
                            }

                            data.date == endDate -> {
                                textView.setTextColorRes(R.color.white)
                                continuousBgView.applyBackground(rangeEndBackground)
                                roundBgView.applyBackground(singleBackground)
                            }

                            /*data.date == today -> {
                                textView.setTextColorRes(R.color.grey_344)
                                roundBgView.applyBackground(todayBackground)
                            }*/

                            else -> textView.setTextColorRes(R.color.grey_344)
                        }
                    }

                    else -> {
                        textView.setTextColorRes(R.color.grey_c6)
                    }
                }
            }

            private fun View.applyBackground(drawable: Drawable) {
                visible()
                background = drawable
            }

        }

    }
    override fun onStart() {
        super.onStart()
        dialog?.window?.setBackgroundDrawableResource(R.drawable.calendar_bg)
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
        )
        isCancelable = false
    }
}

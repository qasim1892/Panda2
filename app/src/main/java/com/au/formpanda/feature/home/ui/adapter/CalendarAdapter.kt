/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.home.ui.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.NO_POSITION
import com.au.formpanda.R
import com.au.formpanda.databinding.LayoutCalendarItemBinding
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.textColor
import com.au.formpanda.feature.home.data.model.Quadruple


class CalendarAdapter(
    private val daysOfWeekAndMonth: Quadruple<Array<String>, Array<String>, Int, Array<String>>,
    private val onDateClick: (selectedDate: String) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    private lateinit var context: Context
    private var currentDate = NO_POSITION
    private var selectedItemPosition = NO_POSITION
    var isCurrentDate = true

    inner class CalendarViewHolder(val binding: LayoutCalendarItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(day: String, dayOfMonth: String) {
            binding.day = day.safeUnwrap()
            binding.date = dayOfMonth.safeUnwrap()
        }

        fun checkDateCondition(
            isCurrentDate: Boolean,
            currentDate: Int?,
            selectedItemPosition: Int,
            position: Int,
            dayOfMonth: String,
            selectedDateAction: () -> Unit,
            unselectedDateAction: () -> Unit,
            dateRangeSelectedDateAction: () -> Unit,
            dateRangesUnselectedDateAction: () -> Unit
        ) {
            /*when {
                isDateRangeEnable.not() -> {
                    if (isCurrentDate) {
                        handleDateCondition(
                            currentDate == dayOfMonth.toIntOrNull(),
                            selectedDateAction,
                            unselectedDateAction
                        )
                    } else {
                        handleDateCondition(
                            selectedItemPosition == position,
                            selectedDateAction,
                            unselectedDateAction
                        )
                    }
                }

                else
                -> {
                    if (isCurrentDate) {
                        handleDateCondition(
                            currentDate == dayOfMonth.toIntOrNull(),
                            dateRangeSelectedDateAction, dateRangesUnselectedDateAction
                        )
                    } else {
                        handleDateCondition(
                            selectedItemPosition == position,
                            dateRangeSelectedDateAction, dateRangesUnselectedDateAction
                        )
                    }
                }
            }*/
        }

        private fun handleDateCondition(
            condition: Boolean,
            onTrue: () -> Unit,
            onFalse: () -> Unit
        ) {
            if (condition) {
                onTrue()
            } else {
                onFalse()
            }
        }

        fun selectedDate() {
            binding.clRoot.setBackgroundResource(R.drawable.ic_selected_date)
            binding.tvDate.textColor(context = binding.tvDate.context, R.color.primary)
            binding.tvDay.textColor(context = binding.tvDate.context, R.color.primary)
            binding.tvDate.setTypeface(null, Typeface.BOLD)
        }

        fun unselectedDate() {
            binding.tvDate.setTypeface(null, Typeface.NORMAL)
            binding.clRoot.setBackgroundResource(android.R.color.transparent)
            binding.tvDate.textColor(context = binding.tvDate.context, R.color.light_blue)
            binding.tvDay.textColor(context = binding.tvDate.context, R.color.light_blue)
        }

        fun disableSelectedDate() {
            binding.clRoot.setBackgroundResource(R.drawable.ic_unselected_date)
            binding.tvDate.textColor(context = binding.tvDate.context, R.color.dim_grey_f1)
            binding.tvDay.textColor(context = binding.tvDate.context, R.color.dim_grey_f1)
            binding.tvDate.setTypeface(null, Typeface.BOLD)
        }

        fun disableUnselectedDate() {
            binding.tvDate.setTypeface(null, Typeface.NORMAL)
            binding.clRoot.setBackgroundResource(android.R.color.transparent)
            binding.tvDate.textColor(context = binding.tvDate.context, R.color.dim_grey_f2)
            binding.tvDay.textColor(context = binding.tvDate.context, R.color.grey_94)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        context = parent.context
        val binding: LayoutCalendarItemBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_calendar_item, parent, false
        )
        return CalendarViewHolder(binding)
    }

    override fun getItemCount(): Int = daysOfWeekAndMonth.first.size

    override fun onBindViewHolder(
        holder: CalendarViewHolder,
        @SuppressLint("RecyclerView") position: Int
    ) {
        val day = daysOfWeekAndMonth.first[position]
        val dayOfMonth = daysOfWeekAndMonth.second[position]
        val currentDate = daysOfWeekAndMonth.third
        val monthAndYear = daysOfWeekAndMonth.fourth[position]
        holder.bind(day, dayOfMonth)
        holder.checkDateCondition(
            isCurrentDate,
            currentDate,
            selectedItemPosition,
            position,
            dayOfMonth,
            { holder.selectedDate() },
            { holder.unselectedDate() },
            { holder.disableSelectedDate() },
            { holder.disableUnselectedDate() })
        holder.itemView.setOnClickListener {
                isCurrentDate = false
                selectedItemPosition = position
                notifyAdapterChange()
                val selectedDate = "$monthAndYear-${dayOfMonth.plus("T00:00:00")}"
                onDateClick(selectedDate)
            }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun notifyAdapterChange() {
        notifyDataSetChanged()
    }
    fun setCurrentDate(date: Int) {
        currentDate = date
    }
}


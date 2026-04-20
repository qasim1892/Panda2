/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.extensions

import androidx.core.content.ContextCompat
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IValueFormatter
import com.au.formpanda.R

fun PieChart.initializePieChart(
    jobStatus: Array<String>,
    jobUnits: DoubleArray,
    holeRadius: Float = 45f,
    isRotationEnabled: Boolean = false,
    iValueFormatter: IValueFormatter,
    completedJobColor: Int, openJobColor: Int
) {
    description.isEnabled = false
    setDrawSlicesUnderHole(false)
    setDrawEntryLabels(false)
    this.holeRadius = holeRadius
    this.isRotationEnabled = isRotationEnabled
    legend.isEnabled = false
    setTouchEnabled(false)
    setTransparentCircleAlpha(0)
    highlightValues(null)
    invalidate()

    this.setChartData(
        jobStatus,
        jobUnits,
        iValueFormatter = iValueFormatter,
        completedJobColor = completedJobColor,
        openJobColor = openJobColor,
    )
}

fun PieChart.setChartData(
    dataPoints: Array<String>,
    values: DoubleArray,
    iValueFormatter: IValueFormatter,
    completedJobColor: Int,
    openJobColor: Int,
) {
    val jobColor = listOf(
        completedJobColor,
        openJobColor,
    )

    val dataEntries: List<PieEntry> = values.mapIndexed { index, value ->
        PieEntry(value.toFloat(), dataPoints[index])
    }

    val pieChartDataSet = PieDataSet(dataEntries, "")
    pieChartDataSet.colors = jobColor
    pieChartDataSet.sliceSpace = 2f
    pieChartDataSet.valueLineColor = ContextCompat.getColor(context, R.color.white)
    pieChartDataSet.valueTextSize = 14f
    pieChartDataSet.setDrawValues(true)
    pieChartDataSet.valueTextColor = ContextCompat.getColor(context, R.color.white_light_dark)
    val pieChartData = PieData(pieChartDataSet)
    pieChartData.setValueFormatter(iValueFormatter)
    this.data = pieChartData
}
/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.custemviews

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.ScrollView

class CustomScrollView : ScrollView {

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(
        context, attrs, defStyleAttr
    )

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        when (ev.action) {
            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_DOWN -> {
                clearFocusIfTouchOutsideEditText(ev)
            }
        }
        return super.onTouchEvent(ev)
    }

    override fun setOnScrollChangeListener(l: OnScrollChangeListener?) {
        super.setOnScrollChangeListener(l)
        //clearFocusIfTouchOutsideEditText(ev)
    }

    private fun isTouchInsideView(event: MotionEvent, view: View): Boolean {
        val location = intArrayOf(0, 0)
        view.getLocationOnScreen(location)
        val x = event.rawX
        val y = event.rawY
        return x > location[0] && x < location[0] + view.width && y > location[1] && y < location[1] + view.height
    }

    private fun clearFocusIfTouchOutsideEditText(event: MotionEvent) {
        val focusedView = findFocus()
        if (focusedView is EditText && !isTouchInsideView(event, focusedView)) {
            // Clear focus from the EditText
            focusedView.clearFocus()
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.custemviews

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.appcompat.widget.AppCompatImageView

class CustomImageView : AppCompatImageView {

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(
        context, attrs, defStyleAttr
    )

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // Example behavior: Change the image resource when touched
        if (event.action == MotionEvent.ACTION_DOWN) {
            performClick()
            //setImageResource(R.drawable.your_pressed_image)
        } else {
            if (event.action != MotionEvent.ACTION_UP && event.action != MotionEvent.ACTION_CANCEL) return super.onTouchEvent(
                event
            )
            //setImageResource(R.drawable.your_normal_image)
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        // Handle click events if needed
        return true
    }
}

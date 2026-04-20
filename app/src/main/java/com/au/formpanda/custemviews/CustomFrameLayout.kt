/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.custemviews

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Matrix
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.widget.FrameLayout

class CustomFrameLayout : FrameLayout {

        private var scaleGestureDetector: ScaleGestureDetector? = null
        private var scaleFactor = 1.0f
        private var contentMatrix = Matrix()

        constructor(context: Context) : super(context) {
            setup(context)
        }

        constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
            setup(context)
        }

        constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(
            context,
            attrs,
            defStyleAttr
        ) {
            setup(context)
        }

        private fun setup(context: Context) {
            scaleGestureDetector = ScaleGestureDetector(context, ScaleListener())
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(event: MotionEvent): Boolean {
            scaleGestureDetector?.onTouchEvent(event)
            return true
        }

        override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
            super.dispatchTouchEvent(ev)
            return scaleGestureDetector?.onTouchEvent(ev) ?: false
        }

        override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
            super.onLayout(changed, left, top, right, bottom)
            // Adjust content matrix when layout changes
            contentMatrix.setScale(scaleFactor, scaleFactor)
        }

        override fun dispatchDraw(canvas: android.graphics.Canvas) {
            canvas.save()
            canvas.concat(contentMatrix)
            super.dispatchDraw(canvas)
            canvas.restore()
        }

        private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                scaleFactor *= detector.scaleFactor
                scaleFactor =
                    0.1f.coerceAtLeast(scaleFactor.coerceAtMost(10.0f)) // Restrict scale factor
                // Apply scale factor to the content matrix
                contentMatrix.setScale(scaleFactor, scaleFactor)
                invalidate()
                return true
            }
        }
    }
/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.custemviews

import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import com.facebook.shimmer.ShimmerFrameLayout

open class ShimmerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ShimmerFrameLayout(context, attrs, defStyleAttr) {

    private val paint = Paint()
    private var gradientShader: Shader? = null
    private var maskOffsetX = 0
    private var maskAnimator: MaskAnimator? = null
    private var isShimmering = false

    init {
        setupPaint()
        startShimmerAnimation()
    }

    private fun setupPaint() {
        paint.isAntiAlias = true
        paint.isDither = true
        paint.isFilterBitmap = true
        paint.color = ContextCompat.getColor(context, android.R.color.darker_gray)
    }

    private fun startShimmerAnimation() {
        maskAnimator = MaskAnimator(this)
        maskAnimator?.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (isShimmering) {
            drawShimmer(canvas)
            maskOffsetX += SHIMMER_SPEED
            this.postInvalidateOnAnimation()
        }
    }

    private fun drawShimmer(canvas: Canvas) {
        gradientShader?.let {
            val matrix = Matrix()
            matrix.setTranslate(maskOffsetX.toFloat(), 0f)
            it.setLocalMatrix(matrix)
            paint.shader = it
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        }
    }

    override fun startShimmer() {
        isShimmering = true
        maskOffsetX = -width / 2
        this.postInvalidateOnAnimation()

    }

    override fun stopShimmer() {
        isShimmering = false
        maskAnimator?.cancel()
    }

    fun setShimmerColor(color: Int) {
        paint.color = color
    }

    fun setShimmerSpeed(speed: Int) {
        maskAnimator?.setSpeed(speed)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        maskAnimator?.cancel()
    }

    private class MaskAnimator(private val shimmerView: ShimmerView) : Runnable {
        private var maskSpeed = SHIMMER_SPEED

        fun setSpeed(speed: Int) {
            maskSpeed = speed
        }

        fun start() {
            shimmerView.post(this)
        }

        override fun run() {
            if (shimmerView.isShimmering) {
                shimmerView.invalidate()
                shimmerView.postDelayed(this, FRAME_DELAY.toLong())
            }
        }

        fun cancel() {
            shimmerView.removeCallbacks(this)
        }
    }

    companion object {
        private const val SHIMMER_SPEED = 10
        private const val FRAME_DELAY = 16
    }
}

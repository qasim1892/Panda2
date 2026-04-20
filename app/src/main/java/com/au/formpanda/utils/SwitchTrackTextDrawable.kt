package com.au.formpanda.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.util.TypedValue
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.au.formpanda.R

class SwitchTrackTextDrawable(
    private val mContext: Context, @StringRes leftTextId: Int, @StringRes rightTextId: Int
) : Drawable() {
    // Left text
    private val mLeftText: String = mContext.getString(leftTextId)

    private val mRightText: String

    private val mTextPaint: Paint

    init {
        mTextPaint = createTextPaint()

        mRightText = mContext.getString(rightTextId)
    }

    private fun createTextPaint(): Paint {
        val textPaint = Paint()
        textPaint.setColor(ContextCompat.getColor(mContext, R.color.white_light_dark))
        textPaint.isAntiAlias = true
        textPaint.style = Paint.Style.FILL
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = mContext.spToPx(13f)
        return textPaint
    }

    fun Context.spToPx(sp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, sp, resources.displayMetrics
        )
    }

    override fun draw(canvas: Canvas) {
        val textBounds = Rect()
        mTextPaint.getTextBounds(mRightText, 0, mRightText.length, textBounds)
        val heightBaseline = canvas.getClipBounds().height() / 2 + textBounds.height() / 2
        val widthQuarter = canvas.getClipBounds().width() / 4
        canvas.drawText(
            mLeftText,
            0,
            mLeftText.length,
            widthQuarter.toFloat(),
            heightBaseline.toFloat(),
            mTextPaint
        )
        canvas.drawText(
            mRightText,
            0,
            mRightText.length,
            (widthQuarter * 3).toFloat(),
            heightBaseline.toFloat(),
            mTextPaint
        )
    }

    override fun setAlpha(alpha: Int) {
    }

    override fun setColorFilter(cf: ColorFilter?) {
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int {
        return PixelFormat.TRANSLUCENT
    }
}
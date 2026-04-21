package com.shinki.store.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.shinki.store.R

/**
 * Заголовок с внешней обводкой: сначала рисуется stroke, затем заливка тем же контуром.
 */
class StrokedTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.textViewStyle
) : AppCompatTextView(context, attrs, defStyleAttr) {

    private var strokeWidthPx: Float = 0f
    private var strokeColor: Int = Color.BLACK

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.StrokedTextView, defStyleAttr, 0)
        strokeWidthPx = a.getDimension(
            R.styleable.StrokedTextView_textStrokeWidth,
            3f * resources.displayMetrics.density
        )
        strokeColor = a.getColor(R.styleable.StrokedTextView_textStrokeColor, Color.BLACK)
        a.recycle()
    }

    override fun onDraw(canvas: Canvas) {
        val textPaint = paint
        val color = textPaint.color
        val style = textPaint.style
        val strokeW = textPaint.strokeWidth

        textPaint.style = Paint.Style.STROKE
        textPaint.strokeWidth = strokeWidthPx
        textPaint.color = strokeColor
        super.onDraw(canvas)

        textPaint.style = Paint.Style.FILL
        textPaint.strokeWidth = 0f
        textPaint.color = color
        super.onDraw(canvas)

        textPaint.style = style
        textPaint.strokeWidth = strokeW
        textPaint.color = color
    }
}

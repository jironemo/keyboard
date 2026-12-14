package com.onebutton.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.SystemClock
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View

/**
 * The single button that makes up the entire keyboard.
 * Tapping it types "ဂျီရို့ကိုချစ်တယ်".
 */
class MonoButtonView(context: Context) : View(context) {

    var onButtonPressed: (() -> Unit)? = null

    private var isPressedDown: Boolean = false
    private var flashUntilUptimeMs: Long = 0L

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF0E131D.toInt()
    }
    private val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
    }
    private val phrasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = 0xFFF8FAFC.toInt()
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val flashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = 0xFFFB7185.toInt()
        textSize = sp(14f)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val cardRect = RectF()

    init {
        isClickable = true
        isFocusable = true
        contentDescription = KeyboardConfig.BUTTON_LABEL
    }

    fun triggerFlash() {
        flashUntilUptimeMs = SystemClock.uptimeMillis() + 450L
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredHeight = dp(210f).toInt()
        val width = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(width, resolveSize(desiredHeight, heightMeasureSpec))
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isPressedDown = true
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                val inside = event.x in 0f..width.toFloat() && event.y in 0f..height.toFloat()
                isPressedDown = false
                if (inside) {
                    performClick()
                    onButtonPressed?.invoke()
                }
                invalidate()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                isPressedDown = false
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val inset = if (isPressedDown) dp(18f) else dp(14f)
        cardRect.set(inset, inset, w - inset, h - inset)

        cardPaint.color = if (isPressedDown) 0xFF4C1D3D.toInt() else 0xFF1A1F2E.toInt()
        borderPaint.color = if (isPressedDown) 0xFFF43F5E.toInt() else 0xFFE11D48.toInt()

        val radius = dp(24f)
        canvas.drawRoundRect(cardRect, radius, radius, cardPaint)
        canvas.drawRoundRect(cardRect, radius, radius, borderPaint)

        val label = KeyboardConfig.BUTTON_LABEL
        val maxTextWidth = cardRect.width() - dp(32f)
        var textSizePx = sp(26f)
        phrasePaint.textSize = textSizePx
        while (phrasePaint.measureText(label) > maxTextWidth && textSizePx > sp(13f)) {
            textSizePx -= dp(1f)
            phrasePaint.textSize = textSizePx
        }

        val fm = phrasePaint.fontMetrics
        val textCenterOffset = -(fm.ascent + fm.descent) / 2f
        canvas.drawText(label, cardRect.centerX(), cardRect.centerY() + textCenterOffset, phrasePaint)

        val now = SystemClock.uptimeMillis()
        if (now < flashUntilUptimeMs) {
            val alpha = (((flashUntilUptimeMs - now) / 450f).coerceIn(0f, 1f) * 255).toInt()
            flashPaint.alpha = alpha
            canvas.drawText("♥", cardRect.centerX(), cardRect.top + dp(28f), flashPaint)
            postInvalidateOnAnimation()
        }
    }

    private fun dp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}

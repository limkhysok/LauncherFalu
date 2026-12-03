package com.slate.launcher

import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

/**
 * LauncherFalu: draws a big warm-lit letter ("F") centred behind the app list,
 * plus a dark vignette toward the screen edges. Static: no animation, so it only
 * redraws when the view is resized.
 */
class LitLetterView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var letter: String = "F"
        set(value) { field = value; invalidate() }

    /** Letter size as a fraction of the shorter screen side (0.77 ≈ 300 px on a 390 px phone). */
    var sizeRatio: Float = 0.77f
        set(value) { field = value; invalidate() }

    // Soft cream letter, warm gold light around it
    private val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(45, 255, 238, 205)   // ≈ 0.18 opacity (Android renders brighter than the mockup)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val vignettePaint = Paint()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // Vignette: clear in the middle, near-black at the corners
        val radius = maxOf(w, h) * 0.6f
        vignettePaint.shader = RadialGradient(
            w / 2f, h / 2f, radius,
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(217, 0, 0, 0)),
            floatArrayOf(0f, 0.4f, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val textSize = minOf(width, height) * sizeRatio
        letterPaint.textSize = textSize
        glowPaint.textSize = textSize

        // Vertically centre the glyph (baseline sits below the middle)
        val cx = width / 2f
        val cy = height / 2f - (letterPaint.descent() + letterPaint.ascent()) / 2f

        // 1) Light spread: wide, medium, tight blur layers
        val density = resources.displayMetrics.density
        for ((radiusDp, alpha) in listOf(160f to 22, 80f to 30, 30f to 40)) {
            glowPaint.color = Color.argb(alpha, 255, 214, 150)
            glowPaint.maskFilter = BlurMaskFilter(radiusDp * density / 2f, BlurMaskFilter.Blur.NORMAL)
            canvas.drawText(letter, cx, cy, glowPaint)
        }

        // 2) The letter itself
        canvas.drawText(letter, cx, cy, letterPaint)

        // 3) Dark edges
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vignettePaint)
    }
}

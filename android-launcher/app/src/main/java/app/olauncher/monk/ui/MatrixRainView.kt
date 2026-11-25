package app.olauncher.monk.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Lightweight Canvas-only Matrix rain layer. It deliberately contains no child Views.
 * Tuning values are kept together so the visual target can be refined without changing UI code.
 */
class MatrixRainView(context: Context) : View(context) {
    private data class Stream(
        var head: Float,
        val speed: Float,
        val length: Int,
        val phase: Float,
        val brightness: Float,
    )

    // Developer-tunable visual parameters.
    private val characterDensity = 0.92f
    private val columnSpacingDp = 14f
    private val characterSizeSp = 11f
    private val speedMinDpPerSecond = 32f
    private val speedMaxDpPerSecond = 118f
    private val brightnessVariation = 0.72f
    private val trailLengthMin = 8
    private val trailLengthMax = 30
    private val overallOpacity = 0.78f
    private val frameIntervalMs = 42L
    private val glyphs = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789@$%#*+=-<>?/\\|"

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity
    private val spacing = max(8f, columnSpacingDp * density)
    private val textSize = max(8f, characterSizeSp * scaledDensity)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.MONOSPACE
        textSize = this@MatrixRainView.textSize
        isSubpixelText = true
    }
    private val random = Random(System.nanoTime())
    private var streams = emptyList<Stream>()
    private var lastFrameNanos = 0L
    private var running = false

    init {
        setBackgroundColor(Color.BLACK)
        isClickable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        val count = (width / spacing * characterDensity).toInt().coerceAtLeast(1)
        streams = List(count) { index ->
            Stream(
                head = random.nextFloat() * (height + textSize * 4f) - textSize * 2f,
                speed = lerp(speedMinDpPerSecond, speedMaxDpPerSecond, random.nextFloat()) * density,
                length = random.nextInt(trailLengthMin, trailLengthMax + 1),
                phase = random.nextFloat() * 1000f,
                brightness = 1f - random.nextFloat() * brightnessVariation,
            )
        }
        invalidate()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (changedView === this) {
            if (visibility == VISIBLE) startAnimation() else stopAnimation()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startAnimation()
    }

    override fun onDetachedFromWindow() {
        stopAnimation()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.BLACK)
        if (width == 0 || height == 0) return

        val now = System.nanoTime()
        val deltaSeconds = if (lastFrameNanos == 0L) 0f
        else min(0.12f, (now - lastFrameNanos) / 1_000_000_000f)
        lastFrameNanos = now

        streams.forEachIndexed { index, stream ->
            stream.head += stream.speed * deltaSeconds
            if (stream.head - stream.length * textSize > height + textSize * 2f) {
                stream.head = -random.nextFloat() * height * 0.45f
            }
            val x = index * spacing + spacing * 0.12f
            for (trailIndex in 0 until stream.length) {
                val y = stream.head - trailIndex * textSize
                if (y < -textSize || y > height + textSize) continue
                val fade = 1f - trailIndex.toFloat() / stream.length
                val highlight = if (((trailIndex * 17 + stream.phase.toInt()) % 29) == 0) 1.35f else 1f
                val alpha = (255f * overallOpacity * stream.brightness * fade * highlight).toInt().coerceIn(12, 235)
                paint.color = Color.argb(alpha, 32, 255, 84)
                paint.textSize = textSize * (if (highlight > 1f) 1.03f else 1f)
                val glyphIndex = ((stream.phase + trailIndex * 13 + stream.head / textSize).toInt() and Int.MAX_VALUE) % glyphs.length
                canvas.drawText(glyphs[glyphIndex].toString(), x, y, paint)
            }
        }
        if (running) postInvalidateDelayed(frameIntervalMs)
    }

    private fun startAnimation() {
        if (running) return
        running = true
        lastFrameNanos = 0L
        postInvalidateOnAnimation()
    }

    private fun stopAnimation() {
        running = false
    }

    private fun lerp(start: Float, end: Float, amount: Float): Float = start + (end - start) * amount
}

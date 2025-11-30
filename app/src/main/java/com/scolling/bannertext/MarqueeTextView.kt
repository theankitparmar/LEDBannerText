//package com.scolling.bannertext
//
//import android.content.Context
//import android.graphics.Canvas
//import android.graphics.Paint
//import android.graphics.Typeface
//import android.os.Handler
//import android.os.Looper
//import android.util.AttributeSet
//import android.view.animation.*
//import androidx.appcompat.widget.AppCompatTextView
//
//class MarqueeTextView @JvmOverloads constructor(
//    context: Context, attrs: AttributeSet? = null
//) : AppCompatTextView(context, attrs) {
//
//    enum class Direction {
//        LEFT_TO_RIGHT, RIGHT_TO_LEFT, TOP_TO_BOTTOM, BOTTOM_TO_TOP
//    }
//
//    enum class AnimationType {
//        NONE, BLINK, PULSE, WAVE
//    }
//
//    var scrollSpeed: Long = 5000L
//    var direction: Direction = Direction.RIGHT_TO_LEFT
//    var animationType: AnimationType = AnimationType.NONE
//
//    // Matrix-style variables
//    private var xPosition = 0f
//    private var yPosition = 0f
//    private var textWidth = 0f
//    private var isScrolling = false
//    private val handler = Handler(Looper.getMainLooper())
//    private var scrollRunnable: Runnable? = null
//    private var effectAnimation: Animation? = null
//
//    init {
//        isSingleLine = true
//        maxLines = 1
//        ellipsize = null
//    }
//
//    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
//        super.onSizeChanged(w, h, oldw, oldh)
//        xPosition = w.toFloat()
//        yPosition = 0f
//        calculateTextWidth()
//    }
//
//    override fun onTextChanged(text: CharSequence?, start: Int, lengthBefore: Int, lengthAfter: Int) {
//        super.onTextChanged(text, start, lengthBefore, lengthAfter)
//        calculateTextWidth()
//    }
//
//    private fun calculateTextWidth() {
//        textWidth = paint.measureText(text?.toString() ?: "")
//    }
//
//    override fun onDraw(canvas: Canvas) {
//        if (text.isNullOrEmpty()) {
//            super.onDraw(canvas)
//            return
//        }
//
//        val textStr = text.toString()
//        val textPaint = paint
//        val yPos = (height / 2f - ((textPaint.descent() + textPaint.ascent()) / 2f))
//
//        when (direction) {
//            Direction.RIGHT_TO_LEFT -> {
//                // Draw main text
//                canvas.drawText(textStr, xPosition, yPos, textPaint)
//
//                // Draw second copy for seamless loop (like LED matrix wrapping)
//                if (xPosition < 0) {
//                    canvas.drawText(textStr, xPosition + textWidth + width, yPos, textPaint)
//                }
//            }
//            Direction.LEFT_TO_RIGHT -> {
//                canvas.drawText(textStr, xPosition, yPos, textPaint)
//
//                if (xPosition > width) {
//                    canvas.drawText(textStr, xPosition - textWidth - width, yPos, textPaint)
//                }
//            }
//            Direction.TOP_TO_BOTTOM -> {
//                canvas.drawText(textStr, (width - textWidth) / 2f, yPosition, textPaint)
//
//                if (yPosition > height) {
//                    canvas.drawText(textStr, (width - textWidth) / 2f, yPosition - height - 100, textPaint)
//                }
//            }
//            Direction.BOTTOM_TO_TOP -> {
//                canvas.drawText(textStr, (width - textWidth) / 2f, yPosition, textPaint)
//
//                if (yPosition < 0) {
//                    canvas.drawText(textStr, (width - textWidth) / 2f, yPosition + height + 100, textPaint)
//                }
//            }
//        }
//    }
//
//    fun startMarquee() {
//        if (isScrolling) return
//        isScrolling = true
//
//        // Initialize position based on direction
//        when (direction) {
//            Direction.RIGHT_TO_LEFT -> xPosition = width.toFloat()
//            Direction.LEFT_TO_RIGHT -> xPosition = -textWidth
//            Direction.TOP_TO_BOTTOM -> yPosition = -100f
//            Direction.BOTTOM_TO_TOP -> yPosition = height.toFloat()
//        }
//
//        // Arduino-style loop with matrix scrolling logic
//        scrollRunnable = object : Runnable {
//            override fun run() {
//                if (!isScrolling) return
//
//                // Scroll logic like: if (--x < -Size) { x = matrix.width(); }
//                when (direction) {
//                    Direction.RIGHT_TO_LEFT -> {
//                        xPosition -= 2f
//                        // Reset when text completely scrolls off screen
//                        if (xPosition < -textWidth) {
//                            xPosition = width.toFloat()
//                        }
//                    }
//                    Direction.LEFT_TO_RIGHT -> {
//                        xPosition += 2f
//                        if (xPosition > width + textWidth) {
//                            xPosition = -textWidth
//                        }
//                    }
//                    Direction.TOP_TO_BOTTOM -> {
//                        yPosition += 2f
//                        if (yPosition > height + 100) {
//                            yPosition = -100f
//                        }
//                    }
//                    Direction.BOTTOM_TO_TOP -> {
//                        yPosition -= 2f
//                        if (yPosition < -100) {
//                            yPosition = height.toFloat()
//                        }
//                    }
//                }
//
//                // Trigger redraw (like matrix.show())
//                invalidate()
//
//                // Control speed (like delay(50))
//                val delayTime = (50 * (10000f / scrollSpeed)).toLong().coerceIn(10, 200)
//                handler.postDelayed(this, delayTime)
//            }
//        }
//
//        handler.post(scrollRunnable!!)
//        startEffectAnimation()
//    }
//
//    private fun startEffectAnimation() {
//        clearAnimation()
//
//        effectAnimation = when (animationType) {
//            AnimationType.BLINK -> {
//                AlphaAnimation(0.3f, 1.0f).apply {
//                    duration = 500
//                    repeatMode = Animation.REVERSE
//                    repeatCount = Animation.INFINITE
//                    fillAfter = false
//                }
//            }
//            AnimationType.PULSE -> {
//                ScaleAnimation(
//                    1f, 1.2f, 1f, 1.2f,
//                    Animation.RELATIVE_TO_SELF, 0.5f,
//                    Animation.RELATIVE_TO_SELF, 0.5f
//                ).apply {
//                    duration = 600
//                    repeatMode = Animation.REVERSE
//                    repeatCount = Animation.INFINITE
//                    fillAfter = false
//                }
//            }
//            AnimationType.WAVE -> {
//                RotateAnimation(
//                    -5f, 5f,
//                    Animation.RELATIVE_TO_SELF, 0.5f,
//                    Animation.RELATIVE_TO_SELF, 0.5f
//                ).apply {
//                    duration = 300
//                    repeatMode = Animation.REVERSE
//                    repeatCount = Animation.INFINITE
//                    fillAfter = false
//                }
//            }
//            AnimationType.NONE -> null
//        }
//
//        effectAnimation?.let { startAnimation(it) }
//    }
//
//    fun stopMarquee() {
//        isScrolling = false
//        scrollRunnable?.let { handler.removeCallbacks(it) }
//        scrollRunnable = null
//        clearAnimation()
//
//        xPosition = width.toFloat()
//        yPosition = 0f
//        invalidate()
//    }
//
//    fun setCustomFont(fontPath: String) {
//        try {
//            val typeface = Typeface.createFromAsset(context.assets, fontPath)
//            setTypeface(typeface)
//            calculateTextWidth()
//            invalidate()
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    override fun onDetachedFromWindow() {
//        super.onDetachedFromWindow()
//        stopMarquee()
//    }
//}

package io.github.chayanforyou.marquee

import android.animation.ValueAnimator
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout

class BaseMarqueeView(context: Context?, attrs: AttributeSet?) : FrameLayout(context!!, attrs) {

    private lateinit var child: View
    private var onLayoutExecuted = false
    private var isLooping = false
    private var scrollSpeed = 3
    private var scrollDirection = ScrollDirection.RIGHT_TO_LEFT

    private val handler = Handler(Looper.getMainLooper())
    private var scrollAnimator: ValueAnimator? = null
    private var isAnimating = false

    companion object {
        private const val INITIAL_DELAY_MS = 100L
        private const val MIN_SPEED = 1
        private const val MAX_SPEED = 10
    }

    init {
        clipChildren = false
        clipToPadding = false
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)

        if (childCount > 0) {
            child = getChildAt(0)

            // Force child to measure with UNSPECIFIED to get full width/height
            measureChild()

            if (!onLayoutExecuted) {
                resetToStartPosition()

                if (canScroll() && isLooping) {
                    handler.postDelayed({
                        if (isAttachedToWindow) startScrolling()
                    }, INITIAL_DELAY_MS)
                }
                onLayoutExecuted = true
            }
        }
    }

    /**
     * Measure child with UNSPECIFIED to get its full natural size
     * This prevents text truncation with "..."
     */
    private fun measureChild() {
        if (!::child.isInitialized) return

        when (scrollDirection) {
            ScrollDirection.LEFT_TO_RIGHT, ScrollDirection.RIGHT_TO_LEFT -> {
                // For horizontal scrolling, allow unlimited width
                child.measure(
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST)
                )
                // Layout child with its measured dimensions
                child.layout(0, 0, child.measuredWidth, child.measuredHeight)
            }
            ScrollDirection.TOP_TO_BOTTOM, ScrollDirection.BOTTOM_TO_TOP -> {
                // For vertical scrolling, allow unlimited height
                child.measure(
                    MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                )
                // Layout child with its measured dimensions
                child.layout(0, 0, child.measuredWidth, child.measuredHeight)
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopScrolling()
        handler.removeCallbacksAndMessages(null)
    }

    private fun canScroll(): Boolean {
        if (!::child.isInitialized) return false
        return when (scrollDirection) {
            ScrollDirection.LEFT_TO_RIGHT, ScrollDirection.RIGHT_TO_LEFT ->
                child.measuredWidth > 0 && width > 0
            ScrollDirection.TOP_TO_BOTTOM, ScrollDirection.BOTTOM_TO_TOP ->
                child.measuredHeight > 0 && height > 0
        }
    }

    private fun resetToStartPosition() {
        if (!::child.isInitialized) return

        when (scrollDirection) {
            ScrollDirection.RIGHT_TO_LEFT -> {
                child.translationX = width.toFloat()
                child.translationY = 0f
            }
            ScrollDirection.LEFT_TO_RIGHT -> {
                child.translationX = -child.measuredWidth.toFloat()
                child.translationY = 0f
            }
            ScrollDirection.TOP_TO_BOTTOM -> {
                child.translationX = 0f
                child.translationY = -child.measuredHeight.toFloat()
            }
            ScrollDirection.BOTTOM_TO_TOP -> {
                child.translationX = 0f
                child.translationY = height.toFloat()
            }
        }
    }

    private fun startScrolling() {
        if (!canScroll() || isAnimating || !isAttachedToWindow) return

        isAnimating = true
        performSeamlessScroll()
    }

    private fun performSeamlessScroll() {
        if (!isAnimating || !::child.isInitialized || !isAttachedToWindow) return

        val (startValue, endValue) = getScrollRange()
        val distance = Math.abs(endValue - startValue)

        scrollAnimator?.cancel()
        scrollAnimator = ValueAnimator.ofFloat(startValue, endValue).apply {
            duration = calculateDuration(distance.toInt())
            interpolator = LinearInterpolator()
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART

            addUpdateListener { animation ->
                if (isAttachedToWindow && ::child.isInitialized) {
                    val value = animation.animatedValue as Float
                    applyTranslation(value)
                }
            }

            start()
        }
    }

    private fun getScrollRange(): Pair<Float, Float> {
        return when (scrollDirection) {
            ScrollDirection.RIGHT_TO_LEFT -> {
                // Start from right edge, end completely off left edge
                Pair(width.toFloat(), -child.measuredWidth.toFloat())
            }
            ScrollDirection.LEFT_TO_RIGHT -> {
                // Start completely off left edge, end at right edge
                Pair(-child.measuredWidth.toFloat(), width.toFloat())
            }
            ScrollDirection.TOP_TO_BOTTOM -> {
                // Start completely off top, end at bottom edge
                Pair(-child.measuredHeight.toFloat(), height.toFloat())
            }
            ScrollDirection.BOTTOM_TO_TOP -> {
                // Start at bottom edge, end completely off top
                Pair(height.toFloat(), -child.measuredHeight.toFloat())
            }
        }
    }

    private fun applyTranslation(value: Float) {
        when (scrollDirection) {
            ScrollDirection.LEFT_TO_RIGHT, ScrollDirection.RIGHT_TO_LEFT -> {
                child.translationX = value
            }
            ScrollDirection.TOP_TO_BOTTOM, ScrollDirection.BOTTOM_TO_TOP -> {
                child.translationY = value
            }
        }
    }

    private fun calculateDuration(distance: Int): Long {
        val safeSpeed = scrollSpeed.coerceIn(MIN_SPEED, MAX_SPEED)
        val pixelsPerSecond = 50 + (safeSpeed * 45)
        return ((distance.toFloat() / pixelsPerSecond) * 1000).toLong()
    }

    private fun stopScrolling() {
        isAnimating = false
        scrollAnimator?.cancel()
        scrollAnimator = null
        handler.removeCallbacksAndMessages(null)
    }

    private fun restartScrolling() {
        stopScrolling()
        onLayoutExecuted = false
        post {
            if (isLooping && canScroll() && isAttachedToWindow) {
                measureChild()
                resetToStartPosition()
                handler.postDelayed({
                    if (isAttachedToWindow) startScrolling()
                }, INITIAL_DELAY_MS)
            }
        }
    }

    // Public API
    fun isLooping(): Boolean = isLooping

    fun setLooping(looping: Boolean) {
        if (this.isLooping != looping) {
            this.isLooping = looping
            if (looping) {
                restartScrolling()
            } else {
                stopScrolling()
            }
        }
    }

    fun setScrollSpeed(speed: Int) {
        val newSpeed = speed.coerceIn(MIN_SPEED, MAX_SPEED)
        if (this.scrollSpeed != newSpeed) {
            this.scrollSpeed = newSpeed
            if (isAnimating) {
                restartScrolling()
            }
        }
    }

    fun getScrollSpeed(): Int = scrollSpeed

    fun setScrollDirection(direction: ScrollDirection) {
        if (this.scrollDirection != direction) {
            this.scrollDirection = direction
            restartScrolling()
        }
    }

    fun getScrollDirection(): ScrollDirection = scrollDirection

    fun forceRestart() {
        if (isLooping) {
            restartScrolling()
        }
    }
}

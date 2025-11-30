package io.github.chayanforyou.marquee

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Typeface
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat

class MarqueeTextView : FrameLayout {

    private lateinit var baseMarqueeView: BaseMarqueeView
    private lateinit var tvMain: TextView

    private var colorAnimator: ValueAnimator? = null

    constructor(context: Context) : super(context) {
        initAttrs(null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        initAttrs(attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        initAttrs(attrs)
    }

    private fun initAttrs(attrs: AttributeSet?) {
        try {
            inflate(context, R.layout.view_marquee, this)

            baseMarqueeView = findViewById(R.id.mv_marquee)
            tvMain = findViewById(R.id.tv_main)

            // Ensure no ellipsis
            tvMain.ellipsize = null
            tvMain.isSingleLine = true
            tvMain.maxLines = 1
            tvMain.setHorizontallyScrolling(true)

            if (attrs != null) {
                val a = context.obtainStyledAttributes(attrs, R.styleable.MarqueeTextView)

                try {
                    tvMain.text = a.getString(R.styleable.MarqueeTextView_marqueeText) ?: ""
                    tvMain.setTextColor(
                        a.getColor(
                            R.styleable.MarqueeTextView_marqueeTextColor,
                            ContextCompat.getColor(context, R.color.black)
                        )
                    )
                    tvMain.setTextSize(
                        TypedValue.COMPLEX_UNIT_PX,
                        a.getDimension(
                            R.styleable.MarqueeTextView_marqueeTextSize,
                            resources.getDimension(R.dimen.default_text_size)
                        )
                    )

                    baseMarqueeView.setLooping(
                        a.getBoolean(
                            R.styleable.MarqueeTextView_marqueeIsLooping,
                            resources.getBoolean(R.bool.default_looping)
                        )
                    )

                    val fontResId = a.getResourceId(R.styleable.MarqueeTextView_marqueeFontFamily, 0)
                    if (fontResId != 0) {
                        tvMain.typeface = ResourcesCompat.getFont(context, fontResId)
                    }
                } finally {
                    a.recycle()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    // Text properties
    var text: String?
        get() = tvMain.text?.toString()
        set(value) {
            if (tvMain.text?.toString() != value) {
                tvMain.text = value
                // Ensure ellipsize is still disabled after text change
                tvMain.ellipsize = null
                baseMarqueeView.forceRestart()
            }
        }

    var textColor: Int
        get() = tvMain.currentTextColor
        set(color) {
            tvMain.setTextColor(color)
        }

    var textSize: Float
        get() = tvMain.textSize
        set(size) {
            tvMain.setTextSize(TypedValue.COMPLEX_UNIT_PX, size)
            baseMarqueeView.forceRestart()
        }

    var typeface: Typeface?
        get() = tvMain.typeface
        set(value) {
            tvMain.typeface = value
            baseMarqueeView.forceRestart()
        }

    // Scrolling properties
    var looping: Boolean
        get() = baseMarqueeView.isLooping()
        set(value) {
            baseMarqueeView.setLooping(value)
        }

    var scrollSpeed: Int
        get() = baseMarqueeView.getScrollSpeed()
        set(value) {
            baseMarqueeView.setScrollSpeed(value)
        }

    var scrollDirection: ScrollDirection
        get() = baseMarqueeView.getScrollDirection()
        set(value) {
            baseMarqueeView.setScrollDirection(value)
        }

    // Advanced features
    fun animateTextColor(fromColor: Int, toColor: Int, duration: Long = 1000) {
        stopColorAnimation()

        colorAnimator = ValueAnimator.ofArgb(fromColor, toColor).apply {
            this.duration = duration
            interpolator = LinearInterpolator()
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE

            addUpdateListener { animation ->
                tvMain.setTextColor(animation.animatedValue as Int)
            }

            start()
        }
    }

    fun stopColorAnimation() {
        colorAnimator?.cancel()
        colorAnimator = null
    }

    fun restart() {
        baseMarqueeView.forceRestart()
    }

    fun stop() {
        baseMarqueeView.setLooping(false)
    }

    fun start() {
        baseMarqueeView.setLooping(true)
    }

    // Add after the existing properties

    // Wave animation (text movement)
    fun startWaveAnimation() {
        stopWaveAnimation()

        val waveAnimator = ValueAnimator.ofFloat(-10f, 10f).apply {
            duration = 1000
            interpolator = LinearInterpolator()
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE

            addUpdateListener { animation ->
                tvMain.translationY = animation.animatedValue as Float
            }

            start()
        }

        tvMain.setTag(R.id.wave_animator, waveAnimator)
    }

    fun stopWaveAnimation() {
        (tvMain.getTag(R.id.wave_animator) as? ValueAnimator)?.cancel()
        tvMain.translationY = 0f
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopColorAnimation()
        stopWaveAnimation()
    }

}

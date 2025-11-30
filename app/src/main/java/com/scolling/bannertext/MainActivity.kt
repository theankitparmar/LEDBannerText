package com.scolling.bannertext

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.button.MaterialButton
import com.scolling.bannertext.databinding.ActivityMainBinding
import io.github.chayanforyou.marquee.ScrollDirection

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val fonts = mapOf(
        "Roboto" to Typeface.DEFAULT,
        "Monospace" to Typeface.MONOSPACE,
        "Serif" to Typeface.SERIF
    )

    private var isScrolling = true
    private var currentTextColor = Color.WHITE
    private var selectedDirection = ScrollDirection.LEFT_TO_RIGHT
    private var selectedFont = "Roboto"
    private var selectedEffect = "Blink"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupMarquee()
        setupControls()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupMarquee() {
        with(binding.marqueeText) {
            text = "Welcome to LED Banner! ✨"
            textColor = currentTextColor
            looping = true
            scrollSpeed = 5
            scrollDirection = selectedDirection
        }
        binding.btnStartStop.text = "Stop Scrolling"
    }

    private fun setupControls() {
        setupTextInput()
        setupDirectionButtons()
        setupColorPalette()
        setupFontButtons()
        setupEffectButtons()
        setupSliders()
        setupStartStopButton()
    }

    private fun setupTextInput() {
        binding.inputText.setText("Welcome to LED Banner! ✨")
        binding.inputText.doAfterTextChanged { text ->
            binding.marqueeText.text = text?.toString() ?: ""
        }
    }

    private fun setupDirectionButtons() {
        val directionButtons = mapOf(
            binding.btnDirectionLeft to ScrollDirection.RIGHT_TO_LEFT,
            binding.btnDirectionRight to ScrollDirection.LEFT_TO_RIGHT,
            binding.btnDirectionUp to ScrollDirection.BOTTOM_TO_TOP,
            binding.btnDirectionDown to ScrollDirection.TOP_TO_BOTTOM
        )

        directionButtons.forEach { (button, direction) ->
            button.setOnClickListener {
                selectedDirection = direction
                binding.marqueeText.scrollDirection = direction
                updateDirectionButtonStates(button)
            }
        }

        // Set initial state
        updateDirectionButtonStates(binding.btnDirectionRight)
    }

    private fun updateDirectionButtonStates(selectedButton: MaterialButton) {
        val allButtons = listOf(
            binding.btnDirectionLeft,
            binding.btnDirectionRight,
            binding.btnDirectionUp,
            binding.btnDirectionDown
        )

        allButtons.forEach { button ->
            if (button == selectedButton) {
                button.backgroundTintList = ContextCompat.getColorStateList(this, R.color.button_selected)
                button.strokeColor = ContextCompat.getColorStateList(this, R.color.button_selected_stroke)
            } else {
                button.backgroundTintList = ContextCompat.getColorStateList(this, R.color.button_unselected)
                button.strokeColor = ContextCompat.getColorStateList(this, R.color.button_unselected_stroke)
            }
        }
    }

    private fun setupColorPalette() {
        val colorViews = listOf(
            binding.colorWhite,
            binding.colorBlue,
            binding.colorYellow,
            binding.colorOrange,
            binding.colorRed,
            binding.colorGreen,
            binding.colorPurple
        )

        colorViews.forEach { colorView ->
            colorView.setOnClickListener {
                val colorHex = colorView.tag as String
                currentTextColor = colorHex.toColorInt()
                binding.marqueeText.textColor = currentTextColor
                updateColorSelection(colorView)

                // Reapply effect only if it's color-based (Blink or Pulse)
                if (selectedEffect == "Blink" || selectedEffect == "Pulse") {
                    applyEffect(selectedEffect)
                }
            }
        }

        updateColorSelection(binding.colorWhite)
    }


    private fun updateColorSelection(selectedView: View) {
        val allColorViews = listOf(
            binding.colorWhite,
            binding.colorBlue,
            binding.colorYellow,
            binding.colorOrange,
            binding.colorRed,
            binding.colorGreen,
            binding.colorPurple
        )

        allColorViews.forEach { view ->
            if (view == selectedView) {
                view.setBackgroundResource(R.drawable.bg_color_selector)
            } else {
                view.setBackgroundResource(R.drawable.bg_color_button)
            }
            // Restore the tint color
            val colorHex = view.tag as String
            view.backgroundTintList = ContextCompat.getColorStateList(
                this,
                android.R.color.transparent
            )
            view.setBackgroundColor(Color.parseColor(colorHex))
        }
    }

    private fun setupFontButtons() {
        val fontButtons = mapOf(
            binding.btnFontRoboto to "Roboto",
            binding.btnFontLedger to "Monospace",
            binding.btnFontPoppins to "Serif"
        )

        fontButtons.forEach { (button, fontName) ->
            button.setOnClickListener {
                selectedFont = fontName
                fonts[fontName]?.let { typeface ->
                    binding.marqueeText.typeface = typeface
                    updateFontButtonStates(button)
                }
            }
        }

        // Set initial state
        updateFontButtonStates(binding.btnFontRoboto)
    }

    private fun updateFontButtonStates(selectedButton: MaterialButton) {
        val allButtons = listOf(
            binding.btnFontRoboto,
            binding.btnFontLedger,
            binding.btnFontPoppins
        )

        allButtons.forEach { button ->
            if (button == selectedButton) {
                button.setTextColor(Color.WHITE)
                button.strokeColor = ContextCompat.getColorStateList(this, R.color.button_selected)
            } else {
                button.setTextColor(Color.parseColor("#8A8FA8"))
                button.strokeColor = ContextCompat.getColorStateList(this, R.color.button_unselected_stroke)
            }
        }
    }

    private fun setupEffectButtons() {
        val effectButtons = mapOf(
            binding.btnEffectBlink to "Blink",
            binding.btnEffectWave to "Wave",
            binding.btnEffectPulse to "Pulse"
        )

        effectButtons.forEach { (button, effectName) ->
            button.setOnClickListener {
                selectedEffect = effectName
                applyEffect(effectName)
                updateEffectButtonStates(button)
            }
        }

        // Set initial state
        updateEffectButtonStates(binding.btnEffectBlink)
    }

    private fun applyEffect(effectName: String) {
        // Stop all animations first
        binding.marqueeText.stopColorAnimation()
        binding.marqueeText.stopWaveAnimation()

        when (effectName) {
            "Blink" -> {
                // Blink effect - rapid on/off (color only)
                binding.marqueeText.animateTextColor(
                    currentTextColor,
                    android.graphics.Color.TRANSPARENT,
                    300
                )
            }
            "Wave" -> {
                // Wave effect - text moves up and down
                binding.marqueeText.startWaveAnimation()
            }
            "Pulse" -> {
                // Pulse effect - gentle color brightness pulsing
                val pulseColor = adjustColorBrightness(currentTextColor, 0.6f)
                binding.marqueeText.animateTextColor(
                    currentTextColor,
                    pulseColor,
                    800
                )
            }
        }
    }

    private fun adjustColorBrightness(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun updateEffectButtonStates(selectedButton: MaterialButton) {
        val allButtons = listOf(
            binding.btnEffectBlink,
            binding.btnEffectWave,
            binding.btnEffectPulse
        )

        allButtons.forEach { button ->
            if (button == selectedButton) {
                button.setTextColor(Color.WHITE)
                button.strokeColor = ContextCompat.getColorStateList(this, R.color.button_selected)
            } else {
                button.setTextColor(Color.parseColor("#8A8FA8"))
                button.strokeColor = ContextCompat.getColorStateList(this, R.color.button_unselected_stroke)
            }
        }
    }

    private fun setupSliders() {
        // Text Size Slider
        binding.textSizeSlider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val size = (progress + 20).toFloat() // Min 20sp, Max 120sp
                binding.marqueeText.textSize = size
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Speed Slider
        binding.speedSlider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val speed = ((progress / 10) + 1).coerceIn(1, 10)
                binding.marqueeText.scrollSpeed = speed
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupStartStopButton() {
        binding.btnStartStop.setOnClickListener {
            isScrolling = !isScrolling
            if (isScrolling) {
                binding.marqueeText.start()
                binding.btnStartStop.text = "Stop Scrolling"
                binding.btnStartStop.backgroundTintList =
                    ContextCompat.getColorStateList(this, R.color.button_stop)
            } else {
                binding.marqueeText.stop()
                binding.btnStartStop.text = "Start Scrolling"
                binding.btnStartStop.backgroundTintList =
                    ContextCompat.getColorStateList(this, R.color.button_start)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (isScrolling) {
            binding.marqueeText.stop()
        }
    }

    override fun onResume() {
        super.onResume()
        if (isScrolling) {
            binding.marqueeText.start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.marqueeText.stopColorAnimation()
        binding.marqueeText.stop()
    }
}

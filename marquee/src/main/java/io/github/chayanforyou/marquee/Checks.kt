package io.github.chayanforyou.marquee

import android.content.Context
import android.os.Build
import java.util.Locale

internal object Checks {

    private fun getOrientation(locale: Locale): Orientation {
        return when (locale.language) {
            "he", "iw", "ar", "fa", "ur" -> Orientation.RIGHT_TO_LEFT
            else -> Orientation.LEFT_TO_RIGHT
        }
    }

    private fun getPrimaryLocale(context: Context): Locale {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        }
    }

    fun isRtl(context: Context): Boolean {
        return getOrientation(getPrimaryLocale(context)) == Orientation.RIGHT_TO_LEFT
    }
}

internal enum class Orientation {
    RIGHT_TO_LEFT,
    LEFT_TO_RIGHT
}

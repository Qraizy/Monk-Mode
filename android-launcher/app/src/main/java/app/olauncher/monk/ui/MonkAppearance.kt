package app.olauncher.monk.ui

import android.content.Context
import android.graphics.Color
import app.olauncher.R
import app.olauncher.data.Prefs
import app.olauncher.helper.getColorFromAttr

/**
 * Runtime semantic colours for user-level Monk appearance choices.
 * Theme primary remains the default readable text role; the Monk accent default
 * preserves the existing green signal language.
 */
object MonkAppearance {
    fun primary(context: Context): Int = context.getColorFromAttr(R.attr.primaryColor)

    fun secondary(context: Context): Int =
        context.getColorFromAttr(R.attr.primaryColorTrans80)

    fun appText(context: Context, prefs: Prefs): Int = when (prefs.monkHomeAppTextColor) {
        1 -> context.getColor(R.color.monk_home_date)
        2 -> context.getColor(R.color.monk_home_shortcut)
        3 -> context.getColor(R.color.white)
        else -> primary(context)
    }

    fun accent(context: Context, prefs: Prefs): Int = when (prefs.monkHomeAccentColor) {
        1 -> context.getColor(R.color.monk_home_date)
        2 -> context.getColor(R.color.monk_home_shortcut)
        3 -> context.getColor(R.color.white)
        else -> context.getColor(R.color.monk_accent)
    }

    fun mutedAccent(context: Context, prefs: Prefs): Int =
        Color.argb(0xB3, Color.red(accent(context, prefs)), Color.green(accent(context, prefs)), Color.blue(accent(context, prefs)))
}

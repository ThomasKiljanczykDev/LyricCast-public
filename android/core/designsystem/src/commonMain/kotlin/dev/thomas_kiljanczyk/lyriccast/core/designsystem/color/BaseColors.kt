package dev.thomas_kiljanczyk.lyriccast.core.designsystem.color

import androidx.annotation.ColorInt

// Value source: https://www.rapidtables.com/web/color/RGB_Color.html

@Suppress("MagicNumber") // The literals are the colours themselves.
data object BaseColors {
    @ColorInt
    val Maroon = 0xFF800000.toInt()

    @ColorInt
    val Tomato = 0xFFFF6347.toInt()

    @ColorInt
    val GoldenRod = 0xFFDAA520.toInt()

    @ColorInt
    val OliveDrab = 0xFF6B8E23.toInt()

    @ColorInt
    val DarkCyan = 0xFF008B8B.toInt()

    @ColorInt
    val Turquoise = 0xFF40E0D0.toInt()

    @ColorInt
    val RoyalBlue = 0xFF4169E1.toInt()

    @ColorInt
    val RoyalBlueDark = 0xFF2149C1.toInt()

    @ColorInt
    val BlueViolet = 0xFF8A2BE2.toInt()

    @ColorInt
    val DeepPink = 0xFFFF1493.toInt()

    @ColorInt
    val NavajoWhite = 0xFFF5DEB3.toInt()

    @ColorInt
    val SlateGray = 0xFF708090.toInt()

    @ColorInt
    val Gray = 0xFF808080.toInt()

    @ColorInt
    val LightSteelBlue = 0xFFB0C4DE.toInt()
}

package com.Zawfite1.Fixxaw.domain.model

enum class SpectrumColor {
    CYAN,
    MAGENTA,
    LIME,
    AMBER,
    VIOLET;

    companion object {
        fun take(count: Int): List<SpectrumColor> = entries.take(count)
    }
}

package com.Zawfite1.Fixxaw.core.config

object Formatting {

    fun grouped(value: Int): String {
        val raw = value.toString()
        if (raw.length <= 3) return raw
        val builder = StringBuilder()
        var count = 0
        for (index in raw.length - 1 downTo 0) {
            builder.append(raw[index])
            count++
            if (count % 3 == 0 && index > 0) builder.append(' ')
        }
        return builder.reverse().toString()
    }

    fun districtOf(stageIndex: Int): Int = ((stageIndex - 1) / 3 + 1).coerceIn(1, 4)
}

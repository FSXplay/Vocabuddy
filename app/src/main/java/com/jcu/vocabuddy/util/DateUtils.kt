package com.jcu.vocabuddy.util

import java.time.LocalDate

object DateUtils {
    fun today(): String = LocalDate.now().toString()
}

package org.jetbrains.amper.ktor

import java.time.LocalDate

data class Assignment(
    val id: Int,
    val title: String,
    val module: String,
    val dueDate: LocalDate,
    var completed: Boolean = false
)
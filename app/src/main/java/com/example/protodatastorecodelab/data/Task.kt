package com.example.protodatastorecodelab.data

import java.util.Date

data class Task(
    val name: String,
    val deadline: Date,
    val priority: Int,        // 1 = alta, 2 = média, 3 = baixa
    val completed: Boolean = false
)
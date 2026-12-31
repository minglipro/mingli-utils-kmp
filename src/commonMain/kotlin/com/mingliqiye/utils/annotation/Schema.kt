package com.mingliqiye.utils.annotation

expect annotation class Schema(
    val name: String = "",
    val description: String = "",
    val type: String = "",
    val format: String = "",
)

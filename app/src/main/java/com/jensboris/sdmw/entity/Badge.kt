package com.jensboris.sdmw.entity

data class Badge(
    val id: Int? = null,
    val name: String,
    val accountId: Int,
    val eventId: Int,
)


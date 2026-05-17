 package com.jensboris.sdmw.entity

data class EventPresence(
    val id: Int? = null,
    val present: Boolean,
    val eventId: Int,
    val accountId: Int,
)


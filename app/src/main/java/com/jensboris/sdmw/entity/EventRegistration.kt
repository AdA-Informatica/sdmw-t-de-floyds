package com.jensboris.sdmw.entity

import java.time.LocalDateTime

data class EventRegistration(
    val id: Int? = null,
    val timestamp: LocalDateTime? = null,
    val event: Event,
    val account: Account,
)

package com.jensboris.sdmw.entity

import java.io.Serializable
import java.time.LocalDateTime

data class Event (
    val id: Int? = null,
    val name: String,
    val description: String,
    val date: LocalDateTime,
    val location: String,
    val type: EventType,
    val communeId: Int,
    val eventCreatorId: Int,
) : Serializable


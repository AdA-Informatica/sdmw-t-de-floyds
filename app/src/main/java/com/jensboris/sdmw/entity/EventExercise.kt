package com.jensboris.sdmw.entity

import java.io.Serializable
import java.time.LocalTime

data class EventExercise(
    val id: Int? = null,
    val name: String,
    val time: LocalTime,
    val eventId: Int,
) : Serializable
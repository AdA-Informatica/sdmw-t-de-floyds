package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.EventExercise
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.time.LocalTime

object EventExerciseDao {

    fun findAllByEventId(eventId: Int): List<EventExercise> {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("SELECT * FROM event_exercise WHERE event_id = ? ORDER BY time ASC").use { statement ->

                statement.setInt(1, eventId)

                statement.executeQuery().use { result ->
                    val eventExercises = mutableListOf<EventExercise>()

                    while (result.next()) {
                        eventExercises.add(
                            EventExercise(
                                id = result.getInt("id"),
                                name = result.getString("name"),
                                time = LocalTime.parse(result.getTime("time").toString()),
                                eventId = result.getInt("event_id")
                            )
                        )
                    }

                    return eventExercises
                }

            }
        }
    }

}
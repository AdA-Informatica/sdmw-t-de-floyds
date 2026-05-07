package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.EventExercise
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.sql.Time
import java.time.LocalTime
import java.util.Locale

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

    fun save(eventExercise: EventExercise) {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("INSERT INTO event_exercise (name, time, event_id) VALUES (?, ?, ?)").use { statement ->

                statement.setString(1, eventExercise.name)
                statement.setTime(2, Time.valueOf(String.format(Locale.US, "%02d:%02d:00", eventExercise.time.hour, eventExercise.time.minute)))
                statement.setInt(3, eventExercise.eventId)

                statement.executeUpdate()
            }
        }
    }

    fun deleteById(eventExerciseId: Int) {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("DELETE FROM event_exercise WHERE id = ?").use { statement ->

                statement.setInt(1, eventExerciseId)

                statement.executeUpdate()
            }
        }
    }

}
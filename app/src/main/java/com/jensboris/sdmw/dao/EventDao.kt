package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventType
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.time.LocalDateTime
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoField

object EventDao {

    // Formatter that accepts optional fractional seconds (e.g. ".0")
    private val formatter = DateTimeFormatterBuilder()
        .appendPattern("yyyy-MM-dd HH:mm:ss")
        .optionalStart()
        .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
        .optionalEnd()
        .toFormatter()

    fun save(event: Event) {
        val connection = DatabaseConnectionProvider.provide()

        try {
            val statement = connection.prepareStatement(
                "INSERT INTO event (name, description, date, location, type, commune_id, event_creator_id) VALUES (?, ?, ?, ?, ?, ?, ?)"
            )

            // Velden instellen op de prepared statement
            statement.setString(1, event.name)
            statement.setString(2, event.description)
            statement.setString(3, event.date.format(formatter)) // <- fix
            statement.setString(4, event.location)
            statement.setString(5, event.type.name)
            statement.setInt(6, event.communeId)
            statement.setInt(7, event.eventCreatorId)
            statement.executeUpdate()
        } finally {
            DatabaseConnectionProvider.closeConnection(connection)
        }
    }

    fun findById(eventId: Int): Event? {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("SELECT * FROM event WHERE id = ?").use { statement ->

                statement.setInt(1, eventId)

                statement.executeQuery().use { result ->

                    if (result.next()) {
                        return Event(
                            result.getInt("id"),
                            result.getString("name"),
                            result.getString("description"),
                            LocalDateTime.parse(result.getString("date"), formatter),
                            result.getString("location"),
                            EventType.valueOf(result.getString("type")),
                            result.getInt("commune_id"),
                            result.getInt("event_creator_id")
                        )
                    }

                    return null
                }
            }
        }
    }

}

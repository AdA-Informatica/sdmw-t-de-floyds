package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.time.format.DateTimeFormatter

object EventDao {

    fun save(event: Event) {
        val connection = DatabaseConnectionProvider.provide()

        // Formatter voor het omzetten van LocalDateTime naar MySql datetime formaat
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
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
}

package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventType
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.time.format.DateTimeFormatter
import java.sql.Timestamp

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

    fun findAll(): List<Event> {
        val events = mutableListOf<Event>()

        // Alle events ophalen uit de database inclusief gemeente naam voor zoeken.
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement(
                """
            SELECT event.id, event.name, event.description, event.date, 
            event.location, event.type, event.commune_id, event.event_creator_id,
            commune.name as commune_name
            FROM event 
            INNER JOIN commune ON event.commune_id = commune.id
            """
            ).use { statement ->
                statement.executeQuery().use { rs ->

                    // Elke rij omzetten naar een Event object.
                    while (rs.next()) {
                        events.add(
                            Event(
                                id = rs.getInt("id"),
                                name = rs.getString("name"),
                                description = rs.getString("description"),
                                date = rs.getTimestamp("date").toInstant()
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .toLocalDateTime(),
                                location = rs.getString("location"),
                                type = EventType.valueOf(rs.getString("type")),
                                communeId = rs.getInt("commune_id"),
                                eventCreatorId = rs.getInt("event_creator_id")
                            )
                        )
                    }
                }
            }
        }
        return events
    }
}

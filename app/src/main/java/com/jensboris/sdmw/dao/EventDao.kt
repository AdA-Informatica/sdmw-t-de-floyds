package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventType
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.time.ZoneId
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoField

object EventDao {

    private val formatter = DateTimeFormatterBuilder()
        .appendPattern("yyyy-MM-dd HH:mm:ss")
        .optionalStart()
        .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
        .optionalEnd()
        .toFormatter()

    fun save(event: Event) {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement(
                "INSERT INTO event (name, description, date, location, type, commune_id, event_creator_id) VALUES (?, ?, ?, ?, ?, ?, ?)"
            ).use { statement ->
                statement.setString(1, event.name)
                statement.setString(2, event.description)
                statement.setString(3, event.date.format(formatter))
                statement.setString(4, event.location)
                statement.setString(5, event.type.name)
                statement.setInt(6, event.communeId)
                statement.setInt(7, event.eventCreatorId)
                statement.executeUpdate()
            }
        }
    }

    fun findAll(): List<Event> {
        val events = mutableListOf<Event>()
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("SELECT * FROM event").use { statement ->
                statement.executeQuery().use { rs ->
                    while (rs.next()) {
                        events.add(
                            Event(
                                id = rs.getInt("id"),
                                name = rs.getString("name"),
                                description = rs.getString("description"),
                                date = rs.getTimestamp("date").toInstant()
                                    .atZone(ZoneId.systemDefault())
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

    fun findById(eventId: Int): Event? {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("SELECT * FROM event WHERE id = ?").use { statement ->
                statement.setInt(1, eventId)
                statement.executeQuery().use { rs ->
                    if (rs.next()) {
                        return Event(
                            id = rs.getInt("id"),
                            name = rs.getString("name"),
                            description = rs.getString("description"),
                            date = rs.getTimestamp("date").toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDateTime(),
                            location = rs.getString("location"),
                            type = EventType.valueOf(rs.getString("type")),
                            communeId = rs.getInt("commune_id"),
                            eventCreatorId = rs.getInt("event_creator_id")
                        )
                    }
                    return null
                }
            }
        }
    }

    fun update(event: Event) {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement(
                "UPDATE event SET name = ?, description = ?, date = ?, location = ?, type = ?, commune_id = ? WHERE id = ?"
            ).use { statement ->
                statement.setString(1, event.name)
                statement.setString(2, event.description)
                statement.setString(3, event.date.format(formatter))
                statement.setString(4, event.location)
                statement.setString(5, event.type.name)
                statement.setInt(6, event.communeId)
                statement.setInt(7, event.id!!)
                statement.executeUpdate()
            }
        }
    }

    fun delete(eventId: Int) {
        DatabaseConnectionProvider.provide().use { connection ->
            try {
                connection.autoCommit = false

                BadgeDao.detachFromEvent(eventId)

                connection.prepareStatement("DELETE FROM event_presence WHERE event_id = ?").use { statement ->
                    statement.setInt(1, eventId)
                    statement.executeUpdate()
                }

                connection.prepareStatement("DELETE FROM event_registration WHERE event_id = ?").use { statement ->
                    statement.setInt(1, eventId)
                    statement.executeUpdate()
                }

                connection.prepareStatement("DELETE FROM event_exercise WHERE event_id = ?").use { statement ->
                    statement.setInt(1, eventId)
                    statement.executeUpdate()
                }

                connection.prepareStatement("DELETE FROM event WHERE id = ?").use { statement ->
                    statement.setInt(1, eventId)
                    statement.executeUpdate()
                }

                connection.commit()
            } catch (e: Exception) {
                connection.rollback()
                throw e
            } finally {
                connection.autoCommit = true
            }
        }
    }
}

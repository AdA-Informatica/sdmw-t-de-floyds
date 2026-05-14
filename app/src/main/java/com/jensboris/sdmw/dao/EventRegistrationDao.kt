package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventRegistration
import com.jensboris.sdmw.entity.EventType
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.time.LocalDateTime
import java.time.ZoneId

object EventRegistrationDao {

    fun findAllByAccount(account: Account): List<EventRegistration> {
        val eventRegistrations = mutableListOf<EventRegistration>()

        DatabaseConnectionProvider.provide().use { connection ->
            // Id toegevoegd aan de SELECT zodat we weten welk event het is
            val sql = "SELECT event.id, event.name, event.location, event.description, event.date, event.type, event.commune_id, event.event_creator_id FROM event_registration INNER JOIN event ON event_registration.event_id = event.id WHERE event_registration.account_id = ?"
            connection.prepareStatement(sql).use { statement ->
                statement.setInt(1, account.id!!)

                statement.executeQuery().use { result ->
                    while (result.next()) {
                        val eventRegistration = EventRegistration(
                            event = Event(
                                id = result.getInt("id"), // Nu gevuld!
                                name = result.getString("name"),
                                location = result.getString("location"),
                                description = result.getString("description"),
                                date = result.getTimestamp("date").toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDateTime(),
                                type = EventType.valueOf(result.getString("type")),
                                communeId = result.getInt("commune_id"),
                                eventCreatorId = result.getInt("event_creator_id"),
                            ),
                            account = account
                        )

                        eventRegistrations.add(eventRegistration)
                    }
                }
            }
        }

        return eventRegistrations
    }

    fun findByEventAndAccount(event: Event, account: Account): EventRegistration? {
        val eventId = event.id ?: return null // Extra check

        DatabaseConnectionProvider.provide().use { connection ->
            val sql = "SELECT * FROM event_registration WHERE event_id = ? AND account_id = ?"
            connection.prepareStatement(sql).use { statement ->
                statement.setInt(1, eventId)
                statement.setInt(2, account.id!!)

                statement.executeQuery().use { result ->
                    if (result.next()) {
                        return EventRegistration(
                            id = result.getInt("id"),
                            event = event,
                            account = account
                        )
                    }
                }
            }
        }

        return null
    }

    fun save(eventRegistration: EventRegistration) {
        DatabaseConnectionProvider.provide().use { connection ->
            val sql = "INSERT INTO event_registration (event_id, account_id) VALUES (?, ?)"

            connection.prepareStatement(sql).use { statement ->
                statement.setInt(1, eventRegistration.event.id!!)
                statement.setInt(2, eventRegistration.account.id!!)
                statement.executeUpdate()
            }
        }
    }

    fun deleteById(id: Int) {
        DatabaseConnectionProvider.provide().use { connection ->
            val sql = "DELETE FROM event_registration WHERE id = ?"

            connection.prepareStatement(sql).use { statement ->
                statement.setInt(1, id)
                statement.executeUpdate()
            }
        }
    }

}
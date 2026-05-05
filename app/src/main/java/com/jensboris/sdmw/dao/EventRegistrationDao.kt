package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventRegistration
import com.jensboris.sdmw.entity.EventType
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.time.LocalDateTime

object EventRegistrationDao {

    fun findAllByAccount(account: Account): List<EventRegistration> {
        val eventRegistrations = mutableListOf<EventRegistration>()

        DatabaseConnectionProvider.provide().use { connection ->
            val sql = "SELECT event.name, event.location, event.description, event.date, event.type, event.commune_id, event.event_creator_id FROM event_registration INNER JOIN event ON event_registration.event_id = event.id WHERE event_registration.account_id = ?"
            connection.prepareStatement(sql).use { statement ->
                statement.setInt(1, account.id!!)

                statement.executeQuery().use { result ->
                    while (result.next()) {
                        val eventRegistration = EventRegistration(
                            event = Event(
                                name = result.getString("name"),
                                location = result.getString("location"),
                                description = "",
                                date = LocalDateTime.now(),
                                type = EventType.SOCIALE_MISSIE,
                                communeId = -1,
                                eventCreatorId = -1,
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
        DatabaseConnectionProvider.provide().use { connection ->
            val sql = "SELECT * FROM event_registration WHERE event_id = ? AND account_id = ?"
            connection.prepareStatement(sql).use { statement ->
                statement.setInt(1, event.id!!)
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

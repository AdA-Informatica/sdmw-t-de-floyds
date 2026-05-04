package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventRegistration
import com.jensboris.sdmw.entity.EventType
import com.jensboris.sdmw.service.DatabaseConnectionProvider
import java.time.Instant
import java.time.LocalDateTime
import kotlin.use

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

}

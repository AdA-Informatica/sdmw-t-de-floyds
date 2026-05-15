package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.EventPresence
import com.jensboris.sdmw.service.DatabaseConnectionProvider

object EventPresenceDao {

    fun findAllByEventId(eventId: Int): List<EventPresence> {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement(
                "SELECT * FROM event_presence WHERE event_id = ?"
            ).use { statement ->
                statement.setInt(1, eventId)
                statement.executeQuery().use { result ->
                    val list = mutableListOf<EventPresence>()
                    while (result.next()) {
                        list.add(
                            EventPresence(
                                id = result.getInt("id"),
                                present = result.getBoolean("present"),
                                eventId = result.getInt("event_id"),
                                accountId = result.getInt("account_id")
                            )
                        )
                    }
                    return list
                }
            }
        }
    }

    fun saveAll(presences: List<EventPresence>) {
        if (presences.isEmpty()) return

        DatabaseConnectionProvider.provide().use { connection ->
            try {
                connection.autoCommit = false

                // Haal bestaande aanwezigheids id's op voor dit event om te bepalen wat we moeten updaten
                val existingIds = mutableMapOf<Int, Int>() // account_id -> presence_id
                val selectSql = "SELECT id, account_id FROM event_presence WHERE event_id = ?"
                connection.prepareStatement(selectSql).use { statement ->
                    statement.setInt(1, presences.first().eventId)
                    statement.executeQuery().use { result ->
                        while (result.next()) {
                            existingIds[result.getInt("account_id")] = result.getInt("id")
                        }
                    }
                }

                // Prepareer de statements voor zowel update als insert
                val updateSql = "UPDATE event_presence SET present = ? WHERE id = ?"
                val insertSql = "INSERT INTO event_presence (present, event_id, account_id) VALUES (?, ?, ?)"

                connection.prepareStatement(updateSql).use { updateStmt ->
                    connection.prepareStatement(insertSql).use { insertStmt ->
                        presences.forEach { presence ->
                            val existingId = existingIds[presence.accountId]
                            
                            if (existingId != null) {
                                // Bestaand record? Update de status maar behoud het id
                                updateStmt.setBoolean(1, presence.present)
                                updateStmt.setInt(2, existingId)
                                updateStmt.addBatch()
                            } else {
                                // Nieuw record? Voeg toe aan de database
                                insertStmt.setBoolean(1, presence.present)
                                insertStmt.setInt(2, presence.eventId)
                                insertStmt.setInt(3, presence.accountId)
                                insertStmt.addBatch()
                            }
                        }
                        updateStmt.executeBatch()
                        insertStmt.executeBatch()
                    }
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

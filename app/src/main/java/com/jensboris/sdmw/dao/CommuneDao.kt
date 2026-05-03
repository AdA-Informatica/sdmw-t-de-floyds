package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Commune
import com.jensboris.sdmw.service.DatabaseConnectionProvider

object CommuneDao {

    fun findAll(): List<Commune> {
        val communes = mutableListOf<Commune>()

        // Alle gemeentes ophalen uit de database
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("SELECT id, name, regio FROM commune")
                .use { statement ->
                    statement.executeQuery().use { rs ->

                        // Elke rij omzetten naar een Commune object en toevoegen aan de lijst
                        while (rs.next()) {
                            communes.add(
                                Commune(
                                    id = rs.getInt("id"),
                                    name = rs.getString("name"),
                                    regio = rs.getString("regio")
                                )
                            )
                        }
                    }
                }
        }
        return communes
    }
}
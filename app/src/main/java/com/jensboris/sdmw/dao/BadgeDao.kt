package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.Badge
import com.jensboris.sdmw.service.DatabaseConnectionProvider

object BadgeDao {

    fun findAllByAccount(account: Account): List<Badge> {
        val badges = mutableListOf<Badge>()

        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("SELECT * FROM badge WHERE account_id = ?").use { statement ->
                    statement.setInt(1, account.id!!)

                    statement.executeQuery().use { result ->
                        while (result.next()) {
                            val badge = Badge(
                                result.getInt("id"),
                                result.getString("name"),
                                result.getInt("account_id"),
                                result.getInt("event_id")
                            )

                            badges.add(badge)
                        }
                    }
                }
        }

        return badges
    }

}
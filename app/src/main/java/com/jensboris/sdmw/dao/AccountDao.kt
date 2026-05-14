package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.AccountRole
import com.jensboris.sdmw.service.DatabaseConnectionProvider

object AccountDao {

    fun findByUsername(username: String ): Account? {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("SELECT * FROM account WHERE username = ?")
                .use { statement ->
                    statement.setString(1, username)

                    statement.executeQuery().use { result ->

                        if (! result.next()) {
                            return null
                        }

                        val account = Account(
                            result.getInt("id"),
                            result.getString("name"),
                            result.getString("username"),
                            result.getString("password"),
                            AccountRole.valueOf(result.getString("role"))
                        )

                        return account
                    }
                }
        }
    }

    fun save(account: Account) {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement("INSERT INTO account (name, username, password, role) VALUES (?, ?, ?, ?)")
                .use { statement ->
                    statement.setString(1, account.name)
                    statement.setString(2, account.username)
                    statement.setString(3, account.password)
                    statement.setString(4, account.role.name)

                    statement.executeUpdate()
                }
        }
    }

    fun findAllByEventId(eventId: Int): List<Account> {
        DatabaseConnectionProvider.provide().use { connection ->
            connection.prepareStatement(
                """
                SELECT DISTINCT a.id, a.name, a.username, a.password, a.role
                FROM account a
                INNER JOIN event_registration er ON er.account_id = a.id
                WHERE er.event_id = ?
                ORDER BY a.name ASC
                """
            ).use { statement ->
                statement.setInt(1, eventId)
                statement.executeQuery().use { result ->
                    val list = mutableListOf<Account>()
                    while (result.next()) {
                        list.add(
                            Account(
                                id = result.getInt("id"),
                                name = result.getString("name"),
                                username = result.getString("username"),
                                password = result.getString("password"),
                                role = AccountRole.valueOf(result.getString("role"))
                            )
                        )
                    }
                    return list
                }
            }
        }
    }

}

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

}


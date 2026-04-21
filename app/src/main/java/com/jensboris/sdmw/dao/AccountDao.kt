package com.jensboris.sdmw.dao

import com.jensboris.sdmw.entity.Account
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
                            result.getString("password")
                        )

                        return account
                    }
                }
        }
    }
}


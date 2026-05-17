package com.jensboris.sdmw.service

import java.sql.Connection
import java.sql.DriverManager

object DatabaseConnectionProvider {

    private const val DATABASE_URL = "jdbc:mysql://db.adainforma.tk:3306/sdmw_de_floyds_bp3"
    private const val DATABASE_USER = "sdmw_de_floyds_bp3"
    private const val DATABASE_PASSWORD = "pU97e#5f"

    fun provide(): Connection {
        return DriverManager.getConnection(DATABASE_URL, DATABASE_USER, DATABASE_PASSWORD)
    }

    fun closeConnection(connection: Connection?) {
        try {
            connection?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}
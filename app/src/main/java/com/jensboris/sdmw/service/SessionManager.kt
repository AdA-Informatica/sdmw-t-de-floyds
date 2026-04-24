package com.jensboris.sdmw.service

import com.jensboris.sdmw.entity.Account

/**
 * Singleton object dat de sessie van de gebruiker bijhoudt.
 *
 * Wanneer een gebruiker inlogt, wordt het Account object van die gebruiker opgeslagen in deze SessionManager.
 */
object SessionManager {
    var loggedInAccount: Account? = null
}
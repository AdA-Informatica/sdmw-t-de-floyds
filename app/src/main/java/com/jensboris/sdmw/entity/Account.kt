package com.jensboris.sdmw.entity

data class Account(
    val id: Int? = null,
    val name: String,
    val username: String,
    val password: String,
    val role: AccountRole = AccountRole.USER
)


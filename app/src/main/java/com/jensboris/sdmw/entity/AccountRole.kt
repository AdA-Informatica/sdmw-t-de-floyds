package com.jensboris.sdmw.entity

enum class AccountRole(val displayName: String) {
    USER("Jongere"),
    MONITOR("Leidinggevende"),
    COMMUNE("Gemeente");

    override fun toString(): String = displayName
}

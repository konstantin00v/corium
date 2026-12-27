package dev.corium.server.infrastructure.db

import org.jetbrains.exposed.v1.jdbc.Database

/**
 * Подключение к БД. Все параметры приходят из application.yaml (corium.db.*) —
 * здесь нет ни дефолтов, ни чтения ENV.
 */
class Db(val url: String, val user: String, val password: String) {

    fun connect() {
        Database.connect(url = url, driver = "org.postgresql.Driver", user = user, password = password)
    }

    fun ping(): Boolean = runCatching {
        java.sql.DriverManager.getConnection(url, user, password).use { it.isValid(2) }
    }.getOrDefault(false)
}
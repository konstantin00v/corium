package dev.corium.server.infrastructure.db

import org.jetbrains.exposed.v1.jdbc.Database

/** Подключение к БД. Значения по умолчанию совпадают с docker-compose.yml; в проде — через ENV. */
object Db {
    val url: String get() = System.getenv("CORIUM_DB_URL") ?: "jdbc:postgresql://localhost:5432/corium"
    val user: String get() = System.getenv("CORIUM_DB_USER") ?: "corium"
    val password: String get() = System.getenv("CORIUM_DB_PASSWORD") ?: "corium"

    fun connect() {
        Database.connect(url = url, driver = "org.postgresql.Driver", user = user, password = password)
    }

    fun ping(): Boolean = runCatching {
        java.sql.DriverManager.getConnection(url, user, password).use { it.isValid(2) }
    }.getOrDefault(false)
}
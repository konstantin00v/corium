package dev.corium.domain.material

/**
 * Порт репозитория материалов. Реализация — в инфраструктурном слое (Exposed/PostgreSQL).
 * Домен не знает ни про SQL, ни про Ktor.
 */
interface MaterialRepository {
    fun findAll(): List<Material>

    /** Сохраняет новый материал и возвращает его с присвоенным id. */
    fun save(material: Material): Material

    /** @return true если материал удалён, false если уже не существует. */
    fun deleteById(id: Int): Boolean
}
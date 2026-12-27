package dev.corium.domain.material

import java.math.BigDecimal

/**
 * Сущность «Материал» (ТЗ 2.5). Инварианты проверяются при создании и не могут быть нарушены
 * ни из UI, ни из БД: имя и категория обязательны, цена закупки неотрицательна.
 *
 * Все денежные и весовые значения — BigDecimal (ТЗ 3.1: двоичная арифметика с плавающей точкой запрещена).
 *
 * @param id идентификатор в репозитории; null — ещё не сохранён.
 */
data class Material(
    val id: Int?,
    val name: String,
    val category: String,
    val supplier: String? = null,
    val article: String? = null,
    val color: String? = null,
    val thicknessMm: BigDecimal? = null,
    val purchaseUnit: String,
    val consumptionUnit: String,
    val purchasePrice: BigDecimal,
    val currency: String,
    val unitFactor: BigDecimal? = null,
    val note: String? = null,
) {
    init {
        require(name.isNotBlank()) { "Название материала обязательно" }
        require(category.isNotBlank()) { "Категория материала обязательна" }
        require(purchasePrice.signum() >= 0) { "Цена закупки не может быть отрицательной" }
        require(thicknessMm == null || thicknessMm.signum() > 0) { "Толщина должна быть > 0" }
    }
}
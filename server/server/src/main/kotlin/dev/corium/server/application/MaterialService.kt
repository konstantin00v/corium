package dev.corium.server.application

import dev.corium.domain.material.Material
import dev.corium.domain.material.MaterialRepository
import java.math.BigDecimal

/** Команда на создание материала: то, что присылает UI. Дефолты единиц/валюты — здесь, не в UI. */
data class CreateMaterialCommand(
    val name: String,
    val category: String,
    val supplier: String? = null,
    val article: String? = null,
    val color: String? = null,
    val thicknessMm: BigDecimal? = null,
    val purchaseUnit: String = "шт",
    val consumptionUnit: String = "дм²",
    val purchasePrice: BigDecimal,
    val currency: String = "RUB",
    val unitFactor: BigDecimal? = null,
    val note: String? = null,
)

/**
 * Сценарии использования над материалами. Тонкий слой: валидация инвариантов живёт
 * в доменной сущности, хранилище — за портом [MaterialRepository].
 */
class MaterialService(private val repository: MaterialRepository) {

    fun list(): List<Material> = repository.findAll()

    fun create(command: CreateMaterialCommand): Material = repository.save(
        Material(
            id = null,
            name = command.name.trim(),
            category = command.category.trim(),
            supplier = command.supplier?.trim()?.ifBlank { null },
            article = command.article?.trim()?.ifBlank { null },
            color = command.color?.trim()?.ifBlank { null },
            thicknessMm = command.thicknessMm,
            purchaseUnit = command.purchaseUnit,
            consumptionUnit = command.consumptionUnit,
            purchasePrice = command.purchasePrice,
            currency = command.currency,
            unitFactor = command.unitFactor,
            note = command.note?.trim()?.ifBlank { null },
        )
    )

    fun delete(id: Int): Boolean = repository.deleteById(id)
}
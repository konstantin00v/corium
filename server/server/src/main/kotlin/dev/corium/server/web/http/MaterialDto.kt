package dev.corium.server.web.http

import dev.corium.domain.material.Material
import dev.corium.server.application.CreateMaterialCommand
import kotlinx.serialization.Serializable
import java.math.BigDecimal

/** HTTP-представление материала. DTO-модель живёт на границе web и никуда не течёт дальше. */
@Serializable
data class MaterialDto(
    val id: Int,
    val name: String,
    val category: String,
    val supplier: String? = null,
    val article: String? = null,
    val color: String? = null,
    @Serializable(with = BigDecimalSerializer::class) val thicknessMm: BigDecimal? = null,
    val purchaseUnit: String,
    val consumptionUnit: String,
    @Serializable(with = BigDecimalSerializer::class) val purchasePrice: BigDecimal,
    val currency: String,
    @Serializable(with = BigDecimalSerializer::class) val unitFactor: BigDecimal? = null,
    val note: String? = null,
) {
    companion object {
        fun from(domain: Material) = MaterialDto(
            id = requireNotNull(domain.id) { "сохранённый материал обязан иметь id" },
            name = domain.name,
            category = domain.category,
            supplier = domain.supplier,
            article = domain.article,
            color = domain.color,
            thicknessMm = domain.thicknessMm,
            purchaseUnit = domain.purchaseUnit,
            consumptionUnit = domain.consumptionUnit,
            purchasePrice = domain.purchasePrice,
            currency = domain.currency,
            unitFactor = domain.unitFactor,
            note = domain.note,
        )
    }
}

@Serializable
data class MaterialCreateRequest(
    val name: String,
    val category: String,
    val supplier: String? = null,
    val article: String? = null,
    val color: String? = null,
    @Serializable(with = BigDecimalSerializer::class) val thicknessMm: BigDecimal? = null,
    val purchaseUnit: String = "шт",
    val consumptionUnit: String = "дм²",
    @Serializable(with = BigDecimalSerializer::class) val purchasePrice: BigDecimal,
    val currency: String = "RUB",
    @Serializable(with = BigDecimalSerializer::class) val unitFactor: BigDecimal? = null,
    val note: String? = null,
) {
    fun toCommand() = CreateMaterialCommand(
        name = name,
        category = category,
        supplier = supplier,
        article = article,
        color = color,
        thicknessMm = thicknessMm,
        purchaseUnit = purchaseUnit,
        consumptionUnit = consumptionUnit,
        purchasePrice = purchasePrice,
        currency = currency,
        unitFactor = unitFactor,
        note = note,
    )
}
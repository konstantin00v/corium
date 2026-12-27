package dev.corium.server

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.math.BigDecimal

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
)

@Serializable
data class MaterialCreate(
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
)

object MaterialsDao {
    fun initSchema() {
        transaction { SchemaUtils.create(Materials) }
    }

    fun list(): List<MaterialDto> = transaction {
        Materials.selectAll().map { row ->
            MaterialDto(
                id = row[Materials.id],
                name = row[Materials.name],
                category = row[Materials.category],
                supplier = row[Materials.supplier],
                article = row[Materials.article],
                color = row[Materials.color],
                thicknessMm = row[Materials.thicknessMm],
                purchaseUnit = row[Materials.purchaseUnit],
                consumptionUnit = row[Materials.consumptionUnit],
                purchasePrice = row[Materials.purchasePrice],
                currency = row[Materials.currency],
                unitFactor = row[Materials.unitFactor],
                note = row[Materials.note],
            )
        }
    }

    fun create(dto: MaterialCreate): MaterialDto = transaction {
        val id = Materials.insert {
            it[name] = dto.name
            it[category] = dto.category
            it[supplier] = dto.supplier
            it[article] = dto.article
            it[color] = dto.color
            it[thicknessMm] = dto.thicknessMm
            it[purchaseUnit] = dto.purchaseUnit
            it[consumptionUnit] = dto.consumptionUnit
            it[purchasePrice] = dto.purchasePrice
            it[currency] = dto.currency
            it[unitFactor] = dto.unitFactor
            it[note] = dto.note
        }[Materials.id]
        list().first { it.id == id }
    }

    fun delete(id: Int): Boolean = transaction {
        Materials.deleteWhere { Materials.id eq id } > 0
    }
}





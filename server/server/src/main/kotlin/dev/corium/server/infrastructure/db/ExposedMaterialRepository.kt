package dev.corium.server.infrastructure.db

import dev.corium.domain.material.Material
import dev.corium.domain.material.MaterialRepository
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/** Реализация [MaterialRepository] на Exposed/PostgreSQL. Единственное место, где домен встречается с SQL. */
class ExposedMaterialRepository : MaterialRepository {

    fun initSchema() {
        transaction { SchemaUtils.create(MaterialsTable) }
    }

    override fun findAll(): List<Material> = transaction {
        MaterialsTable.selectAll().map { it.toMaterial() }
    }

    override fun save(material: Material): Material = transaction {
        val id = MaterialsTable.insert {
            it[name] = material.name
            it[category] = material.category
            it[supplier] = material.supplier
            it[article] = material.article
            it[color] = material.color
            it[thicknessMm] = material.thicknessMm
            it[purchaseUnit] = material.purchaseUnit
            it[consumptionUnit] = material.consumptionUnit
            it[purchasePrice] = material.purchasePrice
            it[currency] = material.currency
            it[unitFactor] = material.unitFactor
            it[note] = material.note
        }[MaterialsTable.id]
        material.copy(id = id)
    }

    override fun deleteById(id: Int): Boolean = transaction {
        MaterialsTable.deleteWhere { MaterialsTable.id eq id } > 0
    }

    private fun org.jetbrains.exposed.v1.core.ResultRow.toMaterial() = Material(
        id = this[MaterialsTable.id],
        name = this[MaterialsTable.name],
        category = this[MaterialsTable.category],
        supplier = this[MaterialsTable.supplier],
        article = this[MaterialsTable.article],
        color = this[MaterialsTable.color],
        thicknessMm = this[MaterialsTable.thicknessMm],
        purchaseUnit = this[MaterialsTable.purchaseUnit],
        consumptionUnit = this[MaterialsTable.consumptionUnit],
        purchasePrice = this[MaterialsTable.purchasePrice],
        currency = this[MaterialsTable.currency],
        unitFactor = this[MaterialsTable.unitFactor],
        note = this[MaterialsTable.note],
    )
}
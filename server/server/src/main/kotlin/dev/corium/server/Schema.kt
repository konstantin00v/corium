package dev.corium.server

import org.jetbrains.exposed.v1.core.Table

// ТЗ 2.5. Поле workspace появится, когда добавим мультитенантность.
// shortcut: один workspace на инсталляцию, мультитенантность — когда пойдут платные клиенты.
object Materials : Table("materials") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 200)
    val category = varchar("category", 100)
    val supplier = varchar("supplier", 200).nullable()
    val article = varchar("article", 100).nullable()
    val color = varchar("color", 50).nullable()
    val thicknessMm = decimal("thickness_mm", 6, 2).nullable()
    val purchaseUnit = varchar("purchase_unit", 20)
    val consumptionUnit = varchar("consumption_unit", 20)
    val purchasePrice = decimal("purchase_price", 14, 2)
    val currency = varchar("currency", 3)
    val unitFactor = decimal("unit_factor", 12, 4).nullable()
    val note = text("note").nullable()

    override val primaryKey = PrimaryKey(id)
}
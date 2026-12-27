package dev.corium.domain.material

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MaterialTest {
    private fun valid(name: String = "Кожа РД") = Material(
        id = null,
        name = name,
        category = "Кожа",
        purchaseUnit = "м²",
        consumptionUnit = "дм²",
        purchasePrice = BigDecimal("4500.00"),
        currency = "RUB",
    )

    @Test
    fun `валидный материал создаётся`() {
        val m = valid()
        assertEquals("Кожа РД", m.name)
        assertEquals(null, m.id)
    }

    @Test
    fun `пустое имя отклоняется`() {
        assertFailsWith<IllegalArgumentException> { valid(name = "   ") }
    }

    @Test
    fun `отрицательная цена отклоняется`() {
        assertFailsWith<IllegalArgumentException> {
            Material(
                id = null, name = "Кожа", category = "Кожа",
                purchaseUnit = "м²", consumptionUnit = "дм²",
                purchasePrice = BigDecimal("-1"), currency = "RUB",
            )
        }
    }

    @Test
    fun `нулевая толщина отклоняется`() {
        assertFailsWith<IllegalArgumentException> {
            Material(
                id = null, name = "Кожа", category = "Кожа",
                purchaseUnit = "м²", consumptionUnit = "дм²",
                purchasePrice = BigDecimal("100"), currency = "RUB",
                thicknessMm = BigDecimal("0"),
            )
        }
    }
}
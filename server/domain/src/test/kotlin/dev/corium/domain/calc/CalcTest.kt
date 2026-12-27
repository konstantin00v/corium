package dev.corium.domain.calc

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals

class CalcTest {
    @Test
    fun `площадь заготовки в дм2`() {
        // ТЗ 2.4: 300 мм × 200 мм = 6 дм²
        assertEquals(0, BigDecimal("6").compareTo(Calc.partAreaDm2(BigDecimal(300), BigDecimal(200))))
    }

    @Test
    fun `стоимость материала`() {
        assertEquals(BigDecimal("3500.00"), Calc.materialCost(BigDecimal("35"), BigDecimal("100")))
    }

    @Test
    fun `цена от маржи 50 процентов`() {
        // ТЗ 3.8: Cost 1000, маржа 50% → цена 2000
        assertEquals(BigDecimal("2000.00"), Calc.priceFromMargin(BigDecimal(1000), BigDecimal("0.5")))
    }

    @Test
    fun `обратный расчёт маржи`() {
        assertEquals(0, BigDecimal("0.5").compareTo(Calc.marginFromPrice(BigDecimal(1000), BigDecimal(2000))))
    }

    @Test
    fun `производство с резервом на брак`() {
        // ТЗ 3.10: заказ 95, выход годных 90% → ceil(95/0.9) = 106
        assertEquals(106, Calc.productionQty(95, BigDecimal("0.9")))
    }
}
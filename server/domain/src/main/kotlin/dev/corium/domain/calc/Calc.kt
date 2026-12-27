package dev.corium.domain.calc

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Математическое ядро «Кожевника». Чистые функции, без I/O и без зависимостей от интерфейса.
 * Все денежные значения — BigDecimal (ТЗ 1.0, п. 3.1: запрещена двоичная арифметика с плавающей точкой).
 */
object Calc {
    private val MONEY_SCALE = 2

    /** Площадь прямоугольной заготовки в дм²: S = L × W / 10 000 (ТЗ 2.4, размеры в мм). */
    fun partAreaDm2(lengthMm: BigDecimal, widthMm: BigDecimal): BigDecimal =
        lengthMm.multiply(widthMm).divide(BigDecimal(10_000), 6, RoundingMode.HALF_UP)

    /** Стоимость израсходованного материала: C = Q × P (ТЗ 3.2). */
    fun materialCost(quantity: BigDecimal, unitPrice: BigDecimal): BigDecimal =
        quantity.multiply(unitPrice).setScale(MONEY_SCALE, RoundingMode.HALF_UP)

    /** Цена от целевой маржинальности: Price = Cost / (1 − Margin) (ТЗ 3.8). */
    fun priceFromMargin(cost: BigDecimal, margin: BigDecimal): BigDecimal {
        require(margin < BigDecimal.ONE) { "маржа должна быть < 1" }
        return cost.divide(BigDecimal.ONE.subtract(margin), MONEY_SCALE, RoundingMode.HALF_UP)
    }

    /** Валовая маржа: (Price − Cost) / Price (ТЗ 3.8). */
    fun marginFromPrice(cost: BigDecimal, price: BigDecimal): BigDecimal {
        require(price > BigDecimal.ZERO) { "цена должна быть > 0" }
        return price.subtract(cost).divide(price, 4, RoundingMode.HALF_UP)
    }

    /** Кол-во изделий на заказ с учётом резерва на брак: Q = ceil(Qorder / Yield) (ТЗ 3.10). */
    fun productionQty(orderQty: Int, yieldRate: BigDecimal): Int {
        require(yieldRate > BigDecimal.ZERO && yieldRate <= BigDecimal.ONE) { "yield должен быть в (0; 1]" }
        return BigDecimal(orderQty).divide(yieldRate, 0, RoundingMode.CEILING).toInt()
    }
}
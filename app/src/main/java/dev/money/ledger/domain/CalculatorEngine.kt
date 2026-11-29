package dev.money.ledger.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

object CalculatorEngine {
    private val mathContext = MathContext(20, RoundingMode.HALF_UP)

    fun evaluate(expression: String): BigDecimal? {
        if (expression.isBlank()) return null
        val normalized = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")

        return runCatching {
            val numbers = mutableListOf<BigDecimal>()
            val operators = mutableListOf<Char>()
            var index = 0

            while (index < normalized.length) {
                val char = normalized[index]
                if (char.isDigit() || char == '.') {
                    val start = index
                    var dots = 0
                    while (index < normalized.length) {
                        val current = normalized[index]
                        if (current == '.') dots += 1
                        if (!current.isDigit() && current != '.') break
                        index += 1
                    }
                    require(dots <= 1) { "小数点格式错误" }
                    val raw = normalized.substring(start, index)
                    require(raw != ".") { "数字格式错误" }
                    numbers += BigDecimal(raw)
                } else if (char in setOf('+', '-', '*', '/')) {
                    require(numbers.isNotEmpty()) { "表达式不完整" }
                    require(operators.size + 1 == numbers.size) { "表达式不完整" }
                    operators += char
                    index += 1
                } else {
                    error("不支持的字符")
                }
            }

            require(numbers.isNotEmpty()) { "表达式不完整" }
            require(operators.size + 1 == numbers.size) { "表达式不完整" }

            var current = numbers.first()
            val additiveValues = mutableListOf<BigDecimal>()
            operators.forEachIndexed { operatorIndex, operator ->
                val operand = numbers[operatorIndex + 1]
                when (operator) {
                    '*' -> current = current.multiply(operand, mathContext)
                    '/' -> {
                        require(operand.compareTo(BigDecimal.ZERO) != 0) { "不能除以 0" }
                        current = current.divide(operand, mathContext)
                    }
                    '+' -> {
                        additiveValues += current
                        current = operand
                    }
                    '-' -> {
                        additiveValues += current
                        current = operand.negate()
                    }
                }
            }
            (additiveValues + current).fold(BigDecimal.ZERO, BigDecimal::add)
        }.getOrNull()
    }

    fun toMinorUnits(value: BigDecimal): Long? =
        runCatching {
            value
                .setScale(2, RoundingMode.HALF_UP)
                .movePointRight(2)
                .longValueExact()
                .takeIf { it > 0 }
        }.getOrNull()

    fun displayValue(value: BigDecimal): String {
        val normalized = value.stripTrailingZeros()
        return if (normalized.scale() < 0) {
            normalized.setScale(0).toPlainString()
        } else {
            normalized.toPlainString()
        }
    }

    fun formatMoney(amountMinor: Long): String {
        val yuan = BigDecimal.valueOf(amountMinor, 2)
            .setScale(2, RoundingMode.UNNECESSARY)
        val grouped = java.text.DecimalFormat("#,##0.00")
            .format(yuan)
        return "¥$grouped"
    }
}


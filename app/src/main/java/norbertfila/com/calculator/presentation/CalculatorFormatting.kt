package norbertfila.com.calculator.presentation

import java.text.NumberFormat
import java.util.Locale

internal fun formatNumber(input: String): String {
    val parts = input.removePrefix("-").split('.', limit = 2)
    val integer = NumberFormat.getIntegerInstance(Locale.US).format(parts[0].toBigInteger())
    val sign = if (input.startsWith('-')) "−" else ""
    return sign + integer + if (parts.size == 2) ".${parts[1]}" else ""
}

package com.example.domain.math

data class NoteDenominationItem(
    val denomination: Int,
    val quantity: Long,
    val subtotal: Long
)

data class NoteCalculationSummary(
    val items: List<NoteDenominationItem>,
    val totalNotes: Long,
    val grandTotal: Long,
    val amountInWords: String
) {
    fun toFormattedReport(): String {
        val activeLines = items.filter { it.quantity > 0 }.map { item ->
            "₹${item.denomination} × ${item.quantity} = ${NumberFormatter.formatInrWhole(item.subtotal)}"
        }
        return buildString {
            appendLine("Zyndx Note Calculator Summary")
            if (activeLines.isEmpty()) {
                appendLine("No notes entered")
            } else {
                activeLines.forEach { appendLine(it) }
            }
            appendLine("Grand Total = ${NumberFormatter.formatInrWhole(grandTotal)}")
            appendLine("Total Notes = $totalNotes")
            append("In Words: $amountInWords")
        }
    }
}

object NoteCalculatorEngine {
    val supportedDenominations: List<Int> = listOf(500, 200, 100, 50, 20, 10, 5, 2)

    fun calculate(quantities: Map<Int, Long>): NoteCalculationSummary {
        val items = supportedDenominations.map { denom ->
            val qty = (quantities[denom] ?: 0L).coerceIn(0L, 9_999_999L)
            val subtotal = denom.toLong() * qty
            NoteDenominationItem(
                denomination = denom,
                quantity = qty,
                subtotal = subtotal
            )
        }
        val totalNotes = items.sumOf { it.quantity }
        val grandTotal = items.sumOf { it.subtotal }
        val words = NumberFormatter.numberToIndianWords(grandTotal)
        return NoteCalculationSummary(
            items = items,
            totalNotes = totalNotes,
            grandTotal = grandTotal,
            amountInWords = words
        )
    }
}

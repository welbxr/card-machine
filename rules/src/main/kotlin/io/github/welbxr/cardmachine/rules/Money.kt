package io.github.welbxr.cardmachine.rules

import kotlin.math.abs

/** Valores do manual, em reais do jogo. */
object Limits {
    const val MIN_TRANSACTION = 10_000L
    const val GO_REWARD = 2_000_000L
    const val START_BALANCE = 15_000_000L
    const val NAME_MAX = 14
    const val MIN_PLAYERS = 2
    const val MAX_PLAYERS = 6
}

/**
 * O valor como a máquina original mostra: 15M, 1.75M, 500K, -300K.
 * Casas decimais usam ponto (A Regra do Ponto, DESIGN.md).
 */
fun formatMoney(value: Long): String {
    val a = abs(value)
    val sign = if (value < 0) "-" else ""
    fun trim(x: Double): String {
        val s = "%.3f".format(java.util.Locale.ROOT, x).trimEnd('0').trimEnd('.')
        return s
    }
    return sign + when {
        a >= 1_000_000 -> trim(a / 1_000_000.0) + "M"
        a == 0L -> "0"
        else -> trim(a / 1_000.0) + "K"
    }
}

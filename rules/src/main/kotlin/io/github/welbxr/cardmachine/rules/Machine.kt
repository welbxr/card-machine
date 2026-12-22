package io.github.welbxr.cardmachine.rules

/**
 * O que está no visor antes de confirmar: os Cartões encostados e as teclas.
 * Não é guardado: só a Transação confirmada vira ação da Partida.
 */
data class Entry(
    val payer: Int? = null,
    val payee: Int? = null,
    /** a flecha do Início foi apertada antes do Cartão: o primeiro Cartão recebe */
    val onlyReceive: Boolean = false,
    val keys: List<String> = emptyList(),
    /** Cartões que entraram pela tecla "Ana (sem Cartão)" (#20) */
    val keyed: Set<Int> = emptySet(),
    /** aluguel cobrado pela carta (#7): a Propriedade e, num serviço, a soma dos dados */
    val rent: Int? = null,
    val dice: Int? = null,
) {
    val cards: List<Int> get() = listOfNotNull(payer, payee)

    /** "1" "." "5" "M" "2" "5" "0" "K" => 1.750.000; "+2000000" é a nota do Início. */
    fun value(): Pair<Long, String> {
        var sum = 0.0
        var num = ""
        for (k in keys) {
            when {
                k == "M" || k == "K" -> { sum += num.toDouble() * (if (k == "M") 1e6 else 1e3); num = "" }
                k.startsWith("+") -> sum += k.drop(1).toDouble()
                else -> num += k
            }
        }
        return Math.round(sum) to num
    }

    val total: Long get() = value().first
    val pending: String get() = value().second
}

sealed interface Refusal {
    data object MatchEnded : Refusal
    data class LeftMatch(val name: String) : Refusal
    data object NotInMatch : Refusal
    data object NotRegistered : Refusal
    data object TwoCardsAlready : Refusal
    data class TurnOf(val name: String) : Refusal
}

sealed interface Missing {
    data object TapCard : Missing
    data class TapCardOf(val name: String) : Missing
    data class TurnOfMissing(val name: String) : Missing
    data object ChooseKOrM : Missing
    data object TypeValue : Missing
    data object Minimum : Missing
}

sealed interface Outcome {
    data object Nothing : Outcome
    data class Refused(val refusal: Refusal) : Outcome
    data class Read(val card: Int) : Outcome
    data class Changed(val entry: Entry) : Outcome
}

/** As regras da tela da Máquina, sem nada de interface (port do protótipo da #13). */
object Machine {
    /** keyed: o Jogador sem Cartão usou a tecla com o nome dele no lugar do chip (#20). */
    fun tapCard(s: MatchState, e: Entry, card: Int, keyed: Boolean = false): Pair<Entry, Outcome> {
        if (s.ended != null) return e to Outcome.Refused(Refusal.MatchEnded)
        if (card in e.cards) return e to Outcome.Nothing
        s.bankruptPlayer(card)?.let { return e to Outcome.Refused(Refusal.LeftMatch(it.name)) }
        if (s.player(card) == null) return e to Outcome.Refused(Refusal.NotInMatch)
        val n = e.cards.size
        val turnName = s.turnPlayer.name
        if (n == 2) return e to Outcome.Refused(Refusal.TwoCardsAlready)
        val hasTurn = s.turn in e.cards
        if ((n == 1 && !hasTurn || e.onlyReceive) && card != s.turn) return e to Outcome.Refused(Refusal.TurnOf(turnName))
        val toPayee = if (n == 0) e.onlyReceive else e.payer != null
        val placed = if (toPayee) e.copy(payee = card, onlyReceive = false) else e.copy(payer = card, onlyReceive = false)
        val next = if (keyed) placed.copy(keyed = placed.keyed + card) else placed
        return next to Outcome.Read(card)
    }

    fun key(e: Entry, k: String): Pair<Entry, Outcome> {
        val (_, p) = e.value()
        val keys = e.keys.toMutableList()
        when {
            k == "K" || k == "M" -> {
                if (p.isEmpty() || p.toDouble() == 0.0) return e to Outcome.Nothing
                keys += k
            }
            k == "." -> {
                if ("." in p) return e to Outcome.Nothing
                if (p.isEmpty()) keys += "0"
                keys += "."
            }
            else -> {
                val parts = p.split(".")
                val full = if (parts.size > 1) parts[1].length >= 2 else parts[0].length >= 3
                if (full) return e to Outcome.Nothing
                if (p == "0") keys.removeAt(keys.lastIndex)
                keys += k
            }
        }
        val next = e.copy(keys = keys)
        return next to Outcome.Changed(next)
    }

    fun canGo(s: MatchState, e: Entry) = s.ended == null && e.cards.size < 2 && (e.cards.isEmpty() || s.turn in e.cards)

    /** A flecha do Início: 2M para quem está na vez. */
    fun go(s: MatchState, e: Entry): Entry {
        if (!canGo(s, e)) return e
        val keys = listOf("+" + Limits.GO_REWARD)
        return if (e.cards.isNotEmpty()) Entry(payee = s.turn, keys = keys) else Entry(onlyReceive = true, keys = keys)
    }

    /**
     * Cobrar aluguel (#7): o Jogador da vez paga ao dono, com o valor já no visor; basta Confirmar, sem Cartão.
     * Só com a Máquina vazia, para não apagar uma Transação em andamento.
     */
    fun rent(s: MatchState, e: Entry, p: Property, dice: Int = 0): Entry? {
        val owner = s.ownerOf(p.id) ?: return null
        if (e.cards.isNotEmpty() || e.keys.isNotEmpty() || owner == s.turn || s.ended != null) return null
        val amount = s.rent(p, dice)
        if (amount <= 0) return null
        return Entry(payer = s.turn, payee = owner, keys = listOf("+$amount"), rent = p.id, dice = dice.takeIf { p.kind == Kind.UTILITY })
    }

    fun swap(e: Entry): Entry = if (e.cards.isEmpty()) e else e.copy(payer = e.payee, payee = e.payer)

    fun clearValue(e: Entry): Entry = e.copy(keys = emptyList(), onlyReceive = false)

    /** Com dois Cartões, tira um; com um, tira tudo. */
    fun remove(e: Entry, payer: Boolean?): Entry = when {
        payer == null || e.cards.size < 2 -> Entry()
        payer -> e.copy(payer = null, keyed = e.keyed - setOfNotNull(e.payer))
        else -> e.copy(payee = null, keyed = e.keyed - setOfNotNull(e.payee))
    }

    fun missing(s: MatchState, e: Entry): Missing? {
        val turnName = s.turnPlayer.name
        if (e.cards.isEmpty()) return if (e.onlyReceive) Missing.TapCardOf(turnName) else Missing.TapCard
        if (s.turn !in e.cards) return Missing.TurnOfMissing(turnName)
        if (e.pending.isNotEmpty()) return Missing.ChooseKOrM
        if (e.total == 0L) return Missing.TypeValue
        if (e.total < Limits.MIN_TRANSACTION) return Missing.Minimum
        return null
    }

    /** Pagamento que deixa quem paga negativo: vale, mas o visor avisa antes (#8). */
    fun goesNegative(s: MatchState, e: Entry): Pair<String, Long>? {
        if (missing(s, e) != null || e.payer == null) return null
        val p = s.player(e.payer) ?: return null
        val left = p.balance - e.total
        return if (left < 0) p.name to left else null
    }

    fun confirm(s: MatchState, e: Entry, now: Long): Transfer? =
        if (missing(s, e) != null || s.ended != null) null
        else Transfer(e.payer, e.payee, e.total, now, keyed = e.keyed.filter { it in e.cards }.sorted(), rent = e.rent, dice = e.dice)

    fun canPass(s: MatchState, e: Entry) = s.ended == null && e.cards.isEmpty() && e.keys.isEmpty() && s.players.size > 1

    /** Reabre no visor a Transação desfeita, com os Cartões e o valor (#12). */
    fun reopen(t: Transfer): Entry {
        val keys = if (t.amount % 1_000_000 == 0L) listOf((t.amount / 1_000_000).toString(), "M")
        else if (t.amount % 1_000 == 0L) listOf((t.amount / 1_000).toString(), "K") else listOf("+" + t.amount)
        // números com mais de 3 dígitos inteiros não cabem nas teclas: guardam o valor como nota
        val fits = keys.size == 2 && keys[0].length <= 3
        return Entry(payer = t.payer, payee = t.payee, keys = if (fits) keys else listOf("+" + t.amount), keyed = t.keyed.toSet(), rent = t.rent, dice = t.dice)
    }
}

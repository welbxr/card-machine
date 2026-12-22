package io.github.welbxr.cardmachine.rules

/** Leilão (#11): lance inicial, segundos do cronômetro e quantas Propostas cabem numa Vez (#10). */
object Deals {
    const val AUCTION_MIN = 50_000L
    const val AUCTION_SECONDS = 15
    const val TRADES_PER_TURN = 3
}

/**
 * Uma Proposta sendo montada (#10): o Jogador da vez entrega give e turnMoney; other entrega take e otherMoney.
 * full: para cada Propriedade hipotecada recebida, se quem recebe quita (true) ou paga só os 10% (false).
 */
data class TradeDraft(
    val turn: Int,
    val other: Int,
    val give: Set<Int> = emptySet(),
    val take: Set<Int> = emptySet(),
    val turnMoney: Long = 0,
    val otherMoney: Long = 0,
    val full: Map<Int, Boolean> = emptyMap(),
)

sealed interface TradeProblem {
    data object NoProperty : TradeProblem
    data class TooLittle(val name: String) : TradeProblem
    data class NoBalance(val name: String, val has: Long, val pays: Long) : TradeProblem
    data class NoBalanceWithMortgage(val name: String, val has: Long, val pays: Long) : TradeProblem
    data object NoAttemptsLeft : TradeProblem
}

/** Quem recebe cada Propriedade hipotecada da Proposta: other recebe give, turn recebe take. */
fun MatchState.mortgagedReceived(d: TradeDraft, card: Int): List<Property> {
    val incoming = if (card == d.other) d.give else d.take
    return incoming.filter { it in mortgaged }.sorted().map(Board::get)
}

fun mortgageCost(p: Property, full: Boolean) = if (full) p.payoff else p.interest

fun MatchState.payoffs(d: TradeDraft): List<Payoff> = listOf(d.turn, d.other).flatMap { card ->
    mortgagedReceived(d, card).map { p -> val full = d.full[p.id] == true; Payoff(card, p.id, full, mortgageCost(p, full)) }
}

/** Tudo o que sai do Saldo de card: a diferença, se for ele quem paga, e as hipotecas do que recebe. */
fun MatchState.tradeOut(d: TradeDraft, card: Int): Long {
    val diff = d.turnMoney - d.otherMoney
    val payer = if (diff >= 0) d.turn else d.other
    return (if (card == payer) kotlin.math.abs(diff) else 0) + payoffs(d).filter { it.card == card }.sumOf { it.amount }
}

/** Quitar continua possível para card se ele tiver Saldo para a troca da opção de 10% pela quitação. */
fun MatchState.canPayOff(d: TradeDraft, card: Int, p: Property): Boolean {
    val now = tradeOut(d, card) - mortgageCost(p, d.full[p.id] == true)
    return now + p.payoff <= (player(card)?.balance ?: 0)
}

/**
 * As regras da #10: dinheiro por dinheiro não vale; cada lado entrega uma Propriedade ou pelo menos 10K;
 * quem paga a diferença precisa ter Saldo; e são 3 Propostas por Vez.
 */
fun MatchState.tradeProblem(d: TradeDraft, attemptsLeft: Int): TradeProblem? {
    val turnName = player(d.turn)?.name ?: ""
    val otherName = player(d.other)?.name ?: ""
    if (d.give.isEmpty() && d.take.isEmpty()) return TradeProblem.NoProperty
    if (d.give.isEmpty() && d.turnMoney < Limits.MIN_TRANSACTION) return TradeProblem.TooLittle(turnName)
    if (d.take.isEmpty() && d.otherMoney < Limits.MIN_TRANSACTION) return TradeProblem.TooLittle(otherName)
    val diff = d.turnMoney - d.otherMoney
    val payer = player(if (diff >= 0) d.turn else d.other)
    if (diff != 0L && payer != null && payer.balance < kotlin.math.abs(diff)) return TradeProblem.NoBalance(payer.name, payer.balance, kotlin.math.abs(diff))
    val turnBalance = player(d.turn)?.balance ?: 0
    if (tradeOut(d, d.turn) > turnBalance) return TradeProblem.NoBalanceWithMortgage(turnName, turnBalance, tradeOut(d, d.turn))
    if (attemptsLeft <= 0) return TradeProblem.NoAttemptsLeft
    return null
}

/** Quem recebe só aceita se tiver o Saldo de tudo o que sai, hipotecas incluídas. */
fun MatchState.acceptProblem(d: TradeDraft): TradeProblem? {
    val p = player(d.other) ?: return null
    val out = tradeOut(d, d.other)
    return if (out > p.balance) TradeProblem.NoBalanceWithMortgage(p.name, p.balance, out) else null
}

fun MatchState.trade(d: TradeDraft, now: Long) =
    Trade(d.turn, d.other, d.give.sorted(), d.take.sorted(), d.turnMoney, d.otherMoney, payoffs(d), now)

sealed interface AuctionProblem {
    data object BelowMinimum : AuctionProblem
    data class LeftMatch(val name: String) : AuctionProblem
    data object NotInMatch : AuctionProblem
    data class NoBalance(val name: String, val has: Long) : AuctionProblem
}

/** O vencedor do Leilão encosta o Cartão e digita o valor; a compra nunca deixa o Saldo negativo (#11). */
fun MatchState.auctionProblem(card: Int, amount: Long?): AuctionProblem? {
    bankruptPlayer(card)?.let { return AuctionProblem.LeftMatch(it.name) }
    val p = player(card) ?: return AuctionProblem.NotInMatch
    if (amount == null) return null
    if (amount < Deals.AUCTION_MIN) return AuctionProblem.BelowMinimum
    if (p.balance < amount) return AuctionProblem.NoBalance(p.name, p.balance)
    return null
}

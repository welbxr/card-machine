package io.github.welbxr.cardmachine.rules

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.random.Random

/**
 * A Partida é guardada como uma sequência de ações (ADR 0001): o estado é calculado
 * repassando a lista do início, e o Extrato sai da mesma lista.
 */
@Serializable
data class PlayerSetup(val card: Int, val name: String)

/** auction: Não comprar leva a Propriedade a leilão (#11). quick: a Partida rápida (#19). */
@Serializable
data class MatchSetup(
    val players: List<PlayerSetup>,
    val startedAt: Long,
    val auction: Boolean = true,
    val quick: Boolean = false,
)

@Serializable
sealed interface Action {
    val at: Long
}

/** Uma ação que o desfazer alcança (#12): undoneAt marca a linha riscada no Extrato. */
interface Undoable {
    val undoneAt: Long?
    fun undone(now: Long): Action
}

/**
 * Uma Transação: payer ou payee nulo é o Banco.
 * keyed: quem entrou pela tecla "sem Cartão", que o Extrato marca (#20).
 * rent: a Propriedade do aluguel cobrado pela carta (#7), e dice a soma dos dados num serviço.
 */
@Serializable
@SerialName("transfer")
data class Transfer(
    val payer: Int?,
    val payee: Int?,
    val amount: Long,
    override val at: Long,
    override val undoneAt: Long? = null,
    val keyed: List<Int> = emptyList(),
    val rent: Int? = null,
    val dice: Int? = null,
) : Action, Undoable {
    override fun undone(now: Long) = copy(undoneAt = now)
}

@Serializable
enum class BuyVia {
    @SerialName("bank") BANK,
    @SerialName("auction") AUCTION,
    @SerialName("draw") DRAW,
}

/** A Propriedade passa do Banco a card pelo preço: compra, Leilão ou sorteio da Partida rápida. */
@Serializable
@SerialName("buy")
data class Buy(
    val card: Int,
    val property: Int,
    val price: Long,
    override val at: Long,
    val via: BuyVia = BuyVia.BANK,
    override val undoneAt: Long? = null,
) : Action, Undoable {
    override fun undone(now: Long) = copy(undoneAt = now)
}

/** Casas de from para to (5 é o hotel): subir paga amount ao Banco, descer recebe amount (#9). */
@Serializable
@SerialName("build")
data class Build(
    val card: Int,
    val property: Int,
    val from: Int,
    val to: Int,
    val amount: Long,
    override val at: Long,
    override val undoneAt: Long? = null,
) : Action, Undoable {
    override fun undone(now: Long) = copy(undoneAt = now)
}

/** on: hipotecar, e o Banco paga amount; off: quitar, e o dono paga amount (#9). */
@Serializable
@SerialName("mortgage")
data class Mortgage(
    val card: Int,
    val property: Int,
    val on: Boolean,
    val amount: Long,
    override val at: Long,
    override val undoneAt: Long? = null,
) : Action, Undoable {
    override fun undone(now: Long) = copy(undoneAt = now)
}

/** Quem recebe uma Propriedade hipotecada numa Proposta quita (full) ou paga só os 10% (#10). */
@Serializable
data class Payoff(val card: Int, val property: Int, val full: Boolean, val amount: Long)

/**
 * Proposta aceita (#10): turn entrega give e turnMoney a other, que entrega take e otherMoney.
 * Só a diferença do dinheiro muda de mãos; as hipotecas recebidas vão ao Banco.
 */
@Serializable
@SerialName("trade")
data class Trade(
    val turn: Int,
    val other: Int,
    val give: List<Int>,
    val take: List<Int>,
    val turnMoney: Long,
    val otherMoney: Long,
    val payoffs: List<Payoff>,
    override val at: Long,
    override val undoneAt: Long? = null,
) : Action, Undoable {
    override fun undone(now: Long) = copy(undoneAt = now)
}

@Serializable
@SerialName("pass")
data class PassTurn(override val at: Long) : Action

@Serializable
@SerialName("rename")
data class Rename(val card: Int, val name: String, override val at: Long) : Action

/** Encerrar com apuração: vence o maior patrimônio (#19). Encerrar sem vencedor apaga a Partida e não vira ação. */
@Serializable
@SerialName("end")
data class EndMatch(override val at: Long) : Action

@Serializable
data class MatchFile(
    val version: Int = CURRENT_VERSION,
    val setup: MatchSetup,
    val actions: List<Action> = emptyList(),
) {
    companion object {
        const val CURRENT_VERSION = 1
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; classDiscriminator = "type" }
        fun decode(text: String): MatchFile = json.decodeFromString(serializer(), text)

        /** Na Partida rápida, cada Jogador começa com 2 Propriedades sorteadas, pagas pelo preço (#19). */
        fun start(players: List<PlayerSetup>, now: Long, auction: Boolean = true, quick: Boolean = false, random: Random = Random): MatchFile {
            val setup = MatchSetup(players.map { it.copy(name = it.name.trim()) }, now, auction, quick)
            if (!quick) return MatchFile(setup = setup)
            val pile = Board.properties.shuffled(random)
            val draws = setup.players.flatMapIndexed { i, p ->
                pile.subList(i * Board.QUICK_DRAW, (i + 1) * Board.QUICK_DRAW).sortedBy { it.id }
                    .map { Buy(p.card, it.id, it.price, now, BuyVia.DRAW) }
            }
            return MatchFile(setup = setup, actions = draws)
        }
    }

    fun encode(): String = json.encodeToString(serializer(), this)
    fun plus(action: Action) = copy(actions = actions + action)
}

data class Player(val card: Int, val name: String, val balance: Long)

enum class EndKind { LAST_PLAYER, QUICK, BY_RANKING }

/** O patrimônio, como no manual: dinheiro, Propriedades pelo preço, hipotecadas pela metade, casas e hotéis pelo custo. */
data class Worth(val money: Long, val properties: Long, val mortgaged: Long, val houses: Long, val hotels: Long) {
    val total: Long get() = money + properties + mortgaged + houses + hotels
}

enum class BuildProblem { NOT_WHOLE_GROUP, GROUP_MORTGAGED }

data class MatchState(
    /** quem continua na Partida, na ordem da mesa */
    val players: List<Player>,
    /** quem faliu, na ordem em que saiu */
    val bankrupt: List<Player>,
    val turn: Int,
    val ended: EndKind?,
    /** dono de cada Propriedade com dono; as que faltam são do Banco */
    val owners: Map<Int, Int> = emptyMap(),
    /** casas de cada terreno, de 1 a 4; 5 é o hotel */
    val houses: Map<Int, Int> = emptyMap(),
    val mortgaged: Set<Int> = emptySet(),
    val quick: Boolean = false,
    val auction: Boolean = true,
) {
    fun player(card: Int): Player? = players.firstOrNull { it.card == card }
    fun bankruptPlayer(card: Int): Player? = bankrupt.firstOrNull { it.card == card }
    fun anyPlayer(card: Int): Player? = player(card) ?: bankruptPlayer(card)
    val turnPlayer: Player get() = player(turn) ?: players.first()
    fun next(): Player {
        val i = players.indexOfFirst { it.card == turn }
        return players[(i + 1) % players.size]
    }

    fun ownerOf(property: Int): Int? = owners[property]
    fun propertiesOf(card: Int): List<Property> = Board.properties.filter { owners[it.id] == card }
    val bankProperties: List<Property> get() = Board.properties.filter { it.id !in owners }
    fun housesOn(property: Int): Int = houses[property] ?: 0

    /** o hotel vem depois de 4 casas, ou de 3 na Partida rápida */
    val hotelAfter: Int get() = if (quick) 3 else 4

    /** quantas construções o estado k representa: o hotel conta como mais uma */
    fun steps(k: Int): Int = if (k == 5) hotelAfter + 1 else k

    /** quanto custa ir de from para to: subir paga o custo de cada casa, descer devolve a metade (#9) */
    fun buildAmount(p: Property, from: Int, to: Int): Long {
        val n = kotlin.math.abs(steps(to) - steps(from))
        return if (to > from) n * p.house else n * p.house / 2
    }

    fun ownsWholeGroup(p: Property): Boolean {
        val owner = owners[p.id] ?: return false
        return Board.groupOf(p).all { owners[it.id] == owner }
    }

    /** construir exige o grupo completo e nenhuma hipoteca nele; não há construção por igual (#9) */
    fun buildProblem(p: Property): BuildProblem? = when {
        !ownsWholeGroup(p) -> BuildProblem.NOT_WHOLE_GROUP
        Board.groupOf(p).any { it.id in mortgaged } -> BuildProblem.GROUP_MORTGAGED
        else -> null
    }

    /** hipotecar exige vender antes as construções do grupo */
    fun groupBuilt(p: Property): Boolean = Board.groupOf(p).any { housesOn(it.id) > 0 }

    /** O aluguel pela carta (#7). Hipotecadas contam para o grupo e a quantidade; só a própria deixa de cobrar. */
    fun rent(p: Property, dice: Int = 0): Long {
        val owner = owners[p.id] ?: return 0
        if (p.id in mortgaged) return 0
        val mine = propertiesOf(owner)
        return when (p.kind) {
            Kind.AIRPORT -> p.rent[mine.count { it.kind == Kind.AIRPORT } - 1]
            Kind.UTILITY -> (if (mine.count { it.kind == Kind.UTILITY } == 2) Board.UTILITY_BOTH else Board.UTILITY_ONE) * dice
            Kind.LOT -> {
                val k = housesOn(p.id)
                if (k > 0) p.rent[k] else if (ownsWholeGroup(p)) 2 * p.rent[0] else p.rent[0]
            }
        }
    }

    fun worth(card: Int): Worth {
        val p = anyPlayer(card) ?: return Worth(0, 0, 0, 0, 0)
        var props = 0L
        var mort = 0L
        var houses = 0L
        var hotels = 0L
        for (x in propertiesOf(card)) {
            if (x.id in mortgaged) mort += x.price / 2 else props += x.price
            val k = housesOn(x.id)
            if (k == 5) hotels += steps(5) * x.house else houses += k * x.house
        }
        return Worth(p.balance, props, mort, houses, hotels)
    }
}

/** Repassa as ações do início; serve ao estado e ao Extrato. */
private class Table(setup: MatchSetup) {
    var players = setup.players.map { Player(it.card, it.name, Limits.START_BALANCE) }
    val bankrupt = mutableListOf<Player>()
    var turn = players.first().card
    var ended: EndKind? = null
    val owners = mutableMapOf<Int, Int>()
    val houses = mutableMapOf<Int, Int>()
    val mortgaged = mutableSetOf<Int>()
    val quick = setup.quick
    val auction = setup.auction

    /** quem saiu na última passagem de vez */
    var left: Player? = null

    fun add(card: Int?, delta: Long) {
        if (card == null || delta == 0L) return
        players = players.map { if (it.card == card) it.copy(balance = it.balance + delta) else it }
    }

    fun apply(a: Action) {
        left = null
        if (a is Undoable && a.undoneAt != null) return
        when (a) {
            is Transfer -> { add(a.payer, -a.amount); add(a.payee, a.amount) }
            is Buy -> { add(a.card, -a.price); owners[a.property] = a.card }
            is Build -> {
                add(a.card, if (a.to > a.from) -a.amount else a.amount)
                if (a.to == 0) houses.remove(a.property) else houses[a.property] = a.to
            }
            is Mortgage -> if (a.on) { add(a.card, a.amount); mortgaged += a.property } else { add(a.card, -a.amount); mortgaged -= a.property }
            is Trade -> {
                a.give.forEach { owners[it] = a.other }
                a.take.forEach { owners[it] = a.turn }
                add(a.turn, a.otherMoney - a.turnMoney)
                add(a.other, a.turnMoney - a.otherMoney)
                for (p in a.payoffs) { add(p.card, -p.amount); if (p.full) mortgaged -= p.property }
            }
            is PassTurn -> {
                val current = players.first { it.card == turn }
                val i = players.indexOf(current)
                turn = players[(i + 1) % players.size].card
                // Saldo negativo ao passar a vez é Falência (#8): as Propriedades voltam ao Banco limpas
                if (current.balance < 0) {
                    players = players - current
                    bankrupt += current
                    left = current
                    val lost = owners.filterValues { it == current.card }.keys
                    lost.forEach { owners.remove(it); houses.remove(it); mortgaged.remove(it) }
                }
                ended = when {
                    quick && bankrupt.size >= 2 -> EndKind.QUICK
                    players.size <= 1 -> EndKind.LAST_PLAYER
                    else -> null
                }
            }
            is Rename -> players = players.map { if (it.card == a.card) it.copy(name = a.name) else it }
            is EndMatch -> ended = EndKind.BY_RANKING
        }
    }

    fun snapshot() = MatchState(players, bankrupt.toList(), turn, ended, owners.toMap(), houses.toMap(), mortgaged.toSet(), quick, auction)
}

fun MatchFile.state(): MatchState {
    val t = Table(setup)
    actions.forEach(t::apply)
    return t.snapshot()
}

/** A ação que ainda se desfaz: a última, se a Vez não passou e ela não foi desfeita (#12). O sorteio não se desfaz. */
fun MatchFile.undoableIndex(): Int? {
    val last = actions.lastOrNull() ?: return null
    if (last !is Undoable || last.undoneAt != null) return null
    if (last is Buy && last.via == BuyVia.DRAW) return null
    return actions.lastIndex
}

fun MatchFile.undo(now: Long): MatchFile {
    val i = undoableIndex() ?: return this
    val a = actions[i] as Undoable
    return copy(actions = actions.toMutableList().also { it[i] = a.undone(now) })
}

/** O motivo que a Máquina conhece de uma linha do Extrato; o texto fica com a tela. */
sealed interface Note {
    data class Rent(val property: Property, val dice: Int?) : Note
    data class Bought(val property: Property, val via: BuyVia) : Note
    data class Houses(val property: Property, val from: Int, val to: Int, val hotelAfter: Int) : Note
    data class Mortgaged(val property: Property, val on: Boolean) : Note
    data class Traded(
        val turnName: String,
        val otherName: String,
        val give: List<Property>,
        val take: List<Property>,
        val turnMoney: Long,
        val otherMoney: Long,
        val payoffs: List<Pair<String, Payoff>>,
    ) : Note
}

/** Uma linha do Extrato, da mais recente para a mais antiga (#14). */
sealed interface StatementLine {
    data class Entry(
        val number: Int,
        val at: Long,
        val payerName: String?,
        val payeeName: String?,
        val amount: Long,
        val undoneAt: Long?,
        val keyed: Boolean,
        val note: Note?,
        val undoable: Boolean,
    ) : StatementLine

    data class TurnOf(val name: String, val at: Long) : StatementLine
    data class LeftMatch(val name: String, val at: Long) : StatementLine
    data class MatchEnd(val at: Long) : StatementLine
}

fun MatchFile.statement(): List<StatementLine> {
    val names = setup.players.associate { it.card to it.name }.toMutableMap()
    val lines = mutableListOf<StatementLine>()
    val t = Table(setup)
    var n = 0
    val undoable = undoableIndex()
    actions.forEachIndexed { i, a ->
        val hotelAfter = if (setup.quick) 3 else 4
        val undoneAt = (a as? Undoable)?.undoneAt
        fun entry(payer: Int?, payee: Int?, amount: Long, note: Note?, keyed: Boolean = false) {
            n++
            lines += StatementLine.Entry(n, a.at, payer?.let(names::getValue), payee?.let(names::getValue), amount, undoneAt, keyed, note, i == undoable)
        }
        when (a) {
            is Transfer -> entry(a.payer, a.payee, a.amount, a.rent?.let { Note.Rent(Board[it], a.dice) }, a.keyed.isNotEmpty())
            is Buy -> entry(a.card, null, a.price, Note.Bought(Board[a.property], a.via))
            is Build -> {
                val note = Note.Houses(Board[a.property], a.from, a.to, hotelAfter)
                if (a.to > a.from) entry(a.card, null, a.amount, note) else entry(null, a.card, a.amount, note)
            }
            is Mortgage -> {
                val note = Note.Mortgaged(Board[a.property], a.on)
                if (a.on) entry(null, a.card, a.amount, note) else entry(a.card, null, a.amount, note)
            }
            is Trade -> {
                val diff = a.turnMoney - a.otherMoney
                val note = Note.Traded(
                    names.getValue(a.turn), names.getValue(a.other), a.give.map(Board::get), a.take.map(Board::get),
                    a.turnMoney, a.otherMoney, a.payoffs.map { names.getValue(it.card) to it },
                )
                if (diff >= 0) entry(a.turn, a.other, diff, note) else entry(a.other, a.turn, -diff, note)
            }
            is PassTurn -> Unit
            is Rename -> names[a.card] = a.name
            is EndMatch -> lines += StatementLine.MatchEnd(a.at)
        }
        t.apply(a)
        if (a is PassTurn) {
            t.left?.let { lines += StatementLine.LeftMatch(names.getValue(it.card), a.at) }
            if (t.ended == null) lines += StatementLine.TurnOf(names.getValue(t.turn), a.at)
            else lines += StatementLine.MatchEnd(a.at)
        }
    }
    return lines.reversed()
}

/** Linhas do Extrato que valem, sem as desfeitas: o número do cabeçalho. */
fun MatchFile.validTransactions(): Int = actions.count { it is Undoable && it.undoneAt == null }

/** Quando a Partida terminou: a hora da última ação que a encerrou, ou null. */
fun MatchFile.endedAt(): Long? = if (state().ended == null) null else actions.lastOrNull()?.at

/**
 * A classificação do fim (#19): quem continua, do maior patrimônio ao menor, com desempate pelo dinheiro;
 * vence o primeiro e quem empatar com ele nos dois. Depois quem faliu, do último a sair ao primeiro.
 */
data class Ranking(val winners: List<Player>, val active: List<Pair<Player, Worth>>, val bankrupt: List<Player>)

fun MatchState.ranking(): Ranking {
    val active = players.map { it to worth(it.card) }
        .sortedWith(compareByDescending<Pair<Player, Worth>> { it.second.total }.thenByDescending { it.second.money })
    val top = active.first().second
    val winners = active.filter { it.second.total == top.total && it.second.money == top.money }.map { it.first }
    return Ranking(winners, active, bankrupt.reversed())
}

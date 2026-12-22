package io.github.welbxr.cardmachine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import io.github.welbxr.cardmachine.rules.Action
import io.github.welbxr.cardmachine.rules.AuctionProblem
import io.github.welbxr.cardmachine.rules.Board
import io.github.welbxr.cardmachine.rules.Build
import io.github.welbxr.cardmachine.rules.BuildProblem
import io.github.welbxr.cardmachine.rules.Buy
import io.github.welbxr.cardmachine.rules.BuyVia
import io.github.welbxr.cardmachine.rules.Deals
import io.github.welbxr.cardmachine.rules.Entry
import io.github.welbxr.cardmachine.rules.Kind
import io.github.welbxr.cardmachine.rules.Limits
import io.github.welbxr.cardmachine.rules.Machine
import io.github.welbxr.cardmachine.rules.MatchState
import io.github.welbxr.cardmachine.rules.Mortgage
import io.github.welbxr.cardmachine.rules.PassTurn
import io.github.welbxr.cardmachine.rules.Property
import io.github.welbxr.cardmachine.rules.Trade
import io.github.welbxr.cardmachine.rules.TradeDraft
import io.github.welbxr.cardmachine.rules.TradeProblem
import io.github.welbxr.cardmachine.rules.acceptProblem
import io.github.welbxr.cardmachine.rules.auctionProblem
import io.github.welbxr.cardmachine.rules.canPayOff
import io.github.welbxr.cardmachine.rules.formatMoney
import io.github.welbxr.cardmachine.rules.trade
import io.github.welbxr.cardmachine.rules.tradeProblem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Uma pergunta de confirmação por cima do painel de Propriedades. */
sealed interface Ask {
    data class Buy(val property: Int) : Ask
    data class Houses(val property: Int, val to: Int) : Ask
    data class Mortgage(val property: Int) : Ask
}

enum class AuctionPhase { RUNNING, SOLD, DONE }

enum class TradePhase { WHO, MOUNT, PASS, OPEN, DONE }

/**
 * A Proposta (#10): o Jogador da vez monta, passa o celular, e só o Cartão de quem recebe abre os termos.
 * editing: o lado cujo dinheiro o teclado pequeno está digitando (true: o Jogador da vez).
 */
data class TradeUi(
    val other: Int?,
    val phase: TradePhase,
    val turnKeys: List<String> = emptyList(),
    val otherKeys: List<String> = emptyList(),
    val editing: Boolean? = null,
    val full: Map<Int, Boolean> = emptyMap(),
    val message: String? = null,
    val accepted: Boolean = false,
    val before: Map<Int, Long> = emptyMap(),
)

/** O Leilão aberto (#11): o cronômetro, os lances contados e, depois de vendido, o Cartão e o valor do vencedor. */
data class AuctionUi(
    val property: Int,
    val endsAt: Long,
    val bids: Int = 0,
    val phase: AuctionPhase = AuctionPhase.RUNNING,
    val winner: Int? = null,
    val keys: List<String> = emptyList(),
    val message: String? = null,
    /** no fim: o Saldo de antes, ou null quando ninguém deu lance */
    val before: Long? = null,
    val price: Long = 0,
)

/**
 * O painel de Propriedades (#7, #9, #11): carta ampliada, compra, casas, hipoteca, aluguel e Leilão.
 * Só o Jogador da vez compra e mexe nas próprias Propriedades; as dos outros só ampliam, com Cobrar aluguel.
 */
class PropertiesModel(private val m: AppModel) {
    /** a carta ampliada */
    var zoom by mutableStateOf<Int?>(null)
        private set
    /** o rascunho de casas da carta ampliada: o − e o + mexem aqui, e a compra é confirmada ao voltar */
    var draftHouses by mutableStateOf(0)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var messageOk by mutableStateOf(false)
        private set
    var buying by mutableStateOf(false)
        private set
    var ask by mutableStateOf<Ask?>(null)
        private set
    var auction by mutableStateOf<AuctionUi?>(null)
        private set
    private var auctionJob: Job? = null

    /** as cartas escolhidas para a Proposta */
    var selected by mutableStateOf(setOf<Int>())
        private set
    var selectionMessage by mutableStateOf<String?>(null)
        private set
    var trade by mutableStateOf<TradeUi?>(null)
        private set
    /** Propostas apresentadas nesta Vez: a Vez é contada pelas passagens de vez da Partida */
    private var attempts = -1 to 0

    private val s: MatchState? get() = m.state

    fun mine(p: Int): Boolean { val st = s ?: return false; return st.ended == null && st.ownerOf(p) == st.turn }

    /** Voltar do Android e toque fora: fecha a camada de cima; o Leilão não fecha assim. */
    fun back(): Boolean {
        when {
            trade != null -> if (trade?.phase == TradePhase.MOUNT || trade?.phase == TradePhase.WHO) trade = null
            auction != null -> if (auction?.phase == AuctionPhase.DONE) closeAuction()
            ask != null -> answer(false)
            zoom != null -> closeZoom()
            buying -> buying = false
            else -> return false
        }
        return true
    }

    /** Depois de um desfazer, nenhuma camada fica aberta sobre o que mudou. */
    fun undone(a: Action) {
        zoom = null; ask = null; message = null
        // desfazer a Proposta aceita devolve a tentativa ao Jogador da vez (#10)
        if (a is Trade && attempts.first == turnKey()) attempts = attempts.first to (attempts.second - 1).coerceAtLeast(0)
    }

    fun reset() {
        zoom = null; ask = null; buying = false; message = null
        auctionJob?.cancel(); auction = null
        trade = null; selected = emptySet(); selectionMessage = null
    }

    // ---------- carta ampliada ----------
    fun open(p: Int) {
        zoom = p
        draftHouses = s?.housesOn(p) ?: 0
        message = null; messageOk = false
    }

    fun closeZoom() {
        val p = zoom ?: return
        val now = s?.housesOn(p) ?: 0
        if (mine(p) && draftHouses != now) { ask = Ask.Houses(p, draftHouses); return }
        zoom = null; message = null
    }

    private fun say(text: String?, ok: Boolean = false) { message = text; messageOk = ok }

    fun houseStep(up: Boolean) {
        val id = zoom ?: return
        val st = s ?: return
        if (!mine(id)) return
        val p = Board[id]
        if (up) {
            when (st.buildProblem(p)) {
                BuildProblem.NOT_WHOLE_GROUP -> return say(m.str(R.string.build_need_group, st.turnPlayer.name))
                BuildProblem.GROUP_MORTGAGED -> return say(m.str(R.string.build_group_mortgaged))
                null -> Unit
            }
        }
        val k = draftHouses
        val last = st.hotelAfter
        draftHouses = when {
            up && k == 5 -> return
            up && k == last -> 5
            !up && k == 5 -> last
            else -> (k + if (up) 1 else -1).coerceIn(0, last)
        }
        m.buzz()
        say(houseChangeText(st, p, draftHouses), ok = true)
    }

    /** "Comprar 2 casas: 1M. Confirme ao voltar." */
    private fun houseChangeText(st: MatchState, p: Property, to: Int): String? {
        val from = st.housesOn(p.id)
        if (to == from) return null
        val amount = st.buildAmount(p, from, to)
        val what = m.housesText(from, to, st.hotelAfter)
        val head = if (to > from) m.str(R.string.houses_buy, what) else m.str(R.string.houses_sell, what)
        val hotel = if (to == 5 && from < 5) m.str(R.string.houses_become_hotel, st.hotelAfter) + " " else ""
        return hotel + m.str(R.string.houses_confirm_on_back, head, formatMoney(amount))
    }

    fun askMortgage() {
        val id = zoom ?: return
        val st = s ?: return
        if (!mine(id)) return
        if (draftHouses != st.housesOn(id)) return
        if (id !in st.mortgaged && st.groupBuilt(Board[id])) return say(m.str(R.string.mortgage_sell_first))
        ask = Ask.Mortgage(id)
    }

    // ---------- aluguel (#7) ----------
    fun chargeRent(dice: Int = 0) {
        val id = zoom ?: return
        val st = s ?: return
        val e = Machine.rent(st, m.entry, Board[id], dice) ?: return say(m.str(R.string.rent_finish_first))
        m.putEntry(e)
        m.feedback(Sounds.Kind.READ)
        zoom = null
        m.closePanel()
    }

    // ---------- compra ----------
    fun openBuying() {
        val st = s ?: return
        if (st.ended != null || st.bankProperties.isEmpty()) return
        buying = true
    }

    fun choose(p: Int) { ask = Ask.Buy(p) }

    fun answer(yes: Boolean) {
        val a = ask ?: return
        val st = s ?: return
        ask = null
        when (a) {
            is Ask.Buy -> if (yes) buy(st, a.property) else notBuy(a.property)
            is Ask.Houses -> if (yes) build(st, a.property, a.to) else { draftHouses = st.housesOn(a.property); zoom = null; message = null }
            is Ask.Mortgage -> if (yes) mortgage(st, a.property)
        }
    }

    /** Escolher outra: volta à lista do Banco */
    fun chooseAnother() { ask = null }

    private fun buy(st: MatchState, id: Int) {
        val p = Board[id]
        val buyer = st.turnPlayer
        if (buyer.balance < p.price || st.ownerOf(id) != null) return
        m.record(Buy(buyer.card, id, p.price, System.currentTimeMillis()))
        m.feedback(Sounds.Kind.OUT)
        buying = false
        m.showUndoBar(m.str(R.string.bought_bar, p.name, buyer.name, formatMoney(p.price)))
    }

    private fun notBuy(id: Int) {
        val st = s ?: return
        if (st.auction) return startAuction(id)
        buying = false
        m.showUndoBar(m.str(R.string.stays_with_bank, Board[id].name), canUndo = false)
    }

    private fun build(st: MatchState, id: Int, to: Int) {
        val p = Board[id]
        val from = st.housesOn(id)
        val amount = st.buildAmount(p, from, to)
        val owner = st.turnPlayer
        if (to > from && owner.balance < amount) return
        m.record(Build(owner.card, id, from, to, amount, System.currentTimeMillis()))
        m.feedback(if (to > from) Sounds.Kind.OUT else Sounds.Kind.IN)
        zoom = null; message = null
        val after = m.state?.player(owner.card)?.balance ?: 0
        m.showUndoBar(m.str(if (to > from) R.string.paid_bar else R.string.received_bar, formatMoney(amount), owner.name, formatMoney(after)))
    }

    private fun mortgage(st: MatchState, id: Int) {
        val p = Board[id]
        val owner = st.turnPlayer
        val on = id !in st.mortgaged
        val amount = if (on) p.mortgage else p.payoff
        if (!on && owner.balance < amount) return
        m.record(Mortgage(owner.card, id, on, amount, System.currentTimeMillis()))
        m.feedback(if (on) Sounds.Kind.IN else Sounds.Kind.OUT)
        message = null
        val after = m.state?.player(owner.card)?.balance ?: 0
        m.showUndoBar(m.str(if (on) R.string.received_bar else R.string.paid_bar, formatMoney(amount), owner.name, formatMoney(after)))
    }

    // ---------- Leilão (#11) ----------
    private fun startAuction(id: Int) {
        buying = false
        auction = AuctionUi(id, System.currentTimeMillis() + Deals.AUCTION_SECONDS * 1000L)
        runClock()
    }

    /** O cronômetro: um bipe por segundo nos últimos 5, e ao zerar o Leilão acaba. */
    private fun runClock() {
        auctionJob?.cancel()
        auctionJob = m.viewModelScope.launch {
            while (true) {
                val a = auction ?: return@launch
                if (a.phase != AuctionPhase.RUNNING) return@launch
                val left = a.endsAt - System.currentTimeMillis()
                if (left <= 0) { finishAuction(); return@launch }
                val secs = ((left + 999) / 1000).toInt()
                if (secs <= 5) m.feedback(Sounds.Kind.KEY)
                delay(left - (secs - 1) * 1000L)
            }
        }
    }

    fun newBid() {
        val a = auction ?: return
        if (a.phase != AuctionPhase.RUNNING) return
        auction = a.copy(bids = a.bids + 1, endsAt = System.currentTimeMillis() + Deals.AUCTION_SECONDS * 1000L, message = null)
        m.feedback(Sounds.Kind.KEY)
        runClock()
    }

    /** Encerrar: o Jogador da vez encerra quando a mesa parar. */
    fun finishAuction() {
        val a = auction ?: return
        auctionJob?.cancel()
        auction = if (a.bids == 0) a.copy(phase = AuctionPhase.DONE, before = null) else a.copy(phase = AuctionPhase.SOLD, message = null)
    }

    /** Voltar: só antes do primeiro lance, e reabre a pergunta de compra. */
    fun auctionBack() {
        val a = auction ?: return
        if (a.bids > 0 || a.phase != AuctionPhase.RUNNING) return
        auctionJob?.cancel()
        auction = null
        buying = true
        ask = Ask.Buy(a.property)
    }

    fun closeAuction() { auctionJob?.cancel(); auction = null }

    /** Uma recusa volta o cronômetro, e quem tinha perdido pode ganhar agora. */
    private fun reopen(text: String) {
        val a = auction ?: return
        auction = a.copy(phase = AuctionPhase.RUNNING, winner = null, keys = emptyList(), message = text,
            endsAt = System.currentTimeMillis() + Deals.AUCTION_SECONDS * 1000L)
        m.feedback(Sounds.Kind.REFUSE)
        runClock()
    }

    private fun problemText(p: AuctionProblem): String = when (p) {
        AuctionProblem.BelowMinimum -> m.str(R.string.auction_below_min, formatMoney(Deals.AUCTION_MIN))
        is AuctionProblem.LeftMatch -> m.str(R.string.refuse_left_match, p.name)
        AuctionProblem.NotInMatch -> m.str(R.string.refuse_not_in_match)
        is AuctionProblem.NoBalance -> m.str(R.string.no_balance, p.name, formatMoney(p.has))
    }

    /** Durante o Leilão vendido, o Cartão é de quem ganhou; na Proposta, abre ou devolve o celular. Devolve se usou o Cartão. */
    fun onCard(card: Int): Boolean {
        if (trade != null) { tradeCard(card); return true }
        val a = auction ?: return false
        val st = s ?: return true
        if (a.phase != AuctionPhase.SOLD) return true
        if (a.winner == null) {
            st.auctionProblem(card, null)?.let { reopen(problemText(it)); return true }
            auction = a.copy(winner = card, message = null)
            m.feedback(Sounds.Kind.READ)
        }
        return true
    }

    fun auctionKey(k: String) {
        val a = auction ?: return
        if (a.phase != AuctionPhase.SOLD || a.winner == null) return
        val keys = when (k) {
            "⌫" -> a.keys.dropLast(1)
            else -> Machine.key(Entry(keys = a.keys), k).first.keys
        }
        auction = a.copy(keys = keys, message = null)
        m.feedback(Sounds.Kind.KEY)
    }

    fun auctionValue(a: AuctionUi = auction!!): Entry = Entry(keys = a.keys)

    fun confirmAuction() {
        val a = auction ?: return
        val st = s ?: return
        val card = a.winner ?: return
        val e = auctionValue(a)
        if (e.pending.isNotEmpty()) { auction = a.copy(message = m.str(R.string.missing_k_or_m)); return }
        st.auctionProblem(card, e.total)?.let { return reopen(problemText(it)) }
        val before = st.player(card)?.balance ?: 0
        m.record(Buy(card, a.property, e.total, System.currentTimeMillis(), BuyVia.AUCTION))
        m.feedback(Sounds.Kind.OUT)
        auction = a.copy(phase = AuctionPhase.DONE, before = before, price = e.total)
        val name = st.player(card)?.name ?: ""
        m.showUndoBar(m.str(R.string.bought_bar, Board[a.property].name, name, formatMoney(e.total)))
    }

    /** O texto do aluguel para a carta de outro Jogador: o valor e o motivo. */
    fun rentReason(st: MatchState, p: Property): String {
        val owner = st.ownerOf(p.id) ?: return ""
        val ownerName = st.anyPlayer(owner)?.name ?: ""
        val k = st.housesOn(p.id)
        return when {
            p.kind == Kind.AIRPORT -> {
                val n = st.propertiesOf(owner).count { it.kind == Kind.AIRPORT }
                m.plural(R.plurals.owner_airports, n, ownerName, n)
            }
            k > 0 -> m.str(R.string.rent_with, m.housesText(0, k, st.hotelAfter))
            st.ownsWholeGroup(p) -> m.str(R.string.rent_whole_group, ownerName)
            else -> m.str(R.string.rent_no_houses)
        }
    }

    // ---------- Proposta (#10) ----------
    private fun turnKey(): Int = m.match?.actions?.count { it is PassTurn } ?: 0

    fun attemptsLeft(): Int = if (attempts.first == turnKey()) Deals.TRADES_PER_TURN - attempts.second else Deals.TRADES_PER_TURN

    /** Escolhe ou desfaz uma carta: a Proposta é entre o Jogador da vez e só mais um, e sem casa nem hotel. */
    fun toggle(id: Int) {
        val st = s ?: return
        if (st.ended != null) return
        selectionMessage = null
        if (id in selected) { selected = selected - id; return }
        if (st.housesOn(id) > 0) { selectionMessage = m.str(R.string.trade_has_houses); m.feedback(Sounds.Kind.REFUSE); return }
        val owner = st.ownerOf(id) ?: return
        val other = selected.mapNotNull { st.ownerOf(it) }.firstOrNull { it != st.turn }
        if (owner != st.turn && other != null && other != owner) {
            selectionMessage = m.str(R.string.trade_only_two, st.turnPlayer.name); m.feedback(Sounds.Kind.REFUSE); return
        }
        selected = selected + id
        m.buzz()
    }

    fun clearSelection() { selected = emptySet(); selectionMessage = null }

    fun mount() {
        val st = s ?: return
        if (st.ended != null) return
        val other = selected.mapNotNull { st.ownerOf(it) }.firstOrNull { it != st.turn }
        trade = TradeUi(other, if (other == null) TradePhase.WHO else TradePhase.MOUNT)
    }

    fun tradeWith(card: Int) { trade = trade?.copy(other = card, phase = TradePhase.MOUNT) }

    fun draft(t: TradeUi = trade!!): TradeDraft {
        val st = s!!
        val other = t.other ?: 0
        return TradeDraft(
            st.turn, other,
            give = selected.filter { st.ownerOf(it) == st.turn }.toSet(),
            take = selected.filter { st.ownerOf(it) == other }.toSet(),
            turnMoney = Entry(keys = t.turnKeys).total,
            otherMoney = Entry(keys = t.otherKeys).total,
            full = t.full,
        )
    }

    fun tradeProblemText(): String? {
        val t = trade ?: return null
        val st = s ?: return null
        if (Entry(keys = t.turnKeys).pending.isNotEmpty() || Entry(keys = t.otherKeys).pending.isNotEmpty()) return m.str(R.string.missing_k_or_m)
        return when (val p = st.tradeProblem(draft(t), attemptsLeft())) {
            null -> null
            TradeProblem.NoProperty -> m.str(R.string.trade_no_property)
            is TradeProblem.TooLittle -> m.str(R.string.trade_too_little, p.name, formatMoney(Limits.MIN_TRANSACTION))
            is TradeProblem.NoBalance -> m.str(R.string.trade_no_balance, p.name, formatMoney(p.has), formatMoney(p.pays))
            is TradeProblem.NoBalanceWithMortgage -> m.str(R.string.trade_no_balance_mortgage, p.name, formatMoney(p.has), formatMoney(p.pays))
            TradeProblem.NoAttemptsLeft -> m.str(R.string.trade_no_attempts)
        }
    }

    fun acceptProblemText(): String? {
        val t = trade ?: return null
        val st = s ?: return null
        // quem recebe só aceita com Saldo para tudo o que sai, hipoteca incluída
        return when (val p = st.acceptProblem(draft(t))) {
            is TradeProblem.NoBalanceWithMortgage -> m.str(R.string.trade_no_balance_mortgage, p.name, formatMoney(p.has), formatMoney(p.pays))
            else -> null
        }
    }

    /** O teclado pequeno: digita o dinheiro de um lado; OK fecha quando o valor está completo. */
    fun editMoney(turnSide: Boolean) { trade = trade?.copy(editing = if (trade?.editing == turnSide) null else turnSide) }

    fun tradeKey(k: String) {
        val t = trade ?: return
        val side = t.editing ?: return
        val keys = if (side) t.turnKeys else t.otherKeys
        if (k == "OK") {
            if (Entry(keys = keys).pending.isEmpty()) trade = t.copy(editing = null)
            return
        }
        val next = if (k == "⌫") keys.dropLast(1) else Machine.key(Entry(keys = keys), k).first.keys
        trade = if (side) t.copy(turnKeys = next) else t.copy(otherKeys = next)
        m.feedback(Sounds.Kind.KEY)
    }

    /** Quem recebe a Propriedade hipotecada decide: quitar ou pagar só os 10%. Sem Saldo para quitar, só os 10%. */
    fun setFull(property: Int, full: Boolean) {
        val t = trade ?: return
        val st = s ?: return
        val d = draft(t)
        val receiver = if (property in d.give) d.other else d.turn
        if (full && !st.canPayOff(d, receiver, Board[property])) return
        trade = t.copy(full = t.full + (property to full))
    }

    fun present() {
        val t = trade ?: return
        if (t.phase != TradePhase.MOUNT || tradeProblemText() != null) return
        val key = turnKey()
        attempts = key to (if (attempts.first == key) attempts.second else 0) + 1
        trade = t.copy(phase = TradePhase.PASS, editing = null, message = null)
    }

    private fun tradeCard(card: Int) {
        val t = trade ?: return
        val st = s ?: return
        when (t.phase) {
            TradePhase.PASS -> if (card == t.other) {
                trade = t.copy(phase = TradePhase.OPEN, message = null); m.feedback(Sounds.Kind.READ)
            } else {
                trade = t.copy(message = m.str(R.string.trade_wrong_card, st.player(t.other ?: 0)?.name ?: "")); m.feedback(Sounds.Kind.REFUSE)
            }
            TradePhase.DONE -> if (card == st.turn) {
                m.feedback(Sounds.Kind.READ); trade = null
            } else {
                trade = t.copy(message = m.str(R.string.trade_wrong_card, st.turnPlayer.name)); m.feedback(Sounds.Kind.REFUSE)
            }
            else -> Unit
        }
    }

    fun accept() {
        val t = trade ?: return
        val st = s ?: return
        if (t.phase != TradePhase.OPEN || acceptProblemText() != null) return
        val d = draft(t)
        val before = mapOf(d.turn to (st.player(d.turn)?.balance ?: 0), d.other to (st.player(d.other)?.balance ?: 0))
        m.record(st.trade(d, System.currentTimeMillis()))
        trade = t.copy(phase = TradePhase.DONE, accepted = true, before = before, message = null)
        // as cartas já mudaram de dono; numa recusa, a escolha fica para uma nova tentativa
        selected = emptySet()
        if (d.turnMoney != d.otherMoney) m.feedback(Sounds.Kind.IN)
        m.showUndoBar(m.str(R.string.trade_accepted_bar))
    }

    fun refuseTrade() {
        val t = trade ?: return
        if (t.phase != TradePhase.OPEN) return
        trade = t.copy(phase = TradePhase.DONE, accepted = false, message = null)
        m.feedback(Sounds.Kind.REFUSE)
    }
}

/** Na Proposta, a tecla sem Cartão vale para quem precisa encostar agora (#20). */
fun PropertiesModel.keyedInTrade(m: AppModel): List<Int> {
    val t = trade ?: return emptyList()
    val st = m.state ?: return emptyList()
    val who = when (t.phase) { TradePhase.PASS -> t.other; TradePhase.DONE -> st.turn; else -> null } ?: return emptyList()
    return listOf(who).filter { it in m.noCard }
}

/** Sem Cartão, o Leilão também aceita a tecla com o nome (#20). */
fun PropertiesModel.keyedInAuction(m: AppModel): List<Int> {
    val a = auction ?: return emptyList()
    val st = m.state ?: return emptyList()
    if (a.phase != AuctionPhase.SOLD || a.winner != null) return emptyList()
    return st.players.map { it.card }.filter { it in m.noCard }
}

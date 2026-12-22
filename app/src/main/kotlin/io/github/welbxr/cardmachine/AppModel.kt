package io.github.welbxr.cardmachine

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.welbxr.cardmachine.rules.Action
import io.github.welbxr.cardmachine.rules.CardRegistry
import io.github.welbxr.cardmachine.rules.EndMatch
import io.github.welbxr.cardmachine.rules.Entry
import io.github.welbxr.cardmachine.rules.Limits
import io.github.welbxr.cardmachine.rules.Machine
import io.github.welbxr.cardmachine.rules.MatchFile
import io.github.welbxr.cardmachine.rules.Missing
import io.github.welbxr.cardmachine.rules.Outcome
import io.github.welbxr.cardmachine.rules.PassTurn
import io.github.welbxr.cardmachine.rules.PlayerSetup
import io.github.welbxr.cardmachine.rules.Refusal
import io.github.welbxr.cardmachine.rules.Rename
import io.github.welbxr.cardmachine.rules.Transfer
import io.github.welbxr.cardmachine.rules.cleanName
import io.github.welbxr.cardmachine.rules.formatMoney
import io.github.welbxr.cardmachine.rules.isRandomUid
import io.github.welbxr.cardmachine.rules.nameProblem
import io.github.welbxr.cardmachine.rules.state
import io.github.welbxr.cardmachine.rules.uidHex
import io.github.welbxr.cardmachine.rules.undo
import io.github.welbxr.cardmachine.rules.undoableIndex
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Panel { STATEMENT, SETTINGS, BALANCES, PROPERTIES }
enum class Sheet { WHICH_CARD, PASS_TURN, RESULT, DRAW }
enum class NfcStatus { ON, OFF, MISSING }

/** Tudo o que a tela mostra, e as ações de cada tecla e de cada Cartão encostado. */
class AppModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    val sounds = Sounds(app)

    var registry by mutableStateOf(store.loadCards())
        private set
    var match by mutableStateOf(store.loadMatch())
        private set
    val state by derivedStateOf { match?.state() }

    var entry by mutableStateOf(Entry())
        private set
    /** o recado invertido do visor, por 2,6 segundos */
    var notice by mutableStateOf<String?>(null)
        private set
    var panel by mutableStateOf<Panel?>(null)
    var sheet by mutableStateOf<Sheet?>(null)
    var nfc by mutableStateOf(NfcStatus.ON)

    /** a barra de Desfazer, por 6 segundos depois de cada Transação (#12) */
    var undoBar by mutableStateOf<String?>(null)
        private set
    /** o Desfazer do Extrato espera o Cartão de quem está na vez */
    var undoWaitsCard by mutableStateOf(false)
    var undoMessage by mutableStateOf<String?>(null)
        private set

    // Cartões (#16, #20)
    var cardsOpen by mutableStateOf(!registry.uids.keys.let { it.size >= Limits.MIN_PLAYERS })
    var cardsMessage by mutableStateOf<String?>(null)
        private set
    /** o chip lido uma vez, esperando a segunda leitura */
    private var firstRead: String? = null
    /** o chip lido duas vezes, esperando a cor */
    var chipToColor by mutableStateOf<String?>(null)
        private set
    /** a cor que espera um chip novo (Trocar chip) */
    var swapFor by mutableStateOf<Int?>(null)
        private set

    /** quem joga sem Cartão até um chip novo entrar (#20) */
    var noCard by mutableStateOf(store.noCard())
        private set

    // Nova Partida (#18)
    var draft by mutableStateOf(listOf<PlayerSetup>())
        private set
    var focusCard by mutableStateOf<Int?>(null)
    /** Partida com Leilão (#11) e Partida rápida (#19) */
    var draftAuction by mutableStateOf(true)
    var draftQuick by mutableStateOf(false)

    var soundCards by mutableStateOf(store.sound(KEY_CARDS))
        private set
    var soundKeys by mutableStateOf(store.sound(KEY_KEYS))
        private set
    var soundMoney by mutableStateOf(store.sound(KEY_MONEY))
        private set

    private var noticeJob: Job? = null
    private var undoJob: Job? = null

    fun str(id: Int, vararg args: Any): String = getApplication<Application>().getString(id, *args)
    fun plural(id: Int, n: Int, vararg args: Any): String = getApplication<Application>().resources.getQuantityString(id, n, *args)

    /** O painel de Propriedades (#7, #9, #10, #11). */
    val props = PropertiesModel(this)

    /** "2 casas", "o hotel", "1 casa e o hotel": o que muda entre from e to (5 é o hotel). */
    fun housesText(from: Int, to: Int, hotelAfter: Int): String {
        val (a, b) = if (from < to) from to to else to to from
        fun steps(k: Int) = if (k == 5) hotelAfter + 1 else k
        val hotel = b == 5
        val houses = steps(b) - steps(a) - (if (hotel) 1 else 0)
        val parts = listOfNotNull(houses.takeIf { it > 0 }?.let { plural(R.plurals.houses, it, it) }, if (hotel) str(R.string.the_hotel) else null)
        return parts.joinToString(" " + str(R.string.and) + " ")
    }
    fun colorName(card: Int): String = getApplication<Application>().resources.getStringArray(R.array.card_colors)[card - 1]

    // ---------- sons ----------
    fun feedback(kind: Sounds.Kind) {
        val on = when (kind) {
            Sounds.Kind.READ, Sounds.Kind.REFUSE -> soundCards
            Sounds.Kind.KEY -> soundKeys
            Sounds.Kind.OUT, Sounds.Kind.IN -> soundMoney
        }
        if (on) sounds.play(kind)
        sounds.vibrate(kind)
    }

    fun setSound(which: String, on: Boolean) {
        store.setSound(which, on)
        when (which) {
            KEY_CARDS -> soundCards = on
            KEY_KEYS -> soundKeys = on
            KEY_MONEY -> soundMoney = on
        }
    }

    fun closePanel() {
        panel = null
        undoWaitsCard = false
        props.reset()
    }

    private fun refuse(text: String) {
        notice = text
        feedback(Sounds.Kind.REFUSE)
        noticeJob?.cancel()
        noticeJob = viewModelScope.launch { delay(2600); notice = null }
    }

    private fun refusalText(r: Refusal): String = when (r) {
        Refusal.MatchEnded -> str(R.string.refuse_match_ended)
        is Refusal.LeftMatch -> str(R.string.refuse_left_match, r.name)
        Refusal.NotInMatch -> str(R.string.refuse_not_in_match)
        Refusal.NotRegistered -> str(R.string.refuse_not_registered)
        Refusal.TwoCardsAlready -> str(R.string.refuse_two_cards)
        is Refusal.TurnOf -> str(R.string.refuse_turn_of, r.name)
    }

    fun missingText(m: Missing): String = when (m) {
        Missing.TapCard -> str(R.string.missing_tap_card)
        is Missing.TapCardOf -> str(R.string.tap_card_of, m.name)
        is Missing.TurnOfMissing -> str(R.string.missing_turn, m.name)
        Missing.ChooseKOrM -> str(R.string.missing_k_or_m)
        Missing.TypeValue -> str(R.string.missing_value)
        Missing.Minimum -> str(R.string.missing_minimum)
    }

    private fun clearNotice() {
        noticeJob?.cancel()
        notice = null
    }

    // ---------- Cartão encostado ----------
    fun onTag(bytes: ByteArray) {
        if (isRandomUid(bytes)) {
            if (cardsOpen) {
                cardsMessage = str(R.string.refuse_random_uid); feedback(Sounds.Kind.REFUSE)
            } else refuse(str(R.string.refuse_random_uid))
            return
        }
        val uid = uidHex(bytes)
        if (cardsOpen) return onChipForCards(uid)
        val card = registry.cardOf(uid) ?: return refuse(str(R.string.refuse_not_registered))
        val m = match
        if (m == null) return onCardForNewMatch(card)
        onCardForMachine(card)
    }

    fun setNoCard(card: Int, on: Boolean) {
        noCard = if (on) noCard + card else noCard - card
        store.setNoCard(noCard)
    }

    /** Os Jogadores sem Cartão cuja tecla vale agora: só onde o Cartão deles poderia ser usado. */
    fun keyedNow(): List<Int> {
        val s = state ?: return emptyList()
        if (sheet != null) return emptyList()
        if (undoWaitsCard) return listOf(s.turn).filter { it in noCard }
        return s.players.map { it.card }.filter { it in noCard && Machine.tapCard(s, entry, it).second is Outcome.Read }
    }

    /** A tecla "Ana (sem Cartão)": faz o papel do Cartão, com as mesmas regras. */
    fun keyedCard(card: Int) = onCardForMachine(card, keyed = true)

    private fun onCardForMachine(card: Int, keyed: Boolean = false) {
        val s = state ?: return
        skipCounting()
        if (sheet == Sheet.RESULT) return
        if (undoWaitsCard) {
            if (card != s.turn) {
                undoMessage = str(R.string.refuse_not_turn_card, s.turnPlayer.name)
                feedback(Sounds.Kind.REFUSE)
                return
            }
            feedback(Sounds.Kind.READ)
            undoWaitsCard = false
            undoMessage = null
            undoLast()
            panel = null
            return
        }
        if (props.onCard(card)) return
        if (panel != null) closePanel()
        val (next, out) = Machine.tapCard(s, entry, card, keyed)
        entry = next
        when (out) {
            is Outcome.Refused -> refuse(refusalText(out.refusal))
            is Outcome.Read -> { clearNotice(); feedback(Sounds.Kind.READ) }
            else -> Unit
        }
    }

    // ---------- teclas ----------
    fun key(k: String) {
        val s = state ?: return
        skipCounting()
        if (s.ended != null) return
        val (next, out) = Machine.key(entry, k)
        when (out) {
            is Outcome.Refused -> refuse(refusalText(out.refusal))
            is Outcome.Changed -> { entry = next; clearNotice(); feedback(Sounds.Kind.KEY) }
            else -> Unit
        }
    }

    fun go() {
        val s = state ?: return
        skipCounting()
        if (!Machine.canGo(s, entry)) return
        entry = Machine.go(s, entry); clearNotice(); feedback(Sounds.Kind.KEY)
    }

    fun clearValue() {
        skipCounting()
        if (entry.keys.isEmpty()) return
        entry = Machine.clearValue(entry); clearNotice(); feedback(Sounds.Kind.KEY)
    }

    fun swap() {
        if (entry.cards.isEmpty()) return
        entry = Machine.swap(entry); clearNotice(); feedback(Sounds.Kind.KEY)
    }

    fun cancelCards() {
        if (entry.cards.isEmpty()) return
        if (entry.cards.size == 2) sheet = Sheet.WHICH_CARD else removeCard(null)
    }

    fun removeCard(payer: Boolean?) {
        entry = Machine.remove(entry, payer); sheet = null; clearNotice(); feedback(Sounds.Kind.KEY)
    }

    fun confirm() {
        val s = state ?: return
        val m = match ?: return
        Machine.missing(s, entry)?.let { return refuse(missingText(it)) }
        val t = Machine.confirm(s, entry, System.currentTimeMillis()) ?: return
        val before = listOfNotNull(t.payer, t.payee).associateWith { s.anyPlayer(it)?.balance ?: 0L }
        val confirmed = entry
        save(m.plus(t))
        entry = Entry()
        clearNotice()
        startCounting(t, confirmed, before)
        showUndoBar(describe(t))
    }

    // ---------- contagem dos Saldos depois de confirmar ----------
    /** O visor segura a Transação confirmada enquanto os Saldos contam de 50K em 50K. */
    data class Counting(val entry: Entry, val shown: Map<Int, Long>)

    /** O valor que voa no visor: de um lugar ("payer", "payee" ou "amount") para outro. */
    data class Flight(val id: Long, val text: String, val from: String, val to: String)

    var flight by mutableStateOf<Flight?>(null)
        private set
    private var flights = 0L

    private fun fly(text: String, from: String, to: String) { flight = Flight(++flights, text, from, to) }

    var counting by mutableStateOf<Counting?>(null)
        private set
    private var countJob: Job? = null

    /** Quem paga desce primeiro e quem recebe sobe depois; com o Banco, só o lado do Jogador conta. */
    private fun startCounting(t: Transfer, confirmed: Entry, before: Map<Int, Long>) {
        countJob?.cancel()
        counting = Counting(confirmed, before)
        countJob = viewModelScope.launch {
            val value = formatMoney(t.amount)
            // com o Banco do outro lado, o valor voa direto para ele; entre dois Jogadores, passa pelo valor do visor
            t.payer?.let {
                fly("-$value", "payer", if (t.payee == null) "payee" else "amount")
                countBy(it, before.getValue(it), -t.amount)
            }
            t.payee?.let {
                if (t.payer != null) delay(PAUSE_BETWEEN_SIDES)
                fly("+$value", if (t.payer == null) "payer" else "amount", "payee")
                countBy(it, before.getValue(it), t.amount)
            }
            delay(HOLD_AFTER_COUNT)
            counting = null
            flight = null
        }
    }

    /**
     * Um degrau de 50K a cada 0,5 s, o primeiro já na saída do valor; com mais de 5 degraus (250K), eles aceleram
     * para a contagem de cada lado não passar de 2 s. Acima de 1,5M os degraus param de acelerar e passam a valer mais,
     * para o som não virar ruído. Os números seguem o áudio que está tocando, com um bipe por degrau.
     */
    private suspend fun countBy(card: Int, from: Long, by: Long) {
        val amount = abs(by)
        val needed = ((amount + COUNT_STEP - 1) / COUNT_STEP).toInt().coerceAtLeast(1)
        val steps = needed.coerceAtMost(MAX_STEPS)
        val pause = if (steps == 1) STEP_PAUSE else minOf(STEP_PAUSE, MAX_COUNT / (steps - 1))
        val sign = if (by < 0) -1 else 1
        fun shownAt(i: Int): Long = when {
            i == steps -> from + by
            needed <= MAX_STEPS -> from + sign * i * COUNT_STEP
            else -> from + sign * ((amount * i / steps + 5_000) / 10_000 * 10_000)
        }
        val sound = soundMoney && sounds.playCount(out = by < 0, steps = steps, pauseMs = pause)
        val started = System.nanoTime()
        var shownStep = 0
        while (shownStep < steps) {
            val wall = (System.nanoTime() - started) / 1_000_000
            // o áudio manda; se ele não andar (falhou ou atrasou demais), o relógio segue com uma folga
            val elapsed = if (sound) maxOf(sounds.countElapsedMs(), wall - AUDIO_SLACK) else wall
            val step = (elapsed / pause + 1).toInt().coerceAtMost(steps)
            if (step != shownStep) {
                shownStep = step
                counting = counting?.let { it.copy(shown = it.shown + (card to shownAt(step))) }
            }
            if (shownStep < steps) delay(FRAME)
        }
    }

    /** Qualquer toque na Máquina durante a contagem a termina na hora, para não travar o jogo. */
    private fun skipCounting() {
        if (counting == null) return
        countJob?.cancel()
        sounds.stopCount()
        counting = null
        flight = null
    }

    fun describe(t: Transfer): String {
        val s = state ?: return ""
        fun name(c: Int) = s.anyPlayer(c)?.name ?: ""
        val v = formatMoney(t.amount)
        val payer = t.payer
        val payee = t.payee
        return when {
            payer != null && payee != null -> str(R.string.paid_to, name(payer), v, name(payee))
            payer != null -> str(R.string.paid_bank, name(payer), v)
            else -> str(R.string.received_bank, name(payee ?: return ""), v)
        }
    }

    // ---------- desfazer (#12) ----------
    /** canUndo falso: a barra só avisa, sem Desfazer (Não comprar sem Leilão) */
    var undoBarCanUndo by mutableStateOf(true)
        private set

    fun showUndoBar(text: String, canUndo: Boolean = true) {
        undoBar = text
        undoBarCanUndo = canUndo
        undoJob?.cancel()
        undoJob = viewModelScope.launch { delay(6000); undoBar = null }
    }

    fun dismissUndoBar() { undoJob?.cancel(); undoBar = null }

    fun undoLast() {
        val m = match ?: return
        skipCounting()
        val i = m.undoableIndex() ?: return
        val a = m.actions[i]
        save(m.undo(System.currentTimeMillis()))
        dismissUndoBar()
        // a Transação e o aluguel reabrem no visor; as ações de Propriedade só voltam como estavam (#12)
        if (a is Transfer) entry = Machine.reopen(a)
        props.undone(a)
        feedback(Sounds.Kind.KEY)
    }

    // ---------- passar a vez ----------
    fun askPass() {
        val s = state ?: return
        if (s.ended != null) { sheet = Sheet.RESULT; return }
        if (!Machine.canPass(s, entry)) return
        sheet = Sheet.PASS_TURN
    }

    fun passTurn() {
        val m = match ?: return
        val s = state ?: return
        if (!Machine.canPass(s, entry)) return
        save(m.plus(PassTurn(System.currentTimeMillis())))
        dismissUndoBar()
        undoWaitsCard = false
        sheet = if (state?.ended != null) Sheet.RESULT else null
        feedback(Sounds.Kind.KEY)
    }

    // ---------- Configurações ----------
    /** Corrige o nome; devolve o problema, ou null quando o nome foi aceito. */
    fun rename(card: Int, name: String): String? {
        val s = state ?: return null
        val m = match ?: return null
        val clean = cleanName(name).trim()
        val others = (s.players + s.bankrupt).filter { it.card != card }.map { it.name }
        when (nameProblem(clean, others)) {
            io.github.welbxr.cardmachine.rules.NameProblem.MISSING -> return str(R.string.name_missing)
            io.github.welbxr.cardmachine.rules.NameProblem.REPEATED -> return str(R.string.name_repeated)
            null -> Unit
        }
        if (s.anyPlayer(card)?.name != clean) save(m.plus(Rename(card, clean, System.currentTimeMillis())))
        return null
    }

    fun endByRanking() {
        val m = match ?: return
        save(m.plus(EndMatch(System.currentTimeMillis())))
        entry = Entry(); dismissUndoBar(); panel = null
        sheet = Sheet.RESULT
    }

    /** Encerrar sem vencedor, ou Nova Partida depois do resultado: apaga a Partida (#19). */
    fun discardMatch() {
        save(null)
        entry = Entry(); dismissUndoBar(); panel = null; sheet = null
        draft = emptyList()
    }

    /** Uma ação de Propriedade confirmada. */
    fun record(a: Action) {
        val m = match ?: return
        save(m.plus(a))
        clearNotice()
    }

    fun putEntry(e: Entry) { entry = e; clearNotice() }

    fun buzz() = sounds.vibrate(Sounds.Kind.KEY)

    private fun save(m: MatchFile?) {
        match = m
        store.saveMatch(m)
    }

    // ---------- Nova Partida (#18) ----------
    private fun onCardForNewMatch(card: Int) {
        if (draft.any { it.card == card }) return
        if (draft.size >= Limits.MAX_PLAYERS) return
        draft = draft + PlayerSetup(card, "")
        focusCard = card
        feedback(Sounds.Kind.READ)
    }

    fun setDraftName(card: Int, name: String) {
        draft = draft.map { if (it.card == card) it.copy(name = cleanName(name)) else it }
    }

    fun moveDraft(card: Int, by: Int) {
        val i = draft.indexOfFirst { it.card == card }
        val j = i + by
        if (i < 0 || j !in draft.indices) return
        draft = draft.toMutableList().also { val x = it[i]; it[i] = it[j]; it[j] = x }
    }

    fun removeDraft(card: Int) { draft = draft.filter { it.card != card } }

    fun startMatch() {
        if (io.github.welbxr.cardmachine.rules.startProblem(draft) != null) return
        save(MatchFile.start(draft, System.currentTimeMillis(), draftAuction, draftQuick))
        // na Partida rápida, o Sorteio mostra as 2 Propriedades de cada um antes de começar
        sheet = if (draftQuick) Sheet.DRAW else null
        draft = emptyList()
        entry = Entry()
        feedback(Sounds.Kind.IN)
    }

    // ---------- Cartões (#16, #20) ----------
    private fun onChipForCards(uid: String) {
        val owner = registry.cardOf(uid)
        if (firstRead != uid) {
            // a primeira leitura só confirma depois da segunda, para recusar chip que muda de número
            if (owner != null && swapFor == null) {
                cardsMessage = str(R.string.cards_already, colorName(owner)); feedback(Sounds.Kind.REFUSE); return
            }
            firstRead = uid
            cardsMessage = str(R.string.cards_tap_again)
            feedback(Sounds.Kind.READ)
            return
        }
        firstRead = null
        if (owner != null && owner != swapFor) {
            cardsMessage = str(R.string.cards_already, colorName(owner)); feedback(Sounds.Kind.REFUSE); return
        }
        feedback(Sounds.Kind.READ)
        val target = swapFor
        if (target != null) assignChip(target, uid) else { chipToColor = uid; cardsMessage = null }
    }

    fun assignChip(card: Int, chip: String? = chipToColor) {
        val uid = chip ?: return
        registry = registry.assign(card, uid)
        store.saveCards(registry)
        setNoCard(card, false)
        chipToColor = null
        swapFor = null
        firstRead = null
        cardsMessage = str(R.string.cards_done, colorName(card))
    }

    fun waitChipFor(card: Int?) {
        swapFor = card
        firstRead = null
        chipToColor = null
        cardsMessage = card?.let { str(R.string.cards_waiting, colorName(it)) }
    }

    fun cancelChip() { chipToColor = null; firstRead = null; cardsMessage = null }

    fun openCards() { panel = null; cardsOpen = true; cardsMessage = null }

    fun closeCards(): Boolean {
        if (registry.uids.size < Limits.MIN_PLAYERS) { cardsMessage = str(R.string.cards_need_two); return false }
        cardsOpen = false; swapFor = null; chipToColor = null; firstRead = null; cardsMessage = null
        return true
    }

    override fun onCleared() { sounds.release() }

    companion object {
        const val KEY_CARDS = "sound_cards"
        const val KEY_KEYS = "sound_keys"
        const val KEY_MONEY = "sound_money"
    }
}

private const val COUNT_STEP = 50_000L
private const val STEP_PAUSE = 500L
private const val MAX_COUNT = 2_000L
/** 1,5M em degraus de 50K: o som mais rápido que ainda soa como contagem */
private const val MAX_STEPS = 30
private const val AUDIO_SLACK = 250L
private const val FRAME = 8L
private const val PAUSE_BETWEEN_SIDES = 150L
private const val HOLD_AFTER_COUNT = 400L

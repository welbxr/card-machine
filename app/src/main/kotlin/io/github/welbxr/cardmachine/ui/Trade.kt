package io.github.welbxr.cardmachine.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.welbxr.cardmachine.AppModel
import io.github.welbxr.cardmachine.R
import io.github.welbxr.cardmachine.TradePhase
import io.github.welbxr.cardmachine.TradeUi
import io.github.welbxr.cardmachine.keyedInTrade
import io.github.welbxr.cardmachine.rules.Board
import io.github.welbxr.cardmachine.rules.Deals
import io.github.welbxr.cardmachine.rules.Entry
import io.github.welbxr.cardmachine.rules.MatchState
import io.github.welbxr.cardmachine.rules.TradeDraft
import io.github.welbxr.cardmachine.rules.canPayOff
import io.github.welbxr.cardmachine.rules.formatMoney
import io.github.welbxr.cardmachine.rules.mortgageCost
import io.github.welbxr.cardmachine.rules.payoffs
import kotlin.math.abs

private val title = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 30.sp, color = C.sheetInk)
private val line = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 21.sp, color = C.sheetInkWeak)
private val strong = line.copy(fontWeight = FontWeight.Bold, color = C.sheetInk)

/** A barra de seleção, presa ao pé do painel: quem entrega e recebe, Limpar e Montar Proposta. */
@Composable
fun SelectionBar(m: AppModel, s: MatchState, modifier: Modifier) {
    val props = m.props
    val msg = props.selectionMessage
    if (props.selected.isEmpty() && msg == null) return
    val mine = props.selected.count { s.ownerOf(it) == s.turn }
    Column(
        modifier.fillMaxWidth().background(Color(0xF217231A), RoundedCornerShape(14.dp)).padding(12.dp),
    ) {
        BasicText(
            msg ?: stringResource(R.string.trade_selection, s.turnPlayer.name, mine, props.selected.size - mine),
            style = line.copy(color = if (msg != null) Color(0xFFFFB4A8) else Color.White, fontWeight = FontWeight.SemiBold),
        )
        if (props.selected.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SheetButton(stringResource(R.string.clear), Modifier.weight(1f), tone = Tone.LIGHT) { props.clearSelection() }
                SheetButton(stringResource(R.string.trade_mount), Modifier.weight(1.4f), tone = Tone.STRONG) { props.mount() }
            }
        }
    }
}

/** A Proposta: uma camada de vidro sobre o painel de Propriedades, com altura fixa e só os termos rolando. */
@Composable
fun TradeLayer(m: AppModel, s: MatchState) {
    val t = m.props.trade ?: return
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = .55f))
                .clickable(remember { MutableInteractionSource() }, null) {},
        )
        Column(
            Modifier.align(Alignment.Center).windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
                .padding(10.dp).fillMaxWidth().widthIn(max = 520.dp).fillMaxHeight(.92f)
                .background(C.sheet, RoundedCornerShape(16.dp))
                .clickable(remember { MutableInteractionSource() }, null) {}
                .padding(16.dp),
        ) {
            when (t.phase) {
                TradePhase.WHO -> Who(m, s)
                TradePhase.MOUNT -> Mount(m, s, t)
                TradePhase.PASS, TradePhase.OPEN -> Pass(m, s, t)
                TradePhase.DONE -> Done(m, s, t)
            }
        }
    }
}

@Composable
private fun ColumnScope.Who(m: AppModel, s: MatchState) {
    BasicText(stringResource(R.string.trade_title), style = title)
    BasicText(stringResource(R.string.trade_who), Modifier.padding(top = 6.dp, bottom = 8.dp), style = line)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        s.players.filter { it.card != s.turn }.forEach { p ->
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp).height(58.dp).background(C.sheetButton, RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) { m.props.tradeWith(p.card) }.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CardTag(p.card, w = 30.dp, h = 21.dp)
                BasicText(p.name, Modifier.padding(start = 12.dp), style = strong.copy(fontSize = 19.sp))
            }
        }
    }
    SheetButton(stringResource(R.string.back)) { m.props.back() }
}

@Composable
private fun BalanceOf(s: MatchState, card: Int) {
    val p = s.player(card) ?: return
    Column(horizontalAlignment = Alignment.End) {
        BasicText(stringResource(R.string.balance_of, p.name), style = line.copy(fontSize = 12.sp))
        LcdChip(formatMoney(p.balance), p.balance < 0, 22f)
    }
}

@Composable
private fun ColumnScope.Mount(m: AppModel, s: MatchState, t: TradeUi) {
    val props = m.props
    val other = t.other ?: return
    val d = props.draft(t)
    Row(verticalAlignment = Alignment.CenterVertically) {
        BasicText(stringResource(R.string.trade_title), Modifier.weight(1f), style = title)
        BalanceOf(s, s.turn)
    }
    BasicText(
        stringResource(R.string.trade_from_to, s.turnPlayer.name, s.player(other)?.name ?: "", Deals.TRADES_PER_TURN - props.attemptsLeft() + 1, Deals.TRADES_PER_TURN),
        Modifier.padding(top = 4.dp, bottom = 8.dp), style = line,
    )
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        Terms(m, s, t, d, d.turn, editable = true, decider = d.turn)
        Terms(m, s, t, d, d.other, editable = true, decider = d.turn)
        Summary(s, d)
    }
    t.editing?.let { MoneyKeys(m) }
    props.tradeProblemText()?.let { BasicText(it, Modifier.padding(top = 6.dp), style = line.copy(color = C.danger)) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SheetButton(stringResource(R.string.back), Modifier.weight(1f)) { props.back() }
        SheetButton(stringResource(R.string.trade_present), Modifier.weight(1f), tone = Tone.STRONG, enabled = props.tradeProblemText() == null) { props.present() }
    }
}

/**
 * Os termos de um lado: as Propriedades e o dinheiro que card entrega.
 * decider: quem decide agora a hipoteca do que recebe; o outro lado mostra o que está previsto.
 */
@Composable
private fun Terms(m: AppModel, s: MatchState, t: TradeUi, d: TradeDraft, card: Int, editable: Boolean, decider: Int) {
    val props = m.props
    val name = s.player(card)?.name ?: ""
    val turnSide = card == d.turn
    val ids = (if (turnSide) d.give else d.take).sorted()
    val keys = if (turnSide) t.turnKeys else t.otherKeys
    val money = Entry(keys = keys)
    val receiver = if (turnSide) d.other else d.turn
    Column(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).background(Color.White.copy(alpha = .7f), RoundedCornerShape(12.dp))
            .then(if (t.editing == turnSide) Modifier.border(2.dp, C.choice, RoundedCornerShape(12.dp)) else Modifier).padding(12.dp),
    ) {
        BasicText(stringResource(R.string.trade_gives, name), style = strong.copy(fontSize = 18.sp))
        if (ids.isEmpty() && money.keys.isEmpty()) BasicText(stringResource(R.string.trade_nothing), Modifier.padding(top = 4.dp), style = line)
        ids.forEach { id ->
            val p = Board[id]
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(14.dp).background(if (p.group != null) C.group(p.group) else C.sheetInk.copy(alpha = .35f), RoundedCornerShape(3.dp)))
                BasicText(p.name, Modifier.padding(start = 8.dp).weight(1f), style = strong)
            }
            if (id in s.mortgaged) MortgageChoice(m, s, t, d, id, receiver, decides = receiver == decider)
        }
        if (money.keys.isNotEmpty()) {
            val shown = listOfNotNull(money.total.takeIf { it > 0 }?.let(::formatMoney), money.pending.takeIf { it.isNotEmpty() }).joinToString(" + ")
            BasicText("$ $shown", Modifier.padding(top = 6.dp), style = strong)
        }
        if (editable) {
            BasicText(
                stringResource(if (money.keys.isEmpty()) R.string.trade_add_money else R.string.trade_change_money),
                Modifier.padding(top = 8.dp).background(C.sheetButton, RoundedCornerShape(8.dp)).clickable(role = Role.Button) { props.editMoney(turnSide) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                style = strong,
            )
        }
    }
}

/** Hipotecada: quem recebe decide quitar ou pagar só os 10%; antes de abrir, o outro lado vê o previsto. */
@Composable
private fun MortgageChoice(m: AppModel, s: MatchState, t: TradeUi, d: TradeDraft, id: Int, receiver: Int, decides: Boolean) {
    val p = Board[id]
    val full = t.full[id] == true
    val name = s.player(receiver)?.name ?: ""
    BasicText(stringResource(R.string.trade_mortgaged), Modifier.padding(start = 22.dp), style = line.copy(color = C.stamp, fontWeight = FontWeight.Bold))
    if (!decides) {
        BasicText(
            if (t.phase == TradePhase.MOUNT || t.phase == TradePhase.PASS) stringResource(R.string.trade_decides_later, name, formatMoney(p.interest))
            else stringResource(if (full) R.string.trade_will_pay_off else R.string.trade_will_pay_interest, name, formatMoney(mortgageCost(p, full))),
            Modifier.padding(start = 22.dp), style = line.copy(fontSize = 13.sp),
        )
        return
    }
    BasicText(stringResource(R.string.trade_decides, name), Modifier.padding(start = 22.dp, top = 2.dp), style = line.copy(fontSize = 13.sp))
    val canFull = s.canPayOff(d, receiver, p)
    Row(Modifier.padding(start = 22.dp, top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Choice(stringResource(R.string.trade_pay_off, formatMoney(p.payoff)), full, canFull || full) { m.props.setFull(id, true) }
        Choice(stringResource(R.string.trade_only_interest, formatMoney(p.interest)), !full, true) { m.props.setFull(id, false) }
    }
}

@Composable
private fun Choice(text: String, on: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.background(if (on) C.sheetInk else Color.White, RoundedCornerShape(8.dp)).border(1.5.dp, C.sheetInk.copy(alpha = .2f), RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick).padding(horizontal = 10.dp, vertical = 8.dp),
    ) { BasicText(text, style = line.copy(fontSize = 13.sp, color = if (on) Color.White else if (enabled) C.sheetInk else C.sheetInk.copy(alpha = .35f), fontWeight = FontWeight.SemiBold)) }
}

/** A diferença e o que cada um paga ao Banco pela hipoteca. */
@Composable
private fun Summary(s: MatchState, d: TradeDraft) {
    val diff = d.turnMoney - d.otherMoney
    val text = when {
        d.turnMoney == 0L && d.otherMoney == 0L -> stringResource(R.string.trade_no_money)
        diff == 0L -> stringResource(R.string.trade_cancels_out)
        else -> {
            val payer = if (diff > 0) d.turn else d.other
            val payee = if (diff > 0) d.other else d.turn
            stringResource(R.string.trade_difference, s.player(payer)?.name ?: "", formatMoney(abs(diff)), s.player(payee)?.name ?: "")
        }
    }
    BasicText(text, style = line.copy(color = C.sheetInk))
    listOf(d.turn, d.other).forEach { card ->
        val cost = s.payoffs(d).filter { it.card == card }.sumOf { it.amount }
        if (cost > 0) BasicText(stringResource(R.string.trade_mortgage_cost, s.player(card)?.name ?: "", formatMoney(cost)), Modifier.padding(top = 4.dp), style = line.copy(color = C.sheetInk))
    }
}

@Composable
private fun MoneyKeys(m: AppModel) {
    listOf(listOf("1", "2", "3", "4", "5"), listOf("6", "7", "8", "9", "0"), listOf(".", "⌫", "K", "M", "OK")).forEach { row ->
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            row.forEach { k ->
                val ok = k == "OK"
                Box(
                    Modifier.weight(1f).height(46.dp).background(if (ok) C.sheetInk else C.key, RoundedCornerShape(9.dp))
                        .border(1.dp, C.keyShadow, RoundedCornerShape(9.dp)).clickable(role = Role.Button) { m.props.tradeKey(k) },
                    contentAlignment = Alignment.Center,
                ) { BasicText(k, style = strong.copy(fontSize = 19.sp, color = if (ok) Color.White else C.keyInk)) }
            }
        }
    }
}

/** Passar o celular: os termos trancados até o Cartão de quem recebe encostar; depois, Recusar ou Aceitar. */
@Composable
private fun ColumnScope.Pass(m: AppModel, s: MatchState, t: TradeUi) {
    val props = m.props
    val other = t.other ?: return
    val d = props.draft(t)
    val open = t.phase == TradePhase.OPEN
    val name = s.player(other)?.name ?: ""
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        BasicText(stringResource(if (open) R.string.trade_from else R.string.trade_pass_to, s.turnPlayer.name), style = line)
        BasicText(name, style = title.copy(fontSize = 32.sp))
        CardTag(other, Modifier.padding(top = 6.dp), w = 96.dp, h = 60.dp)
        if (open) Box(Modifier.padding(top = 8.dp)) { BalanceOf(s, other) }
    }
    Box(Modifier.weight(1f).fillMaxWidth().padding(top = 10.dp)) {
        Column(Modifier.fillMaxSize().then(if (open) Modifier else Modifier.blur(18.dp)).verticalScroll(rememberScrollState(), enabled = open)) {
            Terms(m, s, t, d, d.other, editable = false, decider = if (open) d.other else -1)
            Terms(m, s, t, d, d.turn, editable = false, decider = if (open) d.other else -1)
            Summary(s, d)
        }
        if (!open) {
            Column(Modifier.align(Alignment.Center).background(C.sheetInk, RoundedCornerShape(14.dp)).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                KeyIcon(Icon.PADLOCK, Modifier.size(44.dp), color = Color.White)
                BasicText(stringResource(R.string.trade_tap_to_open, name), Modifier.padding(top = 8.dp), style = line.copy(color = Color.White, textAlign = TextAlign.Center))
            }
        }
    }
    val warn = t.message ?: if (open) props.acceptProblemText() else null
    warn?.let { BasicText(it, Modifier.padding(top = 6.dp), style = line.copy(color = C.danger)) }
    if (open) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SheetButton(stringResource(R.string.refuse), Modifier.weight(1f), tone = Tone.DANGER) { props.refuseTrade() }
            SheetButton(stringResource(R.string.accept), Modifier.weight(1f), tone = Tone.STRONG, enabled = props.acceptProblemText() == null) { props.accept() }
        }
    } else {
        props.keyedInTrade(m).forEach { SheetButton(stringResource(R.string.keyed_button, name)) { m.keyedCard(it) } }
    }
}

/** O resultado, os Saldos antes e depois, e o pedido do Cartão de quem está na vez para continuar. */
@Composable
private fun ColumnScope.Done(m: AppModel, s: MatchState, t: TradeUi) {
    val props = m.props
    val turnName = s.turnPlayer.name
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        BasicText(stringResource(if (t.accepted) R.string.trade_accepted else R.string.trade_refused), style = title)
        if (t.accepted) {
            t.before.forEach { (card, before) ->
                val p = s.player(card) ?: return@forEach
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CardTag(card, w = 26.dp, h = 18.dp)
                    BasicText(p.name, Modifier.padding(start = 8.dp).weight(1f), style = strong)
                    BasicText(stringResource(R.string.balance_change, formatMoney(before), formatMoney(p.balance)), style = strong)
                }
            }
        } else {
            val left = props.attemptsLeft()
            BasicText(
                if (left > 0) pluralStringResource(R.plurals.trades_left, left, left) else stringResource(R.string.trade_none_left),
                Modifier.padding(top = 6.dp), style = line,
            )
        }
        Spacer(Modifier.height(18.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            BasicText(stringResource(R.string.trade_give_back), style = line)
            BasicText(turnName, style = title.copy(fontSize = 30.sp))
            CardTag(s.turn, Modifier.padding(top = 6.dp), w = 96.dp, h = 60.dp)
            BasicText(stringResource(R.string.trade_tap_to_go_on, turnName), Modifier.padding(top = 8.dp), style = line.copy(textAlign = TextAlign.Center))
        }
    }
    t.message?.let { BasicText(it, Modifier.padding(top = 6.dp), style = line.copy(color = C.danger)) }
    props.keyedInTrade(m).forEach { SheetButton(stringResource(R.string.keyed_button, turnName)) { m.keyedCard(it) } }
}

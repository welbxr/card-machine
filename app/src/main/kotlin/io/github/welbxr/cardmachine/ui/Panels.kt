package io.github.welbxr.cardmachine.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.welbxr.cardmachine.AppModel
import io.github.welbxr.cardmachine.R
import io.github.welbxr.cardmachine.rules.StatementLine
import io.github.welbxr.cardmachine.rules.Note
import io.github.welbxr.cardmachine.rules.BuyVia
import io.github.welbxr.cardmachine.rules.formatMoney
import io.github.welbxr.cardmachine.rules.statement
import io.github.welbxr.cardmachine.rules.validTransactions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun clock(at: Long): String = SimpleDateFormat("HH:mm", Locale.ROOT).format(Date(at))

private val receipt = TextStyle(fontFamily = F.courier, fontSize = 19.sp, lineHeight = 25.sp, color = C.paperInk)
private val receiptSmall = receipt.copy(fontSize = 15.sp, lineHeight = 19.sp, color = C.paperInkWeak)

/** O Extrato como recibo de papel térmico (#14): a mais recente primeiro, e só a lista rola. */
@Composable
fun StatementPanel(m: AppModel, modifier: Modifier = Modifier) {
    val match = m.match ?: return
    val lines = remember(match) { match.statement() }
    val opened = remember { System.currentTimeMillis() }
    Column(
        modifier.fillMaxWidth().fillMaxHeight(.86f)
            .swipe { (it == Swipe.DOWN).also { down -> if (down) m.closePanel() } }
            .closeOnOverscroll(down = true) { m.closePanel() },
    ) {
        // a borda de cima picotada, em dentes de 16 × 8
        Canvas(Modifier.fillMaxWidth().height(8.dp)) {
            val tooth = 16.dp.toPx()
            val p = Path().apply {
                moveTo(0f, size.height)
                var x = 0f
                while (x < size.width) { lineTo(x + tooth / 2, 0f); lineTo(x + tooth, size.height); x += tooth }
                close()
            }
            drawPath(p, C.paperEdge)
        }
        Column(Modifier.fillMaxSize().background(C.paper).windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 18.dp)) {
            BasicText(stringResource(R.string.statement_title), Modifier.fillMaxWidth().padding(top = 10.dp), style = receipt.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = 6.sp, textAlign = TextAlign.Center))
            val n = match.validTransactions()
            BasicText(
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ROOT).format(Date(opened)) + " · " +
                    pluralStringResource(R.plurals.statement_count, n, n),
                Modifier.fillMaxWidth().padding(top = 4.dp), style = receiptSmall.copy(textAlign = TextAlign.Center),
            )
            Dashed()
            LazyColumn(Modifier.weight(1f)) {
                if (lines.isEmpty()) item { BasicText(stringResource(R.string.statement_empty), Modifier.fillMaxWidth().padding(vertical = 28.dp), style = receipt.copy(textAlign = TextAlign.Center)) }
                items(lines) { line -> StatementRow(m, line) }
                item { BasicText(stringResource(R.string.statement_footer), Modifier.fillMaxWidth().padding(vertical = 16.dp), style = receiptSmall.copy(textAlign = TextAlign.Center)) }
            }
            PaperButton(stringResource(R.string.close), Modifier.padding(bottom = 12.dp)) { m.closePanel() }
        }
    }
}

@Composable
private fun Dashed() {
    Canvas(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(1.dp)) {
        drawLine(C.paperInkWeak, Offset(0f, 0f), Offset(size.width, 0f), 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    }
}

@Composable
private fun PaperButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.fillMaxWidth().height(52.dp).background(C.paperButtonShadow, RoundedCornerShape(6.dp)).padding(bottom = 3.dp)
            .background(C.paperButton, RoundedCornerShape(6.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { BasicText(text.uppercase(), style = receipt.copy(fontWeight = FontWeight.Bold)) }
}

@Composable
private fun StatementRow(m: AppModel, line: StatementLine) {
    val bank = stringResource(R.string.statement_bank)
    when (line) {
        is StatementLine.Entry -> Column {
            val undone = line.undoneAt != null
            val (note, parts) = noteText(m, line.note)
            val trade = line.note is Note.Traded
            Row(Modifier.fillMaxWidth().alpha(if (undone) .5f else 1f).padding(vertical = 4.dp)) {
                Column(Modifier.width(64.dp)) {
                    BasicText("%03d".format(line.number), style = receiptSmall)
                    BasicText(clock(line.at), style = receiptSmall)
                }
                val deco = if (undone) TextDecoration.LineThrough else null
                Column(Modifier.weight(1f)) {
                    BasicText((line.payerName ?: bank).uppercase(), style = receipt.copy(textDecoration = deco))
                    BasicText(stringResource(if (trade) R.string.statement_with else R.string.statement_to, (line.payeeName ?: bank).uppercase()), style = receiptSmall.copy(textDecoration = deco))
                    note?.let { BasicText(it.uppercase(), style = receiptSmall.copy(fontWeight = FontWeight.Bold, color = C.paperInk, textDecoration = deco)) }
                    parts.forEach { BasicText(it.uppercase(), style = receiptSmall.copy(textDecoration = deco)) }
                    if (line.keyed) BasicText(stringResource(R.string.statement_keyed), style = receiptSmall)
                }
                if (line.amount > 0) BasicText(formatMoney(line.amount), style = receipt.copy(fontWeight = FontWeight.Bold, fontSize = 24.sp, textDecoration = deco))
            }
            if (undone) BasicText(stringResource(R.string.statement_undone, clock(line.undoneAt!!)), Modifier.padding(start = 64.dp, bottom = 4.dp), style = receiptSmall)
            if (line.undoable) {
                val s = m.state
                if (m.undoWaitsCard && s != null) {
                    BasicText(m.undoMessage ?: stringResource(R.string.undo_tap_card, s.turnPlayer.name), Modifier.padding(start = 64.dp, top = 4.dp), style = receiptSmall.copy(color = if (m.undoMessage != null) C.danger else C.paperInk))
                    if (s.turn in m.noCard) {
                        PaperButton(stringResource(R.string.keyed_button, s.turnPlayer.name), Modifier.padding(start = 64.dp, top = 6.dp)) { m.keyedCard(s.turn) }
                    }
                    PaperButton(stringResource(R.string.back), Modifier.padding(start = 64.dp, top = 6.dp, bottom = 6.dp)) { m.undoWaitsCard = false }
                } else {
                    PaperButton(stringResource(R.string.undo), Modifier.padding(start = 64.dp, top = 4.dp, bottom = 6.dp)) { m.undoWaitsCard = true }
                }
            }
            Dashed()
        }
        is StatementLine.TurnOf -> Center(stringResource(R.string.statement_turn, line.name.uppercase(), clock(line.at)))
        is StatementLine.LeftMatch -> Center(stringResource(R.string.statement_left, line.name.uppercase()), bold = true)
        is StatementLine.MatchEnd -> Center(stringResource(R.string.statement_end, clock(line.at)))
    }
}

/** O motivo de uma linha do Extrato e, numa Proposta, o que cada um entregou. */
@Composable
private fun noteText(m: AppModel, note: Note?): Pair<String?, List<String>> = when (note) {
    null -> null to emptyList()
    is Note.Rent -> (if (note.dice != null) stringResource(R.string.note_rent_dice, note.property.name, note.dice!!) else stringResource(R.string.note_rent, note.property.name)) to emptyList()
    is Note.Bought -> stringResource(
        when (note.via) { BuyVia.BANK -> R.string.note_buy; BuyVia.AUCTION -> R.string.note_auction; BuyVia.DRAW -> R.string.note_draw },
        note.property.name,
    ) to emptyList()
    is Note.Houses -> {
        val what = m.housesText(note.from, note.to, note.hotelAfter).replace(stringResource(R.string.the_hotel), stringResource(R.string.hotel).lowercase())
        (if (note.to > note.from) stringResource(R.string.note_houses, what.replaceFirstChar { it.uppercase() }, note.property.name)
        else stringResource(R.string.note_houses_sell, what, note.property.name)) to emptyList()
    }
    is Note.Mortgaged -> stringResource(if (note.on) R.string.note_mortgage else R.string.note_payoff, note.property.name) to emptyList()
    is Note.Traded -> {
        fun side(props: List<io.github.welbxr.cardmachine.rules.Property>, money: Long) =
            (props.map { it.name } + listOfNotNull(money.takeIf { it > 0 }?.let(::formatMoney))).joinToString(" + ")
        val gave = listOf(note.turnName to side(note.give, note.turnMoney), note.otherName to side(note.take, note.otherMoney))
            .filter { it.second.isNotEmpty() }
            .map { (who, what) -> stringResource(R.string.part_gave, who, what) }
        val pays = note.payoffs.map { (who, p) ->
            stringResource(if (p.full) R.string.part_payoff_full else R.string.part_payoff_interest, who, io.github.welbxr.cardmachine.rules.Board[p.property].name, formatMoney(p.amount))
        }
        stringResource(R.string.note_trade) to gave + pays
    }
}

@Composable
private fun Center(text: String, bold: Boolean = false) {
    BasicText(text, Modifier.fillMaxWidth().padding(vertical = 8.dp), style = receiptSmall.copy(textAlign = TextAlign.Center, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = if (bold) C.paperInk else C.paperInkWeak))
}

/** Os blocos cinza do mesmo plástico da Máquina, usados nos Saldos e nas Configurações. */
@Composable
fun GreyCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier.fillMaxWidth().padding(bottom = 10.dp)
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(C.bodyLight, C.body, C.bodyDark)), shape)
            .border(1.dp, Color.White.copy(alpha = .3f), shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) { content() }
}

private val greyTitle = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = C.bodyInk)
private val greyText = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Medium, fontSize = 19.sp, color = C.bodyInk)
private val groupTitle = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp, color = Color(0xFF3B4146))

/** Saldos: vidro vindo da esquerda, um cartão cinza por Jogador; quem faliu fica no fim. */
@Composable
fun BalancesPanel(m: AppModel, modifier: Modifier = Modifier) {
    val s = m.state ?: return
    Column(
        modifier.fillMaxHeight().fillMaxWidth(.88f).widthIn(max = 400.dp)
            .background(Color.White.copy(alpha = .24f))
            .swipe { (it == Swipe.LEFT).also { left -> if (left) m.closePanel() } }
            .windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
            .padding(14.dp).verticalScroll(rememberScrollState()),
    ) {
        GreyCard { BasicText(stringResource(R.string.balances_title), style = greyTitle) }
        s.players.forEach { p ->
            GreyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CardTag(p.card)
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        BasicText(p.name, style = greyText.copy(fontWeight = FontWeight.Bold))
                        if (p.card == s.turn) BasicText(stringResource(R.string.badge_turn), Modifier.padding(top = 2.dp).background(C.choice, RoundedCornerShape(5.dp)).padding(horizontal = 6.dp, vertical = 1.dp), style = greyText.copy(fontSize = 13.sp, color = Color.White))
                    }
                    LcdChip(formatMoney(p.balance), negative = p.balance < 0)
                }
            }
        }
        s.bankrupt.forEach { p ->
            GreyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CardTag(p.card, faded = true)
                    BasicText(p.name, Modifier.padding(start = 10.dp).weight(1f), style = greyText.copy(textDecoration = TextDecoration.LineThrough))
                    BasicText(stringResource(R.string.left_match), style = greyText.copy(fontSize = 15.sp))
                }
            }
        }
    }
}

/** Configurações: vidro que desce do topo, com Sons, Jogadores, Cartões e Partida. */
@Composable
fun SettingsPanel(m: AppModel, modifier: Modifier = Modifier) {
    val s = m.state ?: return
    var confirming by remember { mutableStateOf<Boolean?>(null) } // true: com apuração; false: sem vencedor
    Column(
        modifier.fillMaxWidth().background(Color.White.copy(alpha = .22f), RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
            .swipe { (it == Swipe.UP).also { up -> if (up) m.closePanel() } }
            .closeOnOverscroll(down = false) { m.closePanel() }
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 18.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        GreyCard {
            BasicText(stringResource(R.string.settings_title), style = greyTitle)
        }
        GreyCard {
            Column {
                BasicText(stringResource(R.string.sounds).uppercase(), style = groupTitle)
                SwitchRow(stringResource(R.string.sound_cards), m.soundCards) { m.setSound(AppModel.KEY_CARDS, it) }
                SwitchRow(stringResource(R.string.sound_keys), m.soundKeys) { m.setSound(AppModel.KEY_KEYS, it) }
                SwitchRow(stringResource(R.string.sound_money), m.soundMoney) { m.setSound(AppModel.KEY_MONEY, it) }
                BasicText(stringResource(R.string.sound_note), Modifier.padding(top = 8.dp), style = greyText.copy(fontSize = 15.sp, color = Color(0xFF3B4146)))
            }
        }
        GreyCard {
            Column {
                BasicText(stringResource(R.string.players).uppercase(), style = groupTitle)
                (s.players + s.bankrupt).forEach { p -> NameRow(m, p.card, p.name) }
                BasicText(stringResource(R.string.players_note), Modifier.padding(top = 8.dp), style = greyText.copy(fontSize = 15.sp, color = Color(0xFF3B4146)))
            }
        }
        GreyCard {
            Column {
                BasicText(stringResource(R.string.cards).uppercase(), style = groupTitle)
                BasicText(stringResource(R.string.cards_note), Modifier.padding(top = 6.dp), style = greyText.copy(fontSize = 15.sp, color = Color(0xFF3B4146)))
                SheetButton(stringResource(R.string.cards_open), tone = Tone.LIGHT) { m.openCards() }
            }
        }
        GreyCard {
            Column {
                BasicText(stringResource(R.string.match).uppercase(), style = groupTitle)
                when {
                    s.ended != null -> SheetButton(stringResource(R.string.key_result), tone = Tone.LIGHT) { m.panel = null; m.sheet = io.github.welbxr.cardmachine.Sheet.RESULT }
                    confirming != null -> {
                        val ranking = confirming == true
                        BasicText(
                            stringResource(if (ranking) R.string.end_ranking_warning else R.string.end_discard_warning),
                            Modifier.padding(top = 8.dp), style = greyText.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF5B1209)),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SheetButton(stringResource(R.string.back), tone = Tone.LIGHT, modifier = Modifier.weight(1f)) { confirming = null }
                            SheetButton(stringResource(R.string.end), tone = if (ranking) Tone.STRONG else Tone.DANGER, modifier = Modifier.weight(1f)) {
                                confirming = null
                                if (ranking) m.endByRanking() else m.discardMatch()
                            }
                        }
                    }
                    else -> {
                        SheetButton(stringResource(R.string.end_ranking), tone = Tone.LIGHT) { confirming = true }
                        Box(Modifier.fillMaxWidth().padding(top = 8.dp).height(54.dp).background(Color(0xFFF3DCD8), RoundedCornerShape(10.dp)).clickable { confirming = false }, contentAlignment = Alignment.Center) {
                            BasicText(stringResource(R.string.end_discard), style = greyText.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF8F1D12)))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicText(label, Modifier.weight(1f), style = greyText)
        Rocker(on, onChange, label)
    }
}

@Composable
private fun NameRow(m: AppModel, card: Int, name: String) {
    var text by remember(name) { mutableStateOf(name) }
    var problem by remember { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    fun commit() {
        if (text == name) return
        problem = m.rename(card, text)
        if (problem != null) text = name
    }
    Column(Modifier.padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardTag(card)
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                text, { text = it.take(14) },
                Modifier.weight(1f).background(Color(0xFFF2EEE6), RoundedCornerShape(10.dp)).border(2.dp, C.switchFrame, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .onFocusChanged { if (!it.isFocused) commit() },
                textStyle = greyText.copy(fontWeight = FontWeight.SemiBold),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { commit(); focus.clearFocus() }),
            )
        }
        problem?.let { BasicText(it, Modifier.padding(start = 46.dp, top = 4.dp), style = greyText.copy(fontSize = 15.sp, color = Color(0xFF8F1D12))) }
    }
}

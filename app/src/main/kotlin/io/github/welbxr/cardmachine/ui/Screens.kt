package io.github.welbxr.cardmachine.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.welbxr.cardmachine.AppModel
import io.github.welbxr.cardmachine.Panel
import io.github.welbxr.cardmachine.R
import io.github.welbxr.cardmachine.Sheet
import io.github.welbxr.cardmachine.rules.EndKind
import io.github.welbxr.cardmachine.rules.NameProblem
import io.github.welbxr.cardmachine.rules.StartProblem
import io.github.welbxr.cardmachine.rules.endedAt
import io.github.welbxr.cardmachine.rules.formatMoney
import io.github.welbxr.cardmachine.rules.nameProblem
import io.github.welbxr.cardmachine.rules.ranking
import io.github.welbxr.cardmachine.rules.startProblem
import io.github.welbxr.cardmachine.rules.validTransactions

@Composable
fun App(m: AppModel) {
    val view = LocalView.current
    val playing = m.match != null && m.state?.ended == null
    // a tela fica acesa durante a Partida (#16)
    SideEffect { view.keepScreenOn = playing }
    when {
        m.cardsOpen -> CardsScreen(m)
        m.match == null -> NewMatchScreen(m)
        else -> MachineRoot(m)
    }
}

/** A Máquina com os quatro gestos de painel e as folhas por cima. */
@Composable
private fun MachineRoot(m: AppModel) {
    val covered = m.panel != null || m.sheet != null
    BackHandler(enabled = covered) {
        if (m.props.back()) Unit else if (m.panel != null) m.closePanel() else if (m.sheet != Sheet.DRAW) m.sheet = null
    }
    val spots = remember { mutableMapOf<String, Offset>() }
    CompositionLocalProvider(LocalSpots provides spots) { MachineBox(m, covered) }
}

@Composable
private fun MachineBox(m: AppModel, covered: Boolean) {
    Box(Modifier.fillMaxSize().background(C.body)) {
        MachineScreen(
            m,
            Modifier
                .then(if (covered) Modifier.blur(if (m.sheet == Sheet.RESULT) 9.dp else 4.dp) else Modifier)
                // um arrasto na Máquina abre o painel da direção dele; um arrasto que começa numa tecla não a aperta
                .swipe(beforeChildren = true) { dir ->
                    if (m.panel != null || m.sheet != null) return@swipe false
                    when (dir) {
                        Swipe.UP -> m.panel = Panel.STATEMENT
                        Swipe.DOWN -> m.panel = Panel.SETTINGS
                        Swipe.RIGHT -> m.panel = Panel.BALANCES
                        Swipe.LEFT -> m.panel = Panel.PROPERTIES
                    }
                    true
                },
        )
        FlightLayer(m)
        AnimatedVisibility(covered, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (m.sheet == Sheet.RESULT) .4f else .13f))
                    .clickable(remember { MutableInteractionSource() }, null) {
                        if (m.props.back()) Unit else if (m.panel != null) m.closePanel() else if (m.sheet != Sheet.RESULT && m.sheet != Sheet.DRAW) m.sheet = null
                    },
            )
        }
        AnimatedVisibility(m.panel == Panel.STATEMENT, Modifier.align(Alignment.BottomCenter), enter = slideInVertically(tween(300)) { it }, exit = slideOutVertically(tween(240)) { it }) {
            StatementPanel(m)
        }
        AnimatedVisibility(m.panel == Panel.SETTINGS, Modifier.align(Alignment.TopCenter), enter = slideInVertically(tween(280)) { -it }, exit = slideOutVertically(tween(240)) { -it }) {
            SettingsPanel(m)
        }
        AnimatedVisibility(m.panel == Panel.BALANCES, Modifier.align(Alignment.CenterStart), enter = slideInHorizontally(tween(280)) { -it }, exit = slideOutHorizontally(tween(240)) { -it }) {
            BalancesPanel(m)
        }
        AnimatedVisibility(m.panel == Panel.PROPERTIES, Modifier.align(Alignment.CenterEnd), enter = slideInHorizontally(tween(280)) { it }, exit = slideOutHorizontally(tween(240)) { it }) {
            PropertiesPanel(m)
        }
        if (m.panel == Panel.PROPERTIES) PropertyLayers(m)
        AnimatedVisibility(m.sheet != null, Modifier.align(Alignment.BottomCenter), enter = slideInVertically(tween(260)) { it }, exit = slideOutVertically(tween(200)) { it }) {
            Box(Modifier.windowInsetsPadding(WindowInsets.navigationBars).background(C.sheet)) {
                when (m.sheet) {
                    Sheet.WHICH_CARD -> WhichCardSheet(m)
                    Sheet.PASS_TURN -> PassSheet(m)
                    Sheet.RESULT -> ResultSheet(m)
                    Sheet.DRAW -> DrawSheet(m)
                    null -> Unit
                }
            }
        }
    }
}

@Composable
private fun WhichCardSheet(m: AppModel) {
    val s = m.state ?: return
    SheetBox {
        SheetTitle(stringResource(R.string.which_card_leaves))
        m.entry.payer?.let { c -> SheetButton(s.anyPlayer(c)?.name ?: "") { m.removeCard(true) } }
        m.entry.payee?.let { c -> SheetButton(s.anyPlayer(c)?.name ?: "") { m.removeCard(false) } }
        SheetButton(stringResource(R.string.both_cards), tone = Tone.DANGER) { m.removeCard(null) }
        SheetButton(stringResource(R.string.back)) { m.sheet = null }
    }
}

@Composable
private fun PassSheet(m: AppModel) {
    val s = m.state ?: return
    SheetBox {
        SheetTitle(stringResource(R.string.pass_to, s.next().name))
        val p = s.turnPlayer
        if (p.balance < 0) SheetText(stringResource(R.string.pass_bankrupt, p.name, formatMoney(p.balance)), color = C.danger)
        SheetButton(stringResource(R.string.pass_confirm), tone = Tone.STRONG) { m.passTurn() }
        SheetButton(stringResource(R.string.back)) { m.sheet = null }
    }
}

/** O Sorteio da Partida rápida (#19): as 2 Propriedades de cada um, com o preço pago, e o Saldo que sobrou. */
@Composable
private fun DrawSheet(m: AppModel) {
    val s = m.state ?: return
    SheetBox(Modifier.heightIn(max = 760.dp).verticalScroll(rememberScrollState())) {
        SheetTitle(stringResource(R.string.draw_title))
        s.players.forEach { p ->
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Color.White.copy(alpha = .55f), RoundedCornerShape(12.dp)).padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CardTag(p.card, w = 30.dp, h = 20.dp)
                    BasicText(p.name, Modifier.weight(1f).padding(start = 10.dp), style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = C.sheetInk))
                    LcdChip(formatMoney(p.balance), p.balance < 0, 22f)
                }
                Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    s.propertiesOf(p.card).forEach { x ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TitleCard(x, 96.dp, hotelAfter = s.hotelAfter)
                            BasicText(formatMoney(x.price), Modifier.padding(top = 4.dp), style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = C.sheetInk))
                        }
                    }
                }
            }
        }
        SheetButton(stringResource(R.string.start_with, s.turnPlayer.name), tone = Tone.STRONG) { m.sheet = null }
    }
}

/** O resultado (#19): quem venceu, a classificação e quem faliu. */
@Composable
private fun ResultSheet(m: AppModel) {
    val match = m.match ?: return
    val s = m.state ?: return
    val r = s.ranking()
    val names = r.winners.map { it.name }
    val title = if (names.size == 1) stringResource(R.string.won, names[0])
    else stringResource(R.string.tie, names.dropLast(1).joinToString(", ") + " " + stringResource(R.string.and) + " " + names.last())
    val minutes = (((match.endedAt() ?: System.currentTimeMillis()) - match.setup.startedAt) / 60_000).toInt()
    val duration = if (minutes < 60) stringResource(R.string.duration_min, minutes) else stringResource(R.string.duration_h, minutes / 60, minutes % 60)
    val n = match.validTransactions()
    val how = stringResource(
        when (s.ended) {
            EndKind.BY_RANKING -> R.string.ended_ranking
            EndKind.QUICK -> R.string.ended_quick
            else -> R.string.ended_last
        },
    )
    SheetBox(Modifier.heightIn(max = 760.dp).verticalScroll(rememberScrollState())) {
        SheetTitle(title)
        SheetText(stringResource(R.string.result_meta, how, duration, pluralStringResource(R.plurals.transactions, n, n)))
        r.active.forEachIndexed { i, (p, w) ->
            val won = p in r.winners
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Color.White.copy(alpha = .55f), RoundedCornerShape(12.dp))
                    .then(if (won) Modifier.border(3.dp, C.choice, RoundedCornerShape(12.dp)) else Modifier)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText("${i + 1}", Modifier.width(26.dp), style = TextStyle(fontFamily = F.visor, fontSize = 22.sp, color = C.lcdInk))
                CardTag(p.card, w = 30.dp, h = 20.dp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    BasicText(p.name, style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = C.sheetInk))
                    // a conta do patrimônio, só com o que não é zero
                    val parts = listOf(
                        R.string.cash to w.money, R.string.worth_properties to w.properties, R.string.worth_mortgaged to w.mortgaged,
                        R.string.worth_houses to w.houses, R.string.worth_hotels to w.hotels,
                    ).filter { it.second != 0L || it.first == R.string.cash }
                    BasicText(
                        buildAnnotatedString {
                            parts.forEachIndexed { j, (label, v) ->
                                if (j > 0) append(" · ")
                                withStyle(SpanStyle(color = if (v < 0) C.danger else C.sheetInkWeak)) { append(stringResource(label) + " " + formatMoney(v)) }
                            }
                        },
                        style = TextStyle(fontFamily = F.archivo, fontSize = 14.sp, lineHeight = 18.sp, color = C.sheetInkWeak),
                    )
                }
                LcdChip(formatMoney(w.total), w.total < 0, 22f)
            }
        }
        r.bankrupt.forEach { p ->
            Row(Modifier.fillMaxWidth().alpha(.65f).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                CardTag(p.card, w = 30.dp, h = 20.dp)
                BasicText(p.name, Modifier.weight(1f).padding(start = 10.dp), style = TextStyle(fontFamily = F.archivo, fontSize = 17.sp, color = C.sheetInk, textDecoration = TextDecoration.LineThrough))
                BasicText(stringResource(R.string.left_match), style = TextStyle(fontFamily = F.archivo, fontSize = 15.sp, color = C.sheetInkWeak))
            }
        }
        SheetButton(stringResource(R.string.new_match), tone = Tone.STRONG) { m.discardMatch() }
        SheetButton(stringResource(R.string.see_statement)) { m.sheet = null; m.panel = Panel.STATEMENT }
    }
}

private val sheetStyle = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Medium, fontSize = 19.sp, color = C.sheetInk)

/** Cadastro dos Cartões (#16) e troca de chip perdido (#20). */
@Composable
fun CardsScreen(m: AppModel) {
    BackHandler(enabled = m.chipToColor != null || m.swapFor != null || m.match != null) {
        when {
            m.chipToColor != null -> m.cancelChip()
            m.swapFor != null -> m.waitChipFor(null)
            else -> m.closeCards()
        }
    }
    Box(Modifier.fillMaxSize().background(C.bodyBrush)) {
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
                .padding(14.dp).verticalScroll(rememberScrollState()),
        ) {
            GreyCard { BasicText(stringResource(R.string.cards_title), style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = C.bodyInk)) }
            GreyCard {
                Column {
                    BasicText(stringResource(R.string.cards_intro), style = sheetStyle.copy(fontSize = 17.sp, color = C.bodyInk))
                    m.cardsMessage?.let {
                        BasicText(it.uppercase(), Modifier.padding(top = 10.dp).fillMaxWidth().background(C.lcd, RoundedCornerShape(6.dp)).padding(10.dp), style = TextStyle(fontFamily = F.visor, fontSize = 19.sp, lineHeight = 26.sp, color = C.lcdInk))
                    }
                }
            }
            GreyCard {
                Column {
                    (1..6).forEach { card ->
                        val has = card in m.registry.uids
                        val waiting = m.swapFor == card
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            CardTag(card)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                BasicText(m.colorName(card).replaceFirstChar { it.uppercase() }, style = sheetStyle.copy(fontWeight = FontWeight.SemiBold, color = C.bodyInk))
                                val player = m.state?.player(card)
                                BasicText(
                                    listOfNotNull(player?.name, stringResource(if (has) R.string.cards_registered else R.string.cards_missing)).joinToString(" · "),
                                    style = sheetStyle.copy(fontSize = 14.sp, color = Color(0xFF3B4146)),
                                )
                                if (player != null) {
                                    val on = card in m.noCard
                                    BasicText(
                                        stringResource(if (on) R.string.using_without_card else R.string.use_without_card),
                                        Modifier.padding(top = 6.dp).background(if (on) Color(0xFF17201C) else Color.Transparent, RoundedCornerShape(8.dp))
                                            .dashedBorder(if (on) Color.Transparent else C.bodyInk)
                                            .clickable { m.setNoCard(card, !on) }.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = sheetStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else C.bodyInk),
                                    )
                                }
                            }
                            Box(
                                Modifier.background(if (waiting) Color(0xFF17201C) else C.key, RoundedCornerShape(10.dp))
                                    .clickable { m.waitChipFor(if (waiting) null else card) }.padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                BasicText(
                                    stringResource(if (waiting) R.string.back else if (has) R.string.cards_swap else R.string.cards_register),
                                    style = sheetStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = if (waiting) Color.White else C.keyInk),
                                )
                            }
                        }
                    }
                }
            }
            SheetButton(stringResource(R.string.cards_ready), tone = Tone.STRONG) { m.closeCards() }
        }
        AnimatedVisibility(m.chipToColor != null, Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it }, exit = slideOutVertically { it }) {
            Box(Modifier.background(C.sheet).windowInsetsPadding(WindowInsets.navigationBars)) {
                SheetBox {
                    SheetTitle(stringResource(R.string.cards_choose_color))
                    (1..6).chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { card ->
                                Row(
                                    Modifier.weight(1f).padding(top = 8.dp).height(58.dp).background(C.sheetButton, RoundedCornerShape(10.dp))
                                        .clickable { m.assignChip(card) }.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CardTag(card)
                                    BasicText(m.colorName(card).replaceFirstChar { it.uppercase() }, Modifier.padding(start = 10.dp), style = sheetStyle.copy(fontSize = 17.sp))
                                }
                            }
                        }
                    }
                    SheetButton(stringResource(R.string.back)) { m.cancelChip() }
                }
            }
        }
    }
}

/** Nova Partida (#18): cada Cartão encostado vira uma linha, na ordem em que encostou. */
@Composable
fun NewMatchScreen(m: AppModel) {
    val focus = LocalFocusManager.current
    Box(Modifier.fillMaxSize().background(C.bodyBrush)) {
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
                .windowInsetsPadding(WindowInsets.ime)
                .padding(10.dp)
                .background(Color.White.copy(alpha = .3f), RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = .35f), RoundedCornerShape(16.dp))
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(stringResource(R.string.new_match), Modifier.weight(1f), style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = C.sheetInk))
                BasicText(stringResource(R.string.cards), Modifier.background(C.key, RoundedCornerShape(9.dp)).clickable { m.openCards() }.padding(horizontal = 12.dp, vertical = 8.dp), style = sheetStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold))
            }
            SheetText(stringResource(R.string.new_match_hint), Modifier.padding(top = 6.dp), C.sheetInk)
            m.notice?.let {
                BasicText(it.uppercase(), Modifier.fillMaxWidth().padding(bottom = 8.dp).background(C.lcdInk, RoundedCornerShape(6.dp)).padding(8.dp), style = TextStyle(fontFamily = F.visor, fontSize = 18.sp, color = C.lcd))
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                if (m.draft.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.matchParentSize()) {
                            drawRoundRect(C.sheetInkWeak, cornerRadius = CornerRadius(12.dp.toPx()), style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))))
                        }
                        BasicText(stringResource(R.string.new_match_empty), style = sheetStyle.copy(color = C.sheetInkWeak))
                    }
                }
                m.draft.forEachIndexed { i, p -> DraftRow(m, i, p.card, p.name) }
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText(stringResource(R.string.with_auction), Modifier.weight(1f), style = sheetStyle)
                Rocker(m.draftAuction, { m.draftAuction = it }, stringResource(R.string.with_auction))
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    BasicText(stringResource(R.string.quick_match), style = sheetStyle)
                    BasicText(stringResource(R.string.quick_note), style = sheetStyle.copy(fontSize = 14.sp, lineHeight = 18.sp, color = C.sheetInkWeak))
                }
                Rocker(m.draftQuick, { m.draftQuick = it }, stringResource(R.string.quick_match))
            }
            val problem = startProblem(m.draft)
            problem?.let {
                SheetText(stringResource(if (it == StartProblem.FEW_CARDS) R.string.start_few else R.string.start_bad_names), Modifier.padding(top = 8.dp))
            }
            val first = m.draft.firstOrNull()?.name?.trim().orEmpty()
            SheetButton(if (first.isEmpty()) stringResource(R.string.start) else stringResource(R.string.start_with, first), tone = Tone.STRONG, enabled = problem == null) {
                focus.clearFocus(); m.startMatch()
            }
        }
    }
}

@Composable
private fun DraftRow(m: AppModel, index: Int, card: Int, name: String) {
    val focus = remember { FocusRequester() }
    val others = m.draft.filter { it.card != card }.map { it.name }
    var touched by remember { mutableStateOf(false) }
    val problem = nameProblem(name, others).takeIf { touched || name.isNotEmpty() }
    LaunchedEffect(m.focusCard) { if (m.focusCard == card) { focus.requestFocus(); m.focusCard = null } }
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Color.White.copy(alpha = .55f), RoundedCornerShape(12.dp)).padding(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText("${index + 1}", Modifier.width(22.dp), style = TextStyle(fontFamily = F.visor, fontSize = 22.sp, color = C.lcdInk))
            CardTag(card)
            Spacer(Modifier.width(10.dp))
            val border = when {
                problem != null -> C.danger
                else -> C.switchFrame
            }
            BasicTextField(
                name, { touched = true; m.setDraftName(card, it) },
                Modifier.weight(1f).background(Color.White, RoundedCornerShape(10.dp)).border(2.dp, border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 11.dp).focusRequester(focus),
                textStyle = sheetStyle.copy(fontWeight = FontWeight.SemiBold),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { touched = true; focus.freeFocus() }),
                decorationBox = { inner ->
                    if (name.isEmpty()) BasicText(stringResource(R.string.name_hint), style = sheetStyle.copy(color = C.sheetInkWeak.copy(alpha = .6f)))
                    inner()
                },
            )
            SmallIcon(Icon.UP, stringResource(R.string.move_up), index > 0) { m.moveDraft(card, -1) }
            SmallIcon(Icon.DOWN, stringResource(R.string.move_down), index < m.draft.lastIndex) { m.moveDraft(card, 1) }
            SmallIcon(Icon.CLOSE, stringResource(R.string.remove), true) { m.removeDraft(card) }
        }
        problem?.let {
            BasicText(stringResource(if (it == NameProblem.MISSING) R.string.name_missing else R.string.name_repeated), Modifier.padding(start = 66.dp, top = 4.dp), style = sheetStyle.copy(fontSize = 15.sp, color = C.danger))
        }
    }
}

@Composable
private fun SmallIcon(icon: Icon, label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.padding(start = 4.dp).size(38.dp).alpha(if (enabled) 1f else .3f).background(C.key, RoundedCornerShape(9.dp))
            .clickable(enabled = enabled, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { KeyIcon(icon, Modifier.size(20.dp)) }
}

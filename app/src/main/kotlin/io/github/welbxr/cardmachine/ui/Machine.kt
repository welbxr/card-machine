package io.github.welbxr.cardmachine.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.welbxr.cardmachine.AppModel
import io.github.welbxr.cardmachine.NfcStatus
import io.github.welbxr.cardmachine.R
import io.github.welbxr.cardmachine.rules.Machine
import io.github.welbxr.cardmachine.rules.MatchState
import io.github.welbxr.cardmachine.rules.Entry
import io.github.welbxr.cardmachine.rules.formatMoney
import kotlin.math.abs
import kotlin.math.roundToInt

/** A Máquina: respiro, visor elástico, teclado na posição original, rodapé e respiro (DESIGN.md, Layout). */
@Composable
fun MachineScreen(m: AppModel, modifier: Modifier = Modifier) {
    val s = m.state ?: return
    Column(
        modifier.fillMaxSize().background(C.bodyBrush)
            .windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) { NfcBanner(m) }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            Visor(m, s, Modifier.fillMaxSize())
            m.undoBar?.let { UndoBar(it, m, Modifier.align(Alignment.BottomCenter).padding(10.dp)) }
        }
        Spacer(Modifier.height(14.dp))
        Keypad(m, s)
        Spacer(Modifier.height(14.dp))
        Footer(m, s)
        Spacer(Modifier.height(36.dp))
    }
}

@Composable
private fun NfcBanner(m: AppModel) {
    val context = LocalContext.current
    val text = when (m.nfc) {
        NfcStatus.ON -> return
        NfcStatus.OFF -> stringResource(R.string.nfc_off)
        NfcStatus.MISSING -> stringResource(R.string.nfc_missing)
    }
    BasicText(
        text,
        Modifier.background(C.lcdInk, RoundedCornerShape(8.dp)).clickable(enabled = m.nfc == NfcStatus.OFF) {
            context.startActivity(android.content.Intent(android.provider.Settings.ACTION_NFC_SETTINGS))
        }.padding(horizontal = 12.dp, vertical = 8.dp),
        style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.SemiBold, fontSize = fixed(15f), color = C.lcd),
    )
}

/** O Saldo conta até o valor novo depois de uma Transação, de 10K em 10K. */
@Composable
fun CountingBalance(value: Long, style: TextStyle, modifier: Modifier = Modifier) {
    val anim = remember { Animatable(value.toFloat()) }
    LaunchedEffect(value) { anim.animateTo(value.toFloat(), tween(750)) }
    val shown = (anim.value / 10_000f).roundToInt() * 10_000L
    BasicText(formatMoney(if (anim.isRunning) shown else value), modifier, style = style.copy(color = if (shown < 0) C.pay else style.color))
}

@Composable
private fun Visor(m: AppModel, s: MatchState, modifier: Modifier) {
    // durante a contagem, o visor ainda mostra a Transação confirmada
    val e = m.counting?.entry ?: m.entry
    val lcd = TextStyle(fontFamily = F.visor, color = C.lcdInk)
    val outer = RoundedCornerShape(16.dp)
    Box(
        modifier.background(Color(0xFF4F5559), outer).border(1.dp, C.frameLine.copy(alpha = .7f), outer).padding(9.dp),
    ) {
        Column(
            Modifier.fillMaxSize().background(C.lcd, RoundedCornerShape(9.dp))
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.verticalGradient(listOf(C.lcdInk.copy(alpha = .28f), Color.Transparent), endY = 14.dp.toPx()))
                }
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 8.dp),
        ) {
            val ended = s.ended != null
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    (if (ended) stringResource(R.string.match_ended_top) else stringResource(R.string.turn_of, s.turnPlayer.name)).uppercase(),
                    Modifier.weight(1f), style = lcd.copy(fontSize = fixed(20f)), maxLines = 1, overflow = TextOverflow.Clip,
                )
                if (e.cards.isEmpty() && !ended) CountingBalance(s.turnPlayer.balance, lcd.copy(fontSize = fixed(20f)))
            }
            Box(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 6.dp).height(2.dp).background(C.lcdInk))
            when {
                ended -> BasicText(stringResource(R.string.match_ended_big).uppercase(), style = lcd.copy(fontSize = fixed(39f), lineHeight = fixed(55f)))
                e.cards.isEmpty() -> {
                    if (e.onlyReceive) BasicText(stringResource(R.string.tap_card_of, s.turnPlayer.name).uppercase(), style = lcd.copy(fontSize = fixed(28f), lineHeight = fixed(40f)))
                    else BasicText(stringResource(R.string.tap_card_big).uppercase(), style = lcd.copy(fontSize = fixed(39f), lineHeight = fixed(55f)))
                }
                else -> {
                    VisorLine(m, s, e, payer = true)
                    VisorLine(m, s, e, payer = false)
                }
            }
            KeyedButtons(m)
            val negative = if (m.notice == null && m.counting == null) Machine.goesNegative(s, e) else null
            val notice = m.notice ?: negative?.let { stringResource(R.string.goes_negative, it.first, formatMoney(it.second)) }
            if (notice != null) {
                BasicText(
                    notice.uppercase(),
                    Modifier.padding(top = 6.dp).background(C.lcdInk).padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 2.dp),
                    style = lcd.copy(fontSize = fixed(18.5f), lineHeight = fixed(27f), color = C.lcd), maxLines = 3,
                )
            }
            Spacer(Modifier.weight(1f))
            val (total, pending) = e.value()
            val text = listOfNotNull(if (total > 0) formatMoney(total) else null, pending.ifEmpty { null }).joinToString(" + ")
            if (e.cards.isNotEmpty() || text.isNotEmpty()) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    BasicText("~~~~~~~", Modifier.alpha(.07f), style = lcd.copy(fontSize = fixed(56f)), maxLines = 1)
                    BasicText(text.ifEmpty { "0" }, Modifier.spot("amount"), style = lcd.copy(fontSize = fixed(if (text.length > 7) 40f else 56f), textAlign = TextAlign.End), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun VisorLine(m: AppModel, s: MatchState, e: Entry, payer: Boolean) {
    val card = if (payer) e.payer else e.payee
    val lcd = TextStyle(fontFamily = F.visor, color = C.lcdInk, fontSize = fixed(21f))
    Row(Modifier.fillMaxWidth().height(50.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        SignTriangle(plus = !payer)
        CardTag(card)
        if (card != null) {
            val p = s.anyPlayer(card)!!
            BasicText(p.name.uppercase(), Modifier.weight(1f), style = lcd.copy(fontSize = fixed(if (p.name.length > 11) 16.5f else 21f)), maxLines = 1, overflow = TextOverflow.Clip)
            val counted = m.counting?.shown?.get(card)
            val spot = Modifier.spot(if (payer) "payer" else "payee")
            if (counted != null) BasicText(formatMoney(counted), spot, style = lcd.copy(color = if (counted < 0) C.pay else lcd.color))
            else CountingBalance(p.balance, lcd, spot)
        } else {
            // o lado vazio é o Banco quando o Cartão da vez já está; senão falta o Cartão da vez
            val bank = s.turn in e.cards
            val label = if (bank) stringResource(R.string.bank) else stringResource(R.string.missing_side) + " " + s.turnPlayer.name
            BasicText(label.uppercase(), Modifier.weight(1f).wrapContentWidth(Alignment.Start).spot(if (payer) "payer" else "payee"), style = lcd, maxLines = 1, overflow = TextOverflow.Clip)
        }
    }
}

/** A tecla tracejada "Ana (sem Cartão)", na cor dela, logo abaixo do pedido do Cartão (#20). */
@Composable
fun KeyedButtons(m: AppModel, modifier: Modifier = Modifier) {
    val s = m.state ?: return
    if (m.counting != null) return
    val cards = m.keyedNow()
    if (cards.isEmpty()) return
    Row(modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        cards.forEach { card ->
            val name = s.anyPlayer(card)?.name ?: return@forEach
            Row(
                Modifier.dashedBorder(C.lcdInk).clickable { m.keyedCard(card) }.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CardTag(card, w = 22.dp, h = 16.dp)
                Spacer(Modifier.width(8.dp))
                BasicText(
                    stringResource(R.string.keyed_button, name),
                    style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = fixed(16f), color = C.lcdInk),
                )
            }
        }
    }
}

fun Modifier.dashedBorder(color: Color) = drawWithContent {
    drawContent()
    drawRoundRect(
        color, cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 7f))),
    )
}

@Composable
fun UndoBar(text: String, m: AppModel, modifier: Modifier) {
    var dx by remember { mutableFloatStateOf(0f) }
    var width by remember { mutableFloatStateOf(1f) }
    Row(
        modifier.fillMaxWidth()
            .offset { IntOffset(dx.roundToInt(), 0) }
            .alpha(1f - (abs(dx) / width).coerceIn(0f, .8f))
            .background(Color(0xE617231A), RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                width = size.width.toFloat()
                detectHorizontalDragGestures(
                    onDragEnd = { if (abs(dx) > width / 3) m.dismissUndoBar() else dx = 0f },
                    onDragCancel = { dx = 0f },
                ) { change, amount -> change.consume(); dx += amount }
            }
            .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(text, Modifier.weight(1f), style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.SemiBold, fontSize = fixed(16f), color = Color.White))
        if (m.undoBarCanUndo) Box(
            Modifier.background(C.undoYellow, RoundedCornerShape(9.dp)).clickable { m.undoLast() }.padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            BasicText(stringResource(R.string.undo), style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = fixed(16f), color = C.keyInk))
        }
    }
}

private val keyText @Composable get() = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = fixed(27f), color = C.keyInk, textAlign = TextAlign.Center)

@Composable
private fun RowScope.Cell(content: @Composable () -> Unit) {
    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun Keypad(m: AppModel, s: MatchState) {
    val ended = s.ended != null
    val e = m.entry
    @Composable
    fun Num(k: String, label: String = k) = PlasticKey(Modifier.size(88.dp, 58.dp), RoundedCornerShape(12.dp), onClick = { m.key(k) }, enabled = !ended) {
        BasicText(label, style = keyText.copy(color = if (ended) C.keyOffInk else C.keyInk))
    }
    @Composable
    fun Unit(k: String) = PlasticKey(Modifier.size(112.dp, 58.dp), RoundedCornerShape(13.dp), onClick = { m.key(k) }, enabled = !ended) {
        BasicText(k, style = keyText.copy(color = if (ended) C.keyOffInk else C.keyInk))
    }
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Row {
            Cell { Unit("M") }
            Cell {
                val can = Machine.canGo(s, e)
                PlasticKey(Modifier.size(64.dp), CircleShape, onClick = { m.go() }, enabled = can, label = stringResource(R.string.key_go)) {
                    KeyIcon(Icon.GO, Modifier.size(44.dp, 24.dp), if (can) C.keyInk else C.keyOffInk)
                }
            }
            Cell { Unit("K") }
        }
        listOf("789", "456", "123").forEach { row ->
            Row { row.forEach { d -> Cell { Num(d.toString()) } } }
        }
        Row {
            Cell {
                PlasticKey(Modifier.size(64.dp), CircleShape, onClick = { m.clearValue() }, enabled = !ended, label = stringResource(R.string.key_clear)) {
                    BasicText("C", style = keyText.copy(color = if (ended) C.keyOffInk else C.keyInk))
                }
            }
            Cell { Num("0") }
            Cell { Num(".") }
        }
    }
}

@Composable
private fun Footer(m: AppModel, s: MatchState) {
    val counting = m.counting != null
    val e = m.counting?.entry ?: m.entry
    val ended = s.ended != null
    val hasCards = e.cards.isNotEmpty() && !counting
    Row(Modifier.fillMaxWidth().height(62.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PlasticKey(Modifier.weight(.2f).height(62.dp), RoundedCornerShape(12.dp), onClick = { m.cancelCards() }, enabled = hasCards, label = stringResource(R.string.key_cancel_cards)) {
            KeyIcon(Icon.LOCK, Modifier.size(28.dp), if (hasCards) C.keyInk else C.keyOffInk)
        }
        PlasticKey(Modifier.weight(.2f).height(62.dp), RoundedCornerShape(12.dp), onClick = { m.swap() }, enabled = hasCards, label = stringResource(R.string.key_swap)) {
            KeyIcon(Icon.SWAP, Modifier.size(28.dp), if (hasCards) C.keyInk else C.keyOffInk)
        }
        val passing = !counting && e.cards.isEmpty() && e.keys.isEmpty() && !e.onlyReceive
        val ready = Machine.missing(s, e) == null
        val (icon, label, action) = when {
            ended -> Triple(Icon.CHECK, stringResource(R.string.key_result), { m.askPass() })
            passing -> Triple(Icon.PASS, stringResource(R.string.key_pass), { m.askPass() })
            else -> Triple(Icon.CHECK, stringResource(R.string.key_confirm), { if (!counting) m.confirm() })
        }
        val off = counting || !ended && (!passing && !ready || passing && !Machine.canPass(s, e))
        PlasticKey(Modifier.weight(.6f).height(62.dp), RoundedCornerShape(12.dp), onClick = action, looksOff = off) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KeyIcon(icon, Modifier.size(24.dp), if (off) C.keyOffInk else if (icon == Icon.CHECK) C.receive else C.keyInk)
                Spacer(Modifier.width(10.dp))
                BasicText(label, style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = fixed(22f), color = if (off) C.keyOffInk else C.keyInk))
            }
        }
    }
}

/** O centro de cada lugar do visor de onde o valor sai ou aonde chega, na tela inteira. */
val LocalSpots = staticCompositionLocalOf { mutableMapOf<String, Offset>() }

private fun Modifier.spot(key: String): Modifier = composed {
    val spots = LocalSpots.current
    onGloballyPositioned { spots[key] = it.boundsInRoot().center }
}

/**
 * O voo do valor (#13): aparece crescendo onde sai e desliza até onde chega, em 850 ms.
 * Fica por cima da Máquina inteira, inclusive da barra de desfazer.
 */
@Composable
fun FlightLayer(m: AppModel) {
    val f = m.flight ?: return
    val spots = LocalSpots.current
    var origin by remember { mutableStateOf<Offset?>(null) }
    val progress = remember(f.id) { Animatable(0f) }
    LaunchedEffect(f.id) { progress.animateTo(1f, tween(850, easing = CubicBezierEasing(.22f, 1f, .36f, 1f))) }
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        val o = origin ?: return@Box
        val from = spots[f.from] ?: return@Box
        val to = spots[f.to] ?: return@Box
        val e = progress.value
        if (e >= 1f) return@Box
        // nos primeiros 20%, cresce parado onde sai; depois desliza até onde chega
        val grow = (e / .2f).coerceAtMost(1f)
        val move = ((e - .2f) / .8f).coerceAtLeast(0f)
        val at = from + (to - from) * move - o
        val scale = if (e < .2f) .8f + .35f * grow else 1.15f - .15f * move
        BasicText(
            f.text,
            Modifier
                .layout { measurable, constraints ->
                    val p = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                    layout(p.width, p.height) { p.place((at.x - p.width / 2f).roundToInt(), (at.y - p.height / 2f).roundToInt()) }
                }
                .graphicsLayer { scaleX = scale; scaleY = scale; alpha = grow }
                .shadow(10.dp, RoundedCornerShape(5.dp))
                .background(C.lcdInk, RoundedCornerShape(5.dp))
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            style = TextStyle(fontFamily = F.visor, fontSize = fixed(34f), color = C.lcd),
            maxLines = 1,
        )
    }
}

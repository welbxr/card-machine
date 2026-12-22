package io.github.welbxr.cardmachine.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.welbxr.cardmachine.AppModel
import io.github.welbxr.cardmachine.Ask
import io.github.welbxr.cardmachine.AuctionPhase
import io.github.welbxr.cardmachine.R
import io.github.welbxr.cardmachine.keyedInAuction
import io.github.welbxr.cardmachine.rules.Board
import io.github.welbxr.cardmachine.rules.Deals
import io.github.welbxr.cardmachine.rules.Kind
import io.github.welbxr.cardmachine.rules.MatchState
import io.github.welbxr.cardmachine.rules.Property
import io.github.welbxr.cardmachine.rules.formatMoney
import kotlinx.coroutines.delay

// ---------- título de posse ----------

/** "$20K" com a unidade menor, como impresso na carta. */
private fun deedMoney(v: Long): AnnotatedString {
    val text = formatMoney(v)
    val unit = text.takeLastWhile { it.isLetter() }
    return buildAnnotatedString {
        append("$" + text.dropLast(unit.length))
        withStyle(SpanStyle(fontSize = .72.em)) { append(unit) }
    }
}

private val HOUSE = PathParser().parsePathString("M3 11.5 12 3.5l9 8V21H3z").toPath()
private val HOTEL = PathParser().parsePathString("M2 11 22 3l20 8v10H2z").toPath()
private val PLANE = PathParser().parsePathString(
    "M60 6c3.2 0 5 4 5 9v26l38 20v6l-38-9v24l11 8v5l-16-4-16 4v-5l11-8V58l-38 9v-6l38-20V15c0-5 1.8-9 5-9z",
).toPath()

/**
 * O título de posse, desenhado em 260 × 390 e reduzido para width: a miniatura é a mesma carta a 42%.
 * houses de 1 a 4 põe as casinhas verdes no pé; 5 é o hotel vermelho. Hipotecada fica apagada, com o carimbo.
 */
@Composable
fun TitleCard(p: Property, width: Dp, modifier: Modifier = Modifier, houses: Int = 0, mortgaged: Boolean = false, hotelAfter: Int = 4) {
    val k = width.value / 260f
    Box(modifier.size(width, width * 1.5f)) {
        Box(
            Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(260.dp, 390.dp)
                .graphicsLayer { scaleX = k; scaleY = k; transformOrigin = TransformOrigin(0f, 0f) },
        ) {
            Box(
                Modifier.fillMaxSize().shadow(3.dp, RoundedCornerShape(6.dp)).background(C.deedPaper, RoundedCornerShape(6.dp))
                    .drawBehind {
                        val i = 9.dp.toPx()
                        drawRect(C.deedInk, Offset(i, i), Size(size.width - 2 * i, size.height - 2 * i), style = Stroke(1.6.dp.toPx()))
                    }
                    .padding(12.dp),
            ) {
                Column(Modifier.fillMaxSize().alpha(if (mortgaged) .45f else 1f)) {
                    when (p.kind) {
                        Kind.LOT -> LotFace(p, hotelAfter)
                        else -> SpecialFace(p)
                    }
                }
                if (houses in 1..5) HouseMarks(houses, hotelAfter, Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp))
                if (mortgaged) Stamp(Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
private fun DeedText(text: AnnotatedString, size: Float, modifier: Modifier = Modifier, weight: FontWeight = FontWeight.Medium, align: TextAlign = TextAlign.Start, upper: Boolean = false) {
    val shown = if (upper) AnnotatedString(text.text.uppercase(), text.spanStyles) else text
    BasicText(shown, modifier, style = TextStyle(fontFamily = F.deed, fontWeight = weight, fontSize = fixed(size), color = C.deedInk, textAlign = align, lineHeight = fixed(size * 1.22f)))
}

@Composable
private fun DeedText(text: String, size: Float, modifier: Modifier = Modifier, weight: FontWeight = FontWeight.Medium, align: TextAlign = TextAlign.Start, upper: Boolean = false) =
    DeedText(AnnotatedString(text), size, modifier, weight, align, upper)

@Composable
private fun ColumnScope.LotFace(p: Property, hotelAfter: Int) {
    Column(
        Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp).fillMaxWidth().background(C.group(p.group)).border(1.6.dp, C.deedInk)
            .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DeedText(stringResource(R.string.deed_title), 9.5f, weight = FontWeight.SemiBold, upper = true)
        DeedText(p.name, 18.5f, Modifier.padding(top = 2.dp), weight = FontWeight.ExtraBold, align = TextAlign.Center, upper = true)
    }
    DeedText(
        buildAnnotatedString { append(stringResource(R.string.deed_rent).uppercase() + " "); append(deedMoney(p.rent[0])) }, 16.5f,
        Modifier.fillMaxWidth().padding(top = 11.dp, bottom = 4.dp), weight = FontWeight.Bold, align = TextAlign.Center,
    )
    for (i in 1..5) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
            val label = if (i < 5) pluralStringResource(R.plurals.deed_with_houses, i, i) else stringResource(R.string.deed_with_hotel)
            DeedText(label, 16.5f, Modifier.weight(1f))
            DeedText(deedMoney(p.rent[i]), 16.5f)
        }
    }
    DeedText(
        buildAnnotatedString { append(stringResource(R.string.deed_mortgage) + " "); append(deedMoney(p.mortgage)) }, 16.5f,
        Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp), weight = FontWeight.Bold, align = TextAlign.Center,
    )
    DeedText(
        buildAnnotatedString { append(stringResource(R.string.deed_house_cost) + " "); append(deedMoney(p.house)) }, 15f,
        Modifier.fillMaxWidth(), align = TextAlign.Center,
    )
    DeedText(stringResource(R.string.deed_hotel_cost, "$" + formatMoney(p.house), hotelAfter), 15f, Modifier.fillMaxWidth(), align = TextAlign.Center)
    Spacer(Modifier.weight(1f))
    DeedText(stringResource(R.string.deed_rule), 9f, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), align = TextAlign.Center)
    Box(Modifier.padding(horizontal = 34.dp).fillMaxWidth().height(1.2.dp).background(C.deedInk))
}

@Composable
private fun ColumnScope.SpecialFace(p: Property) {
    Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        DeedIcon(p, Modifier.padding(top = 8.dp).size(126.dp))
        DeedText(p.name, 17f, Modifier.padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 8.dp), weight = FontWeight.ExtraBold, align = TextAlign.Center, upper = true)
        if (p.kind == Kind.AIRPORT) {
            for (i in p.rent.indices) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 2.dp)) {
                    val label = if (i == 0) stringResource(R.string.deed_rent).uppercase() else stringResource(R.string.deed_with_airports, i + 1)
                    DeedText(label, 15.5f, Modifier.weight(1f), weight = FontWeight.Normal)
                    DeedText(deedMoney(p.rent[i]), 15.5f, weight = FontWeight.Normal)
                }
            }
        } else {
            DeedText(stringResource(R.string.deed_utility_rule), 13.5f, Modifier.padding(horizontal = 18.dp), align = TextAlign.Center)
        }
        Spacer(Modifier.weight(1f))
        DeedText(
            buildAnnotatedString { append(stringResource(R.string.deed_mortgage).uppercase() + " – "); append(deedMoney(p.mortgage)) }, 13f,
            Modifier.padding(bottom = 6.dp), align = TextAlign.Center,
        )
        Box(Modifier.padding(horizontal = 34.dp).fillMaxWidth().height(1.2.dp).background(C.deedInk))
    }
}

/** O desenho no lugar da faixa: avião nos aeroportos, celular ou computador nos serviços. */
@Composable
private fun DeedIcon(p: Property, modifier: Modifier) {
    Canvas(modifier) {
        val u = size.width / 120f
        when {
            p.kind == Kind.AIRPORT -> {
                drawRect(Color(0xFF3555B8), Offset(22 * u, 22 * u), Size(76 * u, 76 * u))
                rotate(45f, Offset(60 * u, 60 * u)) {
                    scale(u, u, Offset.Zero) {
                        drawPath(PLANE, Color(0xFFE4E7EC))
                        drawPath(PLANE, Color(0xFF6B7280), style = Stroke(.8f))
                    }
                }
            }
            p.icon == "phone" -> {
                drawRoundRect(Color(0xFF1D1F22), Offset(38 * u, 6 * u), Size(44 * u, 108 * u), CornerRadius(10 * u))
                drawRoundRect(Color(0xFF35B9D9), Offset(44 * u, 16 * u), Size(32 * u, 34 * u), CornerRadius(2 * u))
                for (r in 0..3) for (c in 0..2) drawRoundRect(Color(0xFF55595F), Offset((45 + c * 11) * u, (74 + r * 9) * u), Size(8 * u, 6 * u), CornerRadius(1.5f * u))
            }
            else -> {
                drawRoundRect(Color(0xFF1D1F22), Offset(16 * u, 12 * u), Size(88 * u, 62 * u), CornerRadius(4 * u))
                drawRect(Color(0xFF2A6F86), Offset(22 * u, 18 * u), Size(76 * u, 50 * u))
                drawRect(Color(0xFF2B2E33), Offset(52 * u, 74 * u), Size(16 * u, 10 * u))
                drawRoundRect(Color(0xFF1D1F22), Offset(10 * u, 94 * u), Size(100 * u, 14 * u), CornerRadius(3 * u))
                drawRect(Color(0xFF2F8AA3), Offset(20 * u, 97 * u), Size(80 * u, 7 * u))
            }
        }
    }
}

/** As casinhas verdes numa plaqueta branca no pé da carta; a última troca todas por um hotel vermelho. */
@Composable
private fun HouseMarks(k: Int, hotelAfter: Int, modifier: Modifier) {
    Row(
        modifier.shadow(4.dp, RoundedCornerShape(10.dp)).background(Color.White, RoundedCornerShape(10.dp)).padding(horizontal = 9.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (k == 5) HotelIcon(Modifier.size(58.dp, 32.dp)) else repeat(k.coerceAtMost(hotelAfter)) { HouseIcon(Modifier.size(30.dp)) }
    }
}

@Composable
fun HouseIcon(modifier: Modifier, color: Color = C.house) {
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, Offset.Zero) {
            drawPath(HOUSE, color)
            drawPath(HOUSE, C.houseLine, style = Stroke(1.6f))
        }
    }
}

@Composable
fun HotelIcon(modifier: Modifier) {
    Canvas(modifier) {
        scale(size.width / 44f, size.height / 24f, Offset.Zero) {
            drawPath(HOTEL, C.hotel)
            drawPath(HOTEL, C.hotelLine, style = Stroke(1.6f))
        }
    }
}

@Composable
private fun Stamp(modifier: Modifier) {
    Box(
        modifier.rotate(-18f).background(C.deedPaper.copy(alpha = .85f), RoundedCornerShape(8.dp)).border(4.dp, C.stamp, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        BasicText(
            stringResource(R.string.deed_stamp).uppercase(),
            style = TextStyle(fontFamily = F.deed, fontWeight = FontWeight.ExtraBold, fontSize = fixed(27f), letterSpacing = .04.em, color = C.stamp),
        )
    }
}

// ---------- painel ----------

private val glassTitle = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = C.bodyInk)
private val glassText = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 22.sp, color = C.bodyInk)
private val sheetTitle = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 28.sp, color = C.sheetInk)
private val sheetLine = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 21.sp, color = C.sheetInkWeak)

/** Propriedades: vidro vindo da direita, com uma seção por Jogador e a carta + Comprar no fim das do Jogador da vez. */
@Composable
fun PropertiesPanel(m: AppModel, modifier: Modifier = Modifier) {
    val s = m.state ?: return
    Box(
        modifier.fillMaxHeight().fillMaxWidth(.88f).widthIn(max = 400.dp)
            .background(Color.White.copy(alpha = .24f))
            .swipe { (it == Swipe.RIGHT).also { right -> if (right && m.props.auction == null) m.closePanel() } },
    ) {
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
                .padding(14.dp).verticalScroll(rememberScrollState()),
        ) {
            GreyCard { BasicText(stringResource(R.string.props_title), style = glassTitle) }
            val order = s.players.sortedBy { if (it.card == s.turn) 0 else 1 }
            for (p in order) {
                val mine = s.propertiesOf(p.card)
                GreyCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CardTag(p.card, w = 30.dp, h = 21.dp)
                            BasicText(p.name, Modifier.padding(start = 10.dp).weight(1f, fill = false), style = glassText.copy(fontWeight = FontWeight.Bold, fontSize = fixed(19f)))
                            if (p.card == s.turn && s.ended == null) {
                                BasicText(
                                    stringResource(R.string.badge_turn), Modifier.padding(start = 8.dp).background(C.receive, RoundedCornerShape(6.dp)).padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = glassText.copy(color = Color.White, fontSize = fixed(13f), fontWeight = FontWeight.Bold),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            BasicText(pluralStringResource(R.plurals.props_count, mine.size, mine.size), style = glassText.copy(fontSize = fixed(14f)))
                        }
                        val buyHere = p.card == s.turn && s.ended == null && s.bankProperties.isNotEmpty()
                        if (mine.isEmpty() && !buyHere) {
                            BasicText(stringResource(R.string.props_none), Modifier.padding(top = 8.dp), style = glassText.copy(color = C.bodyInk.copy(alpha = .7f)))
                        } else {
                            Grid(mine.map { it.id } + if (buyHere) listOf(BUY_CELL) else emptyList(), Modifier.padding(top = 10.dp)) { id, w ->
                                if (id == BUY_CELL) BuyCell(w) { m.props.openBuying() }
                                else SelectableThumb(m, s, Board[id], w)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(if (m.props.selected.isNotEmpty() || m.props.selectionMessage != null) 190.dp else 80.dp))
        }
        Column(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.navigationBars).padding(10.dp)) {
            SelectionBar(m, s, Modifier.padding(bottom = 8.dp))
            m.undoBar?.let { UndoBar(it, m, Modifier) }
        }
    }
}

private const val BUY_CELL = -1

/** Três colunas de miniaturas, como na mesa. */
@Composable
private fun Grid(ids: List<Int>, modifier: Modifier = Modifier, cell: @Composable (Int, Dp) -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val gap = 10.dp
        val w = (maxWidth - gap * 2) / 3
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            ids.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) { row.forEach { cell(it, w) } }
            }
        }
    }
}

@Composable
private fun Thumb(s: MatchState, p: Property, w: Dp, onClick: () -> Unit) {
    TitleCard(
        p, w, houses = s.housesOn(p.id), mortgaged = p.id in s.mortgaged, hotelAfter = s.hotelAfter,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = p.name },
    )
}

/**
 * Tocar amplia a carta; segurar a escolhe para uma Proposta. Com alguma escolhida, um toque também escolhe ou desfaz.
 * A escolhida leva contorno verde de 7dp e um visto no canto.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SelectableThumb(m: AppModel, s: MatchState, p: Property, w: Dp) {
    val props = m.props
    val chosen = p.id in props.selected
    Box {
        TitleCard(
            p, w, houses = s.housesOn(p.id), mortgaged = p.id in s.mortgaged, hotelAfter = s.hotelAfter,
            modifier = Modifier
                .then(if (chosen) Modifier.border(5.dp, C.choice, RoundedCornerShape(8.dp)) else Modifier)
                .combinedClickable(
                    role = Role.Button,
                    onLongClick = { props.toggle(p.id) },
                    onClick = { if (props.selected.isNotEmpty()) props.toggle(p.id) else props.open(p.id) },
                )
                .semantics { contentDescription = p.name },
        )
        if (chosen) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(4.dp).size(30.dp).background(C.choice, RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center,
            ) { KeyIcon(Icon.CHECK, Modifier.size(18.dp), color = Color.White) }
        }
    }
}

/** A carta tracejada + Comprar, no fim das Propriedades do Jogador da vez. */
@Composable
private fun BuyCell(w: Dp, onClick: () -> Unit) {
    Column(
        Modifier.size(w, w * 1.5f).background(Color.White.copy(alpha = .3f), RoundedCornerShape(6.dp))
            .drawBehind {
                drawRoundRect(
                    C.sheetInk.copy(alpha = .4f), cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))),
                )
            }
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BasicText("+", style = glassTitle.copy(fontSize = fixed(48f), color = C.sheetInk.copy(alpha = .6f)))
        BasicText(stringResource(R.string.buy_card), style = glassText.copy(fontWeight = FontWeight.Bold, color = C.sheetInk.copy(alpha = .6f)))
    }
}

// ---------- camadas por cima do painel ----------

/** As camadas do painel de Propriedades: lista do Banco, carta ampliada, pergunta e Leilão, de baixo para cima. */
@Composable
fun PropertyLayers(m: AppModel) {
    val s = m.state ?: return
    val props = m.props
    if (props.buying) BuyLayer(m, s)
    props.zoom?.let { ZoomLayer(m, s, Board[it]) }
    props.ask?.let { AskLayer(m, s, it) }
    props.auction?.let { AuctionLayer(m, s) }
    if (props.trade != null) TradeLayer(m, s)
}

@Composable
private fun Dim(alpha: Float = .5f, onClick: (() -> Unit)?) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = alpha))
            .clickable(remember { MutableInteractionSource() }, null) { onClick?.invoke() },
    )
}

/** Uma camada de vidro claro, com título, que não deixa o toque passar para trás. */
@Composable
private fun GlassLayer(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().widthIn(max = 520.dp).background(C.sheet.copy(alpha = .96f), RoundedCornerShape(16.dp))
            .clickable(remember { MutableInteractionSource() }, null) {}
            .padding(18.dp),
        content = content,
    )
}

@Composable
private fun BuyLayer(m: AppModel, s: MatchState) {
    Box(Modifier.fillMaxSize()) {
        Dim { m.props.back() }
        GlassLayer(
            Modifier.align(Alignment.Center).windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
                .padding(10.dp).fillMaxHeight(.92f),
        ) {
            BasicText(stringResource(R.string.buy_title), style = sheetTitle)
            BasicText(stringResource(R.string.buy_where, s.turnPlayer.name), Modifier.padding(top = 4.dp, bottom = 12.dp), style = sheetLine)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Grid(s.bankProperties.map { it.id }) { id, w -> Thumb(s, Board[id], w) { m.props.choose(id) } }
            }
            SheetButton(stringResource(R.string.back)) { m.props.back() }
        }
    }
}

@Composable
private fun ZoomLayer(m: AppModel, s: MatchState, p: Property) {
    val props = m.props
    Box(Modifier.fillMaxSize()) {
        Dim(.62f) { props.closeZoom() }
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
                .padding(14.dp).verticalScroll(rememberScrollState())
                // tocar fora da carta e das ações volta ao painel
                .clickable(remember { MutableInteractionSource() }, null) { props.closeZoom() },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val mine = props.mine(p.id)
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val w = minOf(maxWidth * .72f, 300.dp)
                TitleCard(
                    p, w, houses = if (mine) props.draftHouses else s.housesOn(p.id), mortgaged = p.id in s.mortgaged, hotelAfter = s.hotelAfter,
                    modifier = Modifier.clickable(remember { MutableInteractionSource() }, null) { props.closeZoom() },
                )
            }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.clickable(remember { MutableInteractionSource() }, null) {}) { GlassLayer { ZoomActions(m, s, p) } }
        }
    }
}

@Composable
private fun ColumnScope.ZoomActions(m: AppModel, s: MatchState, p: Property) {
    val props = m.props
    val owner = s.ownerOf(p.id) ?: return
    val ownerName = s.anyPlayer(owner)?.name ?: ""
    val mortgaged = p.id in s.mortgaged
    Row(verticalAlignment = Alignment.CenterVertically) {
        CardTag(owner, w = 30.dp, h = 21.dp)
        BasicText(
            if (mortgaged && !props.mine(p.id)) stringResource(R.string.owner_mortgaged, ownerName) else ownerName,
            Modifier.padding(start = 10.dp), style = sheetTitle.copy(fontSize = fixed(20f)),
        )
    }
    if (s.ended != null) return
    if (props.mine(p.id)) {
        if (p.kind == Kind.LOT) {
            val k = props.draftHouses
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundKey("−", stringResource(R.string.less_house), enabled = k > 0) { props.houseStep(false) }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    val label = when (k) {
                        0 -> stringResource(R.string.houses_none)
                        5 -> stringResource(R.string.hotel)
                        else -> pluralStringResource(R.plurals.houses, k, k)
                    }
                    BasicText(label, style = sheetTitle.copy(fontSize = fixed(19f)))
                    Row(Modifier.height(28.dp).padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (k == 5) HotelIcon(Modifier.size(42.dp, 23.dp))
                        else repeat(s.hotelAfter) { i -> HouseIcon(Modifier.size(22.dp), if (i < k) C.house else Color(0x3317201C)) }
                    }
                }
                RoundKey("+", stringResource(R.string.more_house), enabled = k < 5) { props.houseStep(true) }
            }
        }
        props.message?.let { BasicText(it, Modifier.padding(top = 10.dp), style = sheetLine.copy(color = if (props.messageOk) C.receive else C.danger)) }
        val changed = props.draftHouses != s.housesOn(p.id)
        SheetButton(stringResource(if (mortgaged) R.string.payoff_btn else R.string.mortgage_btn), Modifier.padding(top = 6.dp), enabled = !changed) { props.askMortgage() }
        return
    }
    // a carta de outro Jogador: só Cobrar aluguel (#7)
    when {
        mortgaged -> {
            SheetButton(stringResource(R.string.charge_rent_plain), Modifier.padding(top = 8.dp), tone = Tone.STRONG, enabled = false) {}
            BasicText(stringResource(R.string.mortgaged_no_rent), Modifier.padding(top = 8.dp), style = sheetLine)
        }
        owner == s.turn -> Unit
        p.kind == Kind.UTILITY -> {
            val both = s.propertiesOf(owner).count { it.kind == Kind.UTILITY } == 2
            BasicText(
                stringResource(R.string.utility_ask, formatMoney(if (both) Board.UTILITY_BOTH else Board.UTILITY_ONE), ownerName, stringResource(if (both) R.string.both_utilities else R.string.one_utility)),
                Modifier.padding(top = 10.dp, bottom = 6.dp), style = sheetLine,
            )
            (2..12).chunked(6).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { d ->
                        val label = stringResource(R.string.dice_value, d, formatMoney(s.rent(p, d)))
                        Box(
                            Modifier.weight(1f).height(48.dp).background(C.choice, RoundedCornerShape(9.dp))
                                .clickable(role = Role.Button) { props.chargeRent(d) }.semantics { contentDescription = label },
                            contentAlignment = Alignment.Center,
                        ) { BasicText("$d", style = sheetTitle.copy(color = Color.White, fontSize = fixed(20f))) }
                    }
                    repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        else -> {
            SheetButton(stringResource(R.string.charge_rent, formatMoney(s.rent(p))), Modifier.padding(top = 8.dp), tone = Tone.STRONG) { props.chargeRent() }
            BasicText(stringResource(R.string.rent_pays, props.rentReason(s, p), s.turnPlayer.name, ownerName), Modifier.padding(top = 8.dp), style = sheetLine)
        }
    }
    props.message?.let { BasicText(it, Modifier.padding(top = 10.dp), style = sheetLine.copy(color = C.danger)) }
}

@Composable
private fun RoundKey(text: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(56.dp).alpha(if (enabled) 1f else .35f).background(C.sheetButton, RoundedCornerShape(28.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { BasicText(text, style = sheetTitle.copy(fontSize = fixed(30f))) }
}

/** A confirmação empilhada: a pergunta, o Saldo antes e depois, e o que falta. */
@Composable
private fun AskLayer(m: AppModel, s: MatchState, a: Ask) {
    val props = m.props
    val turn = s.turnPlayer
    fun money(v: Long) = formatMoney(v)
    Box(Modifier.fillMaxSize()) {
        Dim(.35f, null)
        GlassLayer(Modifier.align(Alignment.Center).padding(14.dp)) {
            when (a) {
                is Ask.Buy -> {
                    val p = Board[a.property]
                    val short = turn.balance < p.price
                    BasicText(stringResource(R.string.buy_question, p.name, money(p.price)), style = sheetTitle)
                    BasicText(stringResource(R.string.pays_bank, turn.name, money(p.price), money(turn.balance), money(turn.balance - p.price)), Modifier.padding(top = 10.dp), style = sheetLine)
                    if (short) BasicText(stringResource(R.string.no_balance, turn.name, money(turn.balance)), Modifier.padding(top = 8.dp), style = sheetLine.copy(color = C.danger))
                    BasicText(stringResource(if (s.auction) R.string.goes_to_auction else R.string.stays_if_not, turn.name, p.name), Modifier.padding(top = 8.dp), style = sheetLine)
                    Pair(stringResource(R.string.not_buy), stringResource(R.string.buy)).let { (no, yes) -> TwoButtons(no, yes, !short, { props.answer(false) }, { props.answer(true) }) }
                    SheetButton(stringResource(R.string.choose_another)) { props.chooseAnother() }
                }
                is Ask.Houses -> {
                    val p = Board[a.property]
                    val from = s.housesOn(p.id)
                    val buy = a.to > from
                    val amount = s.buildAmount(p, from, a.to)
                    val what = m.housesText(from, a.to, s.hotelAfter)
                    val short = buy && turn.balance < amount
                    BasicText(stringResource(if (buy) R.string.houses_ask_buy else R.string.houses_ask_sell, what), style = sheetTitle)
                    BasicText(p.name, Modifier.padding(top = 6.dp), style = sheetLine.copy(fontWeight = FontWeight.Bold))
                    val after = if (buy) turn.balance - amount else turn.balance + amount
                    BasicText(
                        if (buy) stringResource(R.string.pays_bank, turn.name, money(amount), money(turn.balance), money(after))
                        else stringResource(R.string.bank_pays, money(amount), turn.name, money(turn.balance), money(after)),
                        Modifier.padding(top = 6.dp), style = sheetLine,
                    )
                    if (short) BasicText(stringResource(R.string.missing_balance, turn.name, money(turn.balance)), Modifier.padding(top = 8.dp), style = sheetLine.copy(color = C.danger))
                    TwoButtons(stringResource(R.string.no_undo), stringResource(if (buy) R.string.yes_buy else R.string.yes_sell), !short, { props.answer(false) }, { props.answer(true) })
                }
                is Ask.Mortgage -> {
                    val p = Board[a.property]
                    val payoff = p.id in s.mortgaged
                    val short = payoff && turn.balance < p.payoff
                    BasicText(stringResource(if (payoff) R.string.ask_payoff else R.string.ask_mortgage, p.name), style = sheetTitle)
                    BasicText(
                        if (payoff) stringResource(R.string.payoff_detail, turn.name, money(p.payoff), money(p.mortgage), money(turn.balance), money(turn.balance - p.payoff))
                        else stringResource(R.string.bank_pays, money(p.mortgage), turn.name, money(turn.balance), money(turn.balance + p.mortgage)),
                        Modifier.padding(top = 10.dp), style = sheetLine,
                    )
                    if (short) BasicText(stringResource(R.string.missing_balance, turn.name, money(turn.balance)), Modifier.padding(top = 8.dp), style = sheetLine.copy(color = C.danger))
                    TwoButtons(stringResource(R.string.no), stringResource(if (payoff) R.string.yes_payoff else R.string.yes_mortgage), !short, { props.answer(false) }, { props.answer(true) })
                }
            }
        }
    }
}

@Composable
private fun TwoButtons(no: String, yes: String, yesEnabled: Boolean, onNo: () -> Unit, onYes: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SheetButton(no, Modifier.weight(1f), onClick = onNo)
        SheetButton(yes, Modifier.weight(1f), tone = Tone.STRONG, enabled = yesEnabled, onClick = onYes)
    }
}

// ---------- Leilão (#11) ----------

@Composable
private fun AuctionLayer(m: AppModel, s: MatchState) {
    val props = m.props
    val a = props.auction ?: return
    val p = Board[a.property]
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(a.phase, a.endsAt) {
        while (a.phase == AuctionPhase.RUNNING) { now = System.currentTimeMillis(); delay(50) }
    }
    Box(Modifier.fillMaxSize()) {
        Dim(.55f, null)
        GlassLayer(
            Modifier.align(Alignment.Center).windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars).padding(10.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(stringResource(if (a.phase == AuctionPhase.SOLD) R.string.sold else R.string.auction_title), Modifier.weight(1f), style = sheetTitle.copy(fontSize = fixed(28f)))
                LcdChip(formatMoney(Deals.AUCTION_MIN), size = 22f)
            }
            BasicText(p.name, Modifier.padding(top = 4.dp, bottom = 12.dp), style = sheetLine.copy(fontWeight = FontWeight.Bold, color = C.sheetInk))
            when (a.phase) {
                AuctionPhase.RUNNING -> {
                    val left = (a.endsAt - now).coerceAtLeast(0)
                    val secs = ((left + 999) / 1000).toInt()
                    Clock(secs, left / (Deals.AUCTION_SECONDS * 1000f))
                    if (a.bids > 0) BasicText(pluralStringResource(R.plurals.bids, a.bids, a.bids), Modifier.padding(top = 8.dp), style = sheetLine)
                    a.message?.let { BasicText(it, Modifier.padding(top = 8.dp), style = sheetLine.copy(color = C.danger)) }
                    Box(
                        Modifier.fillMaxWidth().padding(top = 12.dp).height(76.dp).background(C.choice, RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { props.newBid() },
                        contentAlignment = Alignment.Center,
                    ) { BasicText(stringResource(R.string.new_bid), style = sheetTitle.copy(color = Color.White, fontSize = fixed(26f))) }
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (a.bids == 0) SheetButton(stringResource(R.string.back), Modifier.weight(1f)) { props.auctionBack() }
                        SheetButton(stringResource(R.string.end_auction, s.turnPlayer.name), Modifier.weight(1f)) { props.finishAuction() }
                    }
                }
                AuctionPhase.SOLD -> SoldPart(m, s)
                AuctionPhase.DONE -> {
                    val winner = a.winner?.let { s.anyPlayer(it) }
                    if (a.before == null || winner == null) {
                        BasicText(stringResource(R.string.auction_none, p.name), style = sheetLine.copy(color = C.sheetInk))
                    } else {
                        BasicText(stringResource(R.string.auction_result, winner.name, p.name, formatMoney(a.price)), style = sheetLine.copy(color = C.sheetInk, fontWeight = FontWeight.Bold))
                        BasicText(stringResource(R.string.balance_change, formatMoney(a.before), formatMoney(a.before - a.price)), Modifier.padding(top = 6.dp), style = sheetLine)
                    }
                    SheetButton(stringResource(R.string.close), Modifier.padding(top = 8.dp)) { props.closeAuction() }
                }
            }
        }
    }
}

/** O cronômetro: os segundos em segmentos e uma barra que encolhe com o tempo. */
@Composable
private fun Clock(secs: Int, fraction: Float) {
    Column(
        Modifier.fillMaxWidth().background(C.lcd, RoundedCornerShape(8.dp))
            .drawBehind { drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(C.lcdInk.copy(alpha = .3f), Color.Transparent), endY = 10f)) }
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(
            "%02d".format(secs), Modifier.semantics { contentDescription = "$secs" },
            style = TextStyle(fontFamily = F.visor, fontSize = fixed(88f), color = C.lcdInk),
        )
        Box(Modifier.fillMaxWidth().height(8.dp)) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().background(C.lcdInk))
        }
    }
}

@Composable
private fun SoldPart(m: AppModel, s: MatchState) {
    val props = m.props
    val a = props.auction ?: return
    val winner = a.winner?.let { s.player(it) }
    if (winner == null) {
        BasicText(stringResource(R.string.sold_tap), style = sheetLine.copy(color = C.sheetInk, fontSize = fixed(19f), fontWeight = FontWeight.Bold))
        a.message?.let { BasicText(it, Modifier.padding(top = 8.dp), style = sheetLine.copy(color = C.danger)) }
        props.keyedInAuction(m).forEach { card ->
            val name = s.player(card)?.name ?: return@forEach
            SheetButton(stringResource(R.string.keyed_button, name)) { m.keyedCard(card) }
        }
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        CardTag(winner.card, w = 30.dp, h = 21.dp)
        BasicText(winner.name, Modifier.padding(start = 10.dp).weight(1f), style = sheetTitle.copy(fontSize = fixed(20f)))
        LcdChip(formatMoney(winner.balance), negative = winner.balance < 0, size = 22f)
    }
    BasicText(stringResource(R.string.auction_type), Modifier.padding(top = 8.dp), style = sheetLine)
    val e = props.auctionValue(a)
    val shown = if (a.keys.isEmpty()) "0" else formatMoney(e.total) + if (e.pending.isNotEmpty()) " " + e.pending else ""
    Box(Modifier.fillMaxWidth().padding(top = 8.dp).background(C.lcd, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 4.dp), contentAlignment = Alignment.CenterEnd) {
        BasicText(shown, style = TextStyle(fontFamily = F.visor, fontSize = fixed(44f), color = C.lcdInk))
    }
    a.message?.let { BasicText(it, Modifier.padding(top = 8.dp), style = sheetLine.copy(color = C.danger)) }
    listOf(listOf("7", "8", "9"), listOf("4", "5", "6"), listOf("1", "2", "3"), listOf(".", "0", "⌫"), listOf("K", "M")).forEach { row ->
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            row.forEach { k ->
                Box(
                    Modifier.weight(1f).height(50.dp).background(C.key, RoundedCornerShape(9.dp)).border(1.dp, C.keyShadow, RoundedCornerShape(9.dp))
                        .clickable(role = Role.Button) { props.auctionKey(k) },
                    contentAlignment = Alignment.Center,
                ) { BasicText(k, style = sheetTitle.copy(fontSize = fixed(22f), color = C.keyInk)) }
            }
            if (row.size == 2) Spacer(Modifier.weight(1f))
        }
    }
    SheetButton(stringResource(R.string.confirm_btn), Modifier.padding(top = 8.dp), tone = Tone.STRONG, enabled = a.keys.isNotEmpty()) { props.confirmAuction() }
}

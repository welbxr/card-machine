package io.github.welbxr.cardmachine.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Uma tecla de plástico: relevo, sulco em volta, e afunda 2dp ao toque (A Regra da Tecla que Afunda).
 * looksOff deixa a tecla com cara de inativa sem impedir o toque: Confirmar diz o que falta.
 */
@Composable
fun PlasticKey(
    modifier: Modifier,
    shape: Shape,
    onClick: () -> Unit,
    enabled: Boolean = true,
    looksOff: Boolean = !enabled,
    label: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val down = pressed && enabled
    Box(
        modifier
            .background(C.groove.copy(alpha = .35f), shape)
            .padding(1.5.dp),
    ) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = if (down) 2.dp else 0.dp)
                .shadow(if (down) 0.5.dp else 3.dp, shape, clip = false)
                .background(
                    if (looksOff) Brush.verticalGradient(listOf(C.keyOff, C.keyOff))
                    else Brush.verticalGradient(listOf(Color(0xFFFAF7F0), C.key, C.key, Color(0xFFE3DDD0))),
                    shape,
                )
                .border(1.dp, C.keyShadow, shape)
                .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
                .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/** A etiqueta do Cartão: a cor do Jogador, com contorno interno fino; sem Cartão, tracejada. */
@Composable
fun CardTag(card: Int?, modifier: Modifier = Modifier, w: Dp = 34.dp, h: Dp = 24.dp, faded: Boolean = false) {
    val shape = RoundedCornerShape(4.dp)
    if (card == null) {
        Canvas(modifier.size(w, h)) {
            drawRoundRect(C.lcdInk, cornerRadius = CornerRadius(4.dp.toPx()), style = Stroke(1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))))
        }
    } else {
        Box(
            modifier.size(w, h).alpha(if (faded) .35f else 1f).background(C.card(card), shape)
                .border(1.dp, Color.Black.copy(alpha = .22f), shape),
        )
    }
}

/** O triângulo do Pagador (−) ou do Recebedor (+): A Regra do Sinal. */
@Composable
fun SignTriangle(plus: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.size(30.dp, 26.dp)) {
        val s = size.width / 30f
        val tri = Path().apply { moveTo(15 * s, 2 * s); lineTo(28 * s, 24 * s); lineTo(2 * s, 24 * s); close() }
        drawPath(tri, if (plus) C.receive else C.pay)
        val st = Stroke(2.6f * s, cap = StrokeCap.Round)
        if (plus) {
            drawLine(Color.White, Offset(15 * s, 11 * s), Offset(15 * s, 20 * s), st.width, StrokeCap.Round)
            drawLine(Color.White, Offset(10.5f * s, 15.5f * s), Offset(19.5f * s, 15.5f * s), st.width, StrokeCap.Round)
        } else {
            drawLine(Color.White, Offset(10.5f * s, 16.5f * s), Offset(19.5f * s, 16.5f * s), st.width, StrokeCap.Round)
        }
    }
}

enum class Icon { LOCK, SWAP, CHECK, PASS, GO, UP, DOWN, CLOSE, PADLOCK }

/** Ícones de traço de 2dp com pontas redondas; a flecha do Início tem ponta cheia e cauda em V. */
@Composable
fun KeyIcon(icon: Icon, modifier: Modifier = Modifier, color: Color = C.keyInk) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = 2.4.dp.toPx()
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (icon) {
            Icon.LOCK -> {
                val r = minOf(w, h) * .38f
                drawCircle(color, r, style = stroke)
                drawLine(color, Offset(w / 2 - r * .7f, h / 2 - r * .7f), Offset(w / 2 + r * .7f, h / 2 + r * .7f), sw, StrokeCap.Round)
            }
            Icon.SWAP -> {
                val a = w * .32f
                val b = w * .68f
                drawPath(Path().apply { moveTo(a, h * .85f); lineTo(a, h * .15f); moveTo(a - w * .15f, h * .3f); lineTo(a, h * .15f); lineTo(a + w * .15f, h * .3f) }, color, style = stroke)
                drawPath(Path().apply { moveTo(b, h * .15f); lineTo(b, h * .85f); moveTo(b - w * .15f, h * .7f); lineTo(b, h * .85f); lineTo(b + w * .15f, h * .7f) }, color, style = stroke)
            }
            Icon.CHECK -> drawPath(Path().apply { moveTo(w * .15f, h * .52f); lineTo(w * .4f, h * .78f); lineTo(w * .86f, h * .24f) }, color, style = Stroke(sw * 1.3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            Icon.PASS -> drawPath(Path().apply { moveTo(w * .12f, h / 2); lineTo(w * .86f, h / 2); moveTo(w * .58f, h * .2f); lineTo(w * .88f, h / 2); lineTo(w * .58f, h * .8f) }, color, style = stroke)
            Icon.GO -> {
                val s = w / 48f
                val y = h / 2
                drawPath(Path().apply { moveTo(2 * s, y); lineTo(15 * s, y - 7.5f * s); lineTo(15 * s, y + 7.5f * s); close() }, color)
                drawLine(color, Offset(14 * s, y), Offset(34 * s, y), 3.2f * s, StrokeCap.Round)
                drawPath(Path().apply { moveTo(30 * s, y); lineTo(46.5f * s, y - 8.5f * s); lineTo(39.5f * s, y); lineTo(46.5f * s, y + 8.5f * s); close() }, color)
            }
            Icon.UP -> drawPath(Path().apply { moveTo(w * .2f, h * .65f); lineTo(w / 2, h * .32f); lineTo(w * .8f, h * .65f) }, color, style = stroke)
            Icon.DOWN -> drawPath(Path().apply { moveTo(w * .2f, h * .35f); lineTo(w / 2, h * .68f); lineTo(w * .8f, h * .35f) }, color, style = stroke)
            Icon.CLOSE -> {
                drawLine(color, Offset(w * .27f, h * .27f), Offset(w * .73f, h * .73f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * .73f, h * .27f), Offset(w * .27f, h * .73f), sw, StrokeCap.Round)
            }
            Icon.PADLOCK -> {
                val top = h * .46f
                drawRoundRect(color, Offset(w * .22f, top), Size(w * .56f, h * .4f), CornerRadius(w * .07f), style = stroke)
                drawPath(Path().apply {
                    moveTo(w * .33f, top); lineTo(w * .33f, h * .32f)
                    arcTo(Rect(w * .33f, h * .14f, w * .67f, h * .5f), 180f, 180f, false)
                    lineTo(w * .67f, top)
                }, color, style = stroke)
                drawCircle(color, sw * .9f, Offset(w / 2, top + h * .18f))
            }
        }
    }
}

/** A tecla basculante O/I das Configurações. */
@Composable
fun Rocker(on: Boolean, onChange: (Boolean) -> Unit, label: String) {
    // desenhado direto no Canvas: sombra de elevação e transparência escureciam uma metade sobre o fundo desfocado
    Canvas(
        Modifier.size(78.dp, 42.dp)
            .toggleable(on, remember { MutableInteractionSource() }, null, role = Role.Switch, onValueChange = onChange)
            .semantics { contentDescription = label },
    ) {
        val u = 1.dp.toPx()
        drawRoundRect(C.switchFrame, cornerRadius = CornerRadius(8 * u))
        drawRect(Color.Black.copy(alpha = .45f), Offset(4 * u, 4 * u), Size(70 * u, 3 * u))
        listOf(false, true).forEach { side ->
            val up = side == on
            val left = if (side) 39 * u else 4 * u
            val big = 5 * u
            val small = 2 * u
            val half = Path().apply {
                addRoundRect(
                    RoundRect(
                        Rect(Offset(left, 4 * u), Size(35 * u, 34 * u)),
                        topLeft = CornerRadius(if (side) small else big), bottomLeft = CornerRadius(if (side) small else big),
                        topRight = CornerRadius(if (side) big else small), bottomRight = CornerRadius(if (side) big else small),
                    ),
                )
            }
            if (up) {
                translate(if (side) u else -u, 3 * u) { drawPath(half, Color.Black.copy(alpha = .55f)) }
                drawPath(half, Brush.verticalGradient(listOf(C.switchKey, Color(0xFFDDD6C7)), 4 * u, 38 * u))
                drawRect(Color.White, Offset(left + 3 * u, 5 * u), Size(29 * u, 1.5f * u))
            } else {
                // a metade apertada: mais escura, mesmo tom do protótipo com 62% sobre o aro
                drawPath(half, Brush.verticalGradient(listOf(Color(0xFF85817A), Color(0xFF908B83)), 4 * u, 38 * u))
                drawRect(Color.Black.copy(alpha = .28f), Offset(left, 4 * u), Size(35 * u, 3 * u))
            }
            val ink = if (up) Color(0xFF23211D) else Color(0xFF23211D).copy(alpha = .62f)
            val c = Offset(left + 17.5f * u, 21 * u)
            val k = if (up) 1f else .9f
            if (side) {
                drawLine(ink, Offset(c.x, c.y - 6.2f * k * u), Offset(c.x, c.y + 6.2f * k * u), 2.6f * k * u, StrokeCap.Round)
            } else {
                drawCircle(ink, 5.6f * k * u, c, style = Stroke(2.4f * k * u))
            }
        }
    }
}

/** Uma folha clara que sobe de baixo: título, escolhas, e Voltar por último. */
@Composable
fun SheetBox(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth()
            .background(C.sheet, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 18.dp),
        content = content,
    )
}

@Composable
fun SheetTitle(text: String) {
    BasicText(text, Modifier.padding(bottom = 14.dp), style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 29.sp, color = C.sheetInk))
}

@Composable
fun SheetText(text: String, modifier: Modifier = Modifier, color: Color = C.sheetInkWeak) {
    BasicText(text, modifier.padding(bottom = 12.dp), style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 22.sp, color = color))
}

enum class Tone { PLAIN, STRONG, DANGER, LIGHT }

@Composable
fun SheetButton(text: String, modifier: Modifier = Modifier, tone: Tone = Tone.PLAIN, enabled: Boolean = true, onClick: () -> Unit) {
    val (bg, ink) = when (tone) {
        Tone.PLAIN -> C.sheetButton to C.sheetInk
        Tone.STRONG -> Color(0xFF17201C) to Color.White
        Tone.DANGER -> C.danger to Color.White
        Tone.LIGHT -> C.key to C.keyInk
    }
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier.fillMaxWidth().padding(top = 8.dp).height(58.dp).alpha(if (enabled) 1f else .4f)
            .background(bg, shape).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = TextStyle(fontFamily = F.archivo, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = ink, textAlign = TextAlign.Center))
    }
}

/** Um pedaço de visor LCD dentro de uma folha: o Saldo no painel de Saldos e no resultado. */
@Composable
fun LcdChip(text: String, negative: Boolean = false, size: Float = 26f) {
    Box(
        Modifier.background(C.lcd, RoundedCornerShape(4.dp))
            .drawBehind { drawRect(Brush.verticalGradient(listOf(C.lcdInk.copy(alpha = .3f), Color.Transparent), endY = 8f)) }
            .padding(start = 9.dp, end = 9.dp, top = 3.dp, bottom = 1.dp),
    ) {
        BasicText(text, style = TextStyle(fontFamily = F.visor, fontSize = fixed(size), color = if (negative) C.pay else C.lcdInk))
    }
}

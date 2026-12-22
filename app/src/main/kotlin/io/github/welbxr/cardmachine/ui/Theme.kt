package io.github.welbxr.cardmachine.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.github.welbxr.cardmachine.R

/** As cores do DESIGN.md. */
object C {
    val bodyLight = Color(0xFFB4BABD)
    val body = Color(0xFFA1A8AC)
    val bodyDark = Color(0xFF959CA1)
    val bodyInk = Color(0xFF23262A)
    val groove = Color(0xFF7A8186)
    val frame = Color(0xFF6D7479)
    val frameLine = Color(0xFFC9CECF)
    val key = Color(0xFFF1EDE4)
    val keyInk = Color(0xFF23211D)
    val keyShadow = Color(0xFFCBC4B5)
    val keyOff = Color(0xFFDEDAD1)
    val keyOffInk = Color(0xFF8F897C)
    val lcd = Color(0xFFCBD8B4)
    val lcdInk = Color(0xFF17231A)
    val pay = Color(0xFFB3243C)
    val receive = Color(0xFF1D8A3A)
    val sheet = Color(0xFFF6F7F4)
    val sheetInk = Color(0xFF17201C)
    val sheetButton = Color(0xFFDFE4DD)
    val danger = Color(0xFFB5271A)
    val sheetInkWeak = Color(0xFF4A564F)
    val choice = Color(0xFF12A14A)
    val switchFrame = Color(0xFF2B2F33)
    val switchKey = Color(0xFFF7F3EA)
    val switchDown = Color(0xFFBDB6A8)
    val paper = Color(0xFFF8F6F0)
    val paperEdge = Color(0xFFEEEBE3)
    val paperInk = Color(0xFF2A2724)
    val paperInkWeak = Color(0xFF5E5850)
    val paperButton = Color(0xFFEBE7DC)
    val paperButtonShadow = Color(0xFFD3CCBB)
    val undoYellow = Color(0xFFFFD84D)

    /** As 6 cores dos Cartões e a tinta de cada uma, na ordem dos chips. */
    val cards = listOf(
        Color(0xFFFFFF00) to Color(0xFF2A2400),
        Color(0xFF0400FF) to Color(0xFFFFFFFF),
        Color(0xFF00B5B5) to Color(0xFF002626),
        Color(0xFF40D110) to Color(0xFF0B2602),
        Color(0xFF9728AF) to Color(0xFFFFFFFF),
        Color(0xFFE87000) to Color(0xFF2B1500),
    )

    /** as cores dos grupos no título de posse; aeroportos e serviços usam o azul do desenho */
    private val groups = mapOf(
        "brown" to Color(0xFFA2603B), "light_blue" to Color(0xFF5EC4EC), "pink" to Color(0xFFDC2A8F), "orange" to Color(0xFFF39018),
        "red" to Color(0xFFE23D2B), "yellow" to Color(0xFFFBE91F), "green" to Color(0xFF12A14A), "dark_blue" to Color(0xFF1769C4),
    )
    fun group(g: String?): Color = groups[g] ?: Color(0xFF3555B8)
    val deedPaper = Color(0xFFF6F5F0)
    val deedInk = Color(0xFF141414)
    val stamp = Color(0xFFB01D12)
    val house = Color(0xFF12A14A)
    val houseLine = Color(0xFF0A4F24)
    val hotel = Color(0xFFD62A1D)
    val hotelLine = Color(0xFF6E1109)

    fun card(id: Int) = cards[id - 1].first
    fun cardInk(id: Int) = cards[id - 1].second

    val bodyBrush = Brush.linearGradient(
        0f to bodyLight, .45f to body, 1f to bodyDark,
        start = androidx.compose.ui.geometry.Offset(0f, 0f),
        end = androidx.compose.ui.geometry.Offset(400f, 1100f),
    )
}

object F {
    val visor = FontFamily(Font(R.font.visor14))

    @OptIn(ExperimentalTextApi::class)
    val archivo = FontFamily(
        listOf(400, 500, 600, 700, 800).map { w ->
            Font(R.font.archivo, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
        },
    )
    /** o título de posse */
    @OptIn(ExperimentalTextApi::class)
    val deed = FontFamily(
        listOf(400, 500, 600, 700, 800).map { w ->
            Font(R.font.kumbh_sans, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
        },
    )
    val courier = FontFamily(Font(R.font.courier_prime), Font(R.font.courier_prime_bold, FontWeight.Bold))
}

/** Tamanho de letra fixo em dp: o visor e as teclas não mudam com a fonte do sistema (Regra do Visor Elástico). */
@Composable
fun fixed(px: Float): TextUnit = with(LocalDensity.current) { px.dp.toSp() }

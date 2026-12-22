package io.github.welbxr.cardmachine.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs

enum class Swipe { UP, DOWN, LEFT, RIGHT }

/** A direção de um arrasto, quando um eixo domina o outro; na diagonal, nenhuma. */
private fun directionOf(d: Offset): Swipe? = when {
    abs(d.x) > abs(d.y) * 1.2f -> if (d.x > 0) Swipe.RIGHT else Swipe.LEFT
    abs(d.y) > abs(d.x) * 1.2f -> if (d.y > 0) Swipe.DOWN else Swipe.UP
    else -> null
}

/**
 * Um arrasto vale ao passar de 40 dp, ainda com o dedo na tela, ou ao soltar num gesto rápido.
 * [onSwipe] devolve se usou a direção. Com [beforeChildren], o arrasto é visto antes das teclas e as impede
 * de valer; sem ele, um arrasto que um filho já usou (uma lista rolando) é ignorado.
 */
fun Modifier.swipe(beforeChildren: Boolean = false, onSwipe: (Swipe) -> Boolean): Modifier = pointerInput(beforeChildren) {
    val pass = if (beforeChildren) PointerEventPass.Initial else PointerEventPass.Main
    val far = 40.dp.toPx()
    val fast = 450.dp.toPx() // por segundo
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = pass)
        val tracker = VelocityTracker().apply { addPosition(down.uptimeMillis, down.position) }
        var total = Offset.Zero
        var dragging = false
        var done = false
        while (true) {
            val ch = awaitPointerEvent(pass).changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
            if (!beforeChildren && !dragging && ch.isConsumed) return@awaitEachGesture
            tracker.addPosition(ch.uptimeMillis, ch.position)
            if (!ch.pressed) break
            total += ch.positionChange()
            if (!dragging && total.getDistance() > viewConfiguration.touchSlop) dragging = true
            if (!dragging) continue
            ch.consume()
            if (!done && total.getDistance() > far) directionOf(total)?.let { done = onSwipe(it) }
        }
        if (dragging && !done) {
            val v = tracker.calculateVelocity()
            if (Offset(v.x, v.y).getDistance() > fast) directionOf(total)?.let { onSwipe(it) }
        }
    }
}

/**
 * Fecha um painel que rola quando o arrasto passa do fim da rolagem: [down] verdadeiro fecha ao puxar para baixo
 * estando no topo; falso, ao empurrar para cima estando no fim. Vale para listas mais curtas que a tela.
 */
fun Modifier.closeOnOverscroll(down: Boolean, onClose: () -> Unit): Modifier = composed {
    val far = with(LocalDensity.current) { 40.dp.toPx() }
    val fast = with(LocalDensity.current) { 450.dp.toPx() }
    val sign = if (down) 1f else -1f
    val connection = remember(down, onClose) {
        object : NestedScrollConnection {
            var pulled = 0f
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                if (consumed.y != 0f) pulled = 0f
                if (available.y * sign > 0) {
                    pulled += abs(available.y)
                    if (pulled > far) { pulled = 0f; onClose() }
                }
                return Offset.Zero
            }
            override suspend fun onPreFling(available: Velocity): Velocity { pulled = 0f; return Velocity.Zero }
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (consumed.y == 0f && available.y * sign > fast) onClose()
                return Velocity.Zero
            }
        }
    }
    nestedScroll(connection)
}

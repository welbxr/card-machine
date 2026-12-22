package io.github.welbxr.cardmachine.rules

/** Os 6 Cartões, identificados pela cor, de 1 (amarelo) a 6 (laranja). */
object CardIds {
    val ALL = 1..6
}

/** O UID do chip em hexadecimal maiúsculo, sem separadores. */
fun uidHex(bytes: ByteArray): String = bytes.joinToString("") { "%02X".format(it) }

/**
 * Chips que mudam de UID a cada leitura, como os cartões de banco por aproximação:
 * vazios, ou de 4 bytes começando em 08 (#2).
 */
fun isRandomUid(bytes: ByteArray): Boolean = bytes.isEmpty() || (bytes.size == 4 && bytes[0] == 0x08.toByte())

/**
 * O cadastro dos Cartões no celular: qual chip (UID) é cada cor (#16).
 * Um chip só pode estar numa cor; trocar o chip de uma cor esquece o anterior (#20).
 */
data class CardRegistry(val uids: Map<Int, String> = emptyMap()) {
    fun cardOf(uid: String): Int? = uids.entries.firstOrNull { it.value == uid }?.key
    val complete: Boolean get() = CardIds.ALL.all { it in uids }
    fun assign(card: Int, uid: String): CardRegistry {
        require(card in CardIds.ALL)
        return CardRegistry(uids.filterValues { it != uid } + (card to uid))
    }
    fun forget(card: Int) = CardRegistry(uids - card)
}

/** Por que um nome não serve, ou null quando serve. others: os outros nomes da Partida. */
enum class NameProblem { MISSING, REPEATED }

fun cleanName(name: String): String = name.replace(Regex("[<>&\"\\n]"), "").take(Limits.NAME_MAX)

fun nameProblem(name: String, others: List<String>): NameProblem? {
    val n = name.trim()
    if (n.isEmpty()) return NameProblem.MISSING
    if (others.any { it.trim().equals(n, ignoreCase = true) }) return NameProblem.REPEATED
    return null
}

/** O que impede começar a Partida (#18), ou null quando já pode. */
enum class StartProblem { FEW_CARDS, BAD_NAMES }

fun startProblem(players: List<PlayerSetup>): StartProblem? {
    if (players.size < Limits.MIN_PLAYERS) return StartProblem.FEW_CARDS
    val bad = players.withIndex().any { (i, p) -> nameProblem(p.name, players.filterIndexed { k, _ -> k != i }.map { it.name }) != null }
    return if (bad) StartProblem.BAD_NAMES else null
}

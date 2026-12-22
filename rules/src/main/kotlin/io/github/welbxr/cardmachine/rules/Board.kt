package io.github.welbxr.cardmachine.rules

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
enum class Kind {
    @SerialName("lot") LOT,
    @SerialName("airport") AIRPORT,
    @SerialName("utility") UTILITY,
}

/**
 * Uma Propriedade do tabuleiro, lida do board.json (#15): o nome e os valores do título de posse.
 * rent de um terreno: sem construção, 1 a 4 casas e o hotel; de um aeroporto: com 1 a 4 aeroportos do dono.
 */
@Serializable
data class Property(
    val id: Int,
    val name: String,
    val kind: Kind,
    val group: String? = null,
    val rent: List<Long> = emptyList(),
    val mortgage: Long,
    val house: Long = 0,
    val icon: String? = null,
) {
    /** o preço de compra é sempre o dobro do Valor da Hipoteca (#3) */
    val price: Long get() = 2 * mortgage

    /** os 10% da hipoteca: o que se paga para manter hipotecada uma Propriedade recebida numa Proposta */
    val interest: Long get() = Math.round(mortgage / 10.0)

    /** quitar a hipoteca custa o valor dela mais 10% (#9) */
    val payoff: Long get() = mortgage + interest
}

@Serializable
private data class BoardFile(val version: Int, val properties: List<Property>)

object Board {
    val properties: List<Property> by lazy {
        val text = Board::class.java.getResourceAsStream("/board.json")!!.bufferedReader().use { it.readText() }
        Json { ignoreUnknownKeys = true }.decodeFromString(BoardFile.serializer(), text).properties
    }

    operator fun get(id: Int): Property = properties[id - 1]

    /** as Propriedades do mesmo grupo de cor; aeroportos e serviços formam grupo pelo tipo */
    fun groupOf(p: Property): List<Property> =
        if (p.group != null) properties.filter { it.group == p.group } else properties.filter { it.kind == p.kind }

    /** soma dos dados vezes o fator: 40K com um serviço, 100K com os dois (#7) */
    const val UTILITY_ONE = 40_000L
    const val UTILITY_BOTH = 100_000L

    /** a Partida rápida sorteia 2 Propriedades para cada Jogador (#19) */
    const val QUICK_DRAW = 2
}

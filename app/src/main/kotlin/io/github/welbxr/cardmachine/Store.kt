package io.github.welbxr.cardmachine

import android.content.Context
import android.util.AtomicFile
import io.github.welbxr.cardmachine.rules.CardRegistry
import io.github.welbxr.cardmachine.rules.MatchFile
import org.json.JSONObject
import java.io.File

/**
 * O que fica no celular: a Partida (sequência de ações, ADR 0001), o cadastro dos Cartões e os sons.
 * Cada arquivo é regravado inteiro e de forma atômica.
 */
class Store(context: Context) {
    private val matchFile = AtomicFile(File(context.filesDir, "match.json"))
    private val cardsFile = AtomicFile(File(context.filesDir, "cards.json"))
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun loadMatch(): MatchFile? = read(matchFile)?.let { runCatching { MatchFile.decode(it) }.getOrNull() }

    fun saveMatch(match: MatchFile?) {
        if (match == null) matchFile.delete() else write(matchFile, match.encode())
    }

    fun loadCards(): CardRegistry {
        val text = read(cardsFile) ?: return CardRegistry()
        val uids = runCatching { JSONObject(text).getJSONObject("uids") }.getOrNull() ?: return CardRegistry()
        return CardRegistry(uids.keys().asSequence().associate { it.toInt() to uids.getString(it) })
    }

    fun saveCards(registry: CardRegistry) {
        val uids = JSONObject().apply { registry.uids.forEach { (card, uid) -> put(card.toString(), uid) } }
        write(cardsFile, JSONObject().put("version", 1).put("uids", uids).toString())
    }

    /** Jogadores em "Usar sem Cartão" (#20): vale até um chip novo entrar na cor. */
    fun noCard(): Set<Int> = prefs.getStringSet("no_card", emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()
    fun setNoCard(cards: Set<Int>) = prefs.edit().putStringSet("no_card", cards.map { it.toString() }.toSet()).apply()

    fun sound(key: String): Boolean = prefs.getBoolean(key, true)
    fun setSound(key: String, on: Boolean) = prefs.edit().putBoolean(key, on).apply()

    private fun read(file: AtomicFile): String? =
        if (!file.baseFile.exists()) null else runCatching { file.readFully().decodeToString() }.getOrNull()

    private fun write(file: AtomicFile, text: String) {
        val out = file.startWrite()
        try {
            out.write(text.encodeToByteArray())
            file.finishWrite(out)
        } catch (e: Exception) {
            file.failWrite(out)
            throw e
        }
    }
}

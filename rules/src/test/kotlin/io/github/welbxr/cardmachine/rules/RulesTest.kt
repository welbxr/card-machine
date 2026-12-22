package io.github.welbxr.cardmachine.rules

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RulesTest {
    private val players = listOf(PlayerSetup(1, "Ana"), PlayerSetup(2, "Beto"), PlayerSetup(3, "Caio"))
    private fun match() = MatchFile.start(players, 0)

    private fun typed(vararg keys: String): Entry = keys.fold(Entry()) { e, k -> Machine.key(e, k).first }

    @Test
    fun formatsLikeTheMachine() {
        assertEquals("15M", formatMoney(15_000_000))
        assertEquals("1.75M", formatMoney(1_750_000))
        assertEquals("500K", formatMoney(500_000))
        assertEquals("-300K", formatMoney(-300_000))
        assertEquals("0", formatMoney(0))
        assertEquals("8.42M", formatMoney(8_420_000))
    }

    @Test
    fun keysBuildTheValue() {
        assertEquals(1_750_000, typed("1", "M", "7", "5", "0", "K").total)
        assertEquals(1_500_000, typed("1", ".", "5", "M").total)
        assertEquals("12", typed("1", "2").pending)
        // no máximo 3 dígitos inteiros e 2 decimais antes de K ou M
        assertEquals("123", typed("1", "2", "3", "4").pending)
        assertEquals("1.25", typed("1", ".", "2", "5", "7").pending)
        // K sem número não entra
        assertEquals(emptyList(), typed("K").keys)
    }

    @Test
    fun hasNoLimitPerTransaction() {
        val e = typed("9", "9", "9", "M", "9", "9", "9", "M")
        assertEquals(1_998_000_000L, e.total)
    }

    @Test
    fun cardsFollowTheTurn() {
        val s = match().state()
        // o primeiro Cartão é de quem paga; o segundo, de quem recebe
        val (one, read) = Machine.tapCard(s, Entry(), 2)
        assertEquals(Outcome.Read(2), read)
        assertEquals(2, one.payer)
        // com um Cartão que não é da vez, o segundo tem de ser o da vez
        val (_, refused) = Machine.tapCard(s, one, 3)
        assertEquals(Outcome.Refused(Refusal.TurnOf("Ana")), refused)
        val (two, _) = Machine.tapCard(s, one, 1)
        assertEquals(2, two.payer)
        assertEquals(1, two.payee)
        assertEquals(Outcome.Refused(Refusal.TwoCardsAlready), Machine.tapCard(s, two, 3).second)
        assertEquals(Outcome.Refused(Refusal.NotInMatch), Machine.tapCard(s, Entry(), 6).second)
    }

    @Test
    fun confirmsAndPassesTheTurnWithBankruptcy() {
        var f = match()
        var s = f.state()
        val e = listOf("1", "6", "M").fold(Machine.tapCard(s, Entry(), 1).first) { acc, k -> Machine.key(acc, k).first }
        assertEquals(Missing.TypeValue, Machine.missing(s, Entry(payer = 1)))
        assertEquals("Ana" to -1_000_000L, Machine.goesNegative(s, e))
        f = f.plus(Machine.confirm(s, e, 1)!!)
        s = f.state()
        assertEquals(-1_000_000, s.player(1)!!.balance)
        f = f.plus(PassTurn(2))
        s = f.state()
        assertEquals(2, s.turn)
        assertEquals(listOf(2, 3), s.players.map { it.card })
        assertEquals("Ana", s.bankrupt.single().name)
        assertEquals(Outcome.Refused(Refusal.LeftMatch("Ana")), Machine.tapCard(s, Entry(), 1).second)
        val lines = f.statement()
        assertIs<StatementLine.TurnOf>(lines[0])
        assertIs<StatementLine.LeftMatch>(lines[1])
        assertIs<StatementLine.Entry>(lines[2])
    }

    @Test
    fun lastPlayerEndsTheMatch() {
        val two = MatchFile.start(players.take(2), 0)
        val f = two.plus(Transfer(1, null, 16_000_000, 1)).plus(PassTurn(2))
        assertEquals(EndKind.LAST_PLAYER, f.state().ended)
        assertIs<StatementLine.MatchEnd>(f.statement().first())
    }

    @Test
    fun goRewardGoesToTheTurn() {
        val s = match().state()
        val e = Machine.go(s, Entry())
        assertTrue(e.onlyReceive)
        assertEquals(Missing.TapCardOf("Ana"), Machine.missing(s, e))
        val (after, _) = Machine.tapCard(s, e, 1)
        assertEquals(1, after.payee)
        assertNull(Machine.missing(s, after))
        assertEquals(2_000_000, after.total)
        assertEquals(Outcome.Refused(Refusal.TurnOf("Ana")), Machine.tapCard(s, e, 2).second)
    }

    @Test
    fun undoOnlyTheLastActionOfTheTurn() {
        var f = match().plus(Transfer(1, 2, 1_000_000, 1))
        assertEquals(0, f.undoableIndex())
        f = f.undo(5)
        assertEquals(15_000_000, f.state().player(1)!!.balance)
        assertNull(f.undoableIndex())
        assertEquals(0, f.validTransactions())
        val g = match().plus(Transfer(1, 2, 1_000_000, 1)).plus(PassTurn(2))
        assertNull(g.undoableIndex())
        assertEquals(Entry(payer = 1, payee = 2, keys = listOf("1", "M")), Machine.reopen(Transfer(1, 2, 1_000_000, 1)))
        assertEquals(Entry(payee = 1, keys = listOf("+1750000")), Machine.reopen(Transfer(null, 1, 1_750_000, 1)))
    }

    @Test
    fun keyedPlayerIsMarked() {
        val s = match().state()
        val (e1, out) = Machine.tapCard(s, Entry(), 1, keyed = true)
        assertEquals(Outcome.Read(1), out)
        val e2 = listOf("5", "0", "0", "K").fold(Machine.tapCard(s, e1, 2).first) { acc, k -> Machine.key(acc, k).first }
        val t = Machine.confirm(s, e2, 9)!!
        assertEquals(listOf(1), t.keyed)
        assertEquals(setOf(1), Machine.reopen(t).keyed)
        assertEquals(emptySet(), Machine.remove(e2, payer = true).keyed)
        // arquivos antigos, sem o campo, continuam abrindo
        val old = """{"version":1,"setup":{"players":[{"card":1,"name":"Ana"},{"card":2,"name":"Beto"}],"startedAt":0},"actions":[{"type":"transfer","payer":1,"payee":2,"amount":10000,"at":1}]}"""
        assertEquals(emptyList(), (MatchFile.decode(old).actions.single() as Transfer).keyed)
    }

    @Test
    fun fileRoundTrips() {
        val f = match().plus(Transfer(1, null, 200_000, 3)).plus(PassTurn(4)).plus(Rename(2, "Bete", 5)).plus(EndMatch(6))
        val text = f.encode()
        assertTrue("\"version\":1" in text)
        assertEquals(f, MatchFile.decode(text))
        assertEquals("Bete", f.state().player(2)!!.name)
        assertEquals(EndKind.BY_RANKING, f.state().ended)
        assertEquals(listOf(2, 3), f.state().ranking().winners.map { it.card })
        assertEquals(6L, f.endedAt())
    }

    @Test
    fun registryAndUids() {
        var r = CardRegistry().assign(1, "04A1B2C3D4E5F6").assign(2, "04FFEEDDCCBBAA")
        assertEquals(2, r.cardOf("04FFEEDDCCBBAA"))
        // o chip que vai para outra cor sai da anterior (#20)
        r = r.assign(3, "04A1B2C3D4E5F6")
        assertNull(r.uids[1])
        assertEquals(3, r.cardOf("04A1B2C3D4E5F6"))
        assertTrue(isRandomUid(byteArrayOf(0x08, 1, 2, 3)))
        assertTrue(!isRandomUid(byteArrayOf(4, 1, 2, 3, 4, 5, 6)))
        assertEquals("04A1", uidHex(byteArrayOf(4, 0xA1.toByte())))
    }

    @Test
    fun namesAndStart() {
        assertEquals(NameProblem.REPEATED, nameProblem("ana ", listOf("Ana")))
        assertEquals(NameProblem.MISSING, nameProblem("  ", emptyList()))
        assertEquals(StartProblem.FEW_CARDS, startProblem(players.take(1)))
        assertEquals(StartProblem.BAD_NAMES, startProblem(listOf(PlayerSetup(1, "Ana"), PlayerSetup(2, "ANA"))))
        assertNull(startProblem(players))
        assertEquals("Maria Eduarda ", cleanName("Maria Eduarda <x>").take(14))
    }
}

package io.github.welbxr.cardmachine.rules

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PropertiesTest {
    private val players = listOf(PlayerSetup(1, "Ana"), PlayerSetup(2, "Beto"), PlayerSetup(3, "Caio"))
    private fun match(quick: Boolean = false) = MatchFile.start(players, 0, quick = quick)

    // Dallas (2) e o outro marrom (1); os aeroportos 3, 11; os serviços 8, 21
    private val brown1 = Board[1]
    private val dallas = Board[2]

    @Test
    fun boardHas28Properties() {
        assertEquals(28, Board.properties.size)
        assertEquals((1..28).toList(), Board.properties.map { it.id })
        assertEquals(22, Board.properties.count { it.kind == Kind.LOT })
        assertEquals(4, Board.properties.count { it.kind == Kind.AIRPORT })
        assertEquals(2, Board.properties.count { it.kind == Kind.UTILITY })
        assertEquals("Dallas", dallas.name)
        assertEquals(600_000, dallas.price)
        assertEquals(330_000, dallas.payoff)
        assertEquals(listOf(1, 2), Board.groupOf(dallas).map { it.id })
    }

    @Test
    fun buyingTakesThePriceAndGivesTheOwner() {
        val f = match().plus(Buy(1, 2, dallas.price, 1))
        val s = f.state()
        assertEquals(15_000_000 - 600_000, s.player(1)!!.balance)
        assertEquals(1, s.ownerOf(2))
        assertEquals(listOf(dallas), s.propertiesOf(1))
        assertEquals(27, s.bankProperties.size)
    }

    @Test
    fun rentFollowsTheCard() {
        var f = match().plus(Buy(2, 2, dallas.price, 1))
        assertEquals(40_000, f.state().rent(dallas))
        // grupo completo sem construção: o dobro
        f = f.plus(Buy(2, 1, brown1.price, 2))
        assertEquals(80_000, f.state().rent(dallas))
        f = f.plus(Build(2, 2, 0, 2, 2 * dallas.house, 3))
        assertEquals(600_000, f.state().rent(dallas))
        // hipotecada não cobra, mas conta para o grupo
        val g = match().plus(Buy(2, 2, dallas.price, 1)).plus(Buy(2, 1, brown1.price, 2)).plus(Mortgage(2, 1, true, brown1.mortgage, 3))
        assertEquals(0, g.state().rent(brown1))
        assertEquals(80_000, g.state().rent(dallas))
        // aeroportos pela quantidade e serviços pelos dados
        val a = match().plus(Buy(3, 3, Board[3].price, 1)).plus(Buy(3, 11, Board[11].price, 2)).plus(Buy(3, 8, Board[8].price, 3))
        assertEquals(500_000, a.state().rent(Board[3]))
        assertEquals(40_000L * 7, a.state().rent(Board[8], dice = 7))
        assertEquals(100_000L * 7, a.plus(Buy(3, 21, Board[21].price, 4)).state().rent(Board[8], dice = 7))
    }

    @Test
    fun rentGoesToTheVisorAndIntoTheStatement() {
        val f = match().plus(Buy(2, 2, dallas.price, 1))
        val s = f.state()
        val e = Machine.rent(s, Entry(), dallas)!!
        assertEquals(1, e.payer)
        assertEquals(2, e.payee)
        assertEquals(40_000, e.total)
        assertNull(Machine.missing(s, e))
        // com outra Transação no visor, não cobra
        assertNull(Machine.rent(s, Entry(payer = 1), dallas))
        val t = Machine.confirm(s, e, 5)!!
        assertEquals(2, t.rent)
        val line = f.plus(t).statement().first() as StatementLine.Entry
        assertEquals(Note.Rent(dallas, null), line.note)
        // o dono não cobra de si mesmo
        assertNull(Machine.rent(match().plus(Buy(1, 2, dallas.price, 1)).state(), Entry(), dallas))
    }

    @Test
    fun buildingNeedsTheWholeGroupWithoutMortgage() {
        var f = match().plus(Buy(1, 2, dallas.price, 1))
        assertEquals(BuildProblem.NOT_WHOLE_GROUP, f.state().buildProblem(dallas))
        f = f.plus(Buy(1, 1, brown1.price, 2)).plus(Mortgage(1, 1, true, brown1.mortgage, 3))
        assertEquals(BuildProblem.GROUP_MORTGAGED, f.state().buildProblem(dallas))
        f = f.plus(Mortgage(1, 1, false, brown1.payoff, 4))
        assertNull(f.state().buildProblem(dallas))
        val s = f.state()
        // 4 casas e o hotel: o hotel conta como a quinta; vender devolve a metade
        assertEquals(5 * 500_000L, s.buildAmount(dallas, 0, 5))
        assertEquals(500_000L / 2, s.buildAmount(dallas, 5, 4))
        val before = s.player(1)!!.balance
        val g = f.plus(Build(1, 2, 0, 5, s.buildAmount(dallas, 0, 5), 5))
        assertEquals(before - 2_500_000, g.state().player(1)!!.balance)
        assertEquals(5, g.state().housesOn(2))
        assertTrue(g.state().groupBuilt(brown1))
        // na Partida rápida, o hotel vem depois de 3 casas
        val q = MatchFile(setup = MatchSetup(players, 0, quick = true))
        assertEquals(4 * 500_000L, q.state().buildAmount(dallas, 0, 5))
    }

    @Test
    fun bankruptcyReturnsPropertiesClean() {
        val f = match().plus(Buy(1, 2, dallas.price, 1)).plus(Buy(1, 1, brown1.price, 2))
            .plus(Build(1, 2, 0, 1, dallas.house, 3)).plus(Transfer(1, null, 20_000_000, 4)).plus(PassTurn(5))
        val s = f.state()
        assertEquals(listOf("Ana"), s.bankrupt.map { it.name })
        assertTrue(s.owners.isEmpty())
        assertTrue(s.houses.isEmpty())
    }

    @Test
    fun undoReachesEveryPropertyAction() {
        val base = match().plus(Buy(1, 2, dallas.price, 1))
        assertEquals(0, base.undoableIndex())
        val undone = base.undo(9)
        assertNull(undone.state().ownerOf(2))
        assertEquals(15_000_000, undone.state().player(1)!!.balance)
        assertNull(undone.undoableIndex())
        val line = undone.statement().first() as StatementLine.Entry
        assertEquals(9L, line.undoneAt)
        // o sorteio da Partida rápida não se desfaz
        assertNull(MatchFile.start(players, 0, quick = true, random = Random(1)).undoableIndex())
    }

    @Test
    fun quickMatchDrawsTwoEachAndEndsAtSecondBankruptcy() {
        val f = MatchFile.start(players, 0, quick = true, random = Random(7))
        val s = f.state()
        assertTrue(s.quick)
        assertEquals(6, s.owners.size)
        players.forEach { p ->
            val mine = s.propertiesOf(p.card)
            assertEquals(2, mine.size)
            assertEquals(15_000_000 - mine.sumOf { it.price }, s.player(p.card)!!.balance)
        }
        val g = f.plus(Transfer(1, null, 20_000_000, 1)).plus(PassTurn(2))
            .plus(Transfer(2, null, 20_000_000, 3)).plus(PassTurn(4))
        assertEquals(EndKind.QUICK, g.state().ended)
        assertEquals(listOf(3), g.state().ranking().winners.map { it.card })
    }

    @Test
    fun worthCountsPropertiesMortgagesAndHouses() {
        val f = match().plus(Buy(1, 2, dallas.price, 1)).plus(Buy(1, 1, brown1.price, 2))
            .plus(Build(1, 2, 0, 2, 2 * dallas.house, 3)).plus(Mortgage(1, 1, true, 0, 4))
        val w = f.state().worth(1)
        assertEquals(15_000_000 - 1_200_000 - 1_000_000, w.money)
        assertEquals(600_000, w.properties)
        assertEquals(300_000, w.mortgaged)
        assertEquals(1_000_000, w.houses)
        // Ana tem menos dinheiro, mas o patrimônio vence
        val r = f.plus(EndMatch(5)).state().ranking()
        assertEquals(listOf(2, 3), r.winners.map { it.card })
        assertEquals(14_700_000, r.active.last().second.total)
    }

    @Test
    fun tradeMovesPropertiesMoneyAndMortgages() {
        val f = match().plus(Buy(1, 2, dallas.price, 1)).plus(Buy(2, 1, brown1.price, 2)).plus(Mortgage(2, 1, true, brown1.mortgage, 3))
        val s = f.state()
        // Ana entrega Dallas e 100K; Beto entrega a marrom hipotecada; Ana paga só os 10%
        val d = TradeDraft(1, 2, give = setOf(2), take = setOf(1), turnMoney = 100_000)
        assertNull(s.tradeProblem(d, 3))
        assertEquals(100_000 + brown1.interest, s.tradeOut(d, 1))
        val g = f.plus(s.trade(d, 4))
        val t = g.state()
        assertEquals(2, t.ownerOf(2))
        assertEquals(1, t.ownerOf(1))
        assertTrue(1 in t.mortgaged)
        assertEquals(15_000_000 - 600_000 - 100_000 - 30_000, t.player(1)!!.balance)
        // quitando, a hipoteca sai
        val h = f.plus(s.trade(d.copy(full = mapOf(1 to true)), 4)).state()
        assertFalse(1 in h.mortgaged)
        // as regras da Proposta
        assertEquals(TradeProblem.NoProperty, s.tradeProblem(TradeDraft(1, 2, turnMoney = 100_000, otherMoney = 50_000), 3))
        assertEquals(TradeProblem.TooLittle("Ana"), s.tradeProblem(TradeDraft(1, 2, take = setOf(1)), 3))
        assertIs<TradeProblem.NoBalance>(s.tradeProblem(d.copy(turnMoney = 50_000_000), 3))
        assertEquals(TradeProblem.NoAttemptsLeft, s.tradeProblem(d, 0))
        // o Extrato diz quem pagou a diferença
        val line = g.statement().first() as StatementLine.Entry
        assertEquals("Ana", line.payerName)
        assertEquals("Beto", line.payeeName)
        assertEquals(100_000, line.amount)
        assertIs<Note.Traded>(line.note)
        // desfazer volta tudo
        assertEquals(s, g.undo(5).state())
    }

    @Test
    fun auctionRefusals() {
        val f = match().plus(Transfer(3, null, 14_900_000, 1)).plus(PassTurn(2))
        val s = f.state()
        assertEquals(AuctionProblem.BelowMinimum, s.auctionProblem(2, 40_000))
        assertEquals(AuctionProblem.NoBalance("Caio", 100_000), s.auctionProblem(3, 200_000))
        assertNull(s.auctionProblem(2, 50_000))
        val sold = f.plus(Buy(2, 5, 50_000, 3, BuyVia.AUCTION))
        assertEquals(2, sold.state().ownerOf(5))
        assertEquals(Note.Bought(Board[5], BuyVia.AUCTION), (sold.statement().first() as StatementLine.Entry).note)
    }

    @Test
    fun oldFilesStillOpen() {
        val old = """{"version":1,"setup":{"players":[{"card":1,"name":"Ana"},{"card":2,"name":"Beto"}],"startedAt":0},"actions":[{"type":"transfer","payer":1,"payee":2,"amount":10000,"at":1}]}"""
        val f = MatchFile.decode(old)
        assertTrue(f.setup.auction)
        assertFalse(f.setup.quick)
        val round = match(quick = true)
        assertEquals(round, MatchFile.decode(round.encode()))
    }
}

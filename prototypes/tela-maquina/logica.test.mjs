import { test } from 'node:test'; import assert from 'node:assert/strict'; import * as L from './logica.js';
const t = (s, ...k) => k.map(x => L.teclar(s, x)).at(-1);
test('um Cartão paga ao Banco', () => { const s = L.novoEstado(); L.tocarCartao(s, 1); assert.equal(L.confirmar(s).tipo, 'nada'); t(s, '1', ',', '5', 'M', '2', '5', '0', 'K'); assert.equal(L.valor(s).total, 1_750_000); const e = L.confirmar(s); assert.equal(e.passos.length, 1); assert.equal(L.jog(s, 1).saldo, 13_250_000); assert.equal(L.tocarCartao(s, 2).tipo, 'nada'); L.terminarAnimacao(s); assert.equal(L.cartoes(s).length, 0); });
test('dois Cartões: sai do Pagador, depois entra no Recebedor', () => { const s = L.novoEstado(); L.tocarCartao(s, 1); L.tocarCartao(s, 2); t(s, '2', 'M'); assert.deepEqual(L.confirmar(s).passos.map(p => [p.id, p.para]), [[1, 13e6], [2, 10.42e6]]); });
test('fora da vez espera, e o segundo errado é recusado', () => { const s = L.novoEstado(); assert.equal(L.tocarCartao(s, 2).tipo, 'lido'); t(s, '2', 'M'); assert.equal(L.confirmar(s).tipo, 'nada'); assert.equal(L.tocarCartao(s, 3).tipo, 'recusa'); assert.equal(L.tocarCartao(s, 1).lado, 'recebe'); assert.equal(L.falta(s), null); });
test('remover um mantém papel e valor; remover todos apaga', () => { const s = L.novoEstado(); L.tocarCartao(s, 1); L.tocarCartao(s, 2); t(s, '2', 'M'); L.remover(s, 'paga'); assert.equal(s.recebe, 2); assert.equal(L.valor(s).total, 2e6); assert.match(L.falta(s), /vez de Ana/); assert.equal(L.tocarCartao(s, 1).lado, 'paga'); L.remover(s, 'recebe'); assert.ok(L.comBanco(s)); assert.equal(L.falta(s), null); L.remover(s, 'paga'); assert.equal(s.teclas.length, 0); });
test('mesmo, terceiro e desconhecido', () => { const s = L.novoEstado(); L.tocarCartao(s, 1); assert.equal(L.tocarCartao(s, 1).tipo, 'nada'); assert.equal(L.tocarCartao(s, 6).tipo, 'recusa'); L.tocarCartao(s, 2); assert.equal(L.tocarCartao(s, 3).tipo, 'recusa'); assert.deepEqual([s.paga, s.recebe], [1, 2]); });
test('2M do Início entra como recebimento, antes ou depois do Cartão', () => { let s = L.novoEstado(); L.inicio(s); assert.equal(L.tocarCartao(s, 2).tipo, 'recusa'); L.tocarCartao(s, 1); L.confirmar(s); assert.equal(L.jog(s, 1).saldo, 17e6); s = L.novoEstado(); L.tocarCartao(s, 1); L.inicio(s); assert.equal(s.recebe, 1); });
test('sem máximo por Transação, mínimo e apagar', () => { const s = L.novoEstado(); L.tocarCartao(s, 1); assert.equal(t(s, '2', '1', 'M').tipo, 'tecla'); assert.equal(L.valor(s).total, 21e6); t(s, 'apaga', 'apaga', 'apaga', '5', 'K'); assert.equal(L.falta(s), 'O mínimo é 10K'); });
test('passar a vez: só na espera; negativo sai', () => { const s = L.novoEstado(); L.tocarCartao(s, 1); assert.ok(!L.podePassar(s)); L.remover(s, 'todos'); s.vez = 5; L.passarVez(s); assert.equal(s.vez, 1); assert.equal(L.jog(s, 5), undefined); });
test('formato', () => assert.deepEqual([2e6, 1.75e6, 350e3, -300e3, 0].map(L.fmt), ['2M', '1,75M', '350K', '−300K', '0']));
test('C só limpa o valor; os Cartões ficam', () => { const s = L.novoEstado(); assert.equal(L.limparValor(s).tipo, 'nada'); L.tocarCartao(s, 1); L.tocarCartao(s, 2); t(s, '3', 'M'); L.limparValor(s); assert.deepEqual([s.paga, s.recebe, s.teclas.length], [1, 2, 0]); assert.equal(L.limparValor(s).tipo, 'nada'); assert.deepEqual([s.paga, s.recebe], [1, 2]); });
test('falido: o Cartão é recusado com o nome', () => { const s = L.novoEstado(); s.vez = 5; L.passarVez(s); const e = L.tocarCartao(s, 5); assert.equal(e.msg, 'Edu saiu da Partida'); assert.equal(s.falidos[0].nome, 'Edu'); });
test('aviso de Saldo negativo antes de confirmar', () => { const s = L.novoEstado(); s.vez = 4; L.tocarCartao(s, 4); t(s, '1', 'M'); assert.deepEqual(L.ficaNegativo(s), { nome: 'Maria Eduarda', fica: -360_000 }); L.limparValor(s); t(s, '5', '0', 'K'); assert.equal(L.ficaNegativo(s), null); });
test('aluguel: grupo completo, casas, aeroportos, serviços e hipoteca', () => {
  const a = { tipo: 'terreno', aluguel: [40e3, 200e3, 600e3, 1.8e6, 3.2e6, 4.5e6] }, b = { tipo: 'terreno', aluguel: [20e3] };
  assert.equal(L.aluguel(a, { doDono: [a], doGrupo: [a, b] }), 40e3);
  assert.equal(L.aluguel(a, { doDono: [a, b], doGrupo: [a, b] }), 80e3);
  assert.equal(L.aluguel(a, { doDono: [a, b], doGrupo: [a, b], casas: 2 }), 600e3);
  assert.equal(L.aluguel(a, { doDono: [a, b], doGrupo: [a, b], hipotecada: true }), 0);
  const ar = () => ({ tipo: 'aeroporto', aluguel: [250e3, 500e3, 1e6, 2e6] }), x = ar();
  assert.equal(L.aluguel(x, { doDono: [x, ar(), ar()] }), 1e6);
  const sv = { tipo: 'servico' }, sv2 = { tipo: 'servico' };
  assert.equal(L.aluguel(sv, { doDono: [sv], dados: 7 }), 280e3);
  assert.equal(L.aluguel(sv, { doDono: [sv, sv2], dados: 7 }), 700e3);
  assert.equal(L.preco({ hipoteca: 300e3 }), 600e3);
});
test('Nova Partida: nomes, limites e Saldo inicial', () => {
  assert.equal(L.faltaParaComecar([{ id: 1, nome: 'Ana' }]), 'Encoste pelo menos 2 Cartões');
  assert.equal(L.faltaParaComecar([{ id: 1, nome: 'Ana' }, { id: 3, nome: ' ana ' }]), 'Corrija os nomes marcados');
  assert.equal(L.problemaNome('', ['Ana']), 'Falta o nome');
  assert.equal(L.limpaNome('<b>Maria Eduarda Silva'), 'bMaria Eduarda');
  const s = L.novaPartida([{ id: 6, nome: 'Zé ' }, { id: 2, nome: 'Bia' }], false);
  assert.deepEqual(s.jogadores.map(j => [j.id, j.nome, j.saldo]), [[6, 'Zé', 15e6], [2, 'Bia', 15e6]]);
  assert.equal(s.vez, 6); assert.equal(s.leilao, false);
});
test('fim da Partida: patrimônio, classificação e Partida rápida', () => {
  const s = L.novaPartida([{ id: 1, nome: 'Ana' }, { id: 2, nome: 'Bia' }, { id: 3, nome: 'Caio' }], true, true);
  const dallas = { hipoteca: 300e3, casa: 500e3 }, ny = { hipoteca: 2e6, casa: 2e6 };
  // hotel normal vale 5 casas; na rápida, 4
  assert.equal(L.patrimonio({ rapida: false }, { saldo: 1e6 }, [{ p: dallas, casas: 5 }]).total, 1e6 + 600e3 + 2.5e6);
  assert.equal(L.patrimonio(s, { saldo: 1e6 }, [{ p: dallas, casas: 5 }]).hoteis, 2e6);
  assert.deepEqual(L.patrimonio(s, { saldo: -300e3 }, [{ p: ny, hipotecada: true }, { p: dallas, casas: 2 }]),
    { dinheiro: -300e3, propriedades: 600e3, hipotecadas: 2e6, casas: 1e6, hoteis: 0, total: 3.3e6 });
  assert.equal(L.degraus(s, 5) - L.degraus(s, 3), 1);
  // desempate pelo dinheiro, depois empate
  const bens = { 1: [{ p: dallas }], 2: [], 3: [] };
  s.jogadores[0].saldo = 1e6; s.jogadores[1].saldo = 1.6e6; s.jogadores[2].saldo = 1.6e6;
  let c = L.classifica(s, id => bens[id]);
  assert.deepEqual(c.vencedores.map(j => j.nome), ['Bia', 'Caio']);
  s.jogadores[2].saldo = 1.5e6; c = L.classifica(s, id => bens[id]);
  assert.deepEqual(c.ativos.map(x => x.j.nome), ['Bia', 'Ana', 'Caio']);
  assert.deepEqual(c.vencedores.map(j => j.nome), ['Bia']);
  // rápida acaba na segunda Falência; encerrada recusa Cartão
  assert.equal(L.acabou(s), false);
  s.falidos.push({ id: 5 }, { id: 4 }); assert.equal(L.acabou(s), true);
  assert.deepEqual(L.classifica(s, id => bens[id]).falidos.map(j => j.id), [4, 5]);
  s.fim = { modo: 'venceu' }; assert.equal(L.tocarCartao(s, 1).tipo, 'recusa');
  // sorteio: 2 diferentes para cada um, sem repetir
  const m = L.sorteia([1, 2, 3], [1, 2, 3, 4, 5, 6, 7, 8]);
  const todas = [...m.values()].flat();
  assert.equal(todas.length, 6); assert.equal(new Set(todas).size, 6);
});


// PROTÓTIPO DESCARTÁVEL da issue #13.
import * as L from './logica.js';
import { GRUPOS, PROPRIEDADES, titulo, cartao as desenhoCartao } from './cartas.js';
const $ = (q, r = document) => r.querySelector(q);
const espera = ms => new Promise(r => setTimeout(r, ms));
const calmo = matchMedia('(prefers-reduced-motion: reduce)').matches;
const tela = $('#tela'), folha = $('#folha'), proto = $('#proto');
// Linhas de exemplo para o recibo não abrir vazio; não mexem nos Saldos.
const EXEMPLO_EXTRATO = [['Banco', 'Ana', 2e6, '20:41'], ['Ana', 'Beto', 580e3, '20:44'], ['Caio', 'Banco', 150e3, '20:47'], ['Beto', 'Maria Eduarda', 1.5e6, '20:52'], ['Edu', 'Caio', 60e3, '20:55'], ['Maria Eduarda', 'Banco', 2.08e6, '20:58'], ['Banco', 'Edu', 2e6, '21:03']]
  .map(([paga, recebe, valor, h], i) => ({ n: i + 1, hora: h, paga, recebe, valor, ex: true })).reverse();
const extrato = [{ sep: 'Vez de Ana · 21:05' }, ...EXEMPLO_EXTRATO];
const hora = d => d.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
const tres = n => String(n).padStart(3, '0');
// Só para a lista não abrir vazia; os dados reais saem da issue #3.
const EXEMPLO_PROPS = { 1: [1, 2, 9], 2: [3, 4, 5, 6], 3: [12, 13, 14, 21], 4: [], 5: [8, 26, 27, 28] };
// dono de cada Propriedade (número da carta → id do Jogador); as que faltam são do Banco
const donosDeExemplo = () => new Map(Object.entries(EXEMPLO_PROPS).flatMap(([id, ns]) => ns.map(n => [n, +id])));
let donos = donosDeExemplo();
const deQuem = id => PROPRIEDADES.filter(p => donos.get(p.n) === id);
// construções de cada terreno (0 a 4 casas; 5 é o hotel) e as Propriedades hipotecadas
const obras = new Map(), hipotecadas = new Set();
const CASA = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11.5 12 3.5l9 8V21H3z"/></svg>';
const HOTEL = '<svg viewBox="0 0 44 24" aria-hidden="true"><path d="M2 11 22 3l20 8v10H2z"/></svg>';
function marcas(n, k = obras.get(n) || 0) {
  const pecas = k === 5 ? `<span class="obras hotel">${HOTEL}</span>` : k ? `<span class="obras">${CASA.repeat(k)}</span>` : '';
  return pecas + (hipotecadas.has(n) ? '<span class="carimbo">Hipotecada</span>' : '');
}
// o título de posse com as casas, o hotel ou o carimbo de hipoteca por cima
const comMarcas = p => {
  const h = titulo(p).replace('class="titulo"', `class="titulo${hipotecadas.has(p.n) ? ' hipotecada' : ''}"`), fim = h.lastIndexOf('</article>');
  return h.slice(0, fim) + marcas(p.n) + h.slice(fim);
};
const doGrupo = n => { const g = PROPRIEDADES[n - 1].grupo; return g ? PROPRIEDADES.filter(p => p.grupo === g).map(p => p.n) : [n]; };
const construido = n => doGrupo(n).some(x => obras.get(x));
const todos = (q, r = document) => [...r.querySelectorAll(q)];
// Cartão real: só o segundo byte do UID, como está registrado na issue #2.
const CHIPS = { '32': 1, a5: 2, '2f': 3, f7: 4, e6: 5, fa: 6 };

let s = L.novoEstado();
const v = 'M';
// A máquina original usa ponto decimal, e a fonte do visor só tem o hífen comum.
const F = x => v === 'M' ? L.fmt(x).replace(',', '.').replace('−', '-') : L.fmt(x);
let mostra = {}, aviso = '', avisoT, ultima = Date.now(), nfc = 'desligado';
const sons = { cartao: true, tecla: true, dinheiro: true };
// #20: quem joga sem Cartão, quem entrou pela tecla nesta Transação, e a cor que espera um chip novo
const semCartao = new Set(), viaTecla = new Set();
let trocando = null, trocaMsg = '';

const svg = d => `<svg viewBox="0 0 24 24" aria-hidden="true">${d}</svg>`;
const I = {
  inverter: svg('<path d="M8 20V5M4 9l4-4 4 4M16 4v15M12 15l4 4 4-4"/>'),
  ok: svg('<path d="M4.5 12.5l5 5L19.5 7"/>'),
  vez: svg('<path d="M4 12h14M13 6.5l5.5 5.5-5.5 5.5"/>'),
  bloqueio: svg('<circle cx="12" cy="12" r="8.5"/><path d="M6 6l12 12"/>'),
  mais: svg('<path d="M12 5.5v.01M12 12v.01M12 18.5v.01"/>'),
  soma: svg('<path d="M12 5v14M5 12h14"/>'),
  sobe: svg('<path d="M6 15l6-6 6 6"/>'),
  desce: svg('<path d="M6 9l6 6 6-6"/>'),
  tira: svg('<path d="M6.5 6.5l11 11M17.5 6.5l-11 11"/>'),
};

/* ---------- som e vibração ---------- */
let ctx;
function nota(f, t, dur, tipo = 'sine', vol = .16, f2 = f) {
  ctx ??= new AudioContext(); if (ctx.state === 'suspended') ctx.resume();
  const o = ctx.createOscillator(), g = ctx.createGain(), i = ctx.currentTime + t;
  o.type = tipo; o.frequency.setValueAtTime(f, i); o.frequency.exponentialRampToValueAtTime(f2, i + dur);
  g.gain.setValueAtTime(vol, i); g.gain.exponentialRampToValueAtTime(.0001, i + dur);
  o.connect(g).connect(ctx.destination); o.start(i); o.stop(i + dur);
}
const toca = {
  lido() { sons.cartao && (nota(1046, 0, .09, 'triangle', .3), nota(1568, .08, .16, 'triangle', .3)); navigator.vibrate?.(60); },
  recusa() { sons.cartao && (nota(196, 0, .14, 'square', .12), nota(165, .17, .22, 'square', .12)); navigator.vibrate?.([50, 60, 50]); },
  tecla() { sons.tecla && nota(880, 0, .035, 'square', .06, 640); },
  sai() { if (sons.dinheiro) for (let i = 0; i < 6; i++) nota(1300 - i * 130, i * .1, .12, 'triangle', .2); },
  entra() { if (sons.dinheiro) { for (let i = 0; i < 6; i++) nota(700 + i * 150, i * .1, .12, 'triangle', .2); nota(2093, .62, .4, 'sine', .2); nota(2637, .66, .45, 'sine', .14); } },
};

/* ---------- partes comuns às três telas ---------- */
const nome = id => L.jog(s, id).nome;
const saldo = id => F(mostra[id] ?? L.jog(s, id).saldo);
const neg = id => (mostra[id] ?? L.jog(s, id).saldo) < 0 ? ' neg' : '';
const pinta = id => { const j = L.jog(s, id); return `--c:${j.cor};--t:${j.tinta}`; };
const valorTxt = () => {
  const { total, pendente } = L.valor(s), n = String(+total.toFixed(0));
  return [total ? F(total) : '', v === 'M' ? pendente.replace(',', '.') : pendente].filter(Boolean).join(total && pendente ? ' + ' : '');
};
const recado = () => {
  if (aviso) return aviso;
  if (s.animando) return ' ';
  const f = L.falta(s), n = L.cartoes(s).length;
  if (n === 1 && L.temVez(s)) return `Afaste e encoste o outro Cartão${s.recebe ? '' : ', ou pague ao Banco'}`;
  return f || 'Confira e confirme';
};
const poe = (el, chave, html) => { if (el && el._k !== chave) { el._k = chave; el.innerHTML = html; } };
const tecla = (t, rot = t, cls = '') => `<button class="${cls}" data-do="tecla" data-v="${t}" ${rot.startsWith('<') ? 'aria-label="Corrigir"' : ''}>${rot}</button>`;

/* ---------- M: a máquina original ---------- */
const tri = sinal => `<svg class="tri ${sinal === '+' ? 'mais' : 'menos'}" viewBox="0 0 30 26"><path d="M15 2L28 24H2z"/><path class="s" d="${sinal === '+' ? 'M15 11v9M10.5 15.5h9' : 'M10.5 16.5h9'}"/></svg>`;
const M = {
  monta: () => `<section class="M">
    <header aria-hidden="true"></header>
    <div class="visor"><p class="topo"><span class="vez"></span><i></i></p><div class="linhas"></div><div class="sem-cartao"></div><p class="recado" role="status"></p>
      <div class="num"><span aria-hidden="true">~~~~~~~</span><output data-valor></output></div></div>
    <div class="teclas">
      ${tecla('M', 'M', 'uni')}<button class="redonda" data-do="inicio" aria-label="Início: receber 2M"><svg viewBox="0 0 48 24"><path class="ponta" d="M2 12L15 4.5v15z"/><path d="M14 12h20"/><path class="ponta cauda" d="M30 12L46.5 3.5L39.5 12L46.5 20.5z"/></svg></button>${tecla('K', 'K', 'uni')}
      ${[...'789456123'].map(n => tecla(n)).join('')}
      <button class="redonda" data-do="limpaValor" aria-label="Limpar o valor">C</button>${tecla('0')}${tecla(',', '.')}
    </div>
    <footer><button data-do="cancelar" aria-label="Cancelar os Cartões">${I.bloqueio}</button><button data-do="inverter" aria-label="Inverter Pagador e Recebedor">${I.inverter}</button><button class="sim" data-do="confirmar"></button></footer></section>`,
  atualiza(r) {
    const n = L.cartoes(s).length;
    $('.vez', r).textContent = s.fim ? 'Fim da Partida' : `Vez de ${nome(s.vez)}`;
    $('.topo i', r).textContent = n ? '' : saldo(s.vez);
    const linha = (lado, sinal, rot) => {
      const id = s[lado];
      return `<div class="linha" data-lado="${lado}">${tri(sinal)}<span class="rot">${rot}</span>${id ? `<em style="${pinta(id)}"></em><b class="${nome(id).length > 11 ? 'longo' : ''}">${nome(id)}</b><i data-saldo="${id}">${saldo(id)}</i>` : `<em class="sem"></em><b>${L.temVez(s) ? 'Banco' : `Falta ${nome(s.vez)}`}</b>`}</div>`;
    };
    poe($('.linhas', r), JSON.stringify([s.paga, s.recebe, s.vez, s.soRecebe, !!s.fim]), n ? linha('paga', '-', 'Paga') + linha('recebe', '+', 'Recebe')
      : s.fim ? '<p class="espera">Partida<br>encerrada</p>'
        : `<p class="espera${s.soRecebe ? ' menor' : ''}">${s.soRecebe ? `Encoste o Cartão de ${nome(s.vez)}` : 'Encoste<br>o Cartão'}</p>`);
    poe($('.sem-cartao', r), JSON.stringify([...semCartao, s.paga, s.recebe, s.vez, s.soRecebe, s.animando, !!s.fim]), teclasSemCartao());
    // as dicas saíram do visor; só o aviso de uma recusa aparece, por alguns segundos
    const fica = !aviso && !s.animando && L.ficaNegativo(s);
    $('.recado', r).textContent = aviso || (fica ? `${fica.nome} fica com ${F(fica.fica)}` : '');
    $('.recado', r).classList.toggle('neg', !!fica);
    const passa = !n && !s.teclas.length && !s.animando, b = $('.sim', r);
    if (s.fim) { b.dataset.do = 'resultado'; poe(b, 'fim', `${I.ok}Ver resultado`); }
    else { b.dataset.do = passa ? 'passar' : 'confirmar'; poe(b, passa, passa ? `${I.vez}Passar a vez` : `${I.ok}Confirmar`); }
    $('[data-do=cancelar]', r).disabled = !n || s.animando;
    $('.num', r).hidden = !n && !valorTxt();
    $('[data-valor]', r).textContent = valorTxt() || '0';
  },
  // o Cartão encostado desliza do topo do celular até um pouco abaixo do meio, para e encolhe até a etiqueta da linha
  leu(id, r) {
    tiraVoo(); if (calmo) return;
    const alvo = $(`[data-saldo="${id}"]`, r)?.parentElement.querySelector('em');
    const voo = document.createElement('div'); voo.className = 'voo-cartao'; voo.innerHTML = desenhoCartao(L.jog(s, id));
    document.body.append(voo);
    const esc = Math.min(innerWidth * .86, 380) / 342, larg = 342 * esc, alt = 216 * esc;
    const x = (innerWidth - larg) / 2, y = innerHeight * .56 - alt / 2, pos = (px, py, e, rot = 0) => `translate(${px}px,${py}px) rotate(${rot}deg) scale(${e})`;
    const meio = pos(x, y, esc);
    let fim = pos(x, y + alt * .1, esc * .9);
    if (alvo) { const b = alvo.getBoundingClientRect(); fim = `translate(${b.left}px,${b.top}px) scale(${b.width / 342},${b.height / 216})`; }
    voo.animate([
      { transform: pos(x, -alt - 24, esc, -4), opacity: 1, easing: 'cubic-bezier(.22,1,.36,1)' },
      { transform: meio, opacity: 1, offset: .4 },
      { transform: meio, opacity: 1, offset: .7, easing: 'cubic-bezier(.7,0,.2,1)' },
      { transform: fim, opacity: 1, offset: .96 },
      { transform: fim, opacity: 0 },
    ], { duration: 1500, fill: 'forwards' }).finished.then(() => voo.remove(), () => voo.remove());
  },
};
const TELAS = { M };

/* ---------- desenhar ---------- */
function monta() { tela.innerHTML = TELAS[v].monta(); document.body.dataset.v = v; desenha(); }
function desenha() {
  const r = tela.firstElementChild;
  TELAS[v].atualiza(r);
  r.classList.toggle('aviso', !!aviso); r.classList.toggle('animando', s.animando);
  const pronto = !L.falta(s) && !s.animando;
  $('[data-do=confirmar]', r)?.setAttribute('aria-disabled', !pronto);
  const passar = $('[data-do=passar]', r); if (passar) passar.disabled = !L.podePassar(s);
  $('[data-do=inicio]', r).disabled = !L.podeInicio(s);
  $('[data-do=inverter]', r).disabled = s.animando || !L.cartoes(s).length;
  proto.innerHTML = `<b>Cartões simulados</b>${L.CARTOES.map(c => { const j = L.jog(s, c.id) ?? s.falidos.find(f => f.id === c.id); return `<button class="c${j && !L.jog(s, c.id) ? ' falido' : ''}" data-do="cartao" data-v="${c.id}" style="--c:${c.cor}" aria-label="Encostar o Cartão ${j?.nome ?? 'fora da Partida'}">${j?.nome[0] ?? '?'}</button>`; }).join('')}<button data-do="painel" aria-label="Mais controles">${I.mais}</button>`;
  $('#estado').textContent = JSON.stringify({ ...s, valor: L.valor(s), falta: L.falta(s), nfc }, null, 1);
}
function avisa(msg) { aviso = msg; clearTimeout(avisoT); avisoT = setTimeout(() => { aviso = ''; desenha(); }, 2600); }

const centro = el => { const b = el.getBoundingClientRect(); return [b.left + b.width / 2, b.top + b.height / 2]; };
function voa(txt, de, para) {
  if (calmo || !de || !para) return;
  const d = Object.assign(document.createElement('div'), { className: 'voa', textContent: txt });
  document.body.append(d);
  const [x, y] = centro(de), [X, Y] = centro(para), p = (a, b, e) => `translate(${a}px,${b}px) translate(-50%,-50%) scale(${e})`;
  d.animate([{ transform: p(x, y, .8), opacity: 0 }, { transform: p(x, y, 1.15), opacity: 1, offset: .2 }, { transform: p(X, Y, 1), opacity: 1 }],
    { duration: 850, easing: 'cubic-bezier(.22,1,.36,1)' }).finished.then(() => d.remove());
}
async function conta(id, de, para) {
  const ini = performance.now(), dur = 750;
  for (;;) {
    const k = Math.min(1, (performance.now() - ini) / dur), e = 1 - (1 - k) ** 3;
    mostra[id] = k < 1 ? Math.round((de + (para - de) * e) / 1e4) * 1e4 : para;
    for (const el of tela.querySelectorAll(`[data-saldo="${id}"]`)) { el.textContent = F(mostra[id]); el.classList.toggle('neg', mostra[id] < 0); }
    if (k >= 1) return; await new Promise(requestAnimationFrame);
  }
}
async function dinheiro(ev) {
  for (const p of ev.passos) mostra[p.id] = p.de;
  tiraVoo();
  desenha();
  for (const p of ev.passos) {
    const sai = p.lado === 'paga', q = `[data-saldo="${p.id}"]`, meio = $('[data-valor]', tela), dele = $(q, tela);
    voa((sai ? (v === 'M' ? '-' : '−') : '+') + F(ev.valor), sai ? dele : meio, sai ? (ev.passos.length === 1 ? $('[data-lado=recebe]', tela) : meio) : dele);
    toca[sai ? 'sai' : 'entra']();
    await conta(p.id, p.de, p.para); await espera(150);
  }
  await espera(350);
  mostra = {}; L.terminarAnimacao(s); ultima = Date.now(); desenha();
}
function trata(ev) {
  ultima = Date.now();
  if (ev.tipo === 'recusa') { avisa(ev.msg); toca.recusa(); }
  if (ev.tipo === 'lido') { aviso = ''; toca.lido(); }
  if (ev.tipo === 'tecla') { aviso = ''; toca.tecla(); }
  if (ev.tipo === 'dinheiro') { anota(ev.valor); return dinheiro(ev); }
  desenha();
  if (ev.tipo === 'lido') TELAS[v].leu?.(ev.id, tela.firstElementChild);
}
// o Extrato (#14): Transações numeradas, com etiqueta quando a Máquina sabe o motivo; separadores de Vez e saídas sem número
const proximo = () => extrato.filter(e => e.n).length + 1;
function registra(paga, recebe, valor, nota, partes) {
  extrato.unshift({ n: proximo(), hora: hora(new Date()), paga, recebe, valor, nota, partes });
}
function anota(valor) {
  const lado = id => id ? nome(id) : 'Banco';
  extrato.unshift({ n: proximo(), hora: hora(new Date()), paga: lado(s.paga), recebe: lado(s.recebe), valor, nota: s.nota, sem: marcasSemCartao() });
  viaTecla.clear();
}
const quantas = k => (k === 1 ? '1 Transação' : `${k} Transações`);
const marcaVez = () => extrato.unshift({ sep: `Vez de ${nome(s.vez)} · ${hora(new Date())}` });
function linhaDoExtrato(e) {
  if (e.sep) return `<li class="sep">— ${e.sep} —</li>`;
  if (e.saiu) return `<li class="saiu">${e.saiu} saiu da Partida</li>`;
  const partes = (e.partes || []).map(x => `<small class="parte">${x}</small>`).join('');
  return `<li class="${e.desfeita ? 'desfeita' : ''}"><span class="n">${tres(e.n)}<br>${e.hora}</span><span class="q"><b>${e.paga}</b><small>${e.partes ? 'com' : 'para'} ${e.recebe}</small>${e.nota ? `<small class="nota">${e.nota}</small>` : ''}${e.sem ? `<small class="nota">· ${e.sem}</small>` : ''}${partes}${e.desfeita ? `<small class="nota">desfeita às ${e.desfeita}</small>` : ''}${e === desfazivel?.linhas[0] ? desfazNoExtrato() : ''}</span><strong>${e.valor ? F(e.valor) : '<span class="sem">sem dinheiro</span>'}</strong></li>`;
}
/* ---------- Cartão perdido (#20) ---------- */
// o Cartão de id poderia ser encostado agora? testa numa cópia, sem mexer na Partida
const cabeAgora = id => L.tocarCartao(structuredClone(s), id).tipo === 'lido';
const teclaSem = (id, acao = 'semCartao') => { const j = L.jog(s, id); return `<button class="tecla-sem" data-do="${acao}" data-v="${id}" style="--c:${j.cor}"><i></i>${j.nome} (sem Cartão)</button>`; };
function teclasSemCartao() {
  if (s.fim || s.animando) return '';
  return [...semCartao].filter(id => L.jog(s, id) && cabeAgora(id)).map(id => teclaSem(id)).join('');
}
function porTecla(id) { viaTecla.add(id); cartao(id); }
function marcasSemCartao() {
  const ids = [s.paga, s.recebe].filter(id => id && viaTecla.has(id));
  return ids.length ? 'sem Cartão' : '';
}
function secaoCartoes() {
  const linhas = s.jogadores.map(j => {
    const sem = semCartao.has(j.id), troca = trocando === j.id;
    return `<div class="cartao-linha"><i style="background:${j.cor}"></i><b>${j.nome}</b>
      <button data-do="${troca ? 'naoTroca' : 'trocaChip'}" data-v="${j.id}">${troca ? 'Voltar' : 'Trocar chip'}</button>
      <button class="${sem ? 'forte' : 'traco'}" data-do="usaSem" data-v="${j.id}">${sem ? 'Jogando sem Cartão' : 'Usar sem Cartão'}</button></div>`;
  }).join('');
  const espera = trocando ? `<p class="alerta">${trocaMsg || `Encoste o novo chip do Cartão de ${nome(trocando)}`}</p>
    <div class="dupla"><button data-do="chipNovo">Simular chip novo (protótipo)</button><button data-do="chipMuda">Simular chip que muda (protótipo)</button></div>` : `<p>${trocaMsg || 'Troque o chip de um Cartão perdido. Sem chip, o Jogador usa a tecla com o nome dele.'}</p>`;
  return linhas + espera;
}
// a troca lê o chip duas vezes; um chip que muda de número a cada leitura é recusado
function chipNovo(muda) {
  if (!trocando) return;
  if (muda) { trocaMsg = 'Este chip muda a cada leitura; use outro'; toca.recusa(); return abre('config'); }
  toca.lido(); semCartao.delete(trocando); trocaMsg = `Chip novo no Cartão de ${nome(trocando)}. O antigo foi esquecido.`; trocando = null; abre('config'); desenha();
}

function tiraVoo() { document.querySelectorAll('.voo-cartao').forEach(e => e.remove()); }
function cartao(id) {
  if (folha.open && folha.dataset.k === 'nova') return entraNaPartida(id);
  if (folha.open && folha.dataset.k === 'extrato' && pedeDesfazer) return cartaoDoDesfazer(id);
  if (lei) return cartaoNoLeilao(id);
  if (prop) return cartaoNaProposta(id);
  if (folha.open) { if (!['saldos', 'config', 'props', 'extrato'].includes(folha.dataset.k)) return; folha.close(); }
  trata(L.tocarCartao(s, id));
}

/* ---------- folhas ---------- */
const FOLHAS = {
  saldos: () => `<h2>Saldos</h2><div class="saldos">${s.jogadores.map(j => `<div class="linha"><div class="mini">${desenhoCartao(j)}</div><div><b>${j.nome}</b>${j.id === s.vez ? '<span>na vez</span>' : ''}${s.cadeia.includes(j.id) ? '<span>na cadeia</span>' : ''}<p class="lcd ${j.saldo < 0 ? 'neg' : ''}">${F(j.saldo)}</p></div></div>`).join('')}${s.falidos.map(j => `<div class="linha falido"><div class="mini">${desenhoCartao(j)}</div><div><b>${j.nome}</b><span>saiu da Partida</span></div></div>`).join('')}</div><button data-do="fecha">Fechar</button>`,
  extrato: () => `<header><h2>Extrato</h2><p>${new Date().toLocaleDateString('pt-BR')} ${hora(new Date())}</p><p>${quantas(extrato.filter(e => e.n && !e.desfeita).length)}</p>${extrato.some(e => e.ex) ? `<p>001 a ${tres(EXEMPLO_EXTRATO.length)} são exemplo</p>` : ''}</header>
    ${extrato.some(e => e.n) ? `<ul class="rola">${extrato.map(linhaDoExtrato).join('')}</ul>` : '<p class="vazio">Nenhuma Transação ainda</p>'}
    <p class="fim">*** Fim do Extrato ***</p><button data-do="fecha">Fechar</button>`,
  props: () => `<h2>Propriedades</h2><p class="dica">Toque numa carta para ver. Segure e arraste para escolher várias para uma Proposta. Na vez de ${nome(s.vez)}, só as de ${nome(s.vez)} podem ser alteradas.</p>${s.jogadores.map(j => {
    const lista = deQuem(j.id), daVez = j.id === s.vez && !s.fim;
    const mais = daVez ? `<button class="mini-t mais" data-do="mais" data-v="${j.id}" aria-label="Comprar uma Propriedade do Banco para ${j.nome}"><span class="titulo vazio">${I.soma}<small>Comprar</small></span></button>` : '';
    return `<section class="dono${daVez ? ' da-vez' : ''}"><header><i style="background:${j.cor}"></i><b>${j.nome}</b>${daVez ? '<em>na vez</em>' : ''}<span>${lista.length === 1 ? '1 Propriedade' : `${lista.length} Propriedades`}</span></header>
      ${lista.length || daVez ? `<div class="cartas">${lista.map(p => `<button class="mini-t${sel.has(p.n) ? ' sel' : ''}" data-do="carta" data-v="${p.n}" aria-label="${p.nome}">${comMarcas(p)}</button>`).join('')}${mais}</div>` : '<p class="nada">Nenhuma Propriedade</p>'}</section>`;
  }).join('')}<div class="barra-sel" aria-live="polite"></div><button data-do="fecha">Fechar</button>`,
  config: () => `<h2>Configurações</h2><section class="grupo"><h3>Sons</h3>${[['cartao', 'Leitura de Cartões'], ['tecla', 'Teclas'], ['dinheiro', 'Movimentação do Saldo']].map(([k, t]) => `<label>${t}<input type="checkbox" role="switch" data-som="${k}" ${sons[k] ? 'checked' : ''}></label>`).join('')}<p>A vibração da leitura continua ligada.</p></section>
    <section class="grupo jogadores"><h3>Jogadores</h3>${s.jogadores.map(j => `<label class="nome"><i style="background:${j.cor}"></i><input type="text" data-renome="${j.id}" value="${j.nome}" maxlength="${L.NOME_MAX}" enterkeyhint="done" autocomplete="off" aria-label="Nome do Jogador do Cartão ${j.id}"></label>`).join('')}${renomeMsg ? `<p class="alerta">${renomeMsg}</p>` : '<p>Toque num nome para corrigir.</p>'}</section>
    <section class="grupo cartoes"><h3>Cartões</h3>${secaoCartoes()}</section>
    <section class="grupo"><h3>Partida</h3>${secaoPartida()}</section>`,
  cancelar: () => `<h2>Qual Cartão sai da Transação?</h2><button data-do="tira" data-v="paga">Só ${nome(s.paga)}</button><button data-do="tira" data-v="recebe">Só ${nome(s.recebe)}</button><button class="perigo" data-do="tira" data-v="todos">Os dois${s.teclas.length ? ', e o valor' : ''}</button><button data-do="fecha">Voltar</button>`,
  passar: () => {
    const j = L.jog(s, s.vez), p = L.proximo(s).nome, preso = s.cadeia.includes(j.id);
    return j.saldo < 0 ? `<h2>${j.nome} vai à Falência</h2><p>O Saldo está em ${F(j.saldo)}. Se passar a vez agora, ${j.nome} sai da Partida e as Propriedades ficam sem dono.</p><button class="perigo" data-do="passou">Falir e passar para ${p}</button><button data-do="fecha">Voltar</button>`
      : `<h2>Passar a vez para ${p}?</h2><button class="forte" data-do="passou">Passar para ${p}</button>${s.leilao ? (preso ? '<button data-do="solta">Saí da cadeia</button>' : '<button data-do="passou" data-v="cadeia">Fui para a cadeia e passo a vez</button>') : ''}<button data-do="fecha">Voltar</button>`;
  },
  nova: () => {
    const falta = L.faltaParaComecar(nova.lista);
    return `<h2>Nova Partida</h2><p class="dica">Encoste o Cartão de cada Jogador, na ordem tirada nos dados, e digite o nome.</p>
    ${nova.lista.length ? `<ol class="ordem">${nova.lista.map((j, i, l) => { const c = L.CARTOES.find(x => x.id === j.id); return `<li data-id="${j.id}"><span class="pos">${i + 1}</span><i style="background:${c.cor}"></i><span class="campo"><input type="text" data-nome="${j.id}" value="${j.nome}" maxlength="${L.NOME_MAX}" placeholder="Nome" enterkeyhint="done" autocomplete="off" aria-label="Nome do Jogador do Cartão ${i + 1}"><small class="motivo"></small></span><button data-do="npSobe" data-v="${i}" aria-label="Subir" ${i ? '' : 'disabled'}>${I.sobe}</button><button data-do="npSobe" data-v="${i + 1}" aria-label="Descer" ${i < l.length - 1 ? '' : 'disabled'}>${I.desce}</button><button class="tira" data-do="npTira" data-v="${j.id}" aria-label="Tirar da Partida">${I.tira}</button></li>`; }).join('')}</ol>` : '<p class="vazio-np">Nenhum Cartão ainda</p>'}
    <p class="ex">Protótipo: simular o Cartão</p><div class="simula-np">${L.CARTOES.map(c => `<button data-do="npCartao" data-v="${c.id}" style="--c:${c.cor}" aria-label="Simular o Cartão ${c.id}" ${nova.lista.some(j => j.id === c.id) ? 'disabled' : ''}>${c.id}</button>`).join('')}</div>
    <label class="leilao-np">Partida com Leilão<input type="checkbox" role="switch" data-np-leilao ${nova.leilao ? 'checked' : ''}></label>
    <label class="leilao-np rapida-np"><span>Partida rápida<small>2 Propriedades sorteadas para cada um, hotel com 3 casas e fim na segunda Falência</small></span><input type="checkbox" role="switch" data-np-rapida ${nova.rapida ? 'checked' : ''}></label>
    <p class="falta-np" aria-live="polite">${falta}</p>
    <button class="forte" data-do="npComeca" ${falta ? 'disabled' : ''}>${falta ? 'Começar' : `Começar com ${nova.lista[0].nome.trim()}`}</button>`;
  },
  sorteio: () => `<h2>Sorteio</h2><p class="dica">Cada Jogador recebeu 2 Propriedades e já pagou o preço ao Banco.</p>
    <div class="sorteio">${s.jogadores.map(j => `<section><header><i style="background:${j.cor}"></i><b>${j.nome}</b><span class="lcd">${F(j.saldo)}</span></header><div class="cartas">${deQuem(j.id).map(p => `<span class="mini-t">${comMarcas(p)}<b class="preco">${F(L.preco(p))}</b></span>`).join('')}</div></section>`).join('')}</div>
    <button class="forte" data-do="sorteioOk">Começar com ${nome(s.vez)}</button>`,
  fim: () => {
    const c = L.classifica(s, bensDe), vale = extrato.filter(e => e.n && !e.desfeita).length;
    const titulo = c.vencedores.length > 1 ? `Empate entre ${c.vencedores.map(j => j.nome).join(' e ')}` : `${c.vencedores[0].nome} venceu!`;
    const como = s.fim.modo === 'apuracao' ? 'Encerrada com apuração' : s.rapida ? 'Partida rápida' : 'Fim da Partida';
    const item = (rotulo, v) => (v ? `<li><span>${rotulo}</span><b class="${v < 0 ? 'neg' : ''}">${F(v)}</b></li>` : '');
    const cabeca = (j, i, fim) => `<header><span class="pos">${i}</span><i style="background:${j.cor}"></i><b>${j.nome}</b>${fim}</header>`;
    return `<h2>${titulo}</h2><p class="dica">${como} · ${duracao()} · ${quantas(vale)}</p>
    <ol class="classifica">${c.ativos.map(({ j, conta }, i) => `<li class="${c.vencedores.includes(j) ? 'venceu' : ''}">${cabeca(j, i + 1, `<span class="lcd">${F(conta.total)}</span>`)}<ul class="conta">${item('Dinheiro', conta.dinheiro)}${item('Propriedades', conta.propriedades)}${item('Hipotecadas, pela metade', conta.hipotecadas)}${item('Casas', conta.casas)}${item('Hotéis', conta.hoteis)}</ul></li>`).join('')}${c.falidos.map((j, i) => `<li class="falido">${cabeca(j, c.ativos.length + i + 1, '<span class="saiu">saiu da Partida</span>')}</li>`).join('')}</ol>
    <button class="forte" data-do="zera">Nova Partida</button><button data-do="extrato">Ver Extrato</button>`;
  },
  painel: () => `<h2>Controles do protótipo</h2><p>As bolinhas do topo simulam os 6 Cartões. As com "?" não estão na Partida.</p><button class="forte" data-do="nfc">${nfc === 'ligado' ? 'Cartões reais ligados' : 'Usar os Cartões reais (NFC)'}</button><button data-do="cheia">Tela cheia</button><button data-do="zera">Nova Partida</button><button data-do="exemplo">Voltar aos dados de exemplo</button><button data-do="fecha">Fechar</button>`,
};
function abre(k) {
  folha.dataset.k = k; folha.innerHTML = FOLHAS[k](); if (!folha.open) folha.showModal();
  // os painéis abrem com o foco no próprio papel, sem contorno na primeira carta ou na lista
  if (k in PAINEIS) { folha.tabIndex = -1; folha.focus(); } else folha.removeAttribute('tabindex');
}
// no meio de um Leilão, de uma Proposta passada a outro Jogador ou da Nova Partida, o painel não fecha
const preso = () => lei || ['nova', 'sorteio'].includes(folha.dataset.k) || (prop && ['passa', 'aberta', 'fim'].includes(prop.fase));
folha.addEventListener('click', e => { if (e.target === folha && !preso()) fechaFolha(); });
folha.addEventListener('cancel', e => { if (preso()) e.preventDefault(); });
folha.addEventListener('close', () => { paraLeilao(); encerrando = false; renomeMsg = ''; pedeDesfazer = false; if (barra.parentElement === folha) escondeBarra(); folha.classList.remove('arrasta'); limpaPainel(); sel.clear(); prop = null; desenha(); });

// Gestos dos painéis: na Máquina, arrastar para cima puxa o Extrato, para baixo as Configurações, para a direita os Saldos e para a esquerda as Propriedades.
// Em cada painel, o gesto contrário devolve à Máquina. "sai" é a direção em que o painel some (+1: para baixo ou para a direita).
const PAINEIS = { extrato: { eixo: 'y', sai: 1 }, config: { eixo: 'y', sai: -1 }, saldos: { eixo: 'x', sai: -1 }, props: { eixo: 'x', sai: 1 } };
// encerrando: false, 'apuracao' ou 'sem' — qual das duas teclas pediu a confirmação (#19)
let encerrando = false;
function secaoPartida() {
  if (s.fim) return '<p>A Partida já terminou.</p><button data-do="resultado">Ver resultado</button>';
  if (encerrando === 'apuracao') return `<p class="alerta">A Partida termina agora, e vence quem tiver o maior patrimônio. Depois, só dá para consultar.</p><div class="dupla"><button data-do="naoEncerra">Voltar</button><button class="forte" data-do="encerraCom">Encerrar</button></div>`;
  if (encerrando === 'sem') return `<p class="alerta">Encerrar apaga os Saldos, as Propriedades e o Extrato desta Partida.</p><div class="dupla"><button data-do="naoEncerra">Voltar</button><button class="perigo" data-do="encerra">Encerrar</button></div>`;
  return '<button data-do="encerrarCom">Encerrar com apuração</button><button class="perigo" data-do="encerrar">Encerrar sem vencedor</button>';
}
let gesto = null, engoleAte = 0;
// f = 0 com o painel aberto, 1 com ele fora da tela
function poePainel(f, ms = 0) {
  const { eixo, sai } = PAINEIS[folha.dataset.k], ff = Math.min(1, Math.max(0, f));
  folha.style.transition = ms && !calmo ? `transform ${ms}ms cubic-bezier(.22,1,.36,1)` : 'none';
  folha.style.transform = `translate${eixo.toUpperCase()}(${ff * sai * 100}%)`;
  folha.style.setProperty('--vela', String(1 - ff));
}
function limpaPainel() { folha.style.transition = folha.style.transform = ''; folha.style.removeProperty('--vela'); }
function soltaPainel(aberto) {
  poePainel(aberto ? 0 : 1, 240);
  setTimeout(() => (aberto ? limpaPainel() : folha.close()), calmo ? 0 : 250);
}
function fechaFolha() {
  if (!(folha.dataset.k in PAINEIS) || calmo) return folha.close();
  folha.classList.add('arrasta'); poePainel(0); requestAnimationFrame(() => soltaPainel(false));
}
// qual painel o arrasto mexe, ou null se ele não serve para nenhum
function painelDoGesto(g, eixo, dx, dy) {
  if (g.naMaquina) {
    if (eixo === 'y') return dy < 0 ? 'extrato' : 'config';
    return dx > 0 ? 'saldos' : 'props';
  }
  const k = folha.dataset.k, p = PAINEIS[k];
  if (eixo !== p.eixo || Math.sign(eixo === 'y' ? dy : dx) !== p.sai) return null;
  if (eixo === 'y' && g.rola && g.rola.scrollTop > 0) return null;
  // as Configurações sobem para fechar: com mais conteúdo que a tela, o arrasto rola até o fim antes de fechar
  if (k === 'config' && folha.scrollTop + folha.clientHeight < folha.scrollHeight - 1) return null;
  return k;
}
document.addEventListener('touchstart', e => {
  gesto = null; if (e.touches.length > 1 || e.target.closest('.barra-desfaz')) return;
  const noPainel = folha.open && folha.dataset.k in PAINEIS && folha.contains(e.target) && !e.target.closest('.sobre');
  const naMaquina = !folha.open && tela.contains(e.target) && !s.animando;
  if (!noPainel && !naMaquina) return;
  const t = e.touches[0];
  gesto = { x0: t.clientX, y0: t.clientY, naMaquina, ativo: false, rola: e.target.closest('.rola'), marcas: [] };
}, { passive: true });
document.addEventListener('touchmove', e => {
  if (segura?.feito) { if (e.cancelable) e.preventDefault(); gesto = null; return arrastaSel(e.touches[0].clientX, e.touches[0].clientY); }
  if (!gesto) return;
  const t = e.touches[0], dx = t.clientX - gesto.x0, dy = t.clientY - gesto.y0, adx = Math.abs(dx), ady = Math.abs(dy);
  if (!gesto.ativo) {
    if (adx < 12 && ady < 12) return;
    let eixo = null;
    if (ady >= adx * 2) eixo = 'y'; else if (adx >= ady * 2) eixo = 'x';
    const k = eixo && painelDoGesto(gesto, eixo, dx, dy);
    if (!k) { gesto = null; return; }
    Object.assign(gesto, { ativo: true, k, eixo, p0: eixo === 'y' ? t.clientY : t.clientX });
    if (gesto.naMaquina) abre(k);
    folha.classList.add('arrasta');
    gesto.tam = eixo === 'y' ? folha.offsetHeight : folha.offsetWidth;
    if (gesto.naMaquina) poePainel(1);
  }
  if (e.cancelable) e.preventDefault();
  // d > 0 empurra o painel para fora; d < 0 puxa para dentro
  const d = ((gesto.eixo === 'y' ? t.clientY : t.clientX) - gesto.p0) * PAINEIS[gesto.k].sai;
  gesto.marcas.push([e.timeStamp, d]); if (gesto.marcas.length > 4) gesto.marcas.shift();
  poePainel(gesto.naMaquina ? 1 + d / gesto.tam : d / gesto.tam);
}, { passive: false });
document.addEventListener('touchend', e => {
  const g = gesto; gesto = null;
  if (!g?.ativo) return;
  engoleAte = e.timeStamp + 450;
  // passa de 30% do painel ou sai num gesto rápido (px/ms); um puxão no sentido contrário desfaz
  const [a, b] = [g.marcas[0], g.marcas.at(-1)], d = b?.[1] ?? 0, v = a && b && b[0] > a[0] ? (b[1] - a[1]) / (b[0] - a[0]) : 0;
  let aberto;
  if (g.naMaquina) aberto = (-d > g.tam * 0.3 || v < -0.45) && v < 0.3;
  else aberto = !(d > g.tam * 0.3 || v > 0.45) || v < -0.3;
  soltaPainel(aberto);
});
document.addEventListener('touchcancel', () => { if (gesto?.ativo) soltaPainel(!gesto.naMaquina); gesto = null; });
// um arrasto que começou numa tecla não pode virar um toque nela
document.addEventListener('click', e => { if (e.timeStamp < engoleAte) { e.stopPropagation(); e.preventDefault(); } }, true);
/* ---------- Propriedades: ampliar, escolher para uma Proposta e adicionar a comprada ---------- */
const sel = new Set();
let segura = null, comprador = null;
// camadas por cima do painel; ficam dentro dele porque o resto da página fica inerte com o painel aberto
// cada camada que se sobrepõe a outra desfoca 10% a mais (--nivel)
function sobre(html, classe, empilha = false) {
  if (!empilha) fechaSobre();
  const c = document.createElement('div'); c.className = `sobre ${classe}`; c.popover = 'manual'; c.innerHTML = html;
  c.style.setProperty('--nivel', todos('.sobre').length);
  folha.append(c); c.showPopover(); return c;
}
function fechaSobre() { prop = null; paraLeilao(); todos('.sobre').forEach(c => c.remove()); todos('.mini-t', folha).forEach(m => (m.style.visibility = '')); }
// a carta cresce do lugar dela até ocupar a tela e, ao tocar de novo, volta para o mesmo lugar
function amplia(n) {
  const mini = $(`.mini-t[data-v="${n}"]`, folha); if (!mini) return;
  aberta = n; rascunho = obras.get(n) || 0;
  const r = mini.getBoundingClientRect(), c = sobre(`<div class="fundo" data-do="reduz"></div>${comMarcas(PROPRIEDADES[n - 1])}<div class="acoes"></div>`, 'ampliada');
  const t = $('.titulo', c), acoes = $('.acoes', c), livre = innerHeight - 214;
  const esc = Math.min(innerWidth * .92 / 260, livre / 390), y = Math.max(10, (livre - 390 * esc) / 2);
  t.dataset.do = 'reduz'; mini.style.visibility = 'hidden'; desenhaAcoes();
  const de = `translate(${r.left}px,${r.top}px) scale(${r.width / 260})`;
  const para = `translate(${(innerWidth - 260 * esc) / 2}px,${y}px) scale(${esc})`;
  const ms = calmo ? 0 : 440;
  t.animate([{ transform: de }, { transform: para }], { duration: ms, easing: 'cubic-bezier(.22,1,.36,1)', fill: 'forwards' });
  $('.fundo', c).animate([{ opacity: 0 }, { opacity: 1 }], { duration: ms, fill: 'forwards' });
  acoes.animate([{ opacity: 0, transform: 'translateY(40px)' }, { opacity: 1, transform: 'none' }], { duration: ms, easing: 'cubic-bezier(.22,1,.36,1)', fill: 'forwards' });
}
function reduz() {
  const c = $('.sobre.ampliada'); if (!c || c.dataset.saindo) return;
  if (rascunho !== (obras.get(aberta) || 0)) return perguntaObra();
  c.dataset.saindo = 1;
  const anims = c.getAnimations({ subtree: true }); anims.forEach(a => a.reverse());
  Promise.all(anims.map(a => a.finished)).then(fechaSobre, fechaSobre);
}
// uma Proposta é entre o Jogador da vez e só mais um Jogador
function alterna(n) {
  if (sel.has(n)) { sel.delete(n); return marcaSel(); }
  if (obras.get(n)) return marcaSel('Com casa ou hotel, a Propriedade não pode ser negociada');
  const dono = donos.get(n), outro = [...sel].map(x => donos.get(x)).find(d => d !== s.vez);
  if (dono !== s.vez && outro && outro !== dono) return marcaSel(`A Proposta é entre ${nome(s.vez)} e só mais um Jogador`);
  sel.add(n); marcaSel();
}
function marcaSel(aviso = '') {
  todos('.mini-t:not(.mais)', folha).forEach(m => m.classList.toggle('sel', sel.has(+m.dataset.v)));
  const b = $('.barra-sel', folha); if (!b) return;
  const meus = [...sel].filter(n => donos.get(n) === s.vez).length, deles = sel.size - meus;
  b.innerHTML = sel.size ? `<p class="${aviso ? 'aviso' : ''}">${aviso || `${nome(s.vez)} entrega ${meus} · recebe ${deles}`}</p><button data-do="limpaSel">Limpar</button><button class="forte" data-do="montar">Montar Proposta</button>` : aviso ? `<p class="aviso">${aviso}</p>` : '';
  if (aviso) navigator.vibrate?.(60);
}
// segurar escolhe a carta; sem soltar, arrastar por cima de outras faz com elas o mesmo (escolhe ou desfaz)
// com alguma escolhida, um toque simples também escolhe ou desfaz
folha.addEventListener('pointerdown', e => {
  const m = e.target.closest('.mini-t:not(.mais)'); if (!m || e.target.closest('.sobre')) return;
  m.classList.add('apertando');
  segura = { m, x: e.clientX, y: e.clientY, t: setTimeout(() => comecaArrasto(m), 450) };
});
function comecaArrasto(m) {
  const n = +m.dataset.v;
  m.classList.remove('apertando'); navigator.vibrate?.(25); alterna(n);
  Object.assign(segura, { feito: true, poe: sel.has(n), vistas: new Set([n]), px: segura.x, py: segura.y });
  rolaSel();
}
function arrastaSel(x, y) {
  if (!segura?.feito) return;
  segura.px = x; segura.py = y;
  const m = document.elementFromPoint(x, y)?.closest('.mini-t:not(.mais)');
  if (!m || !folha.contains(m) || m.closest('.sobre')) return;
  const n = +m.dataset.v; if (segura.vistas.has(n)) return;
  segura.vistas.add(n);
  if (sel.has(n) === segura.poe) return;
  alterna(n); if (sel.has(n) === segura.poe) navigator.vibrate?.(12);
}
// perto da borda de cima ou da barra de baixo, o painel rola sozinho enquanto o dedo arrasta
function rolaSel() {
  if (!segura?.feito) return;
  const borda = 90, baixo = innerHeight - ($('.barra-sel', folha)?.offsetHeight || 0) - borda, y = segura.py;
  const passo = y < borda ? -(borda - y) / 6 : y > baixo ? (y - baixo) / 6 : 0;
  if (passo) { folha.scrollTop += passo; arrastaSel(segura.px, segura.py); }
  segura.raf = requestAnimationFrame(rolaSel);
}
const largaSegura = () => { clearTimeout(segura.t); cancelAnimationFrame(segura.raf); segura.m.classList.remove('apertando'); segura = null; };
folha.addEventListener('pointermove', e => {
  if (segura?.feito) return arrastaSel(e.clientX, e.clientY);
  if (segura && Math.hypot(e.clientX - segura.x, e.clientY - segura.y) > 10) largaSegura();
});
for (const tipo of ['pointerup', 'pointercancel']) folha.addEventListener(tipo, e => {
  if (!segura) return;
  if (segura.feito) engoleAte = e.timeStamp + 400; // o toque que terminou a pressão não amplia a carta
  largaSegura();
});
folha.addEventListener('contextmenu', e => { if (e.target.closest('.mini-t')) e.preventDefault(); });
// a Proposta: o Jogador da vez monta, passa o celular, e o outro desliza para ver e encosta o Cartão ou recusa (#10)
let prop = null, tentativas = { vez: 0, usadas: 0 };
const restam = () => (tentativas.vez === s.vez ? 3 - tentativas.usadas : 3);
function montaProposta(com) {
  if (s.fim) return;
  const vez = s.vez, outro = com ?? [...sel].map(n => donos.get(n)).find(d => d !== vez);
  sobre(`<div class="fundo"></div><div class="cartao-prop"></div>`, 'proposta');
  prop = { com: outro, fase: outro ? 'monta' : 'quem', teclas: { vez: [], com: [] }, edita: null, msg: '', hip: {} };
  desenhaProposta();
}
const daProposta = id => [...sel].filter(n => donos.get(n) === id).map(n => PROPRIEDADES[n - 1]);
const dinheiroDe = lado => L.valor({ teclas: prop.teclas[lado] }).total;
// hipotecadas que um Jogador recebe na Proposta; ele escolhe quitar (hipoteca + 10%) ou pagar só os 10% e manter a hipoteca
const outroLado = id => (id === s.vez ? prop.com : s.vez);
const hipRecebidas = id => daProposta(outroLado(id)).filter(p => hipotecadas.has(p.n));
const custoHipDe = (p, modo = prop.hip[p.n]) => (modo === 'quita' ? quitacao(p) : juros(p));
const custoHip = id => hipRecebidas(id).reduce((t, p) => t + custoHipDe(p), 0);
// tudo o que sai do Saldo de um Jogador: a diferença, se for ele quem paga, e a hipoteca do que recebe
function saida(id) {
  const a = dinheiroDe('vez'), b = dinheiroDe('com'), paga = a > b ? s.vez : prop.com;
  return (paga === id ? Math.abs(a - b) : 0) + custoHip(id);
}
const podeQuitar = (id, p) => saida(id) - custoHipDe(p) + quitacao(p) <= L.jog(s, id).saldo;
// sem Saldo para quitar, só sobra a opção dos 10%
function ajustaHip() {
  for (const id of [s.vez, prop.com]) for (const p of hipRecebidas(id)) if (prop.hip[p.n] === 'quita' && !podeQuitar(id, p)) prop.hip[p.n] = 'juros';
}
function escolhaHip(p, quem) {
  const decide = (prop.fase === 'monta' && quem === s.vez) || (prop.fase === 'aberta' && quem === prop.com), modo = prop.hip[p.n] ?? 'juros';
  if (!decide) {
    const quando = prop.fase === 'monta' || prop.fase === 'passa' ? `<b>${nome(quem)}</b> decide ao abrir · previsto 10%: ${F(juros(p))}` : `${nome(quem)} ${modo === 'quita' ? `quita: ${F(quitacao(p))}` : `paga 10%: ${F(juros(p))}`}`;
    return `<small class="hip-esc">${quando}</small>`;
  }
  const pode = podeQuitar(quem, p);
  return `<small class="hip-quem">${nome(quem)} decide</small><span class="hip-op" role="group" aria-label="${nome(quem)} decide a hipoteca de ${p.nome}"><button class="${modo === 'quita' ? 'ativo' : ''}" data-do="pHip" data-v="${p.n}:quita" ${pode ? '' : 'disabled'}>Quitar ${F(quitacao(p))}</button><button class="${modo !== 'quita' ? 'ativo' : ''}" data-do="pHip" data-v="${p.n}:juros">Só 10% ${F(juros(p))}</button></span>`;
}
// os termos de um lado: Propriedades e dinheiro
function termos(id, lado, editavel) {
  const l = daProposta(id), v = dinheiroDe(lado), pend = L.valor({ teclas: prop.teclas[lado] }).pendente;
  const itens = l.map(p => `<li><i style="background:${GRUPOS[p.grupo] ?? '#3555b8'}"></i><span>${p.nome}${hipotecadas.has(p.n) ? ` <em>hipotecada</em>${escolhaHip(p, outroLado(id))}` : ''}</span></li>`).join('');
  const dinheiro = v || pend ? `<li class="din"><i>$</i><span>${F(v)}${pend ? ` <em>${pend}…</em>` : ''}</span></li>` : '';
  const botao = editavel ? `<button class="mais-din${prop.edita === lado ? ' ativo' : ''}" data-do="pDinheiro" data-v="${lado}">${v || pend ? 'Mudar o dinheiro' : '+ Dinheiro'}</button>` : '';
  return `<section class="${prop.edita === lado ? 'editando' : ''}"><h3>${nome(id)} entrega</h3>${itens || dinheiro ? `<ul>${itens}${dinheiro}</ul>` : '<p class="so">Nada ainda</p>'}${botao}</section>`;
}
// as regras da #10: troca vale, dinheiro por dinheiro não; cada lado entrega uma Propriedade ou 10K; ninguém fica negativo
function problema() {
  const vez = s.vez, a = dinheiroDe('vez'), b = dinheiroDe('com'), pa = daProposta(vez).length, pb = daProposta(prop.com).length;
  if (L.valor({ teclas: prop.teclas.vez }).pendente || L.valor({ teclas: prop.teclas.com }).pendente) return 'Termine o valor com K ou M';
  if (!pa && !pb) return 'Inclua pelo menos uma Propriedade: dinheiro por dinheiro não vale';
  if (!pa && a < L.MIN) return `${nome(vez)} precisa entregar uma Propriedade ou pelo menos ${F(L.MIN)}`;
  if (!pb && b < L.MIN) return `${nome(prop.com)} precisa entregar uma Propriedade ou pelo menos ${F(L.MIN)}`;
  const paga = a > b ? vez : prop.com, dif = Math.abs(a - b);
  if (dif && L.jog(s, paga).saldo < dif) return `Falta Saldo: ${nome(paga)} tem ${F(L.jog(s, paga).saldo)} e pagaria ${F(dif)}`;
  if (saida(vez) > L.jog(s, vez).saldo) return `Falta Saldo: ${nome(vez)} tem ${F(L.jog(s, vez).saldo)} e pagaria ${F(saida(vez))}, com a hipoteca`;
  if (restam() <= 0) return `As 3 Propostas desta Vez já foram usadas`;
  return '';
}
function diferenca() {
  const a = dinheiroDe('vez'), b = dinheiroDe('com'), dif = Math.abs(a - b);
  if (!a && !b) return 'Sem dinheiro entre os dois: só as Propriedades trocam de dono.';
  if (!dif) return 'Os valores se anulam: nenhum dinheiro se move.';
  return `Só a diferença se move: <b>${nome(a > b ? s.vez : prop.com)}</b> paga <b>${F(dif)}</b> a <b>${nome(a > b ? prop.com : s.vez)}</b>.`;
}
// a diferença e, embaixo, o que cada um paga ao Banco pela hipoteca
const resumo = () => `${diferenca()}${[s.vez, prop.com].filter(id => custoHip(id)).map(id => `<br><b>${nome(id)}</b> paga <b>${F(custoHip(id))}</b> ao Banco pela hipoteca.`).join('')}`;
// quem recebe precisa ter o Saldo de tudo o que sai, incluindo a hipoteca
const faltaAceite = () => (saida(prop.com) > L.jog(s, prop.com).saldo ? `Falta Saldo: ${nome(prop.com)} tem ${F(L.jog(s, prop.com).saldo)} e pagaria ${F(saida(prop.com))}` : '');
const TECLAS_P = ['1', '2', '3', '4', '5', '6', '7', '8', '9', ',', '0', '⌫', 'K', 'M', 'OK'];
function desenhaProposta() {
  const c = $('.sobre.proposta .cartao-prop'); if (!c || !prop) return;
  if (prop.com) ajustaHip();
  const vez = s.vez, com = prop.com;
  c.classList.toggle('fixa', ['monta', 'passa', 'aberta'].includes(prop.fase));
  if (prop.fase === 'quem') {
    c.innerHTML = `<h2>Proposta</h2><p class="de">Para quem é a Proposta?</p><div class="quem">${s.jogadores.filter(j => j.id !== vez).map(j => `<button data-do="com" data-v="${j.id}"><i style="background:${j.cor}"></i>${j.nome}</button>`).join('')}</div><button data-do="fechaSobre">Voltar</button>`;
    return;
  }
  if (prop.fase === 'monta') {
    const erro = problema();
    const corpo = $('.corpo', c)?.scrollTop ?? 0;
    c.innerHTML = `<header class="topo-p"><h2>Proposta</h2>${saldoDe(vez)}</header><p class="de">de <b>${nome(vez)}</b> para <b>${nome(com)}</b> · ${restam()} de 3 nesta Vez</p>
      <div class="corpo"><div class="lados">${termos(vez, 'vez', true)}${termos(com, 'com', true)}</div>
      <p class="dif">${resumo()}</p></div>
      ${prop.edita ? `<div class="teclado-p" role="group" aria-label="Dinheiro que ${nome(prop.edita === 'vez' ? vez : com)} entrega">${TECLAS_P.map(t => `<button data-do="pTecla" data-v="${t}" class="${t === 'OK' ? 'forte' : ''}">${t}</button>`).join('')}</div>` : ''}
      ${erro ? `<p class="msg">${erro}</p>` : ''}
      <div class="dupla"><button data-do="fechaSobre">Voltar</button><button class="forte" data-do="pApresenta" ${erro ? 'disabled' : ''}>Apresentar</button></div>`;
    $('.corpo', c).scrollTop = corpo;
    return;
  }
  // passar o celular: o Cartão de quem recebe, e a Proposta trancada até esse Cartão encostar
  if (prop.fase === 'passa' || prop.fase === 'aberta') {
    const aberta = prop.fase === 'aberta';
    c.innerHTML = `<div class="passa"><p class="aviso-g">${aberta ? `Proposta de ${nome(vez)} para` : 'Passe o celular para'}</p><h2>${nome(com)}</h2>
        <div class="cartao-g${aberta ? ' lido' : ''}">${desenhoCartao(L.jog(s, com))}</div>${aberta ? saldoDe(com, 'centro') : ''}</div>
      <div class="cofre${aberta ? ' aberto' : ''}">
        <div class="termos"><div class="lados">${termos(com, 'com', false)}${termos(vez, 'vez', false)}</div><p class="dif">${resumo()}</p></div>
        <div class="cadeado" aria-hidden="${aberta}">${CADEADO}<p>Para abrir, ${nome(com)} encosta o Cartão atrás do celular</p></div>
      </div>
      ${prop.msg || (aberta && faltaAceite()) ? `<p class="msg">${prop.msg || faltaAceite()}</p>` : ''}
      ${aberta ? `<div class="dupla"><button class="perigo" data-do="pRecusa">Recusar</button><button class="forte" data-do="pAceita" ${faltaAceite() ? 'disabled' : ''}>Aceitar</button></div>`
        : `${semCartao.has(com) ? teclaSem(com, 'pSem') : ''}<button class="simula" data-do="pSimula">Simular o Cartão de ${nome(com)} (protótipo)</button>`}`;
    return;
  }
  if (prop.fase === 'fim') {
    c.innerHTML = `${prop.fimHtml}<div class="passa devolve"><p class="aviso-g">Devolva o celular para</p><h2>${nome(vez)}</h2>
        <div class="cartao-g">${desenhoCartao(L.jog(s, vez))}</div><p class="pede">Para continuar o jogo, ${nome(vez)} encosta o Cartão atrás do celular</p></div>
      ${prop.msg ? `<p class="msg">${prop.msg}</p>` : ''}${semCartao.has(vez) ? teclaSem(vez, 'pSemVez') : ''}<button class="simula" data-do="pSimulaVez">Simular o Cartão de ${nome(vez)} (protótipo)</button>`;
  }
}
// o Saldo de quem decide, para saber quanto ainda pode oferecer
const saldoDe = (id, classe = '') => `<p class="saldo-p ${classe}"><small>Saldo de ${nome(id)}</small><b class="lcd${L.jog(s, id).saldo < 0 ? ' neg' : ''}">${F(L.jog(s, id).saldo)}</b></p>`;
// o teclado pequeno da Proposta e do Leilão: aplica uma tecla à lista
function aplicaTecla(lista, k) {
  const pend = L.valor({ teclas: lista }).pendente;
  if (k === '⌫') lista.pop();
  else if (k === 'K' || k === 'M') { if (pend) lista.push(k); }
  else if (k !== ',' || !pend.includes(',')) lista.push(k);
}
// "1.5M + 2": o valor fechado e o número ainda sem K ou M
function valorDigitado(teclas) {
  const { total, pendente } = L.valor({ teclas });
  return [total ? F(total) : '', pendente.replace(',', '.')].filter(Boolean).join(' + ') || '0';
}
function teclaProposta(t) {
  const lista = prop.teclas[prop.edita];
  if (t !== 'OK') aplicaTecla(lista, t);
  else if (!L.valor({ teclas: lista }).pendente) prop.edita = null;
  toca.tecla(); desenhaProposta();
}
function apresenta() {
  if (problema()) return;
  if (tentativas.vez !== s.vez) tentativas = { vez: s.vez, usadas: 0 };
  tentativas.usadas++; prop.fase = 'passa'; prop.edita = null; desenhaProposta();
}
const CADEADO = '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="4.5" y="10.5" width="15" height="10.5" rx="2.2"/><path d="M8 10.5V7.5a4 4 0 0 1 8 0v3"/><path d="M12 14.6v2.6"/></svg>';
// só o Cartão de quem recebe abre a Proposta; depois de aberta, ele aceita ou recusa nos botões
function cartaoNaProposta(id) {
  if (prop.fase === 'fim') {
    if (id !== s.vez) { prop.msg = `Este Cartão não é de ${nome(s.vez)}`; toca.recusa(); return desenhaProposta(); }
    toca.lido(); return fimProposta();
  }
  if (prop.fase !== 'passa') return;
  if (id !== prop.com) { prop.msg = `Este Cartão não é de ${nome(prop.com)}`; toca.recusa(); return desenhaProposta(); }
  prop.fase = 'aberta'; prop.msg = ''; toca.lido(); desenhaProposta();
}
const textoLado = (id, lado) => [...daProposta(id).map(p => p.nome), dinheiroDe(lado) && F(dinheiroDe(lado))].filter(Boolean).join(' + ') || 'nada';
function aceita() {
  if (faltaAceite()) return;
  // a tentativa já foi contada ao apresentar; desfazer a Proposta a devolve (#10)
  const retratoAntes = retrato(); retratoAntes.tentativas.usadas--;
  const vez = s.vez, com = prop.com, a = dinheiroDe('vez'), b = dinheiroDe('com'), dif = Math.abs(a - b);
  const hips = [vez, com].flatMap(id => hipRecebidas(id).map(p => ({ id, p, modo: prop.hip[p.n] ?? 'juros', valor: custoHipDe(p) })));
  const paga = a > b ? vez : com, recebe = a > b ? com : vez, antes = { [vez]: L.jog(s, vez).saldo, [com]: L.jog(s, com).saldo };
  const nota = `${textoLado(vez, 'vez')} por ${textoLado(com, 'com')}`;
  const vai = daProposta(vez), vem = daProposta(com);
  for (const p of vai) donos.set(p.n, com);
  for (const p of vem) donos.set(p.n, vez);
  if (dif) { L.jog(s, paga).saldo -= dif; L.jog(s, recebe).saldo += dif; }
  for (const h of hips) {
    L.jog(s, h.id).saldo -= h.valor;
    if (h.modo === 'quita') hipotecadas.delete(h.p.n);
  }
  const entregou = (id, lado) => (textoLado(id, lado) === 'nada' ? [] : [`${nome(id)} entregou ${textoLado(id, lado)}`]);
  const partes = [...entregou(vez, 'vez'), ...entregou(com, 'com'),
    ...hips.map(h => `${nome(h.id)} ${h.modo === 'quita' ? 'quitou a hipoteca de' : 'pagou 10% da hipoteca de'} ${h.p.nome}: ${F(h.valor)}`)];
  registra(nome(dif ? paga : vez), nome(dif ? recebe : com), dif, 'Proposta', partes);
  sel.clear(); prop.fase = 'fim'; prop.msg = '';
  const linha = id => `<li><i style="background:${L.jog(s, id).cor}"></i><span>${nome(id)}</span><strong>${F(antes[id])} → ${F(L.jog(s, id).saldo)}</strong></li>`;
  const hipTxt = hips.map(h => `<br><b>${nome(h.id)}</b> ${h.modo === 'quita' ? 'quitou' : 'pagou 10% de'} ${h.p.nome}: <b>${F(h.valor)}</b> ao Banco.`).join('');
  prop.fimHtml = `<h2>Proposta aceita</h2><p class="de">${nota}</p>${dif || hips.length ? `<p class="dif">${dif ? `<b>${nome(paga)}</b> pagou <b>${F(dif)}</b> a <b>${nome(recebe)}</b>.` : ''}${hipTxt}</p><ul class="saldos-p">${linha(vez)}${linha(com)}</ul>` : '<p class="dif">Nenhum dinheiro se moveu.</p>'}<p class="ex">As Propriedades já trocaram de dono, e a Proposta está no Extrato.</p>`;
  desenhaProposta(); if (dif) toca.entra();
  guardaAcao(retratoAntes, `Proposta aceita: ${nota}`);
}
function recusaProposta() {
  prop.fase = 'fim'; prop.msg = ''; toca.recusa();
  const r = restam();
  prop.fimHtml = `<h2>Proposta recusada</h2><p class="de">${r ? `Restam ${r} ${r === 1 ? 'Proposta' : 'Propostas'} nesta Vez.` : 'As 3 Propostas desta Vez foram usadas.'}</p>`;
  desenhaProposta();
}
function fimProposta() { prop = null; fechaSobre(); redesenhaProps(); }
// "+": escolher a Propriedade sem dono em que o Jogador da vez caiu; a compra desconta o preço (#7)
function escolheCompra(id) {
  comprador = id;
  const livres = PROPRIEDADES.filter(p => !donos.has(p.n));
  sobre(`<div class="fundo" data-do="fechaSobre"></div><div class="cartao-prop compra"><h2>Comprar do Banco</h2><p class="de">Toque na Propriedade em que <b>${nome(id)}</b> caiu.</p>
    <div class="cartas">${livres.map(p => `<button class="mini-t" data-do="compra" data-v="${p.n}" aria-label="${p.nome}">${titulo(p)}</button>`).join('')}</div>
    <button data-do="fechaSobre">Voltar</button></div>`, 'proposta');
}
// a pergunta: Comprar desconta o preço; Não comprar leva a leilão, se a Partida tiver Leilão (#11)
function perguntaCompra(n) {
  const p = PROPRIEDADES[n - 1], j = L.jog(s, comprador), v = L.preco(p), falta = j.saldo < v;
  sobre(`<div class="fundo"></div><div class="cartao-prop confirma"><h3 class="pergunta">Comprar ${p.nome} por ${F(v)}?</h3>
    <p class="conta">${j.nome} paga ${F(v)} ao Banco · Saldo ${F(j.saldo)} → ${F(j.saldo - v)}</p>
    ${falta ? `<p class="msg">Saldo insuficiente: ${j.nome} tem ${F(j.saldo)}</p>` : ''}
    <p class="conta">${s.leilao ? `Se ${j.nome} não comprar, ${p.nome} vai a leilão.` : `Se ${j.nome} não comprar, ${p.nome} continua do Banco.`}</p>
    <div class="dupla"><button data-do="naoCompra" data-v="${n}">Não comprar</button><button class="forte" data-do="simCompra" data-v="${n}" ${falta ? 'disabled' : ''}>Comprar</button></div>
    <button data-do="fechaEmpilhada">Escolher outra</button></div>`, 'proposta empilhada', true);
}
function compra(n) {
  const p = PROPRIEDADES[n - 1], j = L.jog(s, comprador), v = L.preco(p);
  if (j.saldo < v) return;
  const antes = retrato();
  j.saldo -= v; donos.set(n, comprador);
  registra(j.nome, 'Banco', v, `Compra · ${p.nome}`);
  toca.sai(); fechaSobre(); redesenhaProps();
  guardaAcao(antes, `${p.nome} é de ${j.nome}. Pago: ${F(v)}`);
  mostraNova(n);
}
function naoCompra(n) {
  if (s.leilao) return abreLeilao(n);
  fechaSobre(); mostraBarra(`${PROPRIEDADES[n - 1].nome} continua do Banco`);
}
function mostraNova(n) {
  const nova = $(`.mini-t[data-v="${n}"]`, folha);
  nova?.scrollIntoView({ block: 'nearest', behavior: calmo ? 'auto' : 'smooth' });
  nova?.animate([{ transform: 'scale(.6)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: calmo ? 0 : 380, easing: 'cubic-bezier(.22,1,.36,1)' });
}
/* ---------- Leilão (#11): lances falados, cronômetro na tela e o vencedor encosta o Cartão ---------- */
let lei = null;
const TECLAS_L = ['1', '2', '3', '4', '5', '6', '7', '8', '9', ',', '0', '⌫', 'K', 'M', 'C'];
function abreLeilao(n) {
  sobre(`<div class="fundo"></div><div class="cartao-prop leilao"></div>`, 'proposta');
  lei = { n, fase: 'corre', lances: 0, msg: '', quem: 0, teclas: [] };
  correLeilao();
}
// o cronômetro volta a 15 s: ao abrir, a cada Novo lance e depois de uma recusa
function correLeilao(msg = '') {
  clearInterval(lei.t);
  Object.assign(lei, { fase: 'corre', msg, fim: Date.now() + L.LEILAO_S * 1000, bip: L.LEILAO_S });
  lei.t = setInterval(tique, 100);
  desenhaLeilao();
}
function paraLeilao() { if (lei) clearInterval(lei.t); lei = null; }
function tique() {
  const resta = Math.max(0, lei.fim - Date.now()), seg = Math.ceil(resta / 1000);
  const b = $('.leilao .relogio b'); if (b) b.textContent = seg;
  $('.leilao .relogio')?.style.setProperty('--f', resta / (L.LEILAO_S * 1000));
  if (seg < lei.bip && seg <= 5) { lei.bip = seg; if (seg && sons.tecla) nota(660, 0, .07, 'square', .08); }
  if (!resta) encerraLeilao();
}
function encerraLeilao() {
  clearInterval(lei.t);
  lei.fase = lei.lances ? 'vendido' : 'nada'; lei.msg = '';
  if (lei.lances) { sons.dinheiro && [784, 988, 1175].forEach((f, i) => nota(f, i * .12, .2, 'triangle', .2)); navigator.vibrate?.([80, 60, 80]); }
  desenhaLeilao();
}
function desenhaLeilao() {
  const c = $('.sobre.proposta .leilao'); if (!c || !lei) return;
  const p = PROPRIEDADES[lei.n - 1], msg = lei.msg ? `<p class="msg">${lei.msg}</p>` : '';
  const topo = `<header class="topo-p"><h2>Leilão</h2><p class="saldo-p"><small>Lance inicial</small><b class="lcd">${F(L.LANCE_MIN)}</b></p></header><p class="de">${p.nome}</p>`;
  if (lei.fase === 'corre') {
    c.innerHTML = `${topo}<div class="relogio" role="timer" style="--f:1"><b>${L.LEILAO_S}</b><small>segundos</small><i></i></div>
      <p class="conta">Falem os lances em voz alta. A cada lance, toquem em <b>Novo lance</b> e o tempo volta a ${L.LEILAO_S} s.${lei.lances ? ` · ${lei.lances} ${lei.lances === 1 ? 'lance' : 'lances'}` : ''}</p>${msg}
      <button class="forte lance" data-do="lLance">Novo lance</button>
      <div class="dupla">${lei.lances ? '' : '<button data-do="lVolta">Voltar</button>'}<button data-do="lEncerra">Encerrar (${nome(s.vez)})</button></div>`;
    return;
  }
  if (lei.fase === 'nada') {
    c.innerHTML = `${topo}<p class="dif">Ninguém deu lance. ${p.nome} continua do Banco.</p><button class="forte" data-do="lFecha">Fechar</button>`;
    return;
  }
  if (lei.fase === 'vendido') {
    c.innerHTML = `<h2>Vendido!</h2><p class="de">${p.nome}</p>
      <div class="encoste"><i class="icone-cartao" style="--c:#8a8f8c"></i><p>Quem ganhou encosta o Cartão atrás do celular</p></div>${msg}
      ${[...semCartao].filter(id => L.jog(s, id)).map(id => teclaSem(id, 'lSem')).join('')}<p class="ex">Protótipo: simular o Cartão de</p><div class="simula-c">${[...s.jogadores, ...s.falidos].map(j => `<button data-do="lCartao" data-v="${j.id}" style="--c:${j.cor}">${j.nome}</button>`).join('')}</div>`;
    return;
  }
  if (lei.fase === 'valor') {
    c.innerHTML = `<header class="topo-p"><h2>${nome(lei.quem)}</h2>${saldoDe(lei.quem)}</header><p class="de">Lance vencedor por ${p.nome} · mínimo ${F(L.LANCE_MIN)}</p>
      <p class="lance-v lcd">${valorDigitado(lei.teclas)}</p>
      <div class="teclado-p" role="group" aria-label="Valor do lance">${TECLAS_L.map(k => `<button data-do="lTecla" data-v="${k}">${k}</button>`).join('')}</div>${msg}
      <div class="dupla"><button data-do="lOutro">Outro Cartão</button><button class="forte" data-do="lConfirma">Confirmar</button></div>`;
    return;
  }
  c.innerHTML = lei.fimHtml;
}
function cartaoNoLeilao(id) {
  if (lei.fase !== 'vendido') { if (lei.fase === 'corre') { lei.msg = 'Os Cartões ficam para o fim do Leilão'; toca.recusa(); desenhaLeilao(); } return; }
  const falido = s.falidos.find(j => j.id === id), j = L.jog(s, id);
  if (!falido && !j) { lei.msg = 'Este Cartão não está na Partida'; toca.recusa(); return desenhaLeilao(); }
  // quem faliu ou está na cadeia não dá lance: o Leilão volta a correr (#11)
  if (falido) { toca.recusa(); return correLeilao(`${falido.nome} saiu da Partida. O Leilão continua.`); }
  if (s.cadeia.includes(id)) { toca.recusa(); return correLeilao(`${j.nome} está na cadeia e não dá lance. O Leilão continua.`); }
  toca.lido(); Object.assign(lei, { fase: 'valor', quem: id, teclas: [], msg: '' }); desenhaLeilao();
}
function teclaLeilao(k) {
  if (k === 'C') lei.teclas.length = 0; else aplicaTecla(lei.teclas, k);
  lei.msg = ''; toca.tecla(); desenhaLeilao();
}
function confirmaLance() {
  const { total, pendente } = L.valor({ teclas: lei.teclas }), j = L.jog(s, lei.quem), p = PROPRIEDADES[lei.n - 1];
  if (pendente) { lei.msg = 'Termine o valor com K ou M'; return desenhaLeilao(); }
  if (total < L.LANCE_MIN) { toca.recusa(); return correLeilao(`O lance mínimo é ${F(L.LANCE_MIN)}. O Leilão continua.`); }
  if (j.saldo < total) { toca.recusa(); return correLeilao(`Saldo insuficiente: ${j.nome} tem ${F(j.saldo)}. O Leilão continua.`); }
  const antes = j.saldo, retratoAntes = retrato();
  j.saldo -= total; donos.set(lei.n, j.id);
  registra(j.nome, 'Banco', total, `Leilão · ${p.nome}`);
  toca.sai(); guardaAcao(retratoAntes, `${p.nome} é de ${j.nome}. Pago: ${F(total)}`);
  lei.fase = 'fim';
  lei.fimHtml = `<h2>Leilão encerrado</h2><p class="de">${p.nome} é de <b>${j.nome}</b> por <b>${F(total)}</b>.</p>
    <ul class="saldos-p"><li><i style="background:${j.cor}"></i><span>${j.nome}</span><strong>${F(antes)} → ${F(j.saldo)}</strong></li></ul>
    <p class="ex">A compra está no Extrato.</p><button class="forte" data-do="lFecha">Fechar</button>`;
  desenhaLeilao();
}
function fechaLeilao() {
  const n = lei.n, vendida = donos.has(n);
  paraLeilao(); fechaSobre(); redesenhaProps();
  if (vendida) mostraNova(n);
}
/* ---------- ações da Propriedade ampliada: casas e hotel e hipoteca ---------- */
let aberta = 0, rascunho = 0;
const nomeGrupo = n => (PROPRIEDADES[n - 1].grupo || '').replace('-', ' ');
function redesenhaProps() { const topo = folha.scrollTop; folha.innerHTML = FOLHAS.props(); folha.scrollTop = topo; marcaSel(); }
function desenhaAcoes(msg = '', ok = false) {
  const c = $('.sobre.ampliada .acoes'); if (!c) return;
  const p = PROPRIEDADES[aberta - 1], k = rascunho, hip = hipotecadas.has(aberta), mudou = k !== (obras.get(aberta) || 0);
  if (s.fim) { c.innerHTML = `<p class="dono-de"><i style="background:${L.jog(s, donos.get(aberta)).cor}"></i>${nome(donos.get(aberta))}</p>`; return; }
  if (!daVez(aberta)) {
    c.innerHTML = `<p class="dono-de"><i style="background:${L.jog(s, donos.get(aberta)).cor}"></i>${nome(donos.get(aberta))}${hip ? ' · hipotecada' : ''}</p>${cobranca(p, hip)}`;
    return;
  }
  const rotulo = k === 5 ? 'Hotel' : k ? `${k} ${k === 1 ? 'casa' : 'casas'}` : 'Nenhuma';
  const pecas = k === 5 ? `<span class="obras hotel">${HOTEL}</span>` : `<span class="obras">${CASA.repeat(k)}${'<i></i>'.repeat(L.casasDoHotel(s) - k)}</span>`;
  c.innerHTML = `<p class="dono-de"><i style="background:${L.jog(s, donos.get(aberta)).cor}"></i>${nome(donos.get(aberta))}</p>
    ${p.tipo === 'terreno' ? `<div class="casas"><button data-do="casaMenos" aria-label="Tirar uma casa" ${k ? '' : 'disabled'}>−</button><div><b>${rotulo}</b>${pecas}</div><button data-do="casaMais" aria-label="${k === L.casasDoHotel(s) ? `Trocar as ${k} casas por um hotel` : 'Pôr uma casa'}" ${k === 5 ? 'disabled' : ''}>+</button></div>` : ''}
    <p class="msg${ok ? ' ok' : ''}" aria-live="polite">${msg || (mudou ? `${textoObra().frase}: ${F(textoObra().valor)}. Confirme ao voltar.` : '')}</p>
    <button data-do="hipoteca" ${mudou ? 'disabled' : ''}>${hip ? 'Quitar hipoteca' : 'Hipotecar'}</button>`;
}
// Cobrar aluguel (#7): o Jogador da vez caiu na Propriedade de outro; a Máquina calcula e o visor fica pronto para Confirmar
const aluguelDe = (n, dados = 0) => {
  const p = PROPRIEDADES[n - 1], dono = donos.get(n);
  return L.aluguel(p, { doDono: deQuem(dono), doGrupo: p.grupo ? PROPRIEDADES.filter(x => x.grupo === p.grupo) : [], casas: obras.get(n) || 0, hipotecada: hipotecadas.has(n), dados });
};
function porque(p) {
  const dono = donos.get(p.n), k = obras.get(p.n) || 0;
  if (p.tipo === 'aeroporto') { const q = deQuem(dono).filter(x => x.tipo === 'aeroporto').length; return `${nome(dono)} tem ${q} ${q === 1 ? 'aeroporto' : 'aeroportos'}`; }
  if (k) return `Com ${contaObras(k)}`;
  return doGrupo(p.n).every(x => donos.get(x) === dono) ? `${nome(dono)} tem o grupo completo: aluguel em dobro` : 'Sem construções';
}
function cobranca(p, hip) {
  const dono = donos.get(p.n);
  if (hip) return `<button class="forte" disabled>Cobrar aluguel</button><p class="so-ver">Hipotecada: sem aluguel.</p>`;
  if (p.tipo === 'servico') {
    const dois = deQuem(dono).filter(x => x.tipo === 'servico').length === 2;
    return `<p class="so-ver">Cobrar aluguel: quanto deram os dados? ${dois ? '10' : '4'} × dados × 10K, porque ${nome(dono)} tem ${dois ? 'os dois serviços' : 'um serviço'}.</p>
      <div class="dados">${[2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12].map(d => `<button class="forte" data-do="cobra" data-v="${d}" aria-label="Dados: ${d}, aluguel ${F(aluguelDe(p.n, d))}">${d}</button>`).join('')}</div>`;
  }
  return `<button class="forte" data-do="cobra">Cobrar aluguel · ${F(aluguelDe(p.n))}</button><p class="so-ver">${porque(p)}. ${nome(s.vez)} paga a ${nome(dono)}.</p>`;
}
function cobra(dados) {
  const p = PROPRIEDADES[aberta - 1], dono = donos.get(aberta);
  if (L.cartoes(s).length || s.teclas.length) return desenhaAcoes('Termine antes a Transação que está na Máquina');
  Object.assign(s, { paga: s.vez, recebe: dono, soRecebe: false, teclas: ['+' + aluguelDe(aberta, +dados || 0)], nota: `Aluguel · ${p.nome}${p.tipo === 'servico' ? ` (dados ${dados})` : ''}` });
  toca.lido(); fechaSobre(); fechaFolha();
}
// a marca nova aparece na carta ampliada e na miniatura atrás dela
function trocaMarcas() {
  const p = PROPRIEDADES[aberta - 1], t = $('.sobre.ampliada .titulo');
  if (t) { t.querySelectorAll('.obras,.carimbo').forEach(e => e.remove()); t.insertAdjacentHTML('beforeend', marcas(aberta, rascunho)); t.classList.toggle('hipotecada', hipotecadas.has(aberta)); }
  const mini = $(`.mini-t[data-v="${aberta}"]`, folha); if (mini) mini.innerHTML = comMarcas(p);
}
// só o Jogador da vez mexe nas próprias Propriedades; as dos outros ficam só para ver
const daVez = n => !s.fim && donos.get(n) === s.vez;
function obra(passo) {
  if (!daVez(aberta)) return;
  const n = aberta, k = rascunho, dono = donos.get(n);
  if (passo > 0) {
    if (doGrupo(n).some(x => donos.get(x) !== dono)) return desenhaAcoes(`Para construir, ${nome(dono)} precisa ter todas as do grupo ${nomeGrupo(n)}`);
    if (doGrupo(n).some(x => hipotecadas.has(x))) return desenhaAcoes('Quite as hipotecas do grupo antes de construir');
  }
  // o hotel vem depois de 4 casas, ou de 3 na Partida rápida
  const ultima = L.casasDoHotel(s);
  if (passo > 0 && k === 5) return;
  if (passo > 0 && k === ultima) rascunho = 5;
  else if (passo < 0 && k === 5) rascunho = ultima;
  else rascunho = Math.min(ultima, Math.max(0, k + passo));
  trocaMarcas(); desenhaAcoes(rascunho === 5 && passo > 0 ? `As ${ultima} casas viram um hotel. ${textoObra().frase}: ${F(textoObra().valor)}` : '', true);
  navigator.vibrate?.(15);
}
function hipoteca() {
  if (!daVez(aberta)) return;
  const n = aberta;
  if (!hipotecadas.has(n) && construido(n)) return desenhaAcoes('Venda as casas e o hotel do grupo antes de hipotecar');
  if (rascunho !== (obras.get(n) || 0)) return;
  const p = PROPRIEDADES[n - 1], dono = L.jog(s, donos.get(n)), quitar = hipotecadas.has(n), valor = quitar ? quitacao(p) : p.hipoteca;
  const falta = quitar && dono.saldo < valor;
  sobre(`<div class="fundo"></div><div class="cartao-prop confirma"><h3 class="pergunta">${quitar ? `Deseja quitar a hipoteca de ${p.nome}?` : `Deseja hipotecar ${p.nome}?`}</h3>
    <p class="conta">${quitar ? `${dono.nome} paga ${F(valor)} ao Banco: a hipoteca de ${F(p.hipoteca)} mais 10%` : `O Banco paga ${F(valor)} a ${dono.nome}`} · Saldo ${F(dono.saldo)} → ${F(dono.saldo + (quitar ? -valor : valor))}</p>
    ${falta ? `<p class="msg">Falta Saldo: ${dono.nome} tem ${F(dono.saldo)}</p>` : ''}
    <div class="dupla"><button data-do="hipNao">Não</button><button class="forte" data-do="hipSim" ${falta ? 'disabled' : ''}>Sim, ${quitar ? 'quitar' : 'hipotecar'}</button></div></div>`, 'proposta empilhada', true);
}
// hipotecar: o Banco paga o Valor da Hipoteca; quitar: o dono paga a hipoteca mais 10%
const juros = p => Math.round(p.hipoteca / 10);
const quitacao = p => p.hipoteca + juros(p);
function fechaHip(sim) {
  todos('.sobre.empilhada').forEach(e => e.remove());
  const n = aberta, p = PROPRIEDADES[n - 1], dono = L.jog(s, donos.get(n)), quitar = hipotecadas.has(n), valor = quitar ? quitacao(p) : p.hipoteca;
  if (sim) {
    if (quitar && dono.saldo < valor) return;
    const antes = retrato();
    dono.saldo += quitar ? -valor : valor;
    if (quitar) { hipotecadas.delete(n); registra(dono.nome, 'Banco', valor, `Quitação · ${p.nome}`); }
    else { hipotecadas.add(n); registra('Banco', dono.nome, valor, `Hipoteca · ${p.nome}`); }
    toca[quitar ? 'sai' : 'entra']();
    guardaAcao(antes, `${quitar ? 'Pago' : 'Recebido'}: ${F(valor)}. Saldo de ${dono.nome}: ${F(dono.saldo)}`);
    trocaMarcas();
  }
  desenhaAcoes();
}
// o que o rascunho de casas compra ou vende: cada casa custa o "Custo de cada casa"; o hotel conta como a quinta; vender devolve metade
function textoObra() {
  // cada casa e o hotel contam como um degrau; na Partida rápida, o hotel é o quarto
  const passos = (a, b) => Math.abs(L.degraus(s, b) - L.degraus(s, a));
  const p = PROPRIEDADES[aberta - 1], de = obras.get(aberta) || 0, para = rascunho, qtd = passos(de, para);
  const pecas = (a, b) => { const hotel = b === 5 || a === 5, casas = passos(a, b) - (hotel ? 1 : 0); return [casas && `${casas} ${casas === 1 ? 'casa' : 'casas'}`, hotel && 'o hotel'].filter(Boolean).join(' e '); };
  return para > de
    ? { compra: true, valor: qtd * p.casa, quais: pecas(de, para), frase: `Comprar ${pecas(de, para)}`, pergunta: `Deseja comprar ${pecas(de, para)}?` }
    : { compra: false, valor: qtd * p.casa / 2, quais: pecas(para, de), frase: `Vender ${pecas(para, de)}`, pergunta: `Deseja vender ${pecas(para, de)}?` };
}
const contaObras = k => (k === 5 ? 'hotel' : k ? `${k} ${k === 1 ? 'casa' : 'casas'}` : 'nenhuma construção');
function perguntaObra() {
  const o = textoObra(), dono = L.jog(s, donos.get(aberta)), p = PROPRIEDADES[aberta - 1];
  const falta = o.compra && dono.saldo < o.valor;
  sobre(`<div class="fundo"></div><div class="cartao-prop confirma"><h3 class="pergunta">${o.pergunta}</h3>
    <p class="conta">${p.nome}<br>${o.compra ? `${dono.nome} paga ${F(o.valor)} ao Banco` : `O Banco paga ${F(o.valor)} a ${dono.nome}`} · Saldo ${F(dono.saldo)} → ${F(dono.saldo + (o.compra ? -o.valor : o.valor))}</p>
    ${falta ? `<p class="msg">Falta Saldo: ${dono.nome} tem ${F(dono.saldo)}</p>` : ''}
    <div class="dupla"><button data-do="obraNao">Não, desfazer</button><button class="forte" data-do="obraSim" ${falta ? 'disabled' : ''}>Sim, ${o.compra ? 'comprar' : 'vender'}</button></div></div>`, 'proposta empilhada', true);
}
function fechaObra(sim) {
  todos('.sobre.empilhada').forEach(e => e.remove());
  const n = aberta, dono = L.jog(s, donos.get(n)), p = PROPRIEDADES[n - 1];
  if (sim) {
    const o = textoObra();
    if (o.compra && dono.saldo < o.valor) return;
    const antes = retrato();
    dono.saldo += o.compra ? -o.valor : o.valor;
    if (rascunho) obras.set(n, rascunho); else obras.delete(n);
    const quais = o.quais.replace('o hotel', 'hotel'), nota = `${o.compra ? quais[0].toUpperCase() + quais.slice(1) : `Venda de ${quais}`} · ${p.nome}`;
    o.compra ? registra(dono.nome, 'Banco', o.valor, nota) : registra('Banco', dono.nome, o.valor, nota);
    toca[o.compra ? 'sai' : 'entra']();
    guardaAcao(antes, `${o.compra ? 'Pago' : 'Recebido'}: ${F(o.valor)}. Saldo de ${dono.nome}: ${F(dono.saldo)}`);
  } else rascunho = obras.get(n) || 0;
  trocaMarcas(); reduz();
}
/* ---------- desfazer (#12): só a última ação, inteira, enquanto a Vez não passou ---------- */
let desfazivel = null, pedeDesfazer = false, barraT = 0, cartaoErrado = '';
// a barra de 6 segundos fica por cima de tudo: na Máquina depois de uma Transação, ou no painel depois de uma compra
const barra = Object.assign(document.createElement('div'), { className: 'barra-desfaz', popover: 'manual', role: 'status' });
function mostraBarra(texto, desfazer = false) {
  clearTimeout(barraT);
  const casa = folha.open ? folha : document.body;
  if (barra.parentElement !== casa) casa.append(barra);
  // na Máquina, a barra fica no pé do visor, para não cobrir as teclas
  const visor = casa === document.body && $('.visor', tela);
  barra.style.bottom = visor ? `${innerHeight - visor.getBoundingClientRect().bottom + 12}px` : '';
  barra.innerHTML = `<p>${texto}</p>${desfazer ? '<button data-do="desfazer">Desfazer</button>' : ''}`;
  if (!barra.matches(':popover-open')) barra.showPopover();
  barraT = setTimeout(escondeBarra, 6000);
}
function escondeBarra() { clearTimeout(barraT); barra.style.transform = barra.style.opacity = ''; if (barra.matches(':popover-open')) barra.hidePopover(); }
// arrastar a barra para os lados a dispensa; o Desfazer continua no Extrato
let puxa = null, arrastou = false;
barra.addEventListener('pointerdown', e => { puxa = { x: e.clientX, dx: 0, t: e.timeStamp, id: e.pointerId }; clearTimeout(barraT); });
barra.addEventListener('pointermove', e => {
  if (!puxa || e.pointerId !== puxa.id) return;
  puxa.dx = e.clientX - puxa.x;
  if (Math.abs(puxa.dx) < 8) return;
  arrastou = true;
  if (!barra.hasPointerCapture(e.pointerId)) barra.setPointerCapture(e.pointerId);
  barra.style.transition = 'none';
  barra.style.transform = `translateX(${puxa.dx}px)`;
  barra.style.opacity = 1 - Math.min(Math.abs(puxa.dx) / barra.offsetWidth, 1) * .8;
});
for (const tipo of ['pointerup', 'pointercancel']) barra.addEventListener(tipo, e => {
  if (!puxa || e.pointerId !== puxa.id) return;
  const { dx, t } = puxa; puxa = null;
  setTimeout(() => { arrastou = false; });
  const rapido = Math.abs(dx) / Math.max(e.timeStamp - t, 1) > .5;
  barra.style.transition = calmo ? 'none' : 'transform .2s ease-out, opacity .2s ease-out';
  if (tipo === 'pointerup' && (Math.abs(dx) > barra.offsetWidth / 3 || rapido && Math.abs(dx) > 30)) {
    barra.style.transform = `translateX(${Math.sign(dx) * innerWidth}px)`; barra.style.opacity = 0;
    setTimeout(escondeBarra, calmo ? 0 : 200);
  } else {
    barra.style.transform = ''; barra.style.opacity = '';
    barraT = setTimeout(escondeBarra, 3000);
  }
});
// um arrasto não vale como toque no Desfazer
barra.addEventListener('click', e => { if (arrastou) e.stopPropagation(); }, true);
function fechaDesfazer() { desfazivel = null; pedeDesfazer = false; escondeBarra(); }
// tudo o que uma ação pode mudar, guardado antes dela
function retrato() {
  return {
    saldos: new Map(s.jogadores.map(j => [j.id, j.saldo])), donos: new Map(donos), obras: new Map(obras), hipotecadas: new Set(hipotecadas),
    tentativas: { ...tentativas }, transacao: { paga: s.paga, recebe: s.recebe, soRecebe: s.soRecebe, teclas: [...s.teclas], nota: s.nota }, linhas: extrato.length,
  };
}
// as linhas que a ação pôs no Extrato são dela; desfazer risca todas
function guardaAcao(antes, texto, reabre = false) {
  desfazivel = { antes, reabre, vez: s.vez, texto, linhas: extrato.slice(0, extrato.length - antes.linhas) };
  mostraBarra(texto, true);
}
function desfaz() {
  const d = desfazivel;
  if (!d || d.vez !== s.vez || s.animando || s.fim) return;
  if (L.cartoes(s).length || s.teclas.length) return mostraBarra('Cancele antes a Transação que está na Máquina');
  for (const j of s.jogadores) if (d.antes.saldos.has(j.id)) j.saldo = d.antes.saldos.get(j.id);
  donos = new Map(d.antes.donos);
  obras.clear(); d.antes.obras.forEach((k, n) => obras.set(n, k));
  hipotecadas.clear(); d.antes.hipotecadas.forEach(n => hipotecadas.add(n));
  tentativas = { ...d.antes.tentativas };
  // a Transação volta ao visor, com os Cartões e o valor, para corrigir e Confirmar de novo
  if (d.reabre) Object.assign(s, d.antes.transacao, { teclas: [...d.antes.transacao.teclas] });
  const h = hora(new Date());
  for (const e of d.linhas) e.desfeita = h;
  fechaDesfazer(); toca.tecla(); navigator.vibrate?.(40);
  refazTela(d);
}
function refazTela(d) {
  if (d.reabre) { if (folha.open) folha.close(); return desenha(); }
  if (prop?.fase === 'fim') {
    prop.fimHtml = `<h2>Proposta desfeita</h2><p class="de">O dinheiro, as Propriedades e as hipotecas voltaram como estavam, e ${nome(s.vez)} recuperou a tentativa.</p>`;
    return desenhaProposta();
  }
  if (folha.open && folha.dataset.k === 'props') { fechaSobre(); redesenhaProps(); }
  else if (folha.open && folha.dataset.k === 'extrato') abre('extrato');
  desenha();
  mostraBarra(`Desfeito: ${d.texto}`);
}
// no Extrato, a última ação pede o Cartão do Jogador da vez
function desfazNoExtrato() {
  if (desfazivel.vez !== s.vez) return '';
  if (!pedeDesfazer) return '<button class="desfazer" data-do="exDesfaz">Desfazer</button>';
  return `<span class="pede-cartao">${cartaoErrado || `Encoste o Cartão de ${nome(s.vez)} para desfazer`}${semCartao.has(s.vez) ? teclaSem(s.vez, 'exSem') : ''}<button data-do="exSimula">Simular o Cartão (protótipo)</button><button data-do="exNao">Voltar</button></span>`;
}
function cartaoDoDesfazer(id) {
  if (id !== s.vez) { cartaoErrado = `Este Cartão não é de ${nome(s.vez)}`; toca.recusa(); abre('extrato'); cartaoErrado = ''; return; }
  toca.lido(); pedeDesfazer = false; desfaz();
}
folha.addEventListener('change', e => {
  const d = e.target.dataset;
  if (d.som) sons[d.som] = e.target.checked;
  if ('npLeilao' in d) nova.leilao = e.target.checked;
  if ('npRapida' in d) nova.rapida = e.target.checked;
  if (d.renome) renomeia(+d.renome, e.target.value);
});
// Nova Partida (#18): cada Cartão encostado vira uma linha, na ordem de encostar; o nome se digita na hora
let nova = { lista: [], leilao: true, rapida: false }, renomeMsg = '';
function entraNaPartida(id) {
  if (!L.CARTOES.some(c => c.id === id)) { toca.recusa(); return; }
  if (nova.lista.some(j => j.id === id)) return;
  nova.lista.push({ id, nome: '' }); toca.lido();
  abre('nova'); marcaNova();
  const campo = $(`#folha input[data-nome="${id}"]`); campo?.focus(); campo?.scrollIntoView({ block: 'nearest' });
}
// os motivos de cada linha e o botão Começar mudam a cada letra, sem redesenhar a lista nem perder o teclado
function marcaNova() {
  const l = nova.lista;
  l.forEach((j, i) => {
    const li = $(`#folha .ordem li[data-id="${j.id}"]`); if (!li) return;
    const m = j.nome ? L.problemaNome(j.nome, l.filter((_, k) => k !== i).map(o => o.nome)) : '';
    $('.motivo', li).textContent = m; li.classList.toggle('erro', !!m);
  });
  const falta = L.faltaParaComecar(l), b = $('#folha [data-do=npComeca]'), f = $('#folha .falta-np');
  if (b) { b.disabled = !!falta; b.textContent = falta ? 'Começar' : `Começar com ${l[0].nome.trim()}`; }
  if (f) f.textContent = falta;
}
folha.addEventListener('input', e => {
  const id = +e.target.dataset.nome; if (!id) return;
  const limpo = L.limpaNome(e.target.value); if (limpo !== e.target.value) e.target.value = limpo;
  nova.lista.find(j => j.id === id).nome = limpo; marcaNova();
});
folha.addEventListener('keydown', e => { if (e.key === 'Enter' && e.target.matches('input[type=text]')) e.target.blur(); });
function comecaPartida() {
  if (L.faltaParaComecar(nova.lista)) return;
  const estado = L.novaPartida(nova.lista, nova.leilao, nova.rapida), novosDonos = new Map(), linhas = [];
  // Partida rápida (#19): 2 Propriedades sorteadas para cada Jogador, pagas ao Banco antes da primeira Vez
  if (estado.rapida) {
    const sorteio = L.sorteia(estado.jogadores.map(j => j.id), PROPRIEDADES.map(p => p.n));
    for (const j of estado.jogadores) for (const n of sorteio.get(j.id)) {
      const p = PROPRIEDADES[n - 1], v = L.preco(p);
      j.saldo -= v; novosDonos.set(n, j.id);
      linhas.unshift({ n: linhas.length + 1, hora: hora(new Date()), paga: j.nome, recebe: 'Banco', valor: v, nota: `Sorteio · ${p.nome}` });
    }
  }
  folha.close(); recomeca(estado, novosDonos, linhas);
  if (estado.rapida) abre('sorteio');
}
/* ---------- fim da Partida (#19) ---------- */
const bensDe = id => deQuem(id).map(p => ({ p, casas: obras.get(p.n) || 0, hipotecada: hipotecadas.has(p.n) }));
function duracao() {
  const min = Math.round(((s.fim?.hora ?? Date.now()) - s.inicio) / 60_000);
  return min >= 60 ? `${Math.floor(min / 60)}h ${min % 60}min` : `${min} min`;
}
// a Partida fica só para consulta: sem Cartões, sem Desfazer, com o resultado a um toque
function termina(modo) {
  s.fim = { modo, hora: Date.now() };
  fechaDesfazer(); fechaSobre(); sel.clear();
  extrato.unshift({ sep: `Fim da Partida · ${hora(new Date())}` });
  desenha(); abre('fim');
}
function recomeca(estado, novosDonos, linhas) {
  fechaDesfazer(); s = estado; donos = novosDonos; sel.clear(); obras.clear(); hipotecadas.clear();
  extrato.splice(0, Infinity, ...linhas); marcaVez(); mostra = {}; aviso = ''; monta();
}
// corrigir o nome no meio da Partida: mesmas regras da Nova Partida; um nome que não serve volta ao anterior
function renomeia(id, valor) {
  const j = L.jog(s, id), nome = L.limpaNome(valor).trim();
  const m = L.problemaNome(nome, s.jogadores.filter(o => o !== j).map(o => o.nome));
  renomeMsg = m ? `${m}: ${j.nome} continua com o mesmo nome.` : '';
  if (!m) j.nome = nome;
  abre('config'); desenha();
}
// Falência: as Propriedades voltam ao Banco limpas, sem casas, sem hipoteca e sem leilão (#8)
function devolveDosFalidos() {
  const ids = new Set(s.jogadores.map(j => j.id));
  for (const [n, id] of donos) if (!ids.has(id)) { donos.delete(n); obras.delete(n); hipotecadas.delete(n); }
}

async function ligaNfc() {
  if (!('NDEFReader' in window)) { avisa('Este navegador não lê NFC'); return desenha(); }
  try {
    const leitor = new NDEFReader(); await leitor.scan(); nfc = 'ligado';
    leitor.onreading = e => { const b = (e.serialNumber || '').toLowerCase().split(':')[1]; cartao(CHIPS[b] ?? 0); };
    leitor.onreadingerror = () => { if (!s.animando) trata({ tipo: 'recusa', msg: 'Não deu para ler. Encoste de novo' }); };
    avisa('Cartões reais ligados');
  } catch (e) { nfc = 'erro: ' + e.name; avisa('O NFC não foi liberado: ' + e.name); }
  desenha();
}

const ACOES = {
  tecla: t => { if (!s.fim) trata(L.teclar(s, t)); }, cartao: id => cartao(+id), inicio: () => { if (!s.fim) trata(L.inicio(s)); }, inverter: () => trata(L.inverter(s)),
  confirmar: () => {
    const f = L.falta(s); if (f && !s.animando) { avisa(f); return desenha(); }
    // só uma Transação feita devolve a animação; é ela que ganha o Desfazer
    const antes = retrato();
    trata(L.confirmar(s))?.then(() => { const e = extrato[0]; guardaAcao(antes, `${e.paga} pagou ${F(e.valor)} a ${e.recebe}`, true); });
  },
  desfazer: () => desfaz(), exDesfaz: () => { pedeDesfazer = true; abre('extrato'); }, exNao: () => { pedeDesfazer = false; abre('extrato'); },
  exSimula: () => cartao(s.vez), exSem: () => cartao(s.vez),
  semCartao: id => porTecla(+id), pSem: () => cartaoNaProposta(prop.com), pSemVez: () => cartaoNaProposta(s.vez), lSem: id => cartaoNoLeilao(+id),
  usaSem: id => { id = +id; semCartao.has(id) ? semCartao.delete(id) : semCartao.add(id); trocaMsg = ''; abre('config'); desenha(); },
  trocaChip: id => { trocando = +id; trocaMsg = ''; abre('config'); }, naoTroca: () => { trocando = null; trocaMsg = ''; abre('config'); },
  chipNovo: () => chipNovo(false), chipMuda: () => chipNovo(true),
  cancelar: () => { if (s.animando) return; L.cartoes(s).length === 2 ? abre('cancelar') : trata(L.remover(s, 'todos')); },
  limpaValor: () => trata(L.limparValor(s)),
  tira: q => { folha.close(); trata(L.remover(s, q)); },
  saldos: () => abre('saldos'), props: () => abre('props'),
  carta: n => (sel.size ? alterna(+n) : amplia(+n)), reduz: () => reduz(), mais: id => +id === s.vez && escolheCompra(+id), compra: n => perguntaCompra(+n), simCompra: n => compra(+n), naoCompra: n => naoCompra(+n),
  fechaEmpilhada: () => todos('.sobre.empilhada').forEach(e => e.remove()), cobra: d => cobra(d),
  lLance: () => { lei.lances++; toca.tecla(); navigator.vibrate?.(30); correLeilao(); }, lEncerra: () => encerraLeilao(), lFecha: () => fechaLeilao(),
  lVolta: () => { const n = lei.n; paraLeilao(); escolheCompra(s.vez); perguntaCompra(n); },
  lCartao: id => cartaoNoLeilao(+id), lTecla: k => teclaLeilao(k), lConfirma: () => confirmaLance(), lOutro: () => { Object.assign(lei, { fase: 'vendido', msg: '' }); desenhaLeilao(); },
  npSobe: i => { const l = nova.lista; [l[i - 1], l[i]] = [l[i], l[i - 1]]; abre('nova'); marcaNova(); },
  npTira: id => { nova.lista = nova.lista.filter(j => j.id !== +id); abre('nova'); marcaNova(); },
  npCartao: id => entraNaPartida(+id), npComeca: () => comecaPartida(),
  casaMais: () => obra(1), casaMenos: () => obra(-1), hipoteca: () => hipoteca(),
  obraSim: () => fechaObra(true), obraNao: () => fechaObra(false), hipSim: () => fechaHip(true), hipNao: () => fechaHip(false),
  pHip: v => { const [n, modo] = v.split(':'); prop.hip[n] = modo; desenhaProposta(); },
  pDinheiro: lado => { prop.edita = lado; desenhaProposta(); }, pTecla: t => teclaProposta(t), pApresenta: () => apresenta(),
  pAceita: () => aceita(), pRecusa: () => recusaProposta(), pSimula: () => cartaoNaProposta(prop.com),
  pSimulaVez: () => cartaoNaProposta(s.vez),
  config: () => abre('config'), encerrar: () => { encerrando = 'sem'; abre('config'); }, encerrarCom: () => { encerrando = 'apuracao'; abre('config'); }, encerraCom: () => termina('apuracao'), resultado: () => abre('fim'), sorteioOk: () => folha.close(), naoEncerra: () => { encerrando = false; abre('config'); }, encerra: () => ACOES.zera(),
  montar: () => montaProposta(), limpaSel: () => { sel.clear(); marcaSel(); }, com: id => { prop.com = +id; prop.fase = 'monta'; desenhaProposta(); }, fechaSobre: () => fechaSobre(), extrato: () => abre('extrato'), sons: () => abre('sons'), passar: () => abre('passar'), painel: () => abre('painel'), fecha: () => fechaFolha(),
  passou: q => {
    folha.close();
    const antes = s.falidos.length, ev = L.passarVez(s, q === 'cadeia');
    for (const j of s.falidos.slice(antes)) extrato.unshift({ saiu: j.nome });
    fechaDesfazer(); devolveDosFalidos();
    if (L.acabou(s)) return termina('venceu');
    marcaVez(); trata(ev);
  },
  solta: () => { s.cadeia = s.cadeia.filter(i => i !== s.vez); folha.close(); desenha(); },
  nfc: () => { folha.close(); ligaNfc(); },
  cheia: () => { folha.close(); document.fullscreenElement ? document.exitFullscreen() : document.documentElement.requestFullscreen(); },
  zera: () => { folha.close(); if (s.animando) return; nova = { lista: [], leilao: true, rapida: false }; abre('nova'); },
  exemplo: () => { folha.close(); if (s.animando) return; recomeca(L.novoEstado(), donosDeExemplo(), EXEMPLO_EXTRATO); },
};
document.addEventListener('click', e => { const b = e.target.closest('[data-do]'); if (b && !b.disabled) { ultima = Date.now(); ACOES[b.dataset.do](b.dataset.v); } });
setInterval(() => { if (!s.animando && !folha.open && L.cartoes(s).length && !s.teclas.length && Date.now() - ultima > L.OCIOSO_MS) { L.remover(s, 'todos'); desenha(); } }, 1000);
const acorda = () => navigator.wakeLock?.request('screen').catch(() => {});
document.addEventListener('visibilitychange', () => { if (!document.hidden) acorda(); }); acorda();
monta();
// permissão já dada antes: religa sozinho depois de recarregar
navigator.permissions?.query({ name: 'nfc' }).then(p => { if (p.state === 'granted') ligaNfc(); }).catch(() => {});
window.proto = { get s() { return s; }, get donos() { return donos; }, hipotecadas, sel, cartao, ACOES };

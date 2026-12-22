// PROTÓTIPO DESCARTÁVEL da issue #13.
import * as L from './logica.js';
const $ = (q, r = document) => r.querySelector(q);
const espera = ms => new Promise(r => setTimeout(r, ms));
const calmo = matchMedia('(prefers-reduced-motion: reduce)').matches;
const tela = $('#tela'), folha = $('#folha'), proto = $('#proto');
const NOMES = { M: 'Máquina', A: 'Maquininha', B: 'Dois lados', C: 'Frase' };
// Linhas de exemplo para o recibo não abrir vazio; não mexem nos Saldos.
const EXEMPLO_EXTRATO = [['Banco', 'Ana', 2e6, '20:41'], ['Ana', 'Beto', 580e3, '20:44'], ['Caio', 'Banco', 150e3, '20:47'], ['Beto', 'Maria Eduarda', 1.5e6, '20:52'], ['Edu', 'Caio', 60e3, '20:55'], ['Maria Eduarda', 'Banco', 2.08e6, '20:58'], ['Banco', 'Edu', 2e6, '21:03']]
  .map(([paga, recebe, valor, h], i) => ({ n: i + 1, hora: h, paga, recebe, valor, ex: true })).reverse();
const extrato = [...EXEMPLO_EXTRATO];
const hora = d => d.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
const tres = n => String(n).padStart(3, '0');
// Só para a lista não abrir vazia; os dados reais saem da issue #3.
const EXEMPLO_PROPS = { 1: ['Paris', 'Londres'], 2: ['Roma'], 3: ['Nova York', 'Tóquio', 'Sydney'], 4: [], 5: ['Cairo'] };
const FORA = { id: 6, cor: '#e87000' };
// Cartão real: só o segundo byte do UID, como está registrado na issue #2.
const CHIPS = { '32': 1, a5: 2, '2f': 3, f7: 4, e6: 5, fa: 6 };

let s = L.novoEstado(), v = new URLSearchParams(location.search).get('variant') || 'M';
if (!NOMES[v]) v = 'M';
// A máquina original usa ponto decimal, e a fonte do visor só tem o hífen comum.
const F = x => v === 'M' ? L.fmt(x).replace(',', '.').replace('−', '-') : L.fmt(x);
let mostra = {}, aviso = '', avisoT, ultima = Date.now(), nfc = 'desligado';
const sons = { cartao: true, tecla: true, dinheiro: true };

const svg = d => `<svg viewBox="0 0 24 24" aria-hidden="true">${d}</svg>`;
const I = {
  saldos: svg('<ellipse cx="12" cy="6" rx="7" ry="3"/><path d="M5 6v6c0 1.7 3.1 3 7 3s7-1.3 7-3V6M5 12v6c0 1.7 3.1 3 7 3s7-1.3 7-3v-6"/>'),
  som: svg('<path d="M4 9.5v5h3.5L12 18.5v-13L7.5 9.5zM15.5 9a4 4 0 0 1 0 6M18 6.5a7.6 7.6 0 0 1 0 11"/>'),
  inverter: svg('<path d="M8 20V5M4 9l4-4 4 4M16 4v15M12 15l4 4 4-4"/>'),
  apaga: svg('<path d="M9 5h11v14H9l-6-7zM12 9.5l5 5M17 9.5l-5 5"/>'),
  x: svg('<path d="M6 6l12 12M18 6L6 18"/>'), ok: svg('<path d="M4.5 12.5l5 5L19.5 7"/>'),
  bloqueio: svg('<circle cx="12" cy="12" r="8.5"/><path d="M6 6l12 12"/>'),
  props: svg('<path d="M10 20v-4.5a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1V20h2.5a2 2 0 0 0 2-2v-6.5h1.3a.7.7 0 0 0 .4-1.25L12.9 4.7a1.5 1.5 0 0 0-1.8 0l-7 5.55a.7.7 0 0 0 .4 1.25H6V18a2 2 0 0 0 2 2z"/>'),
  extrato: svg('<path d="M5.5 21V4.5A1.5 1.5 0 0 1 7 3h7.5l4 4v14l-2.17-1.6-2.16 1.6-2.17-1.6-2.17 1.6-2.16-1.6zM14.5 3v3a1 1 0 0 0 1 1h3M8.5 8h3.5M8.5 11.5h6.5M8.5 15h6.5"/>'),
  mais: svg('<path d="M12 5.5v.01M12 12v.01M12 18.5v.01"/>'),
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

/* ---------- A: a maquininha ---------- */
const A = {
  monta: () => `<section class="A">
    <header><b class="vez"></b><button data-do="saldos" aria-label="Saldos">${I.saldos}</button><button data-do="sons" aria-label="Sons">${I.som}</button><button class="passar" data-do="passar">Passar a vez</button></header>
    <div class="visor"><div class="linhas"></div><p class="recado" role="status"></p><output class="valor" data-valor></output></div>
    <div class="teclas">
      ${'123'.split('').map(n => tecla(n)).join('')}${tecla('M', 'M', 'uni')}
      ${'456'.split('').map(n => tecla(n)).join('')}${tecla('K', 'K', 'uni')}
      ${'789'.split('').map(n => tecla(n)).join('')}<button class="fun" data-do="inverter" aria-label="Inverter Pagador e Recebedor">${I.inverter}</button>
      ${tecla(',')}${tecla('0')}<button class="fun ini" data-do="inicio">Início <b>+2M</b></button>
    </div>
    <footer><button class="nao" data-do="cancelar">${I.x}Cancelar</button><button class="cor" data-do="tecla" data-v="apaga" aria-label="Corrigir">${I.apaga}</button><button class="sim" data-do="confirmar">${I.ok}Confirmar</button></footer></section>`,
  atualiza(r) {
    const n = L.cartoes(s).length;
    $('.vez', r).textContent = `Vez de ${nome(s.vez)}`;
    r.classList.toggle('vazio', !n);
    const linha = lado => {
      const id = s[lado], rot = lado === 'paga' ? 'Paga' : 'Recebe';
      if (id) return `<div class="linha cheia" data-lado="${lado}" style="${pinta(id)}"><span>${rot}</span><b>${nome(id)}</b><i data-saldo="${id}" class="${neg(id)}">${saldo(id)}</i></div>`;
      return `<div class="linha" data-lado="${lado}"><span>${rot}</span><b>${L.temVez(s) ? 'Banco' : `Falta ${nome(s.vez)}`}</b><i></i></div>`;
    };
    poe($('.linhas', r), JSON.stringify([s.paga, s.recebe, s.vez, L.jog(s, s.vez).saldo * !n]), n ? linha('paga') + linha('recebe')
      : `<div class="espera"><b>${s.soRecebe ? `Encoste o Cartão de ${nome(s.vez)}` : 'Encoste o Cartão'}</b><span>${nome(s.vez)} tem <i class="${neg(s.vez)}">${saldo(s.vez)}</i></span></div>`);
    $('.recado', r).textContent = n || aviso ? recado() : '';
    $('.valor', r).textContent = valorTxt() || (n ? '0' : '');
  },
};

/* ---------- B: dois lados ---------- */
const NOTAS = [10e3, 20e3, 50e3, 100e3, 500e3, 1e6, 5e6];
const B = {
  monta: () => `<section class="B">
    <header><button class="passar" data-do="passar"><b class="vez"></b><span>Passar a vez</span></button><button data-do="saldos" aria-label="Saldos">${I.saldos}</button><button data-do="sons" aria-label="Sons">${I.som}</button></header>
    <div class="campos"><div class="campo" data-lado="paga"></div><div class="campo" data-lado="recebe"></div>
      <div class="costura"><output data-valor></output><button data-do="inverter" aria-label="Inverter Pagador e Recebedor">${I.inverter}</button></div></div>
    <p class="recado" role="status"></p>
    <div class="notas">${NOTAS.map((n, i) => `<button class="nota n${i}" data-do="tecla" data-v="+${n}"><b>${F(n)}</b></button>`).join('')}<button class="nota ini" data-do="inicio">Início<b>+2M</b></button></div>
    <footer><button class="nao" data-do="cancelar">Cancelar</button><button class="cor" data-do="tecla" data-v="apaga">Tirar nota</button><button class="sim" data-do="confirmar">Confirmar</button></footer></section>`,
  atualiza(r) {
    const n = L.cartoes(s).length;
    $('.vez', r).textContent = `Vez de ${nome(s.vez)}`; r.classList.toggle('vazio', !n);
    for (const lado of ['paga', 'recebe']) {
      const id = s[lado], verbo = lado === 'paga' ? 'paga' : 'recebe', el = $(`[data-lado=${lado}]`, r);
      let html;
      if (!n) html = lado === 'paga' ? `<div class="miolo"><b>${s.soRecebe ? `Encoste o Cartão de ${nome(s.vez)}` : 'Encoste o Cartão'}</b><span>${nome(s.vez)} tem <i class="${neg(s.vez)}">${saldo(s.vez)}</i></span></div>` : '';
      else if (id) html = `<div class="tinta" style="${pinta(id)}"></div><div class="miolo" style="${pinta(id)}"><span>${nome(id)} ${verbo}</span><i data-saldo="${id}" class="${neg(id)}">${saldo(id)}</i></div>`;
      else html = L.temVez(s) ? `<div class="miolo"><span>Banco ${verbo}</span></div>` : `<div class="miolo"><span>Falta ${nome(s.vez)}</span></div>`;
      poe(el, [id, n > 0, s.vez, L.temVez(s), s.soRecebe, n ? '' : L.jog(s, s.vez).saldo].join(), html);
      el.classList.toggle('banco', n > 0 && !id);
    }
    $('.recado', r).textContent = n || aviso ? recado() : '';
    $('[data-valor]', r).textContent = valorTxt() || (n ? '0' : '');
  },
};

/* ---------- C: a frase ---------- */
const C = {
  monta: () => `<section class="C">
    <header><b class="vez"></b><button data-do="passar">Passar a vez</button><button data-do="saldos">Saldos</button><button data-do="sons">Sons</button></header>
    <div class="frase"></div><p class="recado" role="status"></p>
    <div class="teclas">
      ${'123'.split('').map(n => tecla(n)).join('')}${tecla('M', 'M', 'uni')}
      ${'456'.split('').map(n => tecla(n)).join('')}${tecla('K', 'K', 'uni')}
      ${'789'.split('').map(n => tecla(n)).join('')}<button class="fun ini" data-do="inicio">Início <b>+2M</b></button>
      ${tecla(',')}${tecla('0')}${tecla('apaga', I.apaga)}<button class="fun" data-do="inverter">Inverter</button>
    </div>
    <footer><button class="nao" data-do="cancelar">Cancelar</button><button class="sim" data-do="confirmar"></button></footer></section>`,
  atualiza(r) {
    const n = L.cartoes(s).length, val = valorTxt(), t = L.valor(s).total;
    $('.vez', r).textContent = `Vez de ${nome(s.vez)}`;
    $('.frase', r).classList.toggle('longa', L.cartoes(s).some(i => nome(i).length > 9));
    const gente = (id, sinal) => `<mark style="${pinta(id)}">${nome(id)}</mark><small><i data-saldo="${id}" class="${neg(id)}">${saldo(id)}</i>${t && !s.animando ? ` <em>fica com ${F(L.jog(s, id).saldo + sinal * t)}</em>` : ''}</small>`;
    const vazio = `<u>${nome(s.vez)}?</u>`, banco = L.temVez(s);
    // só a parte que muda é refeita, para o nome não "entrar" de novo a cada tecla
    if ($('.frase', r)._m !== !!n) { $('.frase', r)._m = !!n; $('.frase', r).innerHTML = n ? '<p class="q" data-lado="paga"></p><p class="v"><span>paga</span> <output data-valor></output></p><p class="q" data-lado="recebe"></p>' : '<p class="espera"></p>'; }
    if (!n) $('.espera', r).innerHTML = `${s.soRecebe ? `Encoste o Cartão de ${nome(s.vez)}` : 'Encoste o Cartão'}<small>${nome(s.vez)} tem <i class="${neg(s.vez)}">${saldo(s.vez)}</i>${val ? `. Valor: <b data-valor>${val}</b>` : ''}</small>`;
    else {
      const lado = (l, sinal, prefixo, oBanco) => {
        const el = $(`[data-lado=${l}]`, r), id = s[l], entra = el._id !== id; el._id = id;
        el.innerHTML = id ? prefixo + gente(id, sinal) : banco ? oBanco : prefixo + vazio;
        if (entra) { el.classList.remove('entra'); void el.offsetWidth; if (id) el.classList.add('entra'); }
      };
      lado('paga', -1, '', 'O Banco'); lado('recebe', 1, 'a ', 'ao Banco');
      $('[data-valor]', r).textContent = val || '…';
    }
    $('.recado', r).textContent = n || aviso ? recado() : '';
    $('.sim', r).textContent = n && !L.falta(s) ? (s.recebe && !s.paga ? `Receber ${val} do Banco` : `Pagar ${val} ${s.recebe ? 'a ' + nome(s.recebe) : 'ao Banco'}`) : 'Confirmar';
  },
};

/* ---------- M: a máquina original ---------- */
const tri = sinal => `<svg class="tri ${sinal === '+' ? 'mais' : 'menos'}" viewBox="0 0 30 26"><path d="M15 2L28 24H2z"/><path class="s" d="${sinal === '+' ? 'M15 11v9M10.5 15.5h9' : 'M10.5 16.5h9'}"/></svg>`;
const ico = (acao, nome, i) => `<button class="ico" data-do="${acao}" aria-label="${nome}">${i}</button>`;
const M = {
  monta: () => `<section class="M">
    <header>${ico('saldos', 'Saldos', I.saldos)}${ico('sons', 'Sons', I.som)}${ico('props', 'Propriedades', I.props)}${ico('extrato', 'Extrato', I.extrato)}<button class="passar" data-do="passar">Passar a vez</button></header>
    <div class="visor"><p class="topo"><span class="vez"></span><i></i></p><div class="linhas"></div><p class="recado" role="status"></p>
      <div class="num"><span aria-hidden="true">~~~~~~~</span><output data-valor></output></div><div class="chega" aria-hidden="true"></div></div>
    <div class="teclas">
      ${tecla('M', 'M', 'uni')}<button class="redonda" data-do="inicio" aria-label="Início: receber 2M"><svg viewBox="0 0 48 24"><path class="ponta" d="M2 12L15 4.5v15z"/><path d="M14 12h20"/><path class="ponta cauda" d="M30 12L46.5 3.5L39.5 12L46.5 20.5z"/></svg></button>${tecla('K', 'K', 'uni')}
      ${[...'789456123'].map(n => tecla(n)).join('')}
      <button class="redonda" data-do="limpaValor" aria-label="Limpar o valor">C</button>${tecla('0')}${tecla(',', '.')}
    </div>
    <footer><button data-do="cancelar" aria-label="Cancelar os Cartões">${I.bloqueio}</button><button data-do="inverter" aria-label="Inverter Pagador e Recebedor">${I.inverter}</button><button class="sim" data-do="confirmar">${I.ok}Confirmar</button></footer></section>`,
  atualiza(r) {
    const n = L.cartoes(s).length;
    $('.vez', r).textContent = `Vez de ${nome(s.vez)}`;
    $('.topo i', r).textContent = n ? '' : saldo(s.vez);
    const linha = (lado, sinal, rot) => {
      const id = s[lado];
      return `<div class="linha" data-lado="${lado}">${tri(sinal)}<span class="rot">${rot}</span>${id ? `<em style="${pinta(id)}"></em><b class="${nome(id).length > 11 ? 'longo' : ''}">${nome(id)}</b><i data-saldo="${id}">${saldo(id)}</i>` : `<em class="sem"></em><b>${L.temVez(s) ? 'Banco' : `Falta ${nome(s.vez)}`}</b>`}</div>`;
    };
    poe($('.linhas', r), JSON.stringify([s.paga, s.recebe, s.vez, s.soRecebe]), n ? linha('paga', '-', 'Paga') + linha('recebe', '+', 'Recebe')
      : `<p class="espera${s.soRecebe ? ' menor' : ''}">${s.soRecebe ? `Encoste o Cartão de ${nome(s.vez)}` : 'Encoste<br>o Cartão'}</p>`);
    $('.recado', r).textContent = n || aviso ? recado() : '';
    $('[data-do=cancelar]', r).disabled = !n || s.animando;
    $('.num', r).hidden = !n && !valorTxt();
    $('[data-valor]', r).textContent = valorTxt() || '0';
  },
  // o Cartão desce de trás do celular, mostra cor e dono, e vira a etiqueta da linha
  leu(id, r) {
    const c = $('.chega', r), alvo = $(`[data-saldo="${id}"]`, r)?.parentElement.querySelector('em'); if (calmo || !alvo) return;
    c.style.cssText = pinta(id); c.textContent = nome(id);
    const a = c.getBoundingClientRect(), b = alvo.getBoundingClientRect(), ease = 'cubic-bezier(.16,1,.3,1)';
    const fim = `translate(${b.left - a.left}px,${b.top - a.top}px) scale(${b.width / a.width},${b.height / a.height})`;
    c.getAnimations().forEach(x => x.cancel());
    c.animate([{ transform: 'translateY(-110%)', opacity: 1, easing: ease }, { transform: 'none', opacity: 1, offset: .4 }, { transform: 'none', opacity: 1, offset: .72, easing: 'cubic-bezier(.7,0,.2,1)' }, { transform: fim, opacity: 1, offset: .98 }, { transform: fim, opacity: 0 }], { duration: 1000 });
  },
};
const TELAS = { M, A, B, C };

/* ---------- desenhar ---------- */
function monta() { tela.innerHTML = TELAS[v].monta(); document.body.dataset.v = v; desenha(); }
function desenha() {
  const r = tela.firstElementChild;
  TELAS[v].atualiza(r);
  r.classList.toggle('aviso', !!aviso); r.classList.toggle('animando', s.animando);
  const pronto = !L.falta(s) && !s.animando;
  $('[data-do=confirmar]', r).setAttribute('aria-disabled', !pronto);
  $('[data-do=passar]', r).disabled = !L.podePassar(s);
  $('[data-do=inicio]', r).disabled = !L.podeInicio(s);
  $('[data-do=inverter]', r).disabled = s.animando || !L.cartoes(s).length;
  proto.innerHTML = `<button data-do="ant" aria-label="Tela anterior">‹</button><b>${v} ${NOMES[v]}</b><button data-do="prox" aria-label="Próxima tela">›</button>
    ${[...s.jogadores, FORA].map(j => `<button class="c" data-do="cartao" data-v="${j.id}" style="--c:${j.cor}" aria-label="Encostar o Cartão ${j.nome || 'fora da Partida'}">${j.nome?.[0] ?? '?'}</button>`).join('')}<button data-do="painel" aria-label="Mais controles">${I.mais}</button>`;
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
  $('.chega', tela)?.getAnimations().forEach(a => a.cancel());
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
function anota(valor) {
  const lado = id => id ? nome(id) : 'Banco';
  extrato.unshift({ n: extrato.length + 1, hora: hora(new Date()), paga: lado(s.paga), recebe: lado(s.recebe), valor });
}
function cartao(id) {
  if (folha.open) { if (!['saldos', 'sons', 'props', 'extrato'].includes(folha.dataset.k)) return; folha.close(); }
  trata(L.tocarCartao(s, id));
}

/* ---------- folhas ---------- */
const FOLHAS = {
  saldos: () => `<h2>Saldos</h2><ul>${s.jogadores.map(j => `<li><i style="background:${j.cor}"></i><b>${j.nome}</b>${j.id === s.vez ? '<span>na vez</span>' : ''}${s.cadeia.includes(j.id) ? '<span>na cadeia</span>' : ''}<strong class="${j.saldo < 0 ? 'neg' : ''}">${F(j.saldo)}</strong></li>`).join('')}</ul><button data-do="fecha">Fechar</button>`,
  extrato: () => `<header><h2>Extrato</h2><p>${new Date().toLocaleDateString('pt-BR')} ${hora(new Date())}</p><p>${extrato.length === 1 ? '1 Transação' : `${extrato.length} Transações`}</p>${extrato.some(e => e.ex) ? `<p>001 a ${tres(EXEMPLO_EXTRATO.length)} são exemplo</p>` : ''}</header>
    ${extrato.length ? `<ul class="rola">${extrato.map(e => `<li><span class="n">${tres(e.n)}<br>${e.hora}</span><span class="q"><b>${e.paga}</b><small>para ${e.recebe}</small></span><strong>${F(e.valor)}</strong></li>`).join('')}</ul>` : '<p class="vazio">Nenhuma Transação ainda</p>'}
    <p class="fim">*** Fim do Extrato ***</p><button data-do="fecha">Fechar</button>`,
  props: () => `<h2>Propriedades</h2><ul class="rola">${s.jogadores.map(j => `<li><i style="background:${j.cor}"></i><b>${j.nome}</b><span class="lista">${(EXEMPLO_PROPS[j.id] || []).join(', ') || 'nenhuma'}</span></li>`).join('')}</ul><p>Nomes de exemplo.</p><button data-do="fecha">Fechar</button>`,
  sons: () => `<h2>Sons</h2>${[['cartao', 'Leitura de Cartões'], ['tecla', 'Teclas'], ['dinheiro', 'Movimentação do Saldo']].map(([k, t]) => `<label>${t}<input type="checkbox" role="switch" data-som="${k}" ${sons[k] ? 'checked' : ''}></label>`).join('')}<p>A vibração da leitura continua ligada.</p><button data-do="fecha">Fechar</button>`,
  cancelar: () => `<h2>Qual Cartão sai da Transação?</h2><button data-do="tira" data-v="paga">Só ${nome(s.paga)}</button><button data-do="tira" data-v="recebe">Só ${nome(s.recebe)}</button><button class="perigo" data-do="tira" data-v="todos">Os dois${s.teclas.length ? ', e o valor' : ''}</button><button data-do="fecha">Voltar</button>`,
  passar: () => {
    const j = L.jog(s, s.vez), p = L.proximo(s).nome, preso = s.cadeia.includes(j.id);
    return j.saldo < 0 ? `<h2>${j.nome} vai à Falência</h2><p>O Saldo está em ${F(j.saldo)}. Se passar a vez agora, ${j.nome} sai da Partida e as Propriedades ficam sem dono.</p><button class="perigo" data-do="passou">Falir e passar para ${p}</button><button data-do="fecha">Voltar</button>`
      : `<h2>Passar a vez para ${p}?</h2><button class="forte" data-do="passou">Passar para ${p}</button>${s.leilao ? (preso ? '<button data-do="solta">Saí da cadeia</button>' : '<button data-do="passou" data-v="cadeia">Fui para a cadeia e passo a vez</button>') : ''}<button data-do="fecha">Voltar</button>`;
  },
  painel: () => `<h2>Controles do protótipo</h2><p>As bolinhas do topo simulam os Cartões. A última não está na Partida.</p><button class="forte" data-do="nfc">${nfc === 'ligado' ? 'Cartões reais ligados' : 'Usar os Cartões reais (NFC)'}</button><button data-do="cheia">Tela cheia</button><button data-do="leilao">Partida com Leilão: ${s.leilao ? 'sim' : 'não'}</button><button data-do="zera">Recomeçar</button><button data-do="fecha">Fechar</button>`,
};
function abre(k) {
  folha.dataset.k = k; folha.innerHTML = FOLHAS[k](); if (!folha.open) folha.showModal();
  // o recibo abre com o foco no próprio papel, sem contorno em volta da lista
  if (k === 'extrato') { folha.tabIndex = -1; folha.focus(); } else folha.removeAttribute('tabindex');
}
folha.addEventListener('click', e => { if (e.target === folha) fechaFolha(); });
folha.addEventListener('close', () => { folha.classList.remove('arrasta'); limpaRecibo(); });

// Gestos do Extrato: na Máquina, arrastar para cima puxa o recibo; no recibo, arrastar para baixo devolve à Máquina.
let gesto = null, engoleAte = 0;
function poeRecibo(y, ms = 0) {
  const h = folha.offsetHeight, yy = Math.min(h, Math.max(0, y));
  folha.style.transition = ms && !calmo ? `transform ${ms}ms cubic-bezier(.22,1,.36,1)` : 'none';
  folha.style.transform = `translateY(${yy}px)`;
  folha.style.setProperty('--vela', String(1 - yy / h));
}
function limpaRecibo() { folha.style.transition = folha.style.transform = ''; folha.style.removeProperty('--vela'); }
function soltaRecibo(aberto) {
  poeRecibo(aberto ? 0 : folha.offsetHeight, 240);
  setTimeout(() => (aberto ? limpaRecibo() : folha.close()), calmo ? 0 : 250);
}
function fechaFolha() {
  if (folha.dataset.k !== 'extrato' || calmo) return folha.close();
  folha.classList.add('arrasta'); poeRecibo(0); requestAnimationFrame(() => soltaRecibo(false));
}
document.addEventListener('touchstart', e => {
  gesto = null; if (e.touches.length > 1) return;
  const noRecibo = folha.open && folha.dataset.k === 'extrato' && folha.contains(e.target);
  const naMaquina = !folha.open && tela.contains(e.target) && !s.animando;
  if (!noRecibo && !naMaquina) return;
  const t = e.touches[0];
  gesto = { x0: t.clientX, y0: t.clientY, abrindo: naMaquina, ativo: false, rola: e.target.closest('.rola'), marcas: [] };
}, { passive: true });
document.addEventListener('touchmove', e => {
  if (!gesto) return;
  const t = e.touches[0], dx = t.clientX - gesto.x0, dy = t.clientY - gesto.y0;
  if (!gesto.ativo) {
    if (Math.abs(dx) > 12 && Math.abs(dx) * 2 > Math.abs(dy)) { gesto = null; return; }
    if (Math.abs(dy) < 12 || Math.abs(dy) < Math.abs(dx) * 2) return;
    const certo = gesto.abrindo ? dy < 0 : dy > 0 && !(gesto.rola && gesto.rola.scrollTop > 0);
    if (!certo) { gesto = null; return; }
    gesto.ativo = true; gesto.y0 = t.clientY;
    if (gesto.abrindo) abre('extrato');
    folha.classList.add('arrasta'); gesto.h = folha.offsetHeight;
    if (gesto.abrindo) poeRecibo(gesto.h);
  }
  if (e.cancelable) e.preventDefault();
  const d = t.clientY - gesto.y0;
  gesto.marcas.push([e.timeStamp, d]); if (gesto.marcas.length > 4) gesto.marcas.shift();
  poeRecibo(gesto.abrindo ? gesto.h + d : d);
}, { passive: false });
document.addEventListener('touchend', e => {
  const g = gesto; gesto = null;
  if (!g?.ativo) return;
  engoleAte = e.timeStamp + 450;
  // passa de 30% do papel ou sai num gesto rápido (px/ms); um puxão no sentido contrário desfaz
  const [a, b] = [g.marcas[0], g.marcas.at(-1)], d = b?.[1] ?? 0, v = a && b && b[0] > a[0] ? (b[1] - a[1]) / (b[0] - a[0]) : 0;
  let aberto;
  if (g.abrindo) aberto = (-d > g.h * 0.3 || v < -0.45) && v < 0.3;
  else aberto = !(d > g.h * 0.3 || v > 0.45) || v < -0.3;
  soltaRecibo(aberto);
});
document.addEventListener('touchcancel', () => { if (gesto?.ativo) soltaRecibo(!gesto.abrindo); gesto = null; });
// um arrasto que começou numa tecla não pode virar um toque nela
document.addEventListener('click', e => { if (e.timeStamp < engoleAte) { e.stopPropagation(); e.preventDefault(); } }, true);
folha.addEventListener('change', e => { sons[e.target.dataset.som] = e.target.checked; });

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
  tecla: t => trata(L.teclar(s, t)), cartao: id => cartao(+id), inicio: () => trata(L.inicio(s)), inverter: () => trata(L.inverter(s)),
  confirmar: () => { const f = L.falta(s); if (f && !s.animando) { avisa(f); return desenha(); } trata(L.confirmar(s)); },
  cancelar: () => { if (s.animando) return; L.cartoes(s).length === 2 ? abre('cancelar') : trata(L.remover(s, 'todos')); },
  limpaValor: () => trata(L.limparValor(s)),
  tira: q => { folha.close(); trata(L.remover(s, q)); },
  saldos: () => abre('saldos'), props: () => abre('props'), extrato: () => abre('extrato'), sons: () => abre('sons'), passar: () => abre('passar'), painel: () => abre('painel'), fecha: () => fechaFolha(),
  passou: q => { folha.close(); trata(L.passarVez(s, q === 'cadeia')); },
  solta: () => { s.cadeia = s.cadeia.filter(i => i !== s.vez); folha.close(); desenha(); },
  ant: () => troca(-1), prox: () => troca(1), nfc: () => { folha.close(); ligaNfc(); },
  cheia: () => { folha.close(); document.fullscreenElement ? document.exitFullscreen() : document.documentElement.requestFullscreen(); },
  leilao: () => { s.leilao = !s.leilao; abre('painel'); }, zera: () => { folha.close(); if (s.animando) return; s = L.novoEstado(); extrato.splice(0, Infinity, ...EXEMPLO_EXTRATO); mostra = {}; aviso = ''; monta(); },
};
function troca(d) {
  if (s.animando) return; const k = Object.keys(NOMES); v = k[(k.indexOf(v) + d + k.length) % k.length];
  const u = new URL(location); u.searchParams.set('variant', v); history.replaceState(null, '', u); monta();
}
document.addEventListener('click', e => { const b = e.target.closest('[data-do]'); if (b && !b.disabled) { ultima = Date.now(); ACOES[b.dataset.do](b.dataset.v); } });
document.addEventListener('keydown', e => { if (e.target.matches('input,textarea') || folha.open) return; if (e.key === 'ArrowLeft') troca(-1); if (e.key === 'ArrowRight') troca(1); });
setInterval(() => { if (!s.animando && !folha.open && L.cartoes(s).length && !s.teclas.length && Date.now() - ultima > L.OCIOSO_MS) { L.remover(s, 'todos'); desenha(); } }, 1000);
const acorda = () => navigator.wakeLock?.request('screen').catch(() => {});
document.addEventListener('visibilitychange', () => { if (!document.hidden) acorda(); }); acorda();
monta();
// permissão já dada antes: religa sozinho depois de recarregar
navigator.permissions?.query({ name: 'nfc' }).then(p => { if (p.state === 'granted') ligaNfc(); }).catch(() => {});
window.proto = { get s() { return s; }, cartao, ACOES };

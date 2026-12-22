// Títulos de posse e Cartões do jogo, desenhados a partir das fotos em images/ (fora do repositório).
// Valores em reais do jogo, transcritos das 28 cartas; a ordem é a das fotos, da mais barata à mais cara.

export const GRUPOS = {
  marrom: '#a2603b', 'azul-claro': '#5ec4ec', rosa: '#dc2a8f', laranja: '#f39018',
  vermelho: '#e23d2b', amarelo: '#fbe91f', verde: '#12a14a', 'azul-escuro': '#1769c4',
};

const K = 1e3, M = 1e6;
// terreno: [nome, grupo, aluguel, 1 casa, 2, 3, 4, hotel, hipoteca, casa]
const t = (nome, grupo, ...v) => ({ tipo: 'terreno', nome, grupo, aluguel: v.slice(0, 6), hipoteca: v[6], casa: v[7] });
const aero = nome => ({ tipo: 'aeroporto', nome, aluguel: [250 * K, 500 * K, M, 2 * M], hipoteca: M });
const servico = (nome, icone) => ({ tipo: 'servico', nome, icone, hipoteca: 750 * K });

export const PROPRIEDADES = [
  t('Estádio Progressive Field, Cleveland', 'marrom', 20 * K, 100 * K, 300 * K, 900 * K, 1.6 * M, 2.5 * M, 300 * K, 500 * K),
  t('Dallas', 'marrom', 40 * K, 200 * K, 600 * K, 1.8 * M, 3.2 * M, 4.5 * M, 300 * K, 500 * K),
  aero("Aeroporto Internacional de O'Hare"),
  t('Hall da Fama e Museu da Música Country', 'azul-claro', 60 * K, 300 * K, 900 * K, 2.7 * M, 4 * M, 5.5 * M, 500 * K, 500 * K),
  t('Arco Gateway, St. Louis', 'azul-claro', 60 * K, 300 * K, 900 * K, 2.7 * M, 4 * M, 5.5 * M, 500 * K, 500 * K),
  t('Shopping da América, Minneapolis', 'azul-claro', 80 * K, 400 * K, M, 3 * M, 4.5 * M, 6 * M, 600 * K, 500 * K),
  t('Parque Olímpico Centenário, Atlanta', 'rosa', 100 * K, 500 * K, 1.5 * M, 4.5 * M, 6.25 * M, 7.5 * M, 700 * K, M),
  servico('Serviço de Telefonia Celular', 'celular'),
  t('Anfiteatro Red Rocks, Denver', 'rosa', 100 * K, 500 * K, 1.5 * M, 4.5 * M, 6.25 * M, 7.5 * M, 700 * K, M),
  t('Sino da Liberdade, Filadélfia', 'rosa', 120 * K, 600 * K, 1.8 * M, 5 * M, 7 * M, 9 * M, 800 * K, M),
  aero('Aeroporto Internacional de Los Angeles'),
  t('South Beach, Miami', 'laranja', 140 * K, 700 * K, 2 * M, 5.5 * M, 7.5 * M, 9.5 * M, 900 * K, M),
  t('Centro Espacial Johnson, Houston', 'laranja', 140 * K, 700 * K, 2 * M, 5.5 * M, 7.5 * M, 9.5 * M, 900 * K, M),
  t('Pioneer Square, Seattle', 'laranja', 160 * K, 800 * K, 2.2 * M, 6 * M, 8 * M, 10 * M, M, M),
  t('Montanha Camelback, Phoenix', 'vermelho', 180 * K, 900 * K, 2.5 * M, 7 * M, 8.75 * M, 10.5 * M, 1.1 * M, 1.5 * M),
  t('Praia de Waikiki, Honolulu', 'vermelho', 180 * K, 900 * K, 2.5 * M, 7 * M, 8.75 * M, 10.5 * M, 1.1 * M, 1.5 * M),
  t('Disney World, Orlando', 'vermelho', 200 * K, M, 3 * M, 7.5 * M, 9.25 * M, 11 * M, 1.2 * M, 1.5 * M),
  aero('Aeroporto Internacional John F. Kennedy'),
  t('French Quarter, Nova Orleans', 'amarelo', 220 * K, 1.1 * M, 3.3 * M, 8 * M, 9.75 * M, 11.5 * M, 1.3 * M, 1.5 * M),
  t('Hollywood, Los Angeles', 'amarelo', 220 * K, 1.1 * M, 3.3 * M, 8 * M, 9.75 * M, 11.5 * M, 1.3 * M, 1.5 * M),
  servico('Serviço de Internet', 'internet'),
  t('Ponte Golden Gate, São Francisco', 'amarelo', 240 * K, 1.2 * M, 3.6 * M, 8.5 * M, 10.25 * M, 12 * M, 1.4 * M, 1.5 * M),
  t('Las Vegas Boulevard, Las Vegas', 'verde', 260 * K, 1.3 * M, 3.9 * M, 9 * M, 11 * M, 12.75 * M, 1.5 * M, 2 * M),
  t('Estádio Wrigley Field, Chicago', 'verde', 260 * K, 1.3 * M, 3.9 * M, 9 * M, 11 * M, 12.75 * M, 1.5 * M, 2 * M),
  t('Casa Branca, Washington D.C.', 'verde', 280 * K, 1.5 * M, 4.5 * M, 10 * M, 12 * M, 14 * M, 1.6 * M, 2 * M),
  aero('Aeroporto Internacional de Atlanta Hartsfield-Jackson'),
  t('Estádio Fenway Park, Boston', 'azul-escuro', 350 * K, 1.75 * M, 5 * M, 11 * M, 13 * M, 15 * M, 1.75 * M, 2 * M),
  t('Nova Iorque', 'azul-escuro', 500 * K, 2 * M, 6 * M, 14 * M, 17 * M, 20 * M, 2 * M, 2 * M),
].map((p, i) => ({ n: i + 1, ...p }));

// $20K, $1.6M: a unidade sai em versalete, como impresso na carta
const valor = v => v >= M ? `$${+(v / M).toFixed(2)}<i>M</i>` : `$${v / K}<i>K</i>`;

const AVIAO = `<svg class="foto aviao" viewBox="0 0 120 120" aria-hidden="true"><rect x="22" y="22" width="76" height="76" fill="#3555b8"/>
  <g transform="rotate(45 60 60)"><defs><linearGradient id="fuse" x1="0" x2="1"><stop offset="0" stop-color="#fff"/><stop offset=".55" stop-color="#e4e7ec"/><stop offset="1" stop-color="#9aa1ad"/></linearGradient></defs>
  <path fill="url(#fuse)" stroke="#6b7280" stroke-width=".8" d="M60 6c3.2 0 5 4 5 9v26l38 20v6l-38-9v24l11 8v5l-16-4-16 4v-5l11-8V58l-38 9v-6l38-20V15c0-5 1.8-9 5-9z"/>
  <g fill="#8a919c"><rect x="40" y="52" width="5" height="11" rx="2"/><rect x="75" y="52" width="5" height="11" rx="2"/><rect x="27" y="58" width="4" height="9" rx="1.5"/><rect x="89" y="58" width="4" height="9" rx="1.5"/></g></g></svg>`;
const ICONES = {
  celular: `<svg class="foto" viewBox="0 0 120 120" aria-hidden="true"><rect x="38" y="6" width="44" height="108" rx="10" fill="#1d1f22"/><rect x="44" y="16" width="32" height="34" rx="2" fill="#35b9d6"/>
    <ellipse cx="60" cy="62" rx="8" ry="5" fill="none" stroke="#8b9096" stroke-width="2.5"/><g fill="#55595f">${[0, 1, 2, 3].map(r => [0, 1, 2].map(c => `<rect x="${45 + c * 11}" y="${74 + r * 9}" width="8" height="4" rx="2"/>`).join('')).join('')}</g></svg>`,
  internet: `<svg class="foto" viewBox="0 0 120 120" aria-hidden="true"><rect x="16" y="12" width="88" height="62" rx="4" fill="#1d1f22"/><rect x="22" y="18" width="76" height="50" fill="#2a6f86"/>
    <path d="M52 74h16l3 10H49z" fill="#2b2e33"/><path d="M14 94h92l8 14H6z" fill="#1d1f22"/><path d="M20 97h80l4 7H16z" fill="#2f8aa3"/></svg>`,
};

export function titulo(p) {
  if (p.tipo === 'aeroporto') return `<article class="titulo esp" data-n="${p.n}">
    ${AVIAO}<h3>${p.nome}</h3>
    <dl><dt>Aluguel</dt><dd>${valor(p.aluguel[0])}</dd>${[2, 3, 4].map((q, i) => `<dt>Com ${q} aeroportos</dt><dd>${valor(p.aluguel[i + 1])}</dd>`).join('')}</dl>
    <p class="hip-esp">Valor da hipoteca – ${valor(p.hipoteca)}</p><hr class="pe"></article>`;
  if (p.tipo === 'servico') return `<article class="titulo esp" data-n="${p.n}">
    ${ICONES[p.icone]}<h3>${p.nome}</h3>
    <p class="regra-esp">Se o “Serviço” tiver dono, o aluguel é 4 vezes o número indicado nos dados, multiplicado por 10K.<br>Se ambos os “Serviços” tiverem o mesmo dono, o aluguel é 10 vezes o número indicado nos dados, multiplicado por 10K.</p>
    <p class="hip-esp">Valor da hipoteca – ${valor(p.hipoteca)}</p><hr class="pe"></article>`;
  const [aluguel, ...casas] = p.aluguel;
  return `<article class="titulo" data-n="${p.n}" style="--g:${GRUPOS[p.grupo]}">
    <header class="faixa"><small>Título de posse</small><h3>${p.nome}</h3></header>
    <p class="alug">Aluguel ${valor(aluguel)}</p>
    <dl>${casas.map((v, i) => `<dt>Com ${i < 4 ? `${i + 1} Casa${i ? 's' : ''}` : 'HOTEL'}</dt><dd>${valor(v)}</dd>`).join('')}</dl>
    <p class="hip">Valor da Hipoteca ${valor(p.hipoteca)}</p>
    <p class="custo">Custo de cada casa ${valor(p.casa)}<br>Hotel ${valor(p.casa)} mais 4 casas</p>
    <p class="regra">Se um jogador possuir TODOS os lotes de qualquer grupo de cor, o ALUGUEL é dobrado para lotes sem construções daquele grupo.</p>
    <hr class="pe"></article>`;
}

// O Cartão de plástico: corpo perolado, faixa vermelha, número em relevo, chip e a cor do Jogador à direita.
// A marca e o mascote do jogo ficam de fora até a issue #15 decidir o uso da marca; no lugar, "BANCO".
const RELEVOS = { 1: 1, 2: 1, 3: 2, 4: 1, 5: 2, 6: 2 };
export function cartao(j) {
  return `<div class="cartao" style="--c:${j.cor}" aria-hidden="true">
    <i class="fita"></i><div class="marca"><b>BANCO</b></div>
    <p class="num">000${j.id} 1935 2005 <span>7070</span></p>
    <p class="dono">${j.nome}</p>
    <svg class="chip" viewBox="0 0 60 46"><rect x="1" y="1" width="58" height="44" rx="7" fill="url(#ouro${j.id})" stroke="#8a6d1d" stroke-width="1.2"/>
      <defs><linearGradient id="ouro${j.id}" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#f3dc8a"/><stop offset=".5" stop-color="#c9a640"/><stop offset="1" stop-color="#e9cd72"/></linearGradient></defs>
      <path d="M1 16h18v14H1M59 16H41v14h18M19 1v15M41 1v15M19 30v15M41 30v15M19 23h22" fill="none" stroke="#8a6d1d" stroke-width="1.2"/></svg>
    <p class="val"><i class="dir"></i>01/35<br>12/05<i class="esq"></i></p>
    <i class="seta"></i><span class="relevo">${'<i></i>'.repeat(RELEVOS[j.id] || 1)}</span></div>`;
}

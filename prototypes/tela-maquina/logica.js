// PROTÓTIPO DESCARTÁVEL da issue #13. Regras da tela da Máquina, sem nada de interface.
// Um "evento" devolvido por cada ação diz à tela o que animar e qual som tocar.
export const MIN = 10_000, MAX = 20_000_000, INICIO = 2_000_000, OCIOSO_MS = 30_000;

export function novoEstado() {
  return {
    jogadores: [
      { id: 1, nome: 'Ana', cor: '#ffff00', tinta: '#2a2400', saldo: 15_000_000 },
      { id: 2, nome: 'Beto', cor: '#0400ff', tinta: '#fff', saldo: 8_420_000 },
      { id: 3, nome: 'Caio', cor: '#00b5b5', tinta: '#002626', saldo: 3_150_000 },
      { id: 4, nome: 'Maria Eduarda', cor: '#40d110', tinta: '#0b2602', saldo: 640_000 },
      { id: 5, nome: 'Edu', cor: '#9728af', tinta: '#fff', saldo: -300_000 },
    ],
    vez: 1, paga: null, recebe: null, soRecebe: false, teclas: [],
    animando: false, leilao: true, cadeia: [],
  };
}

export const jog = (s, id) => s.jogadores.find(j => j.id === id);
export const cartoes = s => [s.paga, s.recebe].filter(Boolean);
export const temVez = s => cartoes(s).includes(s.vez);
export const comBanco = s => cartoes(s).length === 1 && temVez(s);

// "1" "," "5" "M" "2" "5" "0" "K" => 1.750.000; '+500000' é uma nota.
export function valor(s) {
  let soma = 0, num = '';
  for (const t of s.teclas) {
    if (t === 'M' || t === 'K') { soma += parseFloat(num.replace(',', '.')) * (t === 'M' ? 1e6 : 1e3); num = ''; }
    else if (t[0] === '+') soma += +t.slice(1);
    else num += t;
  }
  return { total: Math.round(soma), pendente: num };
}

export function fmt(v) {
  const a = Math.abs(v), sinal = v < 0 ? '−' : '';
  const n = x => String(+x.toFixed(3)).replace('.', ',');
  return sinal + (a >= 1e6 ? n(a / 1e6) + 'M' : a === 0 ? '0' : n(a / 1e3) + 'K');
}

const recusa = msg => ({ tipo: 'recusa', msg });

export function tocarCartao(s, id) {
  if (s.animando || cartoes(s).includes(id)) return { tipo: 'nada' };
  if (!jog(s, id)) return recusa('Este Cartão não está na Partida');
  const n = cartoes(s).length, daVez = jog(s, s.vez).nome;
  if (n === 2) return recusa('Já há dois Cartões. Cancele para trocar');
  if ((n === 1 && !temVez(s) || s.soRecebe) && id !== s.vez) return recusa(`É a vez de ${daVez}`);
  const lado = n === 0 ? (s.soRecebe ? 'recebe' : 'paga') : (s.paga ? 'recebe' : 'paga');
  s[lado] = id; s.soRecebe = false;
  return { tipo: 'lido', id, lado };
}

export function teclar(s, t) {
  if (s.animando) return { tipo: 'nada' };
  const { pendente: p, total } = valor(s);
  const novo = [...s.teclas];
  if (t === 'apaga') { if (!novo.length) return { tipo: 'nada' }; novo.pop(); }
  else if (t === 'K' || t === 'M') { if (!p || +p.replace(',', '.') === 0) return { tipo: 'nada' }; novo.push(t); }
  else if (t === ',') { if (p.includes(',')) return { tipo: 'nada' }; if (!p) novo.push('0'); novo.push(','); }
  else if (t[0] === '+') { if (p) return { tipo: 'nada' }; novo.push(t); }
  else {
    const [int, dec] = p.split(',');
    if (dec !== undefined ? dec.length >= 2 : int.length >= 3) return { tipo: 'nada' };
    if (p === '0') novo.pop();
    novo.push(t);
  }
  const antes = s.teclas; s.teclas = novo;
  if (valor(s).total > MAX && valor(s).total > total) { s.teclas = antes; return recusa('O máximo é 20M por Transação'); }
  if (!novo.length) s.soRecebe = false;
  return { tipo: 'tecla' };
}

export const podeInicio = s => !s.animando && cartoes(s).length < 2 && (cartoes(s).length === 0 || temVez(s));
export function inicio(s) {
  if (!podeInicio(s)) return { tipo: 'nada' };
  s.teclas = ['+' + INICIO];
  if (cartoes(s).length) { s.recebe = s.vez; s.paga = null; } else s.soRecebe = true;
  return { tipo: 'tecla' };
}

export function inverter(s) {
  if (s.animando || !cartoes(s).length) return { tipo: 'nada' };
  [s.paga, s.recebe] = [s.recebe, s.paga];
  return { tipo: 'tecla' };
}

// O que falta para confirmar; null quando está tudo pronto.
export function falta(s) {
  const { total, pendente } = valor(s), daVez = jog(s, s.vez).nome;
  if (!cartoes(s).length) return s.soRecebe ? `Encoste o Cartão de ${daVez}` : 'Encoste o Cartão';
  if (!temVez(s)) return `É a vez de ${daVez}. Falta encostar o Cartão de ${daVez}`;
  if (pendente) return 'Escolha K ou M';
  if (!total) return 'Digite o valor';
  if (total < MIN) return 'O mínimo é 10K';
  return null;
}

// quem: 'paga' | 'recebe' | 'todos'. Com um Cartão só, sai ele e o valor.
export function remover(s, quem) {
  if (s.animando) return { tipo: 'nada' };
  if (quem !== 'todos' && cartoes(s).length === 2) s[quem] = null;
  else { s.paga = s.recebe = null; s.teclas = []; s.soRecebe = false; }
  return { tipo: 'tecla' };
}

// C: só limpa o valor. Quem tira Cartões é o botão de bloqueio, por remover().
export function limparValor(s) {
  if (s.animando || !s.teclas.length) return { tipo: 'nada' };
  s.teclas = []; s.soRecebe = false; return { tipo: 'tecla' };
}

// Os Saldos mudam aqui, de uma vez. A animação depois é só visual.
export function confirmar(s) {
  if (s.animando || falta(s)) return { tipo: 'nada' };
  const v = valor(s).total, passos = [];
  for (const [id, sinal] of [[s.paga, -1], [s.recebe, 1]]) if (id) {
    const j = jog(s, id), de = j.saldo; j.saldo += sinal * v;
    passos.push({ id, lado: sinal < 0 ? 'paga' : 'recebe', de, para: j.saldo });
  }
  s.animando = true;
  return { tipo: 'dinheiro', valor: v, passos };
}
export function terminarAnimacao(s) { s.animando = false; remover(s, 'todos'); }

export function proximo(s) {
  const i = s.jogadores.findIndex(j => j.id === s.vez);
  return s.jogadores[(i + 1) % s.jogadores.length];
}
export const podePassar = s => !s.animando && !cartoes(s).length && !s.teclas.length && s.jogadores.length > 1;
export function passarVez(s, cadeia = false) {
  if (!podePassar(s)) return { tipo: 'nada' };
  const atual = jog(s, s.vez), prox = proximo(s);
  if (cadeia) s.cadeia.push(atual.id);
  s.vez = prox.id;
  if (atual.saldo < 0) s.jogadores = s.jogadores.filter(j => j !== atual);
  return { tipo: 'tecla' };
}

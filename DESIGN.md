---
name: Máquina
description: A máquina de cartões do Monopoly eletrônico, refeita na tela de um celular Android.
colors:
  corpo-claro: "#b4babd"
  corpo: "#a1a8ac"
  corpo-escuro: "#959ca1"
  corpo-tinta: "#23262a"
  sulco: "#7a8186"
  moldura: "#6d7479"
  moldura-fio: "#c9cecf"
  tecla: "#f1ede4"
  tecla-tinta: "#23211d"
  tecla-sombra: "#cbc4b5"
  tecla-inativa: "#dedad1"
  tecla-inativa-tinta: "#8f897c"
  lcd: "#cbd8b4"
  lcd-tinta: "#17231a"
  paga: "#b3243c"
  recebe: "#1d8a3a"
  cartao-1-amarelo: "#ffff00"
  cartao-1-tinta: "#2a2400"
  cartao-2-azul-escuro: "#0400ff"
  cartao-2-tinta: "#ffffff"
  cartao-3-verde-agua: "#00b5b5"
  cartao-3-tinta: "#002626"
  cartao-4-verde-limao: "#40d110"
  cartao-4-tinta: "#0b2602"
  cartao-5-purpura: "#9728af"
  cartao-5-tinta: "#ffffff"
  cartao-6-laranja: "#e87000"
  cartao-6-tinta: "#2b1500"
  folha: "#f6f7f4"
  folha-tinta: "#17201c"
  folha-botao: "#dfe4dd"
  folha-perigo: "#b5271a"
  chave-ligada: "#157a43"
  chave-desligada: "#8b968f"
  papel: "#f8f6f0"
  papel-borda: "#eeebe3"
  papel-tinta: "#2a2724"
  papel-tinta-fraca: "#5e5850"
  papel-botao: "#ebe7dc"
  papel-botao-sombra: "#d3ccbb"
typography:
  visor-valor:
    fontFamily: "Visor14, monospace"
    fontSize: "56px"
    fontWeight: 400
    lineHeight: 1.05
  visor-espera:
    fontFamily: "Visor14, monospace"
    fontSize: "39px"
    fontWeight: 400
    lineHeight: 1.42
  visor-linha:
    fontFamily: "Visor14, monospace"
    fontSize: "21px"
    fontWeight: 400
    lineHeight: 1.35
  visor-topo:
    fontFamily: "Visor14, monospace"
    fontSize: "20px"
    fontWeight: 400
    lineHeight: 1.4
  visor-recado:
    fontFamily: "Visor14, monospace"
    fontSize: "18.5px"
    fontWeight: 400
    lineHeight: 1.5
  tecla:
    fontFamily: "Archivo, sans-serif"
    fontSize: "27px"
    fontWeight: 700
  confirmar:
    fontFamily: "Archivo, sans-serif"
    fontSize: "22px"
    fontWeight: 700
  tecla-topo:
    fontFamily: "Archivo, sans-serif"
    fontSize: "17px"
    fontWeight: 600
  folha-titulo:
    fontFamily: "Archivo, sans-serif"
    fontSize: "26px"
    fontWeight: 700
    lineHeight: 1.1
  folha-corpo:
    fontFamily: "Archivo, sans-serif"
    fontSize: "19px"
    fontWeight: 500
    lineHeight: 1.3
  recibo-titulo:
    fontFamily: "Courier Prime, monospace"
    fontSize: "26px"
    fontWeight: 700
    letterSpacing: "0.24em"
  recibo-corpo:
    fontFamily: "Courier Prime, monospace"
    fontSize: "19px"
    fontWeight: 400
    lineHeight: 1.35
  recibo-valor:
    fontFamily: "Courier Prime, monospace"
    fontSize: "24px"
    fontWeight: 700
rounded:
  etiqueta: "4px"
  visor: "9px"
  tecla-topo: "10px"
  tecla: "12px"
  tecla-unidade: "13px"
  folha: "16px"
  redonda: "50%"
  papel-botao: "6px"
spacing:
  topo: "8px"
  rodape: "12px"
  fileira: "13px"
  corpo: "14px"
  folha: "18px"
components:
  tecla-numero:
    backgroundColor: "{colors.tecla}"
    textColor: "{colors.tecla-tinta}"
    typography: "{typography.tecla}"
    rounded: "{rounded.tecla}"
    width: "88px"
    height: "58px"
  tecla-unidade:
    backgroundColor: "{colors.tecla}"
    textColor: "{colors.tecla-tinta}"
    typography: "{typography.tecla}"
    rounded: "{rounded.tecla-unidade}"
    width: "112px"
    height: "58px"
  tecla-redonda:
    backgroundColor: "{colors.tecla}"
    textColor: "{colors.tecla-tinta}"
    typography: "{typography.tecla}"
    rounded: "{rounded.redonda}"
    size: "64px"
  tecla-rodape:
    backgroundColor: "{colors.tecla}"
    textColor: "{colors.tecla-tinta}"
    typography: "{typography.confirmar}"
    rounded: "{rounded.tecla}"
    height: "62px"
  tecla-topo:
    backgroundColor: "{colors.tecla}"
    textColor: "{colors.tecla-tinta}"
    typography: "{typography.tecla-topo}"
    rounded: "{rounded.tecla-topo}"
    padding: "0 14px 3px"
    height: "44px"
  tecla-icone:
    backgroundColor: "{colors.tecla}"
    textColor: "{colors.tecla-tinta}"
    rounded: "{rounded.tecla-topo}"
    width: "50px"
    height: "44px"
  tecla-inativa:
    backgroundColor: "{colors.tecla-inativa}"
    textColor: "{colors.tecla-inativa-tinta}"
  visor:
    backgroundColor: "{colors.lcd}"
    textColor: "{colors.lcd-tinta}"
    rounded: "{rounded.visor}"
    padding: "12px 12px 10px"
  visor-aviso:
    backgroundColor: "{colors.lcd-tinta}"
    textColor: "{colors.lcd}"
    typography: "{typography.visor-recado}"
    padding: "4px 8px 2px"
  etiqueta-cartao:
    backgroundColor: "{colors.cartao-1-amarelo}"
    rounded: "{rounded.etiqueta}"
    width: "34px"
    height: "24px"
  folha:
    backgroundColor: "{colors.folha}"
    textColor: "{colors.folha-tinta}"
    typography: "{typography.folha-corpo}"
    rounded: "{rounded.folha}"
    padding: "22px 18px 18px"
  folha-botao:
    backgroundColor: "{colors.folha-botao}"
    textColor: "{colors.folha-tinta}"
    rounded: "{rounded.tecla-topo}"
    height: "58px"
  folha-botao-forte:
    backgroundColor: "{colors.folha-tinta}"
    textColor: "#ffffff"
    rounded: "{rounded.tecla-topo}"
    height: "58px"
  folha-botao-perigo:
    backgroundColor: "{colors.folha-perigo}"
    textColor: "#ffffff"
    rounded: "{rounded.tecla-topo}"
    height: "58px"
  recibo:
    backgroundColor: "{colors.papel}"
    textColor: "{colors.papel-tinta}"
    typography: "{typography.recibo-corpo}"
    padding: "30px 22px 18px"
  recibo-botao:
    backgroundColor: "{colors.papel-botao}"
    textColor: "{colors.papel-tinta}"
    typography: "{typography.recibo-corpo}"
    rounded: "{rounded.papel-botao}"
    height: "58px"
---

# Design System: Máquina

## Overview

**Creative North Star: "A máquina original na mesa"**

O celular faz o papel da máquina de cartões que faltava na caixa. A tela inteira é o corpo do aparelho: plástico cinza, teclas off-white em relevo e um visor de LCD esverdeado. Quem já usou a original encontra M, flecha, K, números, C, 0 e ponto no mesmo lugar.

O que é do jogo aparece no visor, em letras de segmentos. O que a máquina original não tinha, como confirmar, trocar e cancelar os Cartões, entra como mais uma tecla do mesmo plástico. A cor forte fica reservada para os Cartões, o que permite reconhecer de quem é cada lado.

Este documento registra a tela aprovada na issue #13 e o Extrato em forma de recibo. O protótipo está na branch `prototype/tela-maquina` e as medidas em `px` equivalem a `dp`. O conteúdo de cada linha do Extrato ainda depende da #14. Propriedades, Propostas, Leilão e configuração da Partida ainda não têm tela definida.

**Key Characteristics:**
- Um aparelho só, em retrato, ocupando a tela toda.
- Teclas físicas: relevo, sulco em volta e afundamento ao toque.
- Visor como única fonte de informação do jogo.
- Cor saturada só nos Cartões.

## Colors

Plástico neutro em volta, LCD verde-oliva no centro e seis cores vivas que pertencem aos Jogadores.

### Primary
- **LCD oliva** (`lcd`) e **tinta de segmento** (`lcd-tinta`): fundo e texto do visor. Invertidos, formam o aviso de recusa e o valor em movimento.

### Secondary
- **Vermelho de saída** (`paga`): triângulo `−` do Pagador.
- **Verde de entrada** (`recebe`): triângulo `+` do Recebedor e o sinal de visto em Confirmar.

### Tertiary
As seis cores dos Cartões, na ordem dos chips. Cada uma tem a sua tinta, para o nome escrito por cima.
- **Amarelo** (`cartao-1-amarelo`), **azul-escuro** (`cartao-2-azul-escuro`), **verde-água** (`cartao-3-verde-agua`), **verde-limão** (`cartao-4-verde-limao`), **púrpura** (`cartao-5-purpura`) e **laranja** (`cartao-6-laranja`).
- A tinta do laranja é uma proposta: no protótipo, esse Cartão fica fora da Partida e nunca mostra nome.

### Neutral
- **Plástico cinza** (`corpo-claro`, `corpo`, `corpo-escuro`): o corpo, em degradê de 160° do claro para o escuro, com o tom médio em 45%.
- **Sulco** (`sulco`), **moldura** (`moldura`) e **fio da moldura** (`moldura-fio`): recorte em volta das teclas e do visor.
- **Off-white das teclas** (`tecla`, `tecla-tinta`, `tecla-sombra`): todas as teclas, sem exceção.
- **Tecla inativa** (`tecla-inativa`, `tecla-inativa-tinta`): quando a ação não está disponível.
- **Folha** (`folha`, `folha-tinta`, `folha-botao`): perguntas e listas que sobem de baixo. `folha-perigo` marca a escolha que descarta tudo ou leva à Falência.
- **Papel do recibo** (`papel`, `papel-borda`, `papel-tinta`, `papel-tinta-fraca`): o Extrato. Branco quente, um pouco mais escuro na borda de cima e no pé, com tinta quase preta e um cinza para hora, número e destino. `papel-botao` e `papel-botao-sombra` fazem a tecla Fechar no mesmo papel.

### Named Rules
**A Regra da Cor do Jogador.** As seis cores só identificam Cartões. Nunca servem para estado, decoração ou botão.

**A Regra da Tecla Neutra.** Nenhuma tecla é colorida. Confirmar se destaca pela largura e pelo visto verde.

**A Regra do Sinal.** Pagador e Recebedor sempre levam `−` e `+` dentro do triângulo. A cor nunca informa sozinha.

**A Regra do Papel.** Off-white e tinta de impressora existem só no Extrato. O recibo não usa amarelo: o papel amarelado pareceu velho demais.

## Typography

**Display Font:** Visor14 (com `monospace` de reserva)
**Body Font:** Archivo (com `sans-serif` de reserva)
**Receipt Font:** Courier Prime (com `monospace` de reserva)

**Character:** Visor14 é uma fonte de 14 segmentos com acentos do português, zero sem risco e diagonais reforçadas em K, M, N, R, V e Z. Archivo faz o papel da letra impressa nas teclas: larga, firme e sem enfeite. Courier Prime é a letra de máquina de escrever do recibo, em maiúsculas, com algarismos de largura fixa para os valores alinharem.

### Hierarchy
- **Valor** (`visor-valor`): o valor da Transação, alinhado à direita na base do visor, sobre sete dígitos apagados com 7% de opacidade.
- **Espera** (`visor-espera`): "Encoste o Cartão". Com o nome do Jogador na frase, cai para 28px.
- **Linha** (`visor-linha`): nome e Saldo de cada lado. Nome com mais de 11 letras cai para 16.5px.
- **Topo** (`visor-topo`): de quem é a vez e, na espera, o Saldo dessa pessoa.
- **Recado** (`visor-recado`): a orientação do momento, em até duas linhas.
- **Tecla** (`tecla`), **Confirmar** (`confirmar`) e **teclas do topo** (`tecla-topo`): o que está impresso no aparelho.
- **Folha** (`folha-titulo`, `folha-corpo`): perguntas, Saldos e Sons.
- **Recibo** (`recibo-titulo`, `recibo-corpo`, `recibo-valor`): o título EXTRATO espaçado, as linhas de cada Transação e o valor à direita. Hora, número e destino descem para 14 a 16px.

### Named Rules
**A Regra do Visor.** Texto do jogo no visor usa Visor14 em maiúsculas. Tecla e folha usam Archivo. O recibo usa só Courier Prime. Nenhuma superfície mistura duas delas.

**A Regra do Ponto.** Casas decimais usam ponto, como na máquina original: `1.75M`, nunca `1,75M`.

## Layout

Uma coluna em retrato, com 14px de margem lateral e 14px entre os blocos. De cima para baixo:

1. **Topo** (54px): quatro teclas de ícone à esquerda (Saldos, Sons, Propriedades e Extrato) e Passar a vez à direita, com 8px entre elas.
2. **Visor**: ocupa toda a altura que sobra. É o único bloco flexível.
3. **Teclado**: três colunas iguais, teclas centralizadas em cada uma, 13px entre as fileiras.
4. **Rodapé** (62px): três teclas na proporção 20/20/60, com 12px entre elas.

| Teclado | Coluna 1 | Coluna 2 | Coluna 3 |
|---|---|---|---|
| Fileira 1 | M | Flecha do Início | K |
| Fileira 2 | 7 | 8 | 9 |
| Fileira 3 | 4 | 5 | 6 |
| Fileira 4 | 1 | 2 | 3 |
| Fileira 5 | C | 0 | ponto |
| **Rodapé** | Bloqueio (20%) | Trocar (20%) | Confirmar (60%) |

Dentro do visor: topo com fio de 2px embaixo, linha de quem paga, linha de quem recebe (50px cada), recado e, preso à base, o valor. Cada linha tem triângulo (30px), etiqueta do Cartão (34px), nome (o que sobra) e Saldo, com 7px entre eles.

O Cartão é lido por trás do celular, no alto. Por isso as ações ficam embaixo, ao alcance do polegar, e servem também com o celular em pé num suporte.

A medida de referência é o POCO X4 GT, com 431 × 885px de página. Nada foi testado em telas mais baixas ou largas. O protótipo tem ainda uma barra preta de 44px no topo, que não faz parte do design.

### Named Rules
**A Regra da Posição Original.** M, flecha, K, números, C, 0 e ponto não mudam de lugar. Função nova vai para o topo ou para o rodapé.

**A Regra do Visor Elástico.** Quando falta altura, quem encolhe é o visor. As teclas mantêm o tamanho.

**A Regra do Arrasto.** Na Máquina, arrastar de baixo para cima puxa o Extrato; no recibo, arrastar para baixo devolve à Máquina. O papel segue o dedo e decide ao soltar: passou de 30% da altura ou saiu num gesto rápido, completa; senão, volta. Um arrasto que começa numa tecla não a aperta.

## Elevation & Depth

A profundidade é a de um objeto: teclas saltam do corpo e o visor afunda nele. A luz vem de cima. Os valores exatos das sombras estão em `.impeccable/design.json`.

### Shadow Vocabulary
- **Tecla em repouso** (`tecla-repouso`): brilho no alto, sombra interna na base, sulco em volta e sombra curta embaixo.
- **Tecla apertada** (`tecla-apertada`): a tecla desce 2px e a sombra quase some.
- **Visor afundado** (`visor-afundado`): sombra interna a partir do alto.
- **Borda do corpo** (`corpo-borda`): luz na lateral esquerda e sombra na direita.
- **Papel** (sem sombra): o recibo é plano. A separação vem do picote e do fundo que escurece, na proporção do quanto o papel subiu.

### Named Rules
**A Regra da Tecla que Afunda.** Toda tecla desce 2px ao toque. É a confirmação visual de que foi apertada.

## Shapes

Cantos suaves de plástico moldado: 12px nas teclas, 13px em M e K e 10px nas do topo. A flecha e o C são círculos de 64px, como na original. O visor tem canto de 9px dentro de uma moldura de 9px. O recibo não tem canto arredondado: a borda de cima é picotada em dentes de 16 × 8px, como papel destacado da impressora.

Triângulos só existem para `−` e `+`. O lado vazio usa o contorno tracejado de um Cartão. Ícones são traçados de 2px com pontas redondas; a flecha do Início é a exceção, com ponta cheia para a esquerda e cauda em V que afina até as pontas.

## Components

### Buttons
Teclas de plástico, táteis e sem cor.
- **Número, zero e ponto:** 88 × 58px.
- **M e K:** 112 × 58px, mais largas que os números.
- **C:** redonda. Só limpa o valor.
- **Flecha:** redonda. Lança 2M como recebimento do Início.
- **Bloqueio:** círculo cortado. Cancela os Cartões; com dois, pergunta qual sai.
- **Trocar:** duas setas verticais opostas. Inverte Pagador e Recebedor.
- **Teclas de ícone do topo:** 50 × 44px, só com o desenho e o nome lido pelo leitor de tela. Saldos é uma pilha de moedas, Sons um alto-falante, Propriedades uma casa com a porta aberta embaixo e Extrato um recibo com o canto dobrado e a borda de baixo picotada.
- **Confirmar:** visto verde e texto. Inativa até a Transação estar completa; se tocada antes, o visor diz o que falta.
- **Estados:** repouso, apertada e inativa. O foco por teclado usa contorno de 3px.

### Visor
Moldura escura, fundo oliva e texto em segmentos.
- **Espera:** topo com a vez e o Saldo, e a frase grande.
- **Transação:** as duas linhas, o recado e o valor.
- **Recusa:** o recado aparece invertido, claro sobre escuro, por 2,6 segundos.

### Etiqueta do Cartão
Retângulo na cor do Jogador, com contorno interno fino para o amarelo não sumir no visor. Sem Cartão, vira tracejado, com "Banco" ou "Falta" e o nome de quem está na vez.

### Leitura do Cartão
O Cartão desce de cima e cobre o visor com a cor e o nome do dono. Depois de uma pausa, encolhe até virar a etiqueta da linha. Dura 1 segundo.

### Dinheiro em movimento
Ao confirmar, uma placa escura com `-valor` vai do Pagador ao centro, e outra com `+valor` vai do centro ao Recebedor. O Saldo de cada um conta junto. São cerca de 2,2 segundos entre dois Jogadores, sem ler Cartões até acabar.

### Folhas
Painel claro que sobe de baixo, com cantos de 16px no alto. Título, uma escolha por linha e "Voltar" ou "Fechar" por último. Serve para Saldos, Sons, Propriedades, Passar a vez e a pergunta de qual Cartão sai.

### Recibo do Extrato
O Extrato sai como um recibo de papel térmico, em vez de folha.
- **Cabeçalho:** EXTRATO centralizado e espaçado, data e hora de abertura e o número de Transações, fechado por uma linha tracejada.
- **Linha:** número de três dígitos e hora à esquerda, Pagador e "para" Recebedor no meio, valor à direita. A mais recente vem primeiro, e os tracejados separam as linhas.
- **Pé:** "*** FIM DO EXTRATO ***" e a tecla Fechar no mesmo papel, com relevo de 3px que afunda ao toque.
- **Vazio:** "NENHUMA TRANSAÇÃO AINDA", centralizado.
- **Abrir:** pelo ícone, o papel sobe em sete solavancos em 0,7 segundo, como saindo da impressora. Pelo arrasto, segue o dedo.
- **Fechar:** arrastando para baixo, pela tecla Fechar ou tocando fora. O papel desce em 0,24 segundo.
- **Rolagem:** só a lista rola. Com ela fora do topo, arrastar para baixo rola a lista em vez de fechar.

### Chave liga e desliga
56 × 32px, verde quando ligada. Usada nos três controles de Sons.

## Do's and Don'ts

### Do:
- **Do** manter M, flecha, K, números, C, 0 e ponto na posição da máquina original.
- **Do** escrever no visor o que falta fazer: "Encoste o Cartão", "Digite o valor", "Escolha K ou M".
- **Do** usar "Vez de Ana", porque o app não sabe se o nome pede "da" ou "do".
- **Do** mostrar o Cartão com cor e nome juntos.
- **Do** respeitar a opção do Android de reduzir animações: os Saldos mudam sem placas voando, e o recibo aparece e some sem deslizar.

### Don't:
- **Don't** colorir teclas ou usar a cor de um Cartão em outra coisa.
- **Don't** pedir para encostar o Cartão na tela: ele só lê por trás, no alto.
- **Don't** criar tecla para apagar um dígito. Quem erra aperta C e digita de novo.
- **Don't** usar vírgula decimal no visor.
- **Don't** usar Courier Prime ou o papel fora do Extrato.
- **Don't** pôr o nome Monopoly ou o logotipo no corpo da máquina enquanto a issue #15 não decidir o uso da marca.

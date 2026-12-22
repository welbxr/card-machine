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
  folha-tinta-fraca: "#4a564f"
  escolha: "#12a14a"
  vidro: "#ffffff"
  titulo-papel: "#f6f5f0"
  titulo-tinta: "#141414"
  carimbo: "#b01d12"
  hotel: "#d62a1d"
  interruptor-moldura: "#2b2f33"
  interruptor-tecla: "#f7f3ea"
  interruptor-abaixado: "#bdb6a8"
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
  saldo-lcd:
    fontFamily: "Visor14, monospace"
    fontSize: "26px"
    fontWeight: 400
    lineHeight: 1.2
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
  relogio:
    fontFamily: "Visor14"
    fontSize: "88px"
    fontWeight: 400
    lineHeight: 1
  titulo-nome:
    fontFamily: "Kumbh Sans, sans-serif"
    fontSize: "18.5px"
    fontWeight: 800
    lineHeight: 1.08
  titulo-corpo:
    fontFamily: "Kumbh Sans, sans-serif"
    fontSize: "16.5px"
    fontWeight: 500
    lineHeight: 1.25
rounded:
  etiqueta: "4px"
  visor: "9px"
  botao: "10px"
  titulo: "6px"
  interruptor: "8px"
  cartao-cinza: "14px"
  tecla: "12px"
  tecla-unidade: "13px"
  folha: "16px"
  redonda: "50%"
  papel-botao: "6px"
spacing:
  respiro: "68px"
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
    rounded: "{rounded.botao}"
    height: "58px"
  folha-botao-forte:
    backgroundColor: "{colors.folha-tinta}"
    textColor: "#ffffff"
    rounded: "{rounded.botao}"
    height: "58px"
  folha-botao-perigo:
    backgroundColor: "{colors.folha-perigo}"
    textColor: "#ffffff"
    rounded: "{rounded.botao}"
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
  painel-vidro:
    backgroundColor: "{colors.vidro}"
    textColor: "{colors.folha-tinta}"
    rounded: "{rounded.folha}"
    padding: "22px 16px 16px"
  cartao-cinza:
    backgroundColor: "{colors.corpo}"
    textColor: "{colors.corpo-tinta}"
    rounded: "{rounded.cartao-cinza}"
    padding: "10px 12px"
  saldo-lcd:
    backgroundColor: "{colors.lcd}"
    textColor: "{colors.lcd-tinta}"
    typography: "{typography.saldo-lcd}"
    rounded: "{rounded.etiqueta}"
    padding: "3px 9px 1px"
  titulo-de-posse:
    backgroundColor: "{colors.titulo-papel}"
    textColor: "{colors.titulo-tinta}"
    typography: "{typography.titulo-corpo}"
    rounded: "{rounded.titulo}"
    padding: "12px"
    width: "260px"
    height: "390px"
  folha-botao-escolha:
    backgroundColor: "{colors.escolha}"
    textColor: "#ffffff"
    rounded: "{rounded.botao}"
    height: "54px"
  interruptor:
    backgroundColor: "{colors.interruptor-moldura}"
    textColor: "{colors.tecla-tinta}"
    rounded: "{rounded.interruptor}"
    width: "78px"
    height: "42px"
  barra-desfaz:
    backgroundColor: "#17201ce6"
    textColor: "#ffffff"
    rounded: "14px"
    padding: "8px 8px 8px 14px"
  linha-classificacao:
    backgroundColor: "#ffffff8c"
    textColor: "{colors.folha-tinta}"
    rounded: "12px"
    padding: "10px 12px"
  relogio-leilao:
    backgroundColor: "{colors.lcd}"
    textColor: "{colors.lcd-tinta}"
    typography: "{typography.relogio}"
    rounded: "{rounded.botao}"
    padding: "14px 0 18px"
  campo-nome:
    backgroundColor: "#ffffff"
    textColor: "{colors.folha-tinta}"
    typography: "{typography.folha-corpo}"
    rounded: "{rounded.botao}"
    height: "46px"
    padding: "0 12px"
  painel-vidro-destaque:
    backgroundColor: "{colors.vidro}"
    textColor: "{colors.folha-tinta}"
    rounded: "{rounded.folha}"
    padding: "22px 18px 18px"
---

# Design System: Máquina

## Overview

**Creative North Star: "A máquina original na mesa"**

O celular faz o papel da máquina de cartões que faltava na caixa. A tela inteira é o corpo do aparelho: plástico cinza, teclas off-white em relevo e um visor de LCD esverdeado. Quem já usou a original encontra M, flecha, K, números, C, 0 e ponto no mesmo lugar.

O que é do jogo aparece no visor, em letras de segmentos. O que a máquina original não tinha, como confirmar, trocar e cancelar os Cartões, entra como mais uma tecla do mesmo plástico. A cor forte fica reservada para os Cartões, o que permite reconhecer de quem é cada lado.

Em volta da Máquina ficam quatro painéis, puxados pelas bordas: Extrato, Configurações, Saldos e Propriedades. Os painéis e as camadas por cima deles são de vidro, para a Máquina continuar visível atrás. As Propriedades aparecem como os títulos de posse do jogo, e é delas que nasce a Proposta.

Este documento registra a tela aprovada na issue #13, o Extrato em forma de recibo e os painéis testados depois no protótipo, na branch `prototype/tela-maquina`. As medidas em `px` equivalem a `dp`. O conteúdo de cada linha do Extrato ainda depende da #14. Leilão e configuração da Partida ainda não têm tela definida.

**Key Characteristics:**
- Um aparelho só, em retrato, ocupando a tela toda.
- Teclas físicas: relevo, sulco em volta e afundamento ao toque.
- Visor como única fonte de informação do jogo; o que não cabe nele fica num painel a um arrasto.
- Cor saturada só nos Cartões e nas faixas dos títulos de posse.
- Vidro discreto nos painéis, para não perder a Máquina de vista.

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
- **Folha** (`folha`, `folha-tinta`, `folha-tinta-fraca`, `folha-botao`): perguntas que sobem de baixo e o texto dos painéis. `folha-perigo` marca a escolha que descarta tudo, devolve ao Banco, recusa uma Proposta ou leva à Falência.
- **Vidro** (`vidro`): branco translúcido dos painéis e das camadas. Nos painéis, fica entre 18% e 30% de opacidade, com desfoque de 4px e borda branca a 22%. Na Nova Partida, o vidro fica em destaque (veja Elevation). Nas camadas por cima deles, como a carta ampliada e a Proposta, sobe para 68% a 78%, para o texto continuar legível.
- **Verde de escolha** (`escolha`): carta escolhida, tecla forte das camadas (Montar, Apresentar, Aceitar) e o selo "na vez". Não é cor de Jogador.
- **Título de posse** (`titulo-papel`, `titulo-tinta`): o papel e a tinta das cartas de Propriedade. A faixa de cima leva a cor do grupo, que é do jogo e não de Jogador.
- **Carimbo** (`carimbo`) e **hotel** (`hotel`): o carimbo HIPOTECADA, em vermelho, e o hotel desenhado sobre a carta. As casas usam `escolha`.
- **Interruptor** (`interruptor-moldura`, `interruptor-tecla`, `interruptor-abaixado`): a moldura escura e as duas metades da tecla basculante das Configurações.
- **Papel do recibo** (`papel`, `papel-borda`, `papel-tinta`, `papel-tinta-fraca`): o Extrato. Branco quente, um pouco mais escuro na borda de cima e no pé, com tinta quase preta e um cinza para hora, número e destino. `papel-botao` e `papel-botao-sombra` fazem a tecla Fechar no mesmo papel.

### Named Rules
**A Regra da Cor do Jogador.** As seis cores só identificam Cartões. Nunca servem para estado, decoração ou botão.

**A Regra da Tecla Neutra.** Nenhuma tecla é colorida. Confirmar se destaca pela largura e pelo visto verde.

**A Regra do Sinal.** Pagador e Recebedor sempre levam `−` e `+` dentro do triângulo. A cor nunca informa sozinha.

**A Regra do Papel.** Off-white e tinta de impressora existem só no Extrato. O recibo não usa amarelo: o papel amarelado pareceu velho demais.

**A Regra do Vidro Discreto.** O vidro desfoca pouco: 4px nos painéis e 4px mais 2,7px por camada empilhada. A exceção são as folhas que abrem sozinhas e pedem destaque (Nova Partida, Sorteio e Resultado): 9,5px. Brilho forte e borda luminosa foram testados e saíram; a borda só deixa passar o fundo.

## Typography

**Display Font:** Visor14 (com `monospace` de reserva)
**Body Font:** Archivo (com `sans-serif` de reserva)
**Receipt Font:** Courier Prime (com `monospace` de reserva)
**Title Deed Font:** Kumbh Sans (com `sans-serif` de reserva)

**Character:** Visor14 é uma fonte de 14 segmentos com acentos do português, zero sem risco e diagonais reforçadas em K, M, N, R, V e Z. Archivo faz o papel da letra impressa nas teclas: larga, firme e sem enfeite. Courier Prime é a letra de máquina de escrever do recibo, em maiúsculas, com algarismos de largura fixa para os valores alinharem. Kumbh Sans reproduz a letra geométrica impressa nos títulos de posse do jogo.

### Hierarchy
- **Valor** (`visor-valor`): o valor da Transação, alinhado à direita na base do visor, sobre sete dígitos apagados com 7% de opacidade.
- **Espera** (`visor-espera`): "Encoste o Cartão". Com o nome do Jogador na frase, cai para 28px.
- **Linha** (`visor-linha`): nome e Saldo de cada lado. Nome com mais de 11 letras cai para 16.5px.
- **Topo** (`visor-topo`): de quem é a vez e, na espera, o Saldo dessa pessoa.
- **Recado** (`visor-recado`): a orientação do momento, em até duas linhas.
- **Tecla** (`tecla`) e **Confirmar** (`confirmar`): o que está impresso no aparelho.
- **Folha** (`folha-titulo`, `folha-corpo`): perguntas, painéis e camadas.
- **Saldo em LCD** (`saldo-lcd`): o Saldo de cada Jogador no painel de Saldos. Ao lado do título da Proposta, cai para 22px.
- **Título de posse** (`titulo-nome`, `titulo-corpo`): nome da Propriedade em maiúsculas dentro da faixa, tabela de aluguel e valores. A regra do pé cai para 8.6px.
- **Recibo** (`recibo-titulo`, `recibo-corpo`, `recibo-valor`): o título EXTRATO espaçado, as linhas de cada Transação e o valor à direita. Hora, número e destino descem para 14 a 16px.

### Named Rules
**A Regra do Visor.** Texto do jogo no visor usa Visor14 em maiúsculas. Tecla e folha usam Archivo. O recibo usa só Courier Prime, e o título de posse só Kumbh Sans. Nenhuma superfície mistura duas delas; o Saldo em LCD é um pedaço de visor dentro da folha.

**A Regra do Ponto.** Casas decimais usam ponto, como na máquina original: `1.75M`, nunca `1,75M`.

## Layout

Uma coluna em retrato, com 14px de margem lateral e 14px entre os blocos. De cima para baixo:

1. **Respiro de cima** (68px): espaço livre, sem teclas. O que ficava ali passou para os gestos e para o rodapé.
2. **Visor**: ocupa toda a altura que sobra. É o único bloco flexível.
3. **Teclado**: três colunas iguais, teclas centralizadas em cada uma, 13px entre as fileiras.
4. **Rodapé** (62px): três teclas na proporção 20/20/60, com 12px entre elas.
5. **Respiro de baixo** (68px): igual ao de cima, para a tela ficar simétrica.

| Teclado | Coluna 1 | Coluna 2 | Coluna 3 |
|---|---|---|---|
| Fileira 1 | M | Flecha do Início | K |
| Fileira 2 | 7 | 8 | 9 |
| Fileira 3 | 4 | 5 | 6 |
| Fileira 4 | 1 | 2 | 3 |
| Fileira 5 | C | 0 | ponto |
| **Rodapé** | Bloqueio (20%) | Trocar (20%) | Confirmar ou Passar a vez (60%) |

Dentro do visor: topo com fio de 2px embaixo, linha de quem paga, linha de quem recebe (50px cada), recado e, preso à base, o valor. O recado só aparece com o aviso de recusa ou com o aviso de Saldo negativo; não há dicas fixas no visor. Cada linha tem triângulo (30px), etiqueta do Cartão (34px), nome (o que sobra) e Saldo, com 7px entre eles.

O Cartão é lido por trás do celular, no alto. Por isso as ações ficam embaixo, ao alcance do polegar, e servem também com o celular em pé num suporte.

A medida de referência é o POCO X4 GT, com 431 × 885px de página. Nada foi testado em telas mais baixas ou largas. O protótipo tem ainda uma barra preta de 44px no topo, com os Cartões simulados, que não faz parte do design.

**Painéis.** Cada borda da Máquina guarda um painel:

| Arrasto na Máquina | Painel | De onde entra |
|---|---|---|
| Para cima | Extrato | De baixo, como recibo |
| Para baixo | Configurações | De cima, com a largura da tela |
| Para a direita | Saldos | Da esquerda, com 88% da largura (até 400px) |
| Para a esquerda | Propriedades | Da direita, com 88% da largura (até 400px) |

Saldos e Propriedades ocupam a altura toda, e a faixa da Máquina que sobra ao lado continua à vista.

### Named Rules
**A Regra da Posição Original.** M, flecha, K, números, C, 0 e ponto não mudam de lugar. Função nova vai para o rodapé ou para um painel; o topo fica livre.

**A Regra do Visor Elástico.** Quando falta altura, quem encolhe é o visor. As teclas mantêm o tamanho.

**A Regra do Arrasto.** Cada painel abre arrastando a Máquina na direção dele e fecha com o gesto contrário. O painel segue o dedo e decide ao soltar: passou de 30% do tamanho ou saiu num gesto rápido, completa; senão, volta. Um arrasto que começa numa tecla não a aperta. Com a lista rolada, arrastar rola a lista em vez de fechar. Gestos dentro de uma camada não mexem no painel.

## Elevation & Depth

A profundidade é a de um objeto: teclas saltam do corpo e o visor afunda nele. A luz vem de cima. Os valores exatos das sombras estão em `.impeccable/design.json`.

### Shadow Vocabulary
- **Tecla em repouso** (`tecla-repouso`): brilho no alto, sombra interna na base, sulco em volta e sombra curta embaixo.
- **Tecla apertada** (`tecla-apertada`): a tecla desce 2px e a sombra quase some.
- **Visor afundado** (`visor-afundado`): sombra interna a partir do alto.
- **Borda do corpo** (`corpo-borda`): luz na lateral esquerda e sombra na direita.
- **Papel** (sem sombra): o recibo é plano. A separação vem do picote e do fundo que escurece, na proporção do quanto o papel subiu.
- **Vidro** (`vidro-painel`): o painel desfoca a Máquina em 4px e escurece o resto da tela em 13%. Cada camada empilhada por cima desfoca 2,7px a mais.
- **Vidro em destaque** (`vidro-destaque`): só nas folhas que abrem sozinhas: Nova Partida, Sorteio e Resultado. O fundo escurece 40%, e o vidro desfoca 9,5px e clareia o que está atrás 1,45 vez, para o painel manter o mesmo brilho dos outros enquanto o resto da tela some.
- **Cartão cinza** (`cartao-cinza`): o mesmo relevo do corpo, com luz no canto de cima e sombra no de baixo, para os blocos do painel de Saldos e das Configurações.
- **Título de posse** (`titulo`): sombra curta de cartão sobre a mesa.

### Named Rules
**A Regra da Tecla que Afunda.** Toda tecla desce 2px ao toque. É a confirmação visual de que foi apertada.

## Shapes

Cantos suaves de plástico moldado: 12px nas teclas, 13px em M e K e 10px nas do topo. A flecha e o C são círculos de 64px, como na original. O visor tem canto de 9px dentro de uma moldura de 9px. O recibo não tem canto arredondado: a borda de cima é picotada em dentes de 16 × 8px, como papel destacado da impressora.

O título de posse tem canto de 6px e uma moldura preta interna de 1.6px, a 9px da borda; nenhum texto da carta passa dessa moldura. Os blocos cinza têm canto de 14px.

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
- **Confirmar e Passar a vez:** a tecla larga do rodapé. Sem valor digitado e sem Cartão encostado, vira **Passar a vez**, com uma seta. Com valor ou Cartão, volta a ser **Confirmar**, com o visto verde. Confirmar fica inativa até a Transação estar completa; se tocada antes, o visor diz o que falta.
- **Estados:** repouso, apertada e inativa. O foco por teclado usa contorno de 3px.

### Visor
Moldura escura, fundo oliva e texto em segmentos.
- **Espera:** topo com a vez e o Saldo, e a frase grande.
- **Transação:** as duas linhas, o recado e o valor.
- **Recusa:** o recado aparece invertido, claro sobre escuro, por 2,6 segundos.
- **Partida encerrada:** o topo diz "FIM DA PARTIDA", a frase grande "PARTIDA ENCERRADA", e a tecla grande vira **Ver resultado**. Um Cartão encostado é recusado com "Partida encerrada".
- **Saldo negativo:** com a Transação pronta, se quem paga vai ficar negativo, o recado invertido diz "EDU FICA COM -1.3M" e fica até confirmar ou mudar o valor.

### Etiqueta do Cartão
Retângulo na cor do Jogador, com contorno interno fino para o amarelo não sumir no visor. Sem Cartão, vira tracejado, com "Banco" ou "Falta" e o nome de quem está na vez.

### Leitura do Cartão
A réplica do Cartão desce do topo da tela, um pouco inclinada, e para a 56% da altura. Depois de uma pausa, encolhe até virar a etiqueta de cor ao lado do nome, na linha em que entrou. Dura 1,5 segundo.

### Dinheiro em movimento
Ao confirmar, uma placa escura com `-valor` vai do Pagador ao centro, e outra com `+valor` vai do centro ao Recebedor. O Saldo de cada um conta junto. São cerca de 2,2 segundos entre dois Jogadores, sem ler Cartões até acabar.

### Folhas
Painel claro que sobe de baixo, com cantos de 16px no alto. Título, uma escolha por linha e "Voltar" ou "Fechar" por último. Serve para Passar a vez e a pergunta de qual Cartão sai.

### Painel de Saldos
Vidro vindo da esquerda. O título e cada Jogador ficam em **cartões cinza** do mesmo plástico da Máquina: o Cartão em miniatura, o nome, os selos "na vez" e "na cadeia", e o Saldo num pedaço de visor LCD (`saldo-lcd`). Saldo negativo fica em vermelho. Quem faliu continua no fim da lista, com o Cartão apagado, o nome riscado e "saiu da Partida", sem Saldo.

### Painel de Propriedades
Vidro vindo da direita, com uma seção por Jogador: etiqueta de cor, nome e quantas Propriedades tem. As cartas ficam em três colunas, como miniaturas do título de posse.
- **Jogador da vez:** leva o selo verde "na vez" e, no fim das cartas dele, a carta tracejada **+ Comprar**, que abre a lista das Propriedades do Banco (veja Compra). Só ele compra e mexe nas próprias Propriedades.
- **Outros Jogadores:** as cartas só ampliam para ver. Quem não tem nenhuma mostra "Nenhuma Propriedade".
- **Tocar** amplia a carta. **Segurar** escolhe a carta para uma Proposta; sem soltar, **arrastar** por cima de outras faz o mesmo com elas, e perto da borda o painel rola sozinho. Com alguma escolhida, um toque simples também escolhe ou desfaz.
- **Carta escolhida:** contorno verde de 7px e um visto num círculo verde no canto.
- **Barra de seleção:** presa ao pé do painel, escura, com "Ana entrega 3 · recebe 2", Limpar e Montar Proposta. Também mostra por que uma carta não pode entrar.
- **Aviso:** depois de comprar, hipotecar ou construir, a barra de Desfazer (veja Desfazer) mostra o que mudou e o Saldo.

### Título de posse
A carta de 260 × 390px reproduz o título do jogo, com "TÍTULO DE POSSE", o nome na faixa da cor do grupo, a tabela de aluguel, o valor da hipoteca, o custo da casa e a regra do grupo no pé. Aeroportos e companhias usam a versão com desenho no lugar da faixa. A miniatura é a mesma carta reduzida a 42%.
- **Casas:** casinhas verdes numa plaqueta branca no pé da carta, até quatro. A quinta troca todas por um hotel vermelho.
- **Hipotecada:** a carta fica cinza e apagada, com o carimbo HIPOTECADA inclinado em vermelho por cima.

### Carta ampliada
Tocar na miniatura faz a carta crescer do lugar dela até ocupar a tela, sobre um fundo escurecido; tocar de novo a devolve ao mesmo lugar. Embaixo, um painel de vidro com o dono e as ações:
- **Casas:** − e +, de 0 a 4 e depois o hotel. O número é um rascunho; ao voltar, uma camada pergunta "Deseja comprar 2 casas?" com o Saldo antes e depois.
- **Hipotecar** ou **Quitar hipoteca**, sempre com uma camada de confirmação que mostra quanto entra ou sai e o Saldo antes e depois.
- **Carta de outro Jogador:** o dono e a única ação, **Cobrar aluguel**, na tecla verde com o valor calculado ("Cobrar aluguel · 120K") e o motivo embaixo ("Beto tem o grupo completo: aluguel em dobro. Ana paga a Beto."). No serviço, no lugar da tecla, a grade verde de 2 a 12 pergunta quanto deram os dados. Hipotecada, a tecla aparece apagada, com "Hipotecada: sem aluguel". Ao cobrar, o painel fecha e o visor fica pronto para Confirmar, sem Cartão.

### Compra
A carta **+ Comprar** abre uma camada de vidro com as Propriedades do Banco em três colunas e o pedido "Toque na Propriedade em que Ana caiu".
- **Pergunta:** uma camada de confirmação empilhada, "Comprar Dallas por 600K?", com o Saldo antes e depois e o que acontece se não comprar: "vai a leilão" ou "continua do Banco".
- **Teclas:** Não comprar e Comprar, verde e maior, e embaixo Escolher outra. Sem Saldo, Comprar fica apagada, com "Saldo insuficiente: Ana tem 300K" em vermelho.

### Leilão
Uma camada de vidro que não fecha pelo Voltar do Android nem tocando fora.
- **Topo:** "Leilão", o lance inicial em LCD à direita e o nome da Propriedade.
- **Cronômetro** (`relogio-leilao`): um pedaço de visor largo, com os segundos em segmentos de 88px e uma barra escura no pé que encolhe com o tempo. Nos últimos 5 segundos, um bipe por segundo.
- **Novo lance:** a tecla verde, de 76px de altura, a maior da camada. Volta o cronômetro a 15 segundos e conta os lances.
- **Pé:** Voltar, só antes do primeiro lance, e "Encerrar (Ana)".
- **Vendido:** o título "Vendido!", o pedido para quem ganhou encostar o Cartão e, depois do Cartão, o nome dele com o Saldo em LCD, o valor digitado num visor alinhado à direita e um teclado pequeno de três colunas. Uma recusa volta o cronômetro e mostra o motivo em vermelho.
- **Fim:** o dono novo e o valor, com o Saldo antes e depois, e Fechar.

### Nova Partida
Uma folha que sobe de baixo, em **vidro em destaque** (`painel-vidro-destaque`), e só fecha ao começar.
- **Lista:** uma linha por Cartão encostado, em branco translúcido: a posição em segmentos, a etiqueta de cor, o campo do nome (`campo-nome`), ↑, ↓ e ✕. Vazia, mostra "Nenhum Cartão ainda" num quadro tracejado.
- **Campo do nome:** branco, com contorno verde ao digitar. Um problema deixa o contorno vermelho e escreve o motivo embaixo: "Nome repetido".
- **Pé:** os interruptores Partida com Leilão e **Partida rápida** (com a explicação em letra pequena: "2 Propriedades sorteadas para cada um, hotel com 3 casas e fim na segunda Falência"), o motivo de não poder começar e a tecla escura **Começar com Ana**, apagada até poder.

### Sorteio
Só na Partida rápida, logo depois de Começar, no mesmo vidro em destaque, e só fecha pela tecla. Um cartão branco translúcido por Jogador: a etiqueta de cor, o nome e o Saldo que sobrou em LCD, e embaixo as 2 miniaturas sorteadas, cada uma com o preço pago em negrito. No pé, a tecla escura **Começar com Ana**.

### Resultado
Abre sozinho no fim da Partida, no vidro em destaque, e volta pela tecla Ver resultado.
- **Título:** "Ana venceu!", ou "Empate entre Ana e Beto". Embaixo, em cinza: como terminou ("Fim da Partida", "Partida rápida" ou "Encerrada com apuração"), a duração e quantas Transações valeram.
- **Classificação** (`linha-classificacao`): um cartão branco translúcido por Jogador, com a posição em segmentos, a etiqueta de cor, o nome e o patrimônio em LCD à direita. Embaixo, a conta em letra menor, só com o que não é zero: Dinheiro (em vermelho se negativo), Propriedades, Hipotecadas pela metade, Casas e Hotéis. O vencedor leva contorno verde de 3px.
- **Quem faliu:** no fim da lista, apagado a 65%, com "saiu da Partida" no lugar do patrimônio.
- **Pé:** a tecla escura **Nova Partida** e, embaixo, **Ver Extrato**.
- **Rolagem:** com 6 Jogadores a folha passa da tela e rola com o dedo.

### Proposta
Uma camada de vidro sobre o painel de Propriedades, com altura fixa de 88% da tela.
- **Topo fixo:** o título "Proposta" e, à direita, o Saldo de quem monta em LCD; embaixo, de quem para quem e quantas Propostas restam na Vez.
- **Miolo com rolagem:** as duas colunas "Ana entrega" e "Beto entrega", com as Propriedades e o dinheiro de cada lado, e o resumo do que se move. É a única parte que rola.
- **Pé fixo:** o teclado do dinheiro, quando aberto, o motivo de um bloqueio, em vermelho, e Voltar e Apresentar.
- **Hipotecada:** etiqueta "hipotecada" e, para quem decide, os botões Quitar e Só 10% com o rótulo "Ana decide". Do outro lado, "Beto decide ao abrir · previsto 10%".
- **Passar o celular:** o nome e a réplica do Cartão de quem recebe, balançando. Os termos ficam desfocados em 18px, com um cadeado escuro por cima e o pedido para encostar o Cartão. O Cartão certo abre os termos e mostra Recusar e Aceitar; o errado mostra "Este Cartão não é de Beto".
- **Fim:** o resultado, com os Saldos antes e depois, e abaixo "Devolva o celular para Ana" com o Cartão da Ana. O jogo só continua quando o Cartão da Ana encosta.

### Painel de Configurações
Vidro que desce do topo, com o título e cada grupo em cartões cinza. **Sons** tem as três chaves: Leitura de Cartões, Teclas e Movimentação do Saldo. **Jogadores** tem um campo de nome por Jogador, com a etiqueta de cor, para corrigir um erro de digitação; um nome que não serve volta ao anterior, com o motivo. **Partida** tem duas teclas: **Encerrar com apuração**, clara, que avisa que vence o maior patrimônio e abre o Resultado; e **Encerrar sem vencedor**, vermelha, que avisa o que será apagado e abre a Nova Partida. A confirmação troca a tecla por Voltar e Encerrar lado a lado. Com a Partida encerrada, o grupo mostra só **Ver resultado**. Quando o conteúdo passa da tela, como com 6 Jogadores, o arrasto para cima primeiro rola até o fim e só então fecha.

### Recibo do Extrato
O Extrato sai como um recibo de papel térmico, em vez de folha.
- **Cabeçalho:** EXTRATO centralizado e espaçado, data e hora de abertura e o número de Transações que valem, sem as desfeitas, fechado por uma linha tracejada.
- **Linha:** número de três dígitos e hora à esquerda, Pagador e "para" Recebedor no meio, valor à direita, sem Saldo. A mais recente vem primeiro, e os tracejados separam as linhas. A linha desfeita fica riscada (veja Desfazer).
- **Etiqueta:** embaixo do Recebedor, em 14px, só quando a Máquina sabe o motivo: "COMPRA · DALLAS", "LEILÃO · DALLAS", "ALUGUEL · DALLAS" ("(DADOS 8)" no serviço), "HIPOTECA", "QUITAÇÃO", "2 CASAS", "HOTEL", "VENDA DE 2 CASAS" e "PROPOSTA". As Transações digitadas não levam etiqueta.
- **Proposta:** uma entrada só, "ANA" e "COM BETO", com a etiqueta PROPOSTA e um item com ponto para o que cada lado entregou e para cada hipoteca paga ao Banco. À direita, a diferença em dinheiro ou "SEM DINHEIRO" em letra pequena, em duas linhas.
- **Separador de Vez:** sem número, centralizado em cinza: "— VEZ DE BETO · 21:05 —". A Falência entra do mesmo jeito, em negrito: "EDU SAIU DA PARTIDA". O fim da Partida fecha a lista com "— FIM DA PARTIDA · 21:40 —", e a Partida rápida começa com as linhas "SORTEIO · DALLAS" antes da primeira Vez.
- **Pé:** "*** FIM DO EXTRATO ***" e a tecla Fechar no mesmo papel, com relevo de 3px que afunda ao toque.
- **Vazio:** "NENHUMA TRANSAÇÃO AINDA", centralizado. A lista mostra a Partida inteira, sem limite nem filtro, e só ela rola.
- **Abrir:** pelo ícone, o papel sobe em sete solavancos em 0,7 segundo, como saindo da impressora. Pelo arrasto, segue o dedo.
- **Fechar:** arrastando para baixo, pela tecla Fechar ou tocando fora. O papel desce em 0,24 segundo.
- **Rolagem:** só a lista rola. Com ela fora do topo, arrastar para baixo rola a lista em vez de fechar.

### Desfazer
Só a última ação da Vez se desfaz, inteira (issue #12).
- **Barra** (`barra-desfaz`): depois de cada ação, uma barra escura e translúcida, de cantos 14px, com o que aconteceu ("Ana pagou 1M a Beto") e a tecla amarela **Desfazer**. Fica 6 segundos e desfaz sem pedir Cartão. Na Máquina, fica sobre o pé do visor, para não cobrir as teclas; num painel, no rodapé, por cima das camadas.
- **Dispensar:** arrastar a barra para os lados a leva junto, apagando; passando de um terço da largura, ou num arrasto rápido, ela sai da tela. Um arrasto curto a devolve ao lugar e não vale como toque no Desfazer. Dispensada, o Desfazer continua no Extrato.
- **No Extrato:** a última ação da Vez leva a tecla de papel **Desfazer** embaixo da linha. Tocar troca a tecla pelo pedido "Encoste o Cartão de Ana para desfazer" e Voltar; um Cartão de outro Jogador é recusado ali mesmo.
- **Linha desfeita:** Pagador, Recebedor e valor riscados e apagados a 50%, com "DESFEITA ÀS 21:05" embaixo. O número continua.
- **Depois:** uma Transação desfeita volta ao visor com os Cartões e o valor; uma Proposta desfeita troca o quadro final por "Proposta desfeita". Passar a vez esconde a barra e tira o Desfazer do Extrato.

### Interruptor
Tecla basculante antiga, de 78 × 42px, numa moldura escura afundada. A metade da esquerda tem um **O** (desligado) e a da direita um **I** (ligado). A metade escolhida fica de pé, clara e com sombra para fora; a outra fica abaixada, com sombra para dentro e apagada a 62%. Usado nas três chaves de Sons, em Partida com Leilão e em Partida rápida.

## Do's and Don'ts

### Do:
- **Do** manter M, flecha, K, números, C, 0 e ponto na posição da máquina original.
- **Do** escrever no visor o que falta fazer: "Encoste o Cartão", "Digite o valor", "Escolha K ou M".
- **Do** usar "Vez de Ana", porque o app não sabe se o nome pede "da" ou "do".
- **Do** mostrar o Cartão com cor e nome juntos.
- **Do** respeitar a opção do Android de reduzir animações: os Saldos mudam sem placas voando, e o recibo e os painéis aparecem e somem sem deslizar.
- **Do** pedir o Cartão de quem decide: o de quem recebe para abrir a Proposta, o de quem está na vez para continuar o jogo e o de quem ganhou o Leilão.
- **Do** deixar dispensar com um arrasto para os lados o que some sozinho, como a barra de Desfazer.
- **Do** mostrar o valor calculado na própria tecla, com o motivo embaixo, quando a Máquina faz a conta: "Cobrar aluguel · 120K".
- **Do** manter fixos o título e os botões de uma camada comprida; só a lista rola.

### Don't:
- **Don't** colorir teclas ou usar a cor de um Cartão em outra coisa.
- **Don't** pedir para encostar o Cartão na tela: ele só lê por trás, no alto.
- **Don't** criar tecla para apagar um dígito. Quem erra aperta C e digita de novo.
- **Don't** usar vírgula decimal no visor.
- **Don't** usar Courier Prime ou o papel fora do Extrato.
- **Don't** deixar texto do título de posse passar da moldura interna da carta.
- **Don't** aumentar o desfoque do vidro a ponto de esconder a Máquina atrás dos painéis.
- **Don't** pôr o nome Monopoly, o logotipo, o "©" da Hasbro ou o texto das cartas de Sorte e Cofre em qualquer tela, no ícone ou no Cartão (#15). O Cartão leva "BANCO", e o app se chama Maquininha.

<p align="right"><a href="README.md"><img src="docs/readme/idioma-pt.svg" width="96" alt="Idioma: Português. Mudar para English"></a></p>

<div align="center">

<img src="docs/readme/pt/maquina.svg" width="760" alt="Visor da Maquininha: Encoste o Cartão">

# Maquininha

**A máquina de cartões do jogo de tabuleiro, refeita num celular Android.**<br>
O celular vira a máquina, e qualquer chip NFC vira um Cartão.

<a href="https://github.com/welbxr/card-machine/releases/latest/download/cardmachine.apk"><img src="docs/readme/pt/baixar.svg" width="380" alt="Baixar o APK"></a>

<a href="#tecnologias"><img src="docs/readme/pt/nav-0.svg" width="140" alt="Tecnologias"></a> <a href="#comparativo"><img src="docs/readme/pt/nav-1.svg" width="140" alt="Comparativo"></a> <a href="#telas"><img src="docs/readme/pt/nav-2.svg" width="140" alt="Telas"></a> <a href="#tutoriais"><img src="docs/readme/pt/nav-3.svg" width="140" alt="Tutoriais"></a> <a href="#instalar"><img src="docs/readme/pt/nav-4.svg" width="140" alt="Instalar"></a>

</div>

## Tecnologias

<img src="docs/readme/pt/tecnologias.svg" width="100%" alt="Kotlin 2.1.20, Jetpack Compose BOM 2025.06, Android 12 a 16 · API 31–36, NFC modo leitor, kotlinx.serialization 1.8.1, AudioTrack som sintetizado, Gradle 8.14 · AGP 8.12, JUnit 4.13">

<details>
<summary><b>Onde cada uma entra</b></summary>
<br>

| Camada | O que usa | Para quê |
|---|---|---|
| Linguagem | Kotlin 2.1.20 | o app e as regras do jogo |
| Tela | Jetpack Compose (BOM 2025.06), sem Material | a Máquina, os painéis e os títulos de posse, todos desenhados à mão |
| Cartões | NFC em modo leitor | o número fixo de cada chip identifica o Cartão |
| Partida salva | kotlinx.serialization 1.8.1 | a Partida inteira num JSON, gravado a cada Transação |
| Som | AudioTrack | os bipes são sintetizados na hora; o APK não tem arquivo de áudio |
| Regras | módulo `rules`, Kotlin puro + JUnit 4.13 | as regras rodam e são testadas sem Android |
| Build | Gradle 8.14 · AGP 8.12 · JDK 17 | APK assinado no computador do dono |
| Fontes | Archivo, Kumbh Sans, Courier Prime e DSEG14 | todas com licença livre (SIL OFL 1.1) |

</details>

## Por que existe

A máquina de cartões do nosso jogo se perdeu. Na versão eletrônica não existe dinheiro de papel: sem a máquina, ninguém paga aluguel, ninguém compra nada, e o jogo fica parado na caixa.

A Maquininha nasceu para pôr a mesa de volta em jogo. O celular faz o papel da máquina, com o mesmo teclado, o mesmo visor e o mesmo gesto de encostar o Cartão. E, já que agora a máquina tem uma tela, ela passou a fazer coisas que a original não fazia.

## Comparativo

Tudo o que a máquina original fazia continua no mesmo lugar. O resto veio com a tela.

<div align="center">
<img src="docs/readme/pt/comparativo.svg" width="600" alt="MÁQUINA ORIGINAL × MAQUININHA">
</div>

## Telas

A Máquina fica no meio, e os painéis ficam em volta dela, a um arrasto de dedo.

<table>
<tr><td align="center" width="25%"><img src="docs/readme/pt/tela-maquina.svg" width="200" alt="Máquina: A tela de sempre. Encoste os Cartões, digite com K e M e confirme."></td><td align="center" width="25%"><img src="docs/readme/pt/tela-saldos.svg" width="200" alt="Saldos: Arraste para a direita →. O Saldo de todos e quem está na Vez."></td><td align="center" width="25%"><img src="docs/readme/pt/tela-extrato.svg" width="200" alt="Extrato: Arraste para cima ↑. Cada Transação em ordem, com Desfazer."></td><td align="center" width="25%"><img src="docs/readme/pt/tela-propriedades.svg" width="200" alt="Propriedades: Arraste para a esquerda ←. Os títulos de cada Jogador. Segure um para propor uma troca."></td></tr>
<tr><td align="center" width="25%"><img src="docs/readme/pt/tela-titulo.svg" width="200" alt="Título de posse: Toque num título. Casas, hotéis e hipoteca no próprio título."></td><td align="center" width="25%"><img src="docs/readme/pt/tela-configuracoes.svg" width="200" alt="Configurações: Arraste para baixo ↓. Sons, nomes, Cartões e fim da Partida."></td><td align="center" width="25%"><img src="docs/readme/pt/tela-cartoes.svg" width="200" alt="Cartões: Em Configurações. Um chip por cor. Troque o chip perdido sem recomeçar."></td><td align="center" width="25%"><img src="docs/readme/pt/tela-resultado.svg" width="200" alt="Resultado: No fim da Partida. A apuração do patrimônio de cada Jogador."></td></tr>
</table>

## Tutoriais

Toque nas teclas para seguir a jogada passo a passo, como na mesa. Toque de novo para fechar.

### Pagar o aluguel

Ana caiu numa Propriedade de Duda.

<div align="center">

<img src="docs/readme/pt/transacao-1.svg" width="250" alt="Na Vez de Ana: A Máquina espera o Cartão.">

<details><summary><img src="docs/readme/pt/transacao-2-passo.svg" width="400" alt="Encoste os Cartões e digite 2.5M"></summary>
<br>
<img src="docs/readme/pt/transacao-2.svg" width="250" alt="Cartões e valor: Ana paga, Duda recebe: 2.5M no visor.">

<details><summary><img src="docs/readme/pt/transacao-3-passo.svg" width="400" alt="Confirmar"></summary>
<br>
<img src="docs/readme/contagem.gif" width="340" alt="O Saldo desce de quem paga e sobe em quem recebe, com som. Se errou, <b>Desfazer</b>."><br>
<sub>O Saldo desce de quem paga e sobe em quem recebe, com som. Se errou, <b>Desfazer</b>.</sub>

</details></details>

</div>

### Leilão

Ana caiu numa Propriedade do Banco e não quer comprar.

<div align="center">

<img src="docs/readme/pt/leilao-1.svg" width="250" alt="Compra: Ana caiu na Disney World e pode comprar.">

<details><summary><img src="docs/readme/pt/leilao-2-passo.svg" width="400" alt="Não comprar"></summary>
<br>
<img src="docs/readme/pt/leilao-2.svg" width="250" alt="Leilão: 15 segundos no relógio, a partir de 50K.">

<details><summary><img src="docs/readme/pt/leilao-3-passo.svg" width="400" alt="Novo lance"></summary>
<br>
<img src="docs/readme/pt/leilao-3.svg" width="250" alt="Lances: Cada lance falado na mesa volta o relógio.">

<details><summary><img src="docs/readme/pt/leilao-4-passo.svg" width="400" alt="Encerrar"></summary>
<br>
<img src="docs/readme/pt/leilao-4.svg" width="250" alt="Vendido: Quem ganhou encosta o Cartão.">

<details><summary><img src="docs/readme/pt/leilao-5-passo.svg" width="400" alt="Beto encosta o Cartão"></summary>
<br>
<img src="docs/readme/pt/leilao-5.svg" width="250" alt="Valor: Beto digita o lance que venceu.">

<details><summary><img src="docs/readme/pt/leilao-6-passo.svg" width="400" alt="Confirmar 2.8M"></summary>
<br>
<img src="docs/readme/pt/leilao-6.svg" width="250" alt="Pronto: A Disney World é de Beto: 9.1M → 6.3M.">

</details></details></details></details></details>

</div>

### Proposta de troca

Ana quer uma Propriedade de Beto.

<div align="center">

<img src="docs/readme/pt/proposta-1.svg" width="250" alt="Escolha: Ana segura o título de Beto.">

<details><summary><img src="docs/readme/pt/proposta-2-passo.svg" width="400" alt="Montar Proposta"></summary>
<br>
<img src="docs/readme/pt/proposta-2.svg" width="250" alt="Proposta: Ana oferece 2M pelo título.">

<details><summary><img src="docs/readme/pt/proposta-3-passo.svg" width="400" alt="Apresentar"></summary>
<br>
<img src="docs/readme/pt/proposta-3.svg" width="250" alt="Trancada: O celular passa para Beto, que não vê nada antes do Cartão.">

<details><summary><img src="docs/readme/pt/proposta-4-passo.svg" width="400" alt="Beto encosta o Cartão"></summary>
<br>
<img src="docs/readme/pt/proposta-4.svg" width="250" alt="Aberta: Beto lê a troca e decide.">

<details><summary><img src="docs/readme/pt/proposta-5-passo.svg" width="400" alt="Aceitar"></summary>
<br>
<sub><b>Proposta aceita.</b> O título e o dinheiro trocam de dono na hora, e o Extrato registra a troca. Cada Jogador pode apresentar até 3 Propostas por Vez.</sub>

</details></details></details></details>

</div>

## Escopo

> [!IMPORTANT]
> **Projeto pessoal, para uso individual e sem fins lucrativos.** O app não é vendido, não tem anúncios e não coleta nada: nem pede acesso à internet. A Partida e os Cartões ficam só no celular.

- **É** a máquina de cartões para jogar em casa, com o tabuleiro e as cartas que você já tem.
- **Não é** o jogo de tabuleiro em versão digital: o tabuleiro, os dados e as cartas continuam na mesa.
- **Não é** online nem joga em vários celulares: um celular só, no meio da mesa.
- **Ainda não tem:** a cadeia e o "Cobrar de todos". O andamento está nas [issues](https://github.com/welbxr/card-machine/issues/1).

Feito para jogar com o Monopoly Cartão Eletrônico (2010). Monopoly é marca da Hasbro, e este projeto não tem vínculo com ela.

## Instalar

1. No celular, toque em **Baixar o APK** lá em cima.
2. Abra o `cardmachine.apk`. Na primeira vez, o Android pede para permitir que o navegador instale apps: é um aviso único.
3. Toque em **Instalar**. O app abre na tela de Cartões: encoste cada chip atrás do celular e escolha a cor dele.

Precisa de Android 12 ou mais novo, com NFC. As atualizações saem no mesmo link e instalam por cima, sem perder a Partida.

<sub>Certificado de assinatura (SHA-256): <code>8A:B1:AF:66:4F:D3:41:10:27:CA:1E:91:D1:2E:43:90:52:8F:C6:D2:52:30:9F:29:45:FE:32:A5:A0:9A:83:96</code></sub>

## Compilar

```bash
export JAVA_HOME=/caminho/do/jdk-17
./gradlew :rules:test          # testes das regras
./gradlew :app:assembleDebug   # APK de desenvolvimento
```

O vocabulário do jogo está no [GLOSSARY.md](GLOSSARY.md), o visual no [DESIGN.md](DESIGN.md) e as decisões em [docs/adr](docs/adr).

## Licença

[MIT](LICENSE). As fontes do app têm licença própria, a SIL OFL 1.1, em [`app/src/main/assets/licenses`](app/src/main/assets/licenses).

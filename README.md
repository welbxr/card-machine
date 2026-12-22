<p align="right"><a href="README.pt-BR.md"><img src="docs/readme/idioma-en.svg" width="96" alt="Language: English. Switch to Português"></a></p>

<div align="center">

<img src="docs/readme/en/maquina.svg" width="760" alt="Maquininha's display: tap the Card">

# Maquininha

**The card machine of the board game, rebuilt on an Android phone.**<br>
The phone becomes the machine, and any NFC chip becomes a Card.

<a href="https://github.com/welbxr/card-machine/releases/latest/download/cardmachine.apk"><img src="docs/readme/en/baixar.svg" width="380" alt="Download the APK"></a>

<a href="#technologies"><img src="docs/readme/en/nav-0.svg" width="140" alt="Technologies"></a> <a href="#comparison"><img src="docs/readme/en/nav-1.svg" width="140" alt="Comparison"></a> <a href="#screens"><img src="docs/readme/en/nav-2.svg" width="140" alt="Screens"></a> <a href="#tutorials"><img src="docs/readme/en/nav-3.svg" width="140" alt="Tutorials"></a> <a href="#install"><img src="docs/readme/en/nav-4.svg" width="140" alt="Install"></a>

</div>

## Technologies

<img src="docs/readme/en/tecnologias.svg" width="100%" alt="Kotlin 2.1.20, Jetpack Compose BOM 2025.06, Android 12 to 16 · API 31–36, NFC reader mode, kotlinx.serialization 1.8.1, AudioTrack synthesized sound, Gradle 8.14 · AGP 8.12, JUnit 4.13">

<details>
<summary><b>Where each one fits</b></summary>
<br>

| Layer | Uses | For |
|---|---|---|
| Language | Kotlin 2.1.20 | the app and the game rules |
| Screen | Jetpack Compose (BOM 2025.06), no Material | the Machine, the panels and the title deeds, all drawn by hand |
| Cards | NFC in reader mode | each chip's fixed ID identifies its Card |
| Saved Match | kotlinx.serialization 1.8.1 | the whole Match in one JSON file, written after every Transaction |
| Sound | AudioTrack | beeps are synthesized on the fly; the APK has no audio files |
| Rules | `rules` module, pure Kotlin + JUnit 4.13 | the rules run and are tested without Android |
| Build | Gradle 8.14 · AGP 8.12 · JDK 17 | the APK is signed on the owner's computer |
| Fonts | Archivo, Kumbh Sans, Courier Prime and DSEG14 | all under a free license (SIL OFL 1.1) |

</details>

## Why it exists

The card machine from our game got lost. The electronic edition has no paper money: without the machine nobody can pay rent or buy anything, and the game stays in the box.

Maquininha ("little machine" in Portuguese) was made to get the table playing again. The phone plays the part of the machine, with the same keypad, the same display and the same tap of the Card. And since the machine now has a screen, it does things the original never did.

## Comparison

Everything the original machine did is still in the same place. The rest came with the screen.

<div align="center">
<img src="docs/readme/en/comparativo.svg" width="600" alt="ORIGINAL MACHINE × MAQUININHA">
</div>

## Screens

The Machine sits in the middle, and the panels sit around it, one swipe away.

<table>
<tr><td align="center" width="25%"><img src="docs/readme/en/tela-maquina.svg" width="200" alt="Machine: The usual screen. Tap the Cards, type with K and M, and confirm."></td><td align="center" width="25%"><img src="docs/readme/en/tela-saldos.svg" width="200" alt="Balances: Swipe right →. Everyone's Balance and whose Turn it is."></td><td align="center" width="25%"><img src="docs/readme/en/tela-extrato.svg" width="200" alt="Statement: Swipe up ↑. Every Transaction in order, with Undo."></td><td align="center" width="25%"><img src="docs/readme/en/tela-propriedades.svg" width="200" alt="Properties: Swipe left ←. Each Player's deeds. Hold one to offer a trade."></td></tr>
<tr><td align="center" width="25%"><img src="docs/readme/en/tela-titulo.svg" width="200" alt="Title deed: Tap a deed. Houses, hotels and mortgages on the deed itself."></td><td align="center" width="25%"><img src="docs/readme/en/tela-configuracoes.svg" width="200" alt="Settings: Swipe down ↓. Sounds, names, Cards and ending the Match."></td><td align="center" width="25%"><img src="docs/readme/en/tela-cartoes.svg" width="200" alt="Cards: In Settings. One chip per color. Swap a lost chip without restarting."></td><td align="center" width="25%"><img src="docs/readme/en/tela-resultado.svg" width="200" alt="Result: When the Match ends. Each Player's net worth, counted."></td></tr>
</table>

## Tutorials

Tap the keys to follow the play step by step, as at the table. Tap a key again to close it.

### Paying rent

Ana landed on one of Duda's Properties.

<div align="center">

<img src="docs/readme/en/transacao-1.svg" width="250" alt="Idle: The Machine waits for a Card.">

<details><summary><img src="docs/readme/en/transacao-2-passo.svg" width="400" alt="Tap the Cards and type 2.5M"></summary>
<br>
<img src="docs/readme/en/transacao-2.svg" width="250" alt="Cards and amount: Ana pays, Duda receives: 2.5M on the display.">

<details><summary><img src="docs/readme/en/transacao-3-passo.svg" width="400" alt="Confirm"></summary>
<br>
<img src="docs/readme/contagem.gif" width="340" alt="Ana's Balance goes down and Duda's goes up, with sound. A mistake? <b>Undo</b>."><br>
<sub>Ana's Balance goes down and Duda's goes up, with sound. A mistake? <b>Undo</b>.</sub>

</details></details>

</div>

### Auction

Ana landed on a Bank Property and doesn't want to buy it.

<div align="center">

<img src="docs/readme/en/leilao-1.svg" width="250" alt="For sale: Ana landed on Disney World and may buy it.">

<details><summary><img src="docs/readme/en/leilao-2-passo.svg" width="400" alt="Don't buy"></summary>
<br>
<img src="docs/readme/en/leilao-2.svg" width="250" alt="Auction: 15 seconds on the clock, from 50K.">

<details><summary><img src="docs/readme/en/leilao-3-passo.svg" width="400" alt="New bid"></summary>
<br>
<img src="docs/readme/en/leilao-3.svg" width="250" alt="Bids: Each bid called out at the table resets the clock.">

<details><summary><img src="docs/readme/en/leilao-4-passo.svg" width="400" alt="Close the auction"></summary>
<br>
<img src="docs/readme/en/leilao-4.svg" width="250" alt="Sold: The winner taps the Card.">

<details><summary><img src="docs/readme/en/leilao-5-passo.svg" width="400" alt="Beto taps the Card"></summary>
<br>
<img src="docs/readme/en/leilao-5.svg" width="250" alt="Amount: Beto types the winning bid.">

<details><summary><img src="docs/readme/en/leilao-6-passo.svg" width="400" alt="Confirm 2.8M"></summary>
<br>
<img src="docs/readme/en/leilao-6.svg" width="250" alt="Done: Disney World now belongs to Beto: 9.1M → 6.3M.">

</details></details></details></details></details>

</div>

### Trade offer

Ana wants one of Beto's Properties.

<div align="center">

<img src="docs/readme/en/proposta-1.svg" width="250" alt="Pick: Ana long-presses Beto's deed.">

<details><summary><img src="docs/readme/en/proposta-2-passo.svg" width="400" alt="Build the offer"></summary>
<br>
<img src="docs/readme/en/proposta-2.svg" width="250" alt="Offer: Ana offers 2M for it.">

<details><summary><img src="docs/readme/en/proposta-3-passo.svg" width="400" alt="Present"></summary>
<br>
<img src="docs/readme/en/proposta-3.svg" width="250" alt="Locked: The phone goes to Beto, who sees nothing before the Card.">

<details><summary><img src="docs/readme/en/proposta-4-passo.svg" width="400" alt="Beto taps the Card"></summary>
<br>
<img src="docs/readme/en/proposta-4.svg" width="250" alt="Open: Beto reads the trade and decides.">

<details><summary><img src="docs/readme/en/proposta-5-passo.svg" width="400" alt="Accept"></summary>
<br>
<sub><b>Trade accepted.</b> The deed and the money change hands at once, and the Statement records it. Each Player can present up to 3 offers per Turn.</sub>

</details></details></details></details>

</div>

## Scope

> [!IMPORTANT]
> **A personal project, for individual, non-commercial use.** The app is not sold, has no ads and collects nothing: it doesn't even ask for internet access. The Match and the Cards stay on the phone.

- **It is** the card machine for playing at home, with the board and cards you already have.
- **It is not** a digital version of the board game: the board, the dice and the cards stay on the table.
- **It is not** online, and it doesn't play across phones: one phone, in the middle of the table.
- **The app speaks Brazilian Portuguese** only, the language of the table it was made for.
- **Not there yet:** jail and "Charge everyone". Progress is in the [issues](https://github.com/welbxr/card-machine/issues/1).

Made to play with Monopoly Electronic Banking (2010). Monopoly is a trademark of Hasbro, and this project is not affiliated with it.

## Install

1. On the phone, tap **Download the APK** at the top.
2. Open `cardmachine.apk`. The first time, Android asks you to let the browser install apps: it only asks once.
3. Tap **Install**. The app opens on the Cards screen: hold each chip to the back of the phone and pick its color.

It needs Android 12 or newer, with NFC. Updates come from the same link and install over the old version without losing the Match.

<sub>Signing certificate (SHA-256): <code>8A:B1:AF:66:4F:D3:41:10:27:CA:1E:91:D1:2E:43:90:52:8F:C6:D2:52:30:9F:29:45:FE:32:A5:A0:9A:83:96</code></sub>

## Build

```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew :rules:test          # rule tests
./gradlew :app:assembleDebug   # development APK
```

The game vocabulary is in [GLOSSARY.md](GLOSSARY.md), the look in [DESIGN.md](DESIGN.md) and the decisions in [docs/adr](docs/adr), all in Portuguese.

## License

[MIT](LICENSE). The app's fonts have their own license, SIL OFL 1.1, in [`app/src/main/assets/licenses`](app/src/main/assets/licenses).

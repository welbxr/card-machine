"""Every piece of README text, in English (default) and Brazilian Portuguese."""

REPO = "https://github.com/welbxr/card-machine"

T = {
    "en": {
        "file": "README.md", "other_file": "README.pt-BR.md",
        "hero_top": "TURN: ANA",
        "hero_msgs": ["TAP THE CARD", "ANA PAID DUDA 2.5M", "DUDA GETS 2.5M", "NO INTERNET NEEDED"],
        "hero_alt": "Maquininha's display: tap the Card",
        "tagline": "The card machine of the board game, rebuilt on an Android phone.",
        "tagline2": "The phone becomes the machine, and any NFC chip becomes a Card.",
        "button": ("Download the APK", "cardmachine.apk · Android 12 or newer"),
        "deed": "TITLE DEED",
        "stack": [
            ("Kotlin", "2.1.20", "app and rules"),
            ("Jetpack Compose", "BOM 2025.06", "the whole screen"),
            ("Android", "12 to 16 · API 31–36", "phones with NFC"),
            ("NFC", "reader mode", "a chip becomes a Card"),
            ("kotlinx.serialization", "1.8.1", "Match saved as JSON"),
            ("AudioTrack", "synthesized sound", "no audio files"),
            ("Gradle", "8.14 · AGP 8.12", "build and signing"),
            ("JUnit", "4.13", "24 rule tests"),
        ],
        "nav": [("Technologies", "#technologies"), ("Comparison", "#comparison"), ("Screens", "#screens"),
                ("Tutorials", "#tutorials"), ("Install", "#install")],
        "h": {"tech": "Technologies", "why": "Why it exists", "cmp": "Comparison", "screens": "Screens",
              "tut": "Tutorials", "scope": "Scope", "install": "Install", "build": "Build", "license": "License"},
        "tech_summary": "Where each one fits",
        "tech_table": """| Layer | Uses | For |
|---|---|---|
| Language | Kotlin 2.1.20 | the app and the game rules |
| Screen | Jetpack Compose (BOM 2025.06), no Material | the Machine, the panels and the title deeds, all drawn by hand |
| Cards | NFC in reader mode | each chip's fixed ID identifies its Card |
| Saved Match | kotlinx.serialization 1.8.1 | the whole Match in one JSON file, written after every Transaction |
| Sound | AudioTrack | beeps are synthesized on the fly; the APK has no audio files |
| Rules | `rules` module, pure Kotlin + JUnit 4.13 | the rules run and are tested without Android |
| Build | Gradle 8.14 · AGP 8.12 · JDK 17 | the APK is signed on the owner's computer |
| Fonts | Archivo, Kumbh Sans, Courier Prime and DSEG14 | all under a free license (SIL OFL 1.1) |""",
        "why": """The card machine from our game got lost. The electronic edition has no paper money: without the machine nobody can pay rent or buy anything, and the game stays in the box.

Maquininha ("little machine" in Portuguese) was made to get the table playing again. The phone plays the part of the machine, with the same keypad, the same display and the same tap of the Card. And since the machine now has a screen, it does things the original never did.""",
        "cmp_intro": "Everything the original machine did is still in the same place. The rest came with the screen.",
        "compare": [
            ("Tap the Card and type with K and M", True),
            ("Pay and receive, Players and Bank", True),
            ("Collect 2M at Start with one key", True),
            ("Player name on the display", False),
            ("Balance counting, with sound", False),
            ("Everyone's Balance at hand", False),
            ("Statement with Undo", False),
            ("Deeds, houses, hotels, mortgages", False),
            ("Auction with a timer", False),
            ("Trade locked until the Card taps", False),
            ("Play without a Card, swap a chip", False),
            ("Quick game and bankruptcy", False),
            ("Net worth count at the end", False),
            ("Match saved if the battery dies", False),
        ],
        "cmp_receipt": ("COMPARISON", "ORIGINAL MACHINE × MAQUININHA", "ORIG.", "MAQ.", "YES", "TOTAL"),
        "screens_intro": "The Machine sits in the middle, and the panels sit around it, one swipe away.",
        "screens": [
            ("maquina", "Machine", "The usual screen", "Tap the Cards, type with K and M, and confirm."),
            ("saldos", "Balances", "Swipe right →", "Everyone's Balance and whose Turn it is."),
            ("extrato", "Statement", "Swipe up ↑", "Every Transaction in order, with Undo."),
            ("propriedades", "Properties", "Swipe left ←", "Each Player's deeds. Hold one to offer a trade."),
            ("titulo", "Title deed", "Tap a deed", "Houses, hotels and mortgages on the deed itself."),
            ("configuracoes", "Settings", "Swipe down ↓", "Sounds, names, Cards and ending the Match."),
            ("cartoes", "Cards", "In Settings", "One chip per color. Swap a lost chip without restarting."),
            ("resultado", "Result", "When the Match ends", "Each Player's net worth, counted."),
        ],
        "tut_intro": "Tap the keys to follow the play step by step, as at the table. Tap a key again to close it.",
        "tutorials": {
            "transacao": ("Paying rent", "Ana landed on one of Duda's Properties.", [
                ("espera", "Idle", "The Machine waits for a Card.", None, None),
                ("maquina", "Cards and amount", "Ana pays, Duda receives: 2.5M on the display.", "Tap the Cards and type 2.5M", "Ana"),
            ], ("Confirm", "Ana's Balance goes down and Duda's goes up, with sound. A mistake? <b>Undo</b>.")),
            "leilao": ("Auction", "Ana landed on a Bank Property and doesn't want to buy it.", [
                ("leilao-1", "For sale", "Ana landed on Disney World and may buy it.", None, None),
                ("leilao-2", "Auction", "15 seconds on the clock, from 50K.", "Don't buy", None),
                ("leilao-3", "Bids", "Each bid called out at the table resets the clock.", "New bid", None),
                ("leilao-4", "Sold", "The winner taps the Card.", "Close the auction", None),
                ("leilao-5", "Amount", "Beto types the winning bid.", "Beto taps the Card", "Beto"),
                ("leilao-6", "Done", "Disney World now belongs to Beto: 9.1M → 6.3M.", "Confirm 2.8M", None),
            ], None),
            "proposta": ("Trade offer", "Ana wants one of Beto's Properties.", [
                ("proposta-1", "Pick", "Ana long-presses Beto's deed.", None, None),
                ("proposta-2", "Offer", "Ana offers 2M for it.", "Build the offer", None),
                ("proposta-3", "Locked", "The phone goes to Beto, who sees nothing before the Card.", "Present", None),
                ("proposta-4", "Open", "Beto reads the trade and decides.", "Beto taps the Card", "Beto"),
            ], ("Accept", "<b>Trade accepted.</b> The deed and the money change hands at once, and the Statement records it. Each Player can present up to 3 offers per Turn.")),
        },
        "scope": f"""> [!IMPORTANT]
> **A personal project, for individual, non-commercial use.** The app is not sold, has no ads and collects nothing: it doesn't even ask for internet access. The Match and the Cards stay on the phone.

- **It is** the card machine for playing at home, with the board and cards you already have.
- **It is not** a digital version of the board game: the board, the dice and the cards stay on the table.
- **It is not** online, and it doesn't play across phones: one phone, in the middle of the table.
- **The app speaks Brazilian Portuguese** only, the language of the table it was made for.
- **Not there yet:** jail and "Charge everyone". Progress is in the [issues]({REPO}/issues/1).

Made to play with Monopoly Electronic Banking (2010). Monopoly is a trademark of Hasbro, and this project is not affiliated with it.""",
        "install": """1. On the phone, tap **Download the APK** at the top.
2. Open `cardmachine.apk`. The first time, Android asks you to let the browser install apps: it only asks once.
3. Tap **Install**. The app opens on the Cards screen: hold each chip to the back of the phone and pick its color.

It needs Android 12 or newer, with NFC. Updates come from the same link and install over the old version without losing the Match.

<sub>Signing certificate (SHA-256): <code>8A:B1:AF:66:4F:D3:41:10:27:CA:1E:91:D1:2E:43:90:52:8F:C6:D2:52:30:9F:29:45:FE:32:A5:A0:9A:83:96</code></sub>""",
        "build": """```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew :rules:test          # rule tests
./gradlew :app:assembleDebug   # development APK
```

The game vocabulary is in [GLOSSARY.md](GLOSSARY.md), the look in [DESIGN.md](DESIGN.md) and the decisions in [docs/adr](docs/adr), all in Portuguese.""",
        "license": "[MIT](LICENSE). The app's fonts have their own license, SIL OFL 1.1, in [`app/src/main/assets/licenses`](app/src/main/assets/licenses).",
        "toggle_alt": "Language: English. Switch to Português",
    },
    "pt": {
        "file": "README.pt-BR.md", "other_file": "README.md",
        "hero_top": "VEZ DE ANA",
        "hero_msgs": ["ENCOSTE O CARTÃO", "ANA PAGA 2.5M A DUDA", "DUDA RECEBE 2.5M", "FUNCIONA SEM INTERNET"],
        "hero_alt": "Visor da Maquininha: Encoste o Cartão",
        "tagline": "A máquina de cartões do jogo de tabuleiro, refeita num celular Android.",
        "tagline2": "O celular vira a máquina, e qualquer chip NFC vira um Cartão.",
        "button": ("Baixar o APK", "cardmachine.apk · Android 12 ou mais novo"),
        "deed": "TÍTULO DE POSSE",
        "stack": [
            ("Kotlin", "2.1.20", "app e regras"),
            ("Jetpack Compose", "BOM 2025.06", "toda a tela"),
            ("Android", "12 a 16 · API 31–36", "celulares com NFC"),
            ("NFC", "modo leitor", "o chip vira Cartão"),
            ("kotlinx.serialization", "1.8.1", "Partida salva em JSON"),
            ("AudioTrack", "som sintetizado", "sem arquivos de áudio"),
            ("Gradle", "8.14 · AGP 8.12", "build e assinatura"),
            ("JUnit", "4.13", "24 testes das regras"),
        ],
        "nav": [("Tecnologias", "#tecnologias"), ("Comparativo", "#comparativo"), ("Telas", "#telas"),
                ("Tutoriais", "#tutoriais"), ("Instalar", "#instalar")],
        "h": {"tech": "Tecnologias", "why": "Por que existe", "cmp": "Comparativo", "screens": "Telas",
              "tut": "Tutoriais", "scope": "Escopo", "install": "Instalar", "build": "Compilar", "license": "Licença"},
        "tech_summary": "Onde cada uma entra",
        "tech_table": """| Camada | O que usa | Para quê |
|---|---|---|
| Linguagem | Kotlin 2.1.20 | o app e as regras do jogo |
| Tela | Jetpack Compose (BOM 2025.06), sem Material | a Máquina, os painéis e os títulos de posse, todos desenhados à mão |
| Cartões | NFC em modo leitor | o número fixo de cada chip identifica o Cartão |
| Partida salva | kotlinx.serialization 1.8.1 | a Partida inteira num JSON, gravado a cada Transação |
| Som | AudioTrack | os bipes são sintetizados na hora; o APK não tem arquivo de áudio |
| Regras | módulo `rules`, Kotlin puro + JUnit 4.13 | as regras rodam e são testadas sem Android |
| Build | Gradle 8.14 · AGP 8.12 · JDK 17 | APK assinado no computador do dono |
| Fontes | Archivo, Kumbh Sans, Courier Prime e DSEG14 | todas com licença livre (SIL OFL 1.1) |""",
        "why": """A máquina de cartões do nosso jogo se perdeu. Na versão eletrônica não existe dinheiro de papel: sem a máquina, ninguém paga aluguel, ninguém compra nada, e o jogo fica parado na caixa.

A Maquininha nasceu para pôr a mesa de volta em jogo. O celular faz o papel da máquina, com o mesmo teclado, o mesmo visor e o mesmo gesto de encostar o Cartão. E, já que agora a máquina tem uma tela, ela passou a fazer coisas que a original não fazia.""",
        "cmp_intro": "Tudo o que a máquina original fazia continua no mesmo lugar. O resto veio com a tela.",
        "compare": [
            ("Encostar o Cartão e digitar com K e M", True),
            ("Pagar e receber, entre Jogadores e Banco", True),
            ("Receber 2M no Início numa tecla", True),
            ("Nome do Jogador no visor", False),
            ("Saldo contando na tela, com som", False),
            ("Saldo de todos à mão", False),
            ("Extrato com Desfazer", False),
            ("Títulos, casas, hotéis e hipoteca", False),
            ("Leilão com cronômetro", False),
            ("Proposta trancada pelo Cartão", False),
            ("Jogar sem Cartão e trocar o chip", False),
            ("Partida rápida e Falência", False),
            ("Apuração do patrimônio no fim", False),
            ("Partida salva se a bateria acabar", False),
        ],
        "cmp_receipt": ("COMPARATIVO", "MÁQUINA ORIGINAL × MAQUININHA", "ORIG.", "MAQ.", "SIM", "TOTAL"),
        "screens_intro": "A Máquina fica no meio, e os painéis ficam em volta dela, a um arrasto de dedo.",
        "screens": [
            ("maquina", "Máquina", "A tela de sempre", "Encoste os Cartões, digite com K e M e confirme."),
            ("saldos", "Saldos", "Arraste para a direita →", "O Saldo de todos e quem está na Vez."),
            ("extrato", "Extrato", "Arraste para cima ↑", "Cada Transação em ordem, com Desfazer."),
            ("propriedades", "Propriedades", "Arraste para a esquerda ←", "Os títulos de cada Jogador. Segure um para propor uma troca."),
            ("titulo", "Título de posse", "Toque num título", "Casas, hotéis e hipoteca no próprio título."),
            ("configuracoes", "Configurações", "Arraste para baixo ↓", "Sons, nomes, Cartões e fim da Partida."),
            ("cartoes", "Cartões", "Em Configurações", "Um chip por cor. Troque o chip perdido sem recomeçar."),
            ("resultado", "Resultado", "No fim da Partida", "A apuração do patrimônio de cada Jogador."),
        ],
        "tut_intro": "Toque nas teclas para seguir a jogada passo a passo, como na mesa. Toque de novo para fechar.",
        "tutorials": {
            "transacao": ("Pagar o aluguel", "Ana caiu numa Propriedade de Duda.", [
                ("espera", "Na Vez de Ana", "A Máquina espera o Cartão.", None, None),
                ("maquina", "Cartões e valor", "Ana paga, Duda recebe: 2.5M no visor.", "Encoste os Cartões e digite 2.5M", "Ana"),
            ], ("Confirmar", "O Saldo desce de quem paga e sobe em quem recebe, com som. Se errou, <b>Desfazer</b>.")),
            "leilao": ("Leilão", "Ana caiu numa Propriedade do Banco e não quer comprar.", [
                ("leilao-1", "Compra", "Ana caiu na Disney World e pode comprar.", None, None),
                ("leilao-2", "Leilão", "15 segundos no relógio, a partir de 50K.", "Não comprar", None),
                ("leilao-3", "Lances", "Cada lance falado na mesa volta o relógio.", "Novo lance", None),
                ("leilao-4", "Vendido", "Quem ganhou encosta o Cartão.", "Encerrar", None),
                ("leilao-5", "Valor", "Beto digita o lance que venceu.", "Beto encosta o Cartão", "Beto"),
                ("leilao-6", "Pronto", "A Disney World é de Beto: 9.1M → 6.3M.", "Confirmar 2.8M", None),
            ], None),
            "proposta": ("Proposta de troca", "Ana quer uma Propriedade de Beto.", [
                ("proposta-1", "Escolha", "Ana segura o título de Beto.", None, None),
                ("proposta-2", "Proposta", "Ana oferece 2M pelo título.", "Montar Proposta", None),
                ("proposta-3", "Trancada", "O celular passa para Beto, que não vê nada antes do Cartão.", "Apresentar", None),
                ("proposta-4", "Aberta", "Beto lê a troca e decide.", "Beto encosta o Cartão", "Beto"),
            ], ("Aceitar", "<b>Proposta aceita.</b> O título e o dinheiro trocam de dono na hora, e o Extrato registra a troca. Cada Jogador pode apresentar até 3 Propostas por Vez.")),
        },
        "scope": f"""> [!IMPORTANT]
> **Projeto pessoal, para uso individual e sem fins lucrativos.** O app não é vendido, não tem anúncios e não coleta nada: nem pede acesso à internet. A Partida e os Cartões ficam só no celular.

- **É** a máquina de cartões para jogar em casa, com o tabuleiro e as cartas que você já tem.
- **Não é** o jogo de tabuleiro em versão digital: o tabuleiro, os dados e as cartas continuam na mesa.
- **Não é** online nem joga em vários celulares: um celular só, no meio da mesa.
- **Ainda não tem:** a cadeia e o "Cobrar de todos". O andamento está nas [issues]({REPO}/issues/1).

Feito para jogar com o Monopoly Cartão Eletrônico (2010). Monopoly é marca da Hasbro, e este projeto não tem vínculo com ela.""",
        "install": """1. No celular, toque em **Baixar o APK** lá em cima.
2. Abra o `cardmachine.apk`. Na primeira vez, o Android pede para permitir que o navegador instale apps: é um aviso único.
3. Toque em **Instalar**. O app abre na tela de Cartões: encoste cada chip atrás do celular e escolha a cor dele.

Precisa de Android 12 ou mais novo, com NFC. As atualizações saem no mesmo link e instalam por cima, sem perder a Partida.

<sub>Certificado de assinatura (SHA-256): <code>8A:B1:AF:66:4F:D3:41:10:27:CA:1E:91:D1:2E:43:90:52:8F:C6:D2:52:30:9F:29:45:FE:32:A5:A0:9A:83:96</code></sub>""",
        "build": """```bash
export JAVA_HOME=/caminho/do/jdk-17
./gradlew :rules:test          # testes das regras
./gradlew :app:assembleDebug   # APK de desenvolvimento
```

O vocabulário do jogo está no [GLOSSARY.md](GLOSSARY.md), o visual no [DESIGN.md](DESIGN.md) e as decisões em [docs/adr](docs/adr).""",
        "license": "[MIT](LICENSE). As fontes do app têm licença própria, a SIL OFL 1.1, em [`app/src/main/assets/licenses`](app/src/main/assets/licenses).",
        "toggle_alt": "Idioma: Português. Mudar para English",
    },
}

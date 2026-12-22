# Gerador do README

Gera o `README.md` (inglês, o padrão), o `README.pt-BR.md` e as imagens de `docs/readme/`, no visual do app: o corpo da Máquina, as teclas, o visor, o recibo do Extrato e os títulos de posse.

```bash
python3 -m venv /tmp/readme-venv
/tmp/readme-venv/bin/pip install -r tools/readme/requirements.txt
/tmp/readme-venv/bin/python tools/readme/make.py
```

Rodar de novo sem mudar nada não altera nenhum arquivo.

## Arquivos

- `texts.py`: todo o texto, nas duas línguas. Para mudar uma frase, mude aqui e rode o `make.py`.
- `draw.py`: as peças em SVG. As fontes saem recortadas de `app/src/main/res/font` e vão embutidas em cada SVG, porque o GitHub mostra SVG como imagem e não carrega arquivos de fora.
- `make.py`: gera as imagens e monta os dois READMEs.
- `shots/`: as capturas, em 360 px de largura.
- `demo/`: a Partida de demonstração das capturas (Ana, Beto, Caio e Duda) e os Cartões dela, com UIDs inventados.
- `shot.sh`: prepara uma captura nova.

## Cuidados

- **Visor:** num visor de 14 segmentos, W, X e Y ficam difíceis de ler. Evite essas letras nos textos do visor em inglês.
- **Marca:** "Monopoly" só aparece na frase de aviso da Hasbro decidida na [#15](https://github.com/welbxr/card-machine/issues/15). As capturas vêm do build de desenvolvimento sem `app.label`.
- **UIDs:** só os inventados de `demo/cards.json`. UIDs reais nunca entram no repositório.
- **GIF da contagem:** `docs/readme/contagem.gif` não é gerado aqui; é uma gravação de tela.

## Refazer as capturas

No emulador, com o APK de desenvolvimento instalado:

```bash
P=io.github.welbxr.cardmachine.debug
adb shell pm clear $P
adb push tools/readme/demo/match.json /data/local/tmp/match.json
adb push tools/readme/demo/cards.json /data/local/tmp/cards.json
adb shell "run-as $P sh -c 'mkdir -p files && cat /data/local/tmp/match.json > files/match.json && cat /data/local/tmp/cards.json > files/cards.json'"
adb shell am broadcast -a com.android.systemui.demo -e command enter   # barra de status fixa
adb shell am start -n $P/io.github.welbxr.cardmachine.MainActivity
```

Um Cartão é simulado com `adb shell am broadcast -a $P.SIMULATE_CARD -p $P --es uid 04A1A1A1A1A1A1` (Ana; Beto é `04A2…`, Caio `04A3…`, Duda `04A4…`). Capture com `adb exec-out screencap -p > captura.png` e passe por `shot.sh`.

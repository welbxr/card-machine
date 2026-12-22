# card-machine

Maquininha, app Android offline que substitui a máquina de cartões de um Monopoly eletrônico, usando chips NFC como cartões.

O nome Monopoly, o logotipo e o texto das cartas da Hasbro não entram no app nem no repositório; veja a issue #15. As fotos do jogo ficam em `images/`, fora do git.

## Conta do GitHub

O repositório é da conta `welbxr`, que não é a conta ativa do `gh` nesta máquina. Prefixe os comandos: `GH_TOKEN=$(gh auth token --user welbxr) gh ...`. O `git push` já usa essa conta pela configuração local do repositório. Não troque a conta ativa.

## Agent skills

- **Issue tracker**: issues do GitHub. Veja `docs/agents/issue-tracker.md`.
- **Domínio**: contexto único. Use os termos de `GLOSSARY.md`; ADRs ficam em `docs/adr/`.

## Build

- Dois módulos: `rules` (Kotlin puro, regras e arquivo da Partida, com testes) e `app` (Compose). O JDK 17 vem do mise: `export JAVA_HOME=$(mise where java@temurin-17.0.21.1+2)`.
- Testes das regras: `./gradlew :rules:test`. APK de desenvolvimento: `./gradlew :app:assembleDebug`, em `app/build/outputs/apk/debug/cardmachine-debug.apk`, instalado com `adb install -r`.
- Na versão de desenvolvimento, um Cartão pode ser simulado sem chip: `adb shell am broadcast -a io.github.welbxr.cardmachine.debug.SIMULATE_CARD -p io.github.welbxr.cardmachine.debug --es uid 04A1B2C3D4E5F6`. UIDs reais nunca entram no repositório.
- O nome do ícone pode ser trocado só num computador com `app.label=<nome>` no `local.properties`, que fica fora do git. O repositório guarda só "Maquininha"; nomes de marca nunca entram nele.

# card-machine

Maquininha, app Android offline que substitui a máquina de cartões de um Monopoly eletrônico, usando chips NFC como cartões.

O nome Monopoly, o logotipo e o texto das cartas da Hasbro não entram no app nem no repositório; veja a issue #15. As fotos do jogo ficam em `images/`, fora do git.

## Conta do GitHub

O repositório é da conta `welbxr`, que não é a conta ativa do `gh` nesta máquina. Prefixe os comandos: `GH_TOKEN=$(gh auth token --user welbxr) gh ...`. O `git push` já usa essa conta pela configuração local do repositório. Não troque a conta ativa.

## Agent skills

- **Issue tracker**: issues do GitHub. Veja `docs/agents/issue-tracker.md`.
- **Domínio**: contexto único. Use os termos de `GLOSSARY.md`; ADRs ficam em `docs/adr/`.

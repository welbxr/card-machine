#!/usr/bin/env bash
# Prepara uma captura do emulador (1080 × 2212) para o README: tira a barra de status e a barra de gestos,
# reduz para 360 px de largura e grava em shots/<nome>.jpg.
#   tools/readme/shot.sh captura.png saldos
#   tools/readme/shot.sh captura.png maquina --sem-aviso   # apaga o aviso "Este celular não tem NFC"
set -euo pipefail
src=$1 name=$2 dir=$(dirname "$0")/shots
tmp=$(mktemp --suffix=.png) patch=$(mktemp --suffix=.png)
trap 'rm -f "$tmp" "$patch"' EXIT
cp "$src" "$tmp"
if [ "${3:-}" = --sem-aviso ]; then
  # O emulador não tem NFC e mostra o aviso no alto. Cobre a faixa dele com o fundo
  # interpolado entre as duas laterais, linha a linha.
  magick "$tmp" \( "$tmp" -crop 1x130+230+60 +repage \) \( "$tmp" -crop 1x130+850+60 +repage \) \
    -delete 0 +append -filter Triangle -resize 620x130\! "$patch"
  magick "$tmp" "$patch" -geometry +230+60 -composite "$tmp"
fi
magick "$tmp" -crop 1080x2082+0+70 +repage -resize 360x -strip -quality 82 "$dir/$name.jpg"
echo "$dir/$name.jpg"

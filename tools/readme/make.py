"""Regenerate the README in both languages: the images in docs/readme/{en,pt}/, the language switch,
and README.md (English, the default) with README.pt-BR.md. Texts live in texts.py.

    python3 tools/readme/make.py
"""
import draw
from texts import REPO, T


def images(lang, t):
    d = f"{lang}/"
    draw.hero(d + "maquina.svg", t["hero_top"], t["hero_msgs"], t["hero_alt"])
    draw.download_key(d + "baixar.svg", *t["button"])
    draw.title_deeds(d + "tecnologias.svg", t["deed"], t["stack"])
    draw.comparison_receipt(d + "comparativo.svg", t["compare"], t["cmp_receipt"])
    for i, (label, _) in enumerate(t["nav"]):
        draw.nav_key(d + f"nav-{i}.svg", label)
    for key, title, gesture, desc in t["screens"]:
        draw.screen_frame(d + f"tela-{key}.svg", key, title, gesture, desc)
    for name, (_, _, steps, final) in t["tutorials"].items():
        for n, (shot, title, desc, action, who) in enumerate(steps, 1):
            draw.screen_frame(d + f"{name}-{n}.svg", shot, title, None, desc)
            if action:
                draw.step_key(d + f"{name}-{n}-passo.svg", action, who, n - 1)
        if final:
            draw.step_key(d + f"{name}-{len(steps) + 1}-passo.svg", final[0], None, len(steps))


def tutorial_md(t, name, D):
    """A tutorial as nested <details>: each step key opens the next step, and closing one closes the rest."""
    title, intro, steps, final = t["tutorials"][name]
    out = [f"### {title}", "", intro, "", '<div align="center">', ""]
    _, t1, d1, _, _ = steps[0]
    out.append(f'<img src="{D}/{name}-1.svg" width="250" alt="{t1}: {d1}">')
    out.append("")
    opened = 0
    for n, (_, title_n, desc, action, _) in enumerate(steps[1:], 2):
        out.append(f'<details><summary><img src="{D}/{name}-{n}-passo.svg" width="400" alt="{action}"></summary>')
        out += ["<br>", f'<img src="{D}/{name}-{n}.svg" width="250" alt="{title_n}: {desc}">', ""]
        opened += 1
    if final:
        label, text = final
        n = len(steps) + 1
        out.append(f'<details><summary><img src="{D}/{name}-{n}-passo.svg" width="400" alt="{label}"></summary>')
        out.append("<br>")
        if name == "transacao":
            out.append(f'<img src="docs/readme/contagem.gif" width="340" alt="{text}"><br>')
        out += [f"<sub>{text}</sub>", ""]
        opened += 1
    out += ["</details>" * opened, "", "</div>", ""]
    return "\n".join(out)


def markdown(lang, t):
    D = f"docs/readme/{lang}"
    h = t["h"]
    nav_keys = " ".join(
        f'<a href="{href}"><img src="{D}/nav-{i}.svg" width="140" alt="{label}"></a>' for i, (label, href) in enumerate(t["nav"])
    )
    cells = []
    for r in range(2):
        cells.append("<tr>" + "".join(
            f'<td align="center" width="25%"><img src="{D}/tela-{k}.svg" width="200" alt="{ti}: {g}. {d}"></td>'
            for k, ti, g, d in t["screens"][r * 4:(r + 1) * 4]) + "</tr>")
    tuts = "\n".join(tutorial_md(t, name, D) for name in t["tutorials"])
    return f"""<p align="right"><a href="{t['other_file']}"><img src="docs/readme/idioma-{lang}.svg" width="96" alt="{t['toggle_alt']}"></a></p>

<div align="center">

<img src="{D}/maquina.svg" width="760" alt="{t['hero_alt']}">

# Maquininha

**{t['tagline']}**<br>
{t['tagline2']}

<a href="{REPO}/releases/latest/download/cardmachine.apk"><img src="{D}/baixar.svg" width="380" alt="{t['button'][0]}"></a>

{nav_keys}

</div>

## {h['tech']}

<img src="{D}/tecnologias.svg" width="100%" alt="{', '.join(f'{a} {b}' for a, b, _ in t['stack'])}">

<details>
<summary><b>{t['tech_summary']}</b></summary>
<br>

{t['tech_table']}

</details>

## {h['why']}

{t['why']}

## {h['cmp']}

{t['cmp_intro']}

<div align="center">
<img src="{D}/comparativo.svg" width="600" alt="{t['cmp_receipt'][1]}">
</div>

## {h['screens']}

{t['screens_intro']}

<table>
{chr(10).join(cells)}
</table>

## {h['tut']}

{t['tut_intro']}

{tuts}
## {h['scope']}

{t['scope']}

## {h['install']}

{t['install']}

## {h['build']}

{t['build']}

## {h['license']}

{t['license']}
"""


if __name__ == "__main__":
    draw.language_switch("idioma-en.svg", "EN")
    draw.language_switch("idioma-pt.svg", "PT")
    for lang, t in T.items():
        images(lang, t)
        (draw.ROOT / t["file"]).write_text(markdown(lang, t))
    print("README.md, README.pt-BR.md and docs/readme/ regenerated")

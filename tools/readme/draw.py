"""SVG pieces of the README, drawn in the app's own look: the Machine body, its keys, the visor,
the Statement receipt and the title deeds. Fonts come subset from the app, embedded in each SVG,
because GitHub shows SVGs as images and they cannot load outside files."""
import base64
import io
import logging
import pathlib
import textwrap

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

ROOT = pathlib.Path(__file__).resolve().parents[2]
OUT = ROOT / "docs" / "readme"
SHOTS = pathlib.Path(__file__).parent / "shots"
APP_FONTS = ROOT / "app" / "src" / "main" / "res" / "font"
logging.getLogger("fontTools.subset").setLevel(logging.ERROR)  # quiet about the FFTM table it drops

VISOR_TEXT = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 .,:-+/~ÃÇÉÁÕÓÍÚÊÔ"
TEXT = (
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 .,:;!?-–—+−·/()$%*#@&→←↑↓×\"'"
    "ÁÀÂÃÉÊÍÓÔÕÚÇáàâãéêíóôõúç✓"
)

# Colors from DESIGN.md.
BODY_GRAD = (
    '<linearGradient id="body" x1="0" y1="0" x2="0" y2="1">'
    '<stop offset="0" stop-color="#b4babd"/><stop offset="1" stop-color="#959ca1"/></linearGradient>'
)
KEY_GRAD = (
    "<linearGradient id='key' x1='0' y1='0' x2='0' y2='1'><stop offset='0' stop-color='#f6f3ec'/>"
    "<stop offset='1' stop-color='#ebe6da'/></linearGradient>"
)
GROUPS = [  # board group color and the ink that reads on it
    ("#a2603b", "#ffffff"), ("#5ec4ec", "#141414"), ("#dc2a8f", "#ffffff"), ("#f39018", "#141414"),
    ("#e23d2b", "#ffffff"), ("#fbe91f", "#141414"), ("#12a14a", "#ffffff"), ("#1769c4", "#ffffff"),
]
CARD_COLORS = {"Ana": "#ffff00", "Beto": "#0400ff", "Caio": "#00b5b5", "Duda": "#40d110"}

VISOR_STYLE = (
    ".lcd{font-family:Visor14,monospace;fill:#17231a}"
    ".g{font-family:Archivo,sans-serif;font-weight:700;fill:#23262a}"
    ".d{font-family:Archivo,sans-serif;font-weight:500;fill:#3a3f44}"
)
RECEIPT_STYLE = (
    ".et{font-family:'Courier Prime',monospace;font-weight:700;fill:#2a2724}"
    ".eb{font-family:'Courier Prime',monospace;font-weight:700;fill:#2a2724}"
    ".es{font-family:'Courier Prime',monospace;fill:#5e5850}"
)
DEED_STYLE = (
    ".k8{font-family:'Kumbh Sans',sans-serif;font-weight:800}"
    ".k4{font-family:'Kumbh Sans',sans-serif;font-weight:400}"
)


# ---------------------------------------------------------------- fonts and the SVG shell


def woff2(file, text, axes=None):
    font = TTFont(APP_FONTS / file, recalcTimestamp=False)
    if axes:
        # Pin the variable font to one weight, then reload it as a plain static font before subsetting.
        static = io.BytesIO()
        instancer.instantiateVariableFont(font, axes).save(static)
        static.seek(0)
        font = TTFont(static, recalcTimestamp=False)
    options = subset.Options()
    options.flavor = "woff2"
    options.layout_features = ["*"]
    subsetter = subset.Subsetter(options)
    subsetter.populate(text=text)
    subsetter.subset(font)
    font.flavor = "woff2"
    buffer = io.BytesIO()
    font.save(buffer)
    return buffer.getvalue()


def face(family, data, weight=400):
    b64 = base64.b64encode(data).decode()
    return f"@font-face{{font-family:'{family}';font-weight:{weight};src:url(data:font/woff2;base64,{b64}) format('woff2')}}"


VISOR = face("Visor14", woff2("visor14.ttf", VISOR_TEXT))
ARCH7 = face("Archivo", woff2("archivo.ttf", TEXT, {"wght": 700, "wdth": 100}), 700)
ARCH5 = face("Archivo", woff2("archivo.ttf", TEXT, {"wght": 500, "wdth": 100}), 500)
COUR = face("Courier Prime", woff2("courier_prime.ttf", TEXT), 400)
COURB = face("Courier Prime", woff2("courier_prime_bold.ttf", TEXT), 700)
KUM8 = face("Kumbh Sans", woff2("kumbh_sans.ttf", TEXT, {"wght": 800}), 800)
KUM4 = face("Kumbh Sans", woff2("kumbh_sans.ttf", TEXT, {"wght": 400}), 400)


def esc(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def svg(name, w, h, faces, style, body, label):
    css = "".join(faces) + style
    doc = (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" role="img" aria-label="{esc(label)}">'
        f"<title>{esc(label)}</title><style>{css}</style>{body}</svg>"
    )
    path = OUT / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(doc)


def shot_uri(name):
    return "data:image/jpeg;base64," + base64.b64encode((SHOTS / f"{name}.jpg").read_bytes()).decode()


def zigzag(w, y, up, step=16, depth=9):
    """The torn edge of the receipt paper, as polygon points."""
    pts = []
    for i, x in enumerate(range(0, w + step, step)):
        pts.append(f"{min(x, w)},{y + (0 if i % 2 == 0 else (-depth if up else depth))}")
    return " ".join(pts)


# ---------------------------------------------------------------- top of the page


def hero(file, top, msgs, label):
    """The Machine visor spelling MAQUININHA, with the bottom line cycling through msgs."""
    w, h = 960, 420
    n = len(msgs)
    lines = "".join(f'<text class="msg m{i}" x="92" y="356">{esc(m)}</text>' for i, m in enumerate(msgs))
    # The first message is visible at time zero, so the visor never shows empty where animation is off.
    keys = "".join(
        f"@keyframes k{i}{{0%,{i*100/n:.2f}%{{opacity:{1 if i == 0 else 0}}}{i*100/n+0.01:.2f}%,{(i+1)*100/n-0.01:.2f}%{{opacity:1}}{(i+1)*100/n:.2f}%,100%{{opacity:0}}}}"
        f".m{i}{{opacity:{1 if i == 0 else 0};animation:k{i} {n*2.6}s steps(1,end) infinite}}"
        for i in range(n)
    )
    style = (
        ".v{font-family:Visor14,monospace;fill:#17231a}"
        ".msg{font-family:Visor14,monospace;font-size:36px;fill:#17231a}"
        + keys + "@media (prefers-reduced-motion:reduce){.msg{animation:none}.m0{opacity:1}}"
    )
    body = (
        f"<defs>{BODY_GRAD}"
        '<linearGradient id="lcd" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#bfcca7"/>'
        '<stop offset=".12" stop-color="#cbd8b4"/><stop offset="1" stop-color="#c8d5b0"/></linearGradient></defs>'
        f'<rect x="1" y="1" width="{w-2}" height="{h-2}" rx="44" fill="url(#body)" stroke="#7a8186" stroke-width="2"/>'
        '<rect x="36" y="34" width="888" height="352" rx="30" fill="#50575c"/>'
        '<rect x="52" y="50" width="856" height="320" rx="16" fill="url(#lcd)"/>'
        f'<text class="v" x="92" y="112" font-size="38">{esc(top)}</text>'
        '<text class="v" x="868" y="112" font-size="38" text-anchor="end">12.2M</text>'
        '<rect x="88" y="128" width="784" height="4" fill="#17231a"/>'
        '<text class="v" x="92" y="268" font-size="92" opacity=".07">~~~~~~~~~~</text>'  # unlit segments
        '<text class="v" x="92" y="268" font-size="92">MAQUININHA</text>'
        + lines
    )
    svg(file, w, h, [VISOR], style, body, label)


def download_key(file, title, sub):
    """The Confirm key of the app, with a download arrow."""
    w, h = 460, 96
    style = (
        ".bt{font-family:Archivo,sans-serif;font-weight:700;font-size:30px;fill:#23211d}"
        ".bs{font-family:Archivo,sans-serif;font-weight:500;font-size:17px;fill:#6b665b}"
    )
    body = (
        '<defs><linearGradient id="key" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#f6f3ec"/>'
        '<stop offset="1" stop-color="#ebe6da"/></linearGradient></defs>'
        f'<rect x="2" y="9" width="{w-4}" height="{h-12}" rx="20" fill="#a9a395"/>'
        f'<rect x="2" y="2" width="{w-4}" height="{h-12}" rx="20" fill="url(#key)" stroke="#cbc4b5" stroke-width="1.5"/>'
        '<path d="M58 26v30M44 44l14 14 14-14M42 66h32" stroke="#1d8a3a" stroke-width="6" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
        f'<text class="bt" x="100" y="48">{esc(title)}</text>'
        f'<text class="bs" x="101" y="72">{esc(sub)}</text>'
    )
    svg(file, w, h, [ARCH7, ARCH5], style, body, title)


def nav_key(file, label):
    """A cream Machine key that links to a section."""
    w, h = 176, 66
    body = (
        f"<defs>{KEY_GRAD}</defs>"
        f"<rect x='2' y='8' width='{w-4}' height='{h-10}' rx='14' fill='#a9a395'/>"
        f"<rect x='2' y='2' width='{w-4}' height='{h-10}' rx='14' fill='url(#key)' stroke='#cbc4b5' stroke-width='1.5'/>"
        f"<text x='{w/2}' y='38' text-anchor='middle' style=\"font-family:Archivo,sans-serif;font-weight:700;font-size:19px;fill:#23211d\">{esc(label)}</text>"
    )
    svg(file, w, h, [ARCH7], "", body, label)


def language_switch(file, active):
    """The rocker switch of Settings, EN on the left and PT on the right; the active half stands up."""
    w, h = 150, 60
    halves = []
    for i, code in enumerate(("EN", "PT")):
        x = 7 + i * 68
        if code == active:
            halves.append(
                f"<rect x='{x}' y='9' width='68' height='44' rx='5' fill='#000' opacity='.35'/>"
                f"<rect x='{x}' y='6' width='68' height='44' rx='5' fill='url(#up)'/>"
                f"<text x='{x + 34}' y='36' class='on' text-anchor='middle'>{code}</text>"
            )
        else:
            halves.append(
                f"<rect x='{x}' y='7' width='68' height='46' rx='5' fill='#bdb6a8'/>"
                f"<rect x='{x}' y='7' width='68' height='6' rx='3' fill='#000' opacity='.18'/>"
                f"<text x='{x + 34}' y='38' class='off' text-anchor='middle'>{code}</text>"
            )
    body = (
        "<defs><linearGradient id='up' x1='0' y1='0' x2='0' y2='1'><stop offset='0' stop-color='#fbf8f1'/>"
        "<stop offset='1' stop-color='#e9e3d6'/></linearGradient></defs>"
        f"<rect x='1' y='1' width='{w-2}' height='{h-2}' rx='9' fill='#2b2f33'/>" + "".join(halves)
    )
    style = (
        ".on{font-family:Archivo,sans-serif;font-weight:700;font-size:22px;fill:#23211d}"
        ".off{font-family:Archivo,sans-serif;font-weight:700;font-size:22px;fill:#23211d;opacity:.38}"
    )
    svg(file, w, h, [ARCH7], style, body, f"Language: {active}")


# ---------------------------------------------------------------- sections


def title_deeds(file, deed, stack):
    """One title deed per technology, each in a board group color."""
    cw, ch, gap = 222, 196, 18
    w = cw * 4 + gap * 3 + 8
    h = ch * 2 + gap + 12
    cards = ""
    for i, (name, version, what) in enumerate(stack):
        x, y = 4 + (i % 4) * (cw + gap), 2 + (i // 4) * (ch + gap)
        bg, ink = GROUPS[i]
        size = min(21, round((cw - 50) / (len(name) * 0.68)))
        cards += (
            f'<g transform="translate({x},{y})">'
            f'<rect x="0" y="0" width="{cw}" height="{ch}" fill="#f6f5f0" stroke="#d9d6cc" stroke-width="1.5"/>'
            f'<rect x="10" y="10" width="{cw-20}" height="{ch-20}" fill="none" stroke="#141414" stroke-width="2"/>'
            f'<rect x="20" y="20" width="{cw-40}" height="66" fill="{bg}" stroke="#141414" stroke-width="1.5"/>'
            f'<text class="k4" x="{cw/2}" y="40" font-size="10" fill="{ink}" text-anchor="middle" letter-spacing=".5">{esc(deed)}</text>'
            f'<text class="k8" x="{cw/2}" y="70" font-size="{size}" fill="{ink}" text-anchor="middle">{esc(name.upper())}</text>'
            f'<text class="k8" x="{cw/2}" y="122" font-size="17" fill="#141414" text-anchor="middle">{esc(version)}</text>'
            f'<text class="k4" x="{cw/2}" y="152" font-size="15" fill="#141414" text-anchor="middle">{esc(what)}</text>'
            "</g>"
        )
    svg(file, w, h, [KUM8, KUM4], DEED_STYLE, cards, ", ".join(f"{a} {b}" for a, b, _ in stack))


def comparison_receipt(file, rows, words):
    """The original machine against Maquininha, printed as a Statement receipt."""
    title, sub, c1, c2, yes, total = words
    w, row, top = 760, 38, 170
    h = top + row * len(rows) + 110
    paper = (
        "<defs><filter id='sh' x='-5%' y='-5%' width='110%' height='110%'><feDropShadow dx='0' dy='6' stdDeviation='8' flood-opacity='.18'/></filter></defs>"
        f"<polygon filter='url(#sh)' fill='#f8f6f0' stroke='#eeebe3' points='{zigzag(w, 10, True)} {w},{h-10} "
        + " ".join(reversed(zigzag(w, h - 10, False).split())) + "'/>"
    )
    parts = [
        paper,
        f"<text class='et' x='{w/2}' y='70' font-size='32' letter-spacing='8' text-anchor='middle'>{esc(title)}</text>",
        f"<text class='es' x='{w/2}' y='102' font-size='17' text-anchor='middle'>{esc(sub)}</text>",
        f"<line x1='36' x2='{w-36}' y1='122' y2='122' stroke='#2a2724' stroke-width='1.5' stroke-dasharray='6 6'/>",
        f"<text class='es' x='{w-170}' y='150' font-size='16' text-anchor='middle'>{c1}</text>",
        f"<text class='es' x='{w-70}' y='150' font-size='16' text-anchor='middle'>{c2}</text>",
    ]
    for i, (label, original) in enumerate(rows):
        y = top + 18 + i * row
        parts.append(f"<text class='es' x='36' y='{y}' font-size='16'>{i+1:03d}</text>")
        parts.append(f"<text class='eb' x='86' y='{y}' font-size='19'>{esc(label.upper())}</text>")
        parts.append(f"<text class='eb' x='{w-170}' y='{y}' font-size='19' text-anchor='middle'>{yes if original else '—'}</text>")
        parts.append(f"<text class='eb' x='{w-70}' y='{y}' font-size='19' text-anchor='middle'>{yes}</text>")
    y = top + row * len(rows) + 4
    parts.append(f"<line x1='36' x2='{w-36}' y1='{y}' y2='{y}' stroke='#2a2724' stroke-width='1.5' stroke-dasharray='6 6'/>")
    parts.append(f"<text class='eb' x='36' y='{y + 36}' font-size='20'>{total}</text>")
    parts.append(f"<text class='eb' x='{w-170}' y='{y + 36}' font-size='20' text-anchor='middle'>{sum(o for _, o in rows)}</text>")
    parts.append(f"<text class='eb' x='{w-70}' y='{y + 36}' font-size='20' text-anchor='middle'>{len(rows)}</text>")
    svg(file, w, h, [COUR, COURB], RECEIPT_STYLE, "".join(parts), f"{title}: {sub}")


def screen_frame(file, shot, title, gesture, desc):
    """A screenshot in the Machine body, its name on an LCD strip and a caption below."""
    w = 420
    lines = textwrap.wrap(desc, 34)
    y0 = 760
    h = y0 + 64 + 22 + (38 if gesture else 0) + 28 * len(lines) + 20
    parts = [
        f"<defs>{BODY_GRAD}<clipPath id='c'><rect x='30' y='30' width='360' height='694' rx='16'/></clipPath></defs>",
        f"<rect x='1' y='1' width='{w-2}' height='{h-2}' rx='34' fill='url(#body)' stroke='#7a8186' stroke-width='2'/>",
        "<rect x='22' y='22' width='376' height='710' rx='22' fill='#50575c'/>",
        f"<image href='{shot_uri(shot)}' x='30' y='30' width='360' height='694' clip-path='url(#c)'/>",
        f"<rect x='22' y='{y0 - 12}' width='376' height='64' rx='12' fill='#cbd8b4' stroke='#50575c' stroke-width='5'/>",
        f"<text class='lcd' x='42' y='{y0 + 33}' font-size='30'>{esc(title.upper())}</text>",
    ]
    y = y0 + 64 + 22
    if gesture:
        parts.append(f"<text class='g' x='30' y='{y + 8}' font-size='23'>{esc(gesture)}</text>")
        y += 38
    for ln in lines:
        parts.append(f"<text class='d' x='30' y='{y}' font-size='20'>{esc(ln)}</text>")
        y += 28
    svg(file, w, h, [VISOR, ARCH7, ARCH5], VISOR_STYLE, "".join(parts), f"{title}: {desc}")


def step_key(file, label, who, n):
    """The key that opens a tutorial step: the Card color when someone taps a Card, else the step number."""
    w, h = 560, 88
    if who:
        icon = f"<rect x='22' y='24' width='62' height='40' rx='6' fill='{CARD_COLORS[who]}' stroke='#23211d' stroke-width='2'/>"
        tx = 102
    else:
        icon = (f"<rect x='22' y='20' width='48' height='48' rx='8' fill='#cbd8b4' stroke='#50575c' stroke-width='3'/>"
                f"<text class='n' x='46' y='57' text-anchor='middle'>{n}</text>")
        tx = 84
    small = " font-size='21'" if len(label) > 24 else ""
    body = (
        f"<defs>{KEY_GRAD}</defs>"
        f"<rect x='2' y='9' width='{w-4}' height='{h-12}' rx='18' fill='#a9a395'/>"
        f"<rect x='2' y='2' width='{w-4}' height='{h-12}' rx='18' fill='url(#key)' stroke='#cbc4b5' stroke-width='1.5'/>"
        + icon
        + f"<text class='l' x='{tx}' y='52'{small}>{esc(label)}</text>"
        + f"<rect x='{w-64}' y='20' width='44' height='44' rx='22' fill='#e2dccd'/>"
        f"<path d='M{w-52} 38l10 10 10-10' stroke='#6b665b' stroke-width='3.5' fill='none' stroke-linecap='round' stroke-linejoin='round'/>"
    )
    style = (
        ".l{font-family:Archivo,sans-serif;font-weight:700;font-size:25px;fill:#23211d}"
        ".n{font-family:Visor14,monospace;font-size:30px;fill:#17231a}"
    )
    svg(file, w, h, [ARCH7, ARCH5, VISOR], style, body, label)

#!/usr/bin/env python3
"""Met les icônes des apps à la même taille et fabrique leurs fichiers Android (guide de style, § 2).

  python3 outils/icones.py mesurer DESSIN.svg…           dit si chaque dessin suit la règle (échoue sinon)
  python3 outils/icones.py harmoniser DESSIN.svg…        agrandit, réduit ou recentre les dessins, sur place
  python3 outils/icones.py fabriquer APP DESSIN.svg RES  écrit l'icône de l'app dans son dossier res/
  python3 outils/icones.py entete DESSIN.svg RES         écrit drawable/ic_trait.xml, le dessin des en-têtes de l'app
  python3 outils/icones.py verifier                      vérifie icones.json, le guide et l'outil lui-même

APP est une clé de icones.json (par exemple data_vador). Aucune bibliothèque à installer.
"""
import json
import math
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent
CONFIG = json.loads((RACINE / "outils" / "icones.json").read_text("utf-8"))

# Mesures du tracé, sans compter l'épaisseur du trait (1), dans la grille de 48.
CADRE = 41.0       # plus grand côté : 42 avec le trait
CIBLE = 36.0       # côté du carré de même surface, pour un dessin compact : 37 avec le trait
TOLERANCE = 0.03   # en dessous de 3 % d'écart, la taille ne change pas
DECALAGE = 0.6     # en dessous, le centrage ne change pas
# Icône de l'app : 108 dp, dont un cercle de 33 dp de rayon jamais rogné par Android.
AGRANDISSEMENT = 1.25
TRAIT_DP = 2.0
RAYON_SUR = 33.0
# Un « agrandissement » choisi exprès dans icones.json peut dépasser un peu ce cercle,
# mais reste à 1 dp du bord du plus petit cercle visible (36 dp).
RAYON_LIMITE = 35.0

NB = {"M": 2, "L": 2, "H": 1, "V": 1, "C": 6, "S": 4, "Q": 4, "T": 2, "A": 7, "Z": 0}
NOMBRE = re.compile(r"[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?")
FORMES = "path|circle|ellipse|rect|line|polyline|polygon"


class Refus(Exception):
    """Le dessin ne suit pas les consignes du guide."""


def nb(v):
    s = f"{v:.3f}".rstrip("0").rstrip(".")
    return "0" if s in ("-0", "") else s


# ----- Tracés

def lire(d):
    """« M1 2h3 » → [("M", [1, 2]), ("h", [3])], avec une commande par groupe de nombres."""
    sortie, i, cmd, args = [], 0, None, []
    while i < len(d):
        c = d[i]
        if c in " ,\t\r\n":
            i += 1
        elif c.isalpha():
            if c.upper() not in NB or args:
                raise Refus(f"tracé illisible près de « {d[i:i + 12]} »")
            cmd = c
            i += 1
            if c in "Zz":
                sortie.append((c, []))
        else:
            if cmd is None or cmd in "Zz":
                raise Refus(f"tracé illisible près de « {d[i:i + 12]} »")
            if cmd in "Aa" and len(args) in (3, 4):
                if c not in "01":
                    raise Refus("drapeau d'arc qui n'est ni 0 ni 1")
                args.append(float(c))
                i += 1
            else:
                m = NOMBRE.match(d, i)
                if not m:
                    raise Refus(f"tracé illisible près de « {d[i:i + 12]} »")
                args.append(float(m.group()))
                i = m.end()
            if len(args) == NB[cmd.upper()]:
                sortie.append((cmd, args))
                args = []
                cmd = {"M": "L", "m": "l"}.get(cmd, cmd)
    if args or not sortie or sortie[0][0] not in "Mm":
        raise Refus("tracé incomplet")
    return sortie


def ecrire(cmds):
    return "".join(c + " ".join(nb(a) for a in args) for c, args in cmds)


def deplacer(cmds, e, dx, dy):
    """Applique x → x·e + dx et y → y·e + dy, sans <g transform>."""
    sortie = []
    for i, (c, a) in enumerate(cmds):
        absolu = c.isupper() or i == 0  # un « m » en tête vaut « M »
        tx, ty = (dx, dy) if absolu else (0, 0)
        u = c.upper()
        if u == "A":
            b = [a[0] * e, a[1] * e, a[2], a[3], a[4], a[5] * e + tx, a[6] * e + ty]
        elif u == "V":
            b = [a[0] * e + ty]
        else:
            b = [v * e + (ty if k % 2 else tx) for k, v in enumerate(a)]
        sortie.append((c, b))
    return sortie


def points_arc(x0, y0, rx, ry, angle, grand, sens, x, y):
    if not rx or not ry:
        return [(x, y)]
    rx, ry, p = abs(rx), abs(ry), math.radians(angle)
    co, si = math.cos(p), math.sin(p)
    ux, uy = co * (x0 - x) / 2 + si * (y0 - y) / 2, -si * (x0 - x) / 2 + co * (y0 - y) / 2
    k = ux * ux / rx / rx + uy * uy / ry / ry
    if not k:
        return []
    if k > 1:
        rx, ry, k = rx * math.sqrt(k), ry * math.sqrt(k), 1
    f = math.sqrt(max(0, 1 / k - 1)) * (-1 if grand == sens else 1)
    cx, cy = f * rx * uy / ry, -f * ry * ux / rx
    a1 = math.atan2((uy - cy) / ry, (ux - cx) / rx)
    da = math.atan2((-uy - cy) / ry, (-ux - cx) / rx) - a1
    if sens and da < 0:
        da += 2 * math.pi
    if not sens and da > 0:
        da -= 2 * math.pi
    mx, my = (x0 + x) / 2, (y0 + y) / 2
    pts = []
    for i in range(1, 65):
        t = a1 + da * i / 64
        px, py = cx + rx * math.cos(t), cy + ry * math.sin(t)
        pts.append((co * px - si * py + mx, si * px + co * py + my))
    return pts


def points(cmds):
    pts, x, y, dx, dy, avant, ctrl = [], 0, 0, 0, 0, "", None
    for c, a in cmds:
        u, ox, oy = c.upper(), 0 if c.isupper() else x, 0 if c.isupper() else y
        if u == "Z":
            x, y = dx, dy
        elif u in "ML":
            x, y = a[0] + ox, a[1] + oy
            if u == "M":
                dx, dy = x, y
            pts.append((x, y))
        elif u == "H":
            x = a[0] + ox
            pts.append((x, y))
        elif u == "V":
            y = a[0] + oy
            pts.append((x, y))
        elif u == "A":
            fx, fy = a[5] + ox, a[6] + oy
            pts += points_arc(x, y, *a[:5], fx, fy)
            x, y = fx, fy
        else:
            q = [(a[i] + ox, a[i + 1] + oy) for i in range(0, len(a), 2)]
            if u in "ST":
                suite = avant in ("CS" if u == "S" else "QT") and ctrl
                q.insert(0, (2 * x - ctrl[0], 2 * y - ctrl[1]) if suite else (x, y))
            ctrl = q[-2]
            q.insert(0, (x, y))
            for i in range(1, 65):
                r, t = q, i / 64
                while len(r) > 1:
                    r = [(m[0] + (n[0] - m[0]) * t, m[1] + (n[1] - m[1]) * t) for m, n in zip(r, r[1:])]
                pts.append(r[0])
            x, y = q[-1]
        avant = u
    return pts


# ----- Dessin SVG

def forme(e):
    """N'importe quelle forme simple, en tracé."""
    f = lambda n: float(e.get(n) or 0)
    tag = e.tag.split("}")[-1]
    if tag == "path":
        return lire(e.get("d") or "")
    if tag in ("circle", "ellipse"):
        cx, cy = f("cx"), f("cy")
        rx, ry = (f("r"), f("r")) if tag == "circle" else (f("rx"), f("ry"))
        return lire(f"M{cx + rx} {cy}A{rx} {ry} 0 1 1 {cx - rx} {cy}A{rx} {ry} 0 1 1 {cx + rx} {cy}Z")
    if tag == "rect":
        x, y, w, h = f("x"), f("y"), f("width"), f("height")
        r = min(f("rx") or f("ry"), w / 2, h / 2)
        if not r:
            return lire(f"M{x} {y}H{x + w}V{y + h}H{x}Z")
        a = f"A{r} {r} 0 0 1 "
        return lire(f"M{x + r} {y}H{x + w - r}{a}{x + w} {y + r}V{y + h - r}{a}{x + w - r} {y + h}"
                    f"H{x + r}{a}{x} {y + h - r}V{y + r}{a}{x + r} {y}Z")
    if tag == "line":
        return lire(f"M{f('x1')} {f('y1')}L{f('x2')} {f('y2')}")
    p = e.get("points") or ""
    return lire("M" + p + ("Z" if tag == "polygon" else ""))


def formes(texte):
    racine = ET.fromstring(texte)
    if [float(v) for v in re.split(r"[\s,]+", (racine.get("viewBox") or "").strip()) if v] != [0, 0, 48, 48]:
        raise Refus("la grille (viewBox) doit être 0 0 48 48")
    sortie = []
    for e in racine.iter():
        if not isinstance(e.tag, str):
            continue
        tag = e.tag.split("}")[-1]
        if e.get("transform"):
            raise Refus("transformation dans le dessin : à appliquer aux tracés")
        if float(e.get("stroke-width") or 1) != 1 or "stroke-width" in (e.get("style") or ""):
            raise Refus("le trait doit faire 1 px")
        if e.get("stroke-dasharray"):
            raise Refus("trait pointillé : Android ne sait pas le dessiner")
        if (e.get("fill") or "none") != "none":
            raise Refus("aplat dans le dessin : seulement du trait")
        if re.fullmatch(FORMES, tag):
            sortie.append(forme(e))
        elif tag not in ("svg", "g", "title", "desc", "metadata", "defs"):
            raise Refus(f"élément <{tag}> non prévu")
    if not sortie:
        raise Refus("dessin vide")
    return sortie


def reglage(texte, cible=CIBLE):
    """Ce qu'il faut faire au dessin : (échelle, dx, dy), ou (1, 0, 0) s'il suit déjà la règle."""
    pts = [p for f in formes(texte) for p in points(f)]
    xs, ys = [p[0] for p in pts], [p[1] for p in pts]
    l, h = max(xs) - min(xs), max(ys) - min(ys)
    if not max(l, h):
        raise Refus("dessin sans taille")
    e = CADRE / max(l, h)
    if min(l, h):
        e = min(e, cible / math.sqrt(l * h))
    if abs(e - 1) <= TOLERANCE:
        e = 1
    cx, cy = (max(xs) + min(xs)) / 2, (max(ys) + min(ys)) / 2
    if e == 1 and max(abs(cx - 24), abs(cy - 24)) <= DECALAGE:
        return 1, 0, 0
    return e, 24 - cx * e, 24 - cy * e


def harmoniser(texte, cible=CIBLE, impose=None):
    e, dx, dy = impose or reglage(texte, cible)
    if (e, dx, dy) == (1, 0, 0):
        return texte
    en_x, en_y, tailles = ("x", "cx", "x1", "x2"), ("y", "cy", "y1", "y2"), ("r", "rx", "ry", "width", "height")

    def attribut(m):
        n, v = m.group(1), m.group(2)
        if n == "d":
            v = ecrire(deplacer(lire(v), e, dx, dy))
        elif n == "points":
            v = " ".join(nb(float(p) * e + (dy if i % 2 else dx)) for i, p in enumerate(NOMBRE.findall(v)))
        elif n in en_x:
            v = nb(float(v) * e + dx)
        elif n in en_y:
            v = nb(float(v) * e + dy)
        elif n in tailles:
            v = nb(float(v) * e)
        return f' {n}="{v}"'

    # Les commentaires et la mise en page du fichier sont gardés.
    return re.sub(rf"<(?:{FORMES})\b[^>]*>", lambda m: re.sub(r'\s([\w-]+)="([^"]*)"', attribut, m.group()), texte)


# ----- Fichiers Android

def vecteur(texte, agrandissement=None):
    limite = RAYON_LIMITE if agrandissement else RAYON_SUR
    agr = agrandissement or AGRANDISSEMENT
    decal = 54 - 24 * agr
    traces = formes(texte)
    rayon = max(math.hypot(x - 24, y - 24) for t in traces for x, y in points(t)) * agr + TRAIT_DP / 2
    if rayon > limite + 0.05:
        raise Refus(f"le dessin sort de la zone jamais rognée ({rayon:.1f} dp pour {limite:.0f})")
    chemins = "\n".join(f'''        <path
            android:pathData="{" ".join(c + (" " if a else "") + " ".join(nb(v) for v in a) for c, a in t)}"
            android:strokeColor="{CONFIG['trait']}"
            android:strokeWidth="{nb(TRAIT_DP / agr)}"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />''' for t in traces)
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Fabriqué par kit-graphisme-app/outils/icones.py : ne pas modifier à la main. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <group
        android:scaleX="{nb(agr)}"
        android:scaleY="{nb(agr)}"
        android:translateX="{nb(decal)}"
        android:translateY="{nb(decal)}">
{chemins}
    </group>
</vector>
'''


def fabriquer(cle, dessin, res):
    app = CONFIG["apps"].get(cle)
    if not app:
        raise Refus(f"« {cle} » n'est pas dans outils/icones.json")
    if app.get("pixels"):
        raise Refus(f"{app['nom']} garde son icône en pixels : rien à fabriquer")
    texte = Path(dessin).read_text("utf-8")
    if reglage(texte, app.get("cible", CIBLE)) != (1, 0, 0):
        raise Refus("dessin pas encore à la bonne taille : lancer d'abord « harmoniser »")
    entete = '<?xml version="1.0" encoding="utf-8"?>\n<!-- Fabriqué par kit-graphisme-app/outils/icones.py : ne pas modifier à la main. -->\n'
    fichiers = {
        "drawable/ic_launcher_foreground.xml": vecteur(texte, app.get("agrandissement")),
        "values/icone_fond.xml": f'{entete}<resources>\n    <color name="icone_fond">{app["fond"]}</color>\n</resources>\n',
        "mipmap-anydpi-v26/ic_launcher.xml": f'''{entete}<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/icone_fond" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
''',
    }
    for nom, contenu in fichiers.items():
        p = Path(res) / nom
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(contenu, "utf-8")
        print(f"écrit : {p}")


def entete(dessin, res):
    """Le même dessin, seul, pour les en-têtes et les écrans vides : l'écran lui donne sa couleur."""
    chemins = "\n".join(f'''    <path
        android:pathData="{" ".join(c + (" " if a else "") + " ".join(nb(v) for v in a) for c, a in t)}"
        android:strokeColor="#000000"
        android:strokeWidth="1.3"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />''' for t in formes(Path(dessin).read_text("utf-8")))
    p = Path(res) / "drawable" / "ic_trait.xml"
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Fabriqué par kit-graphisme-app/outils/icones.py : ne pas modifier à la main. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="40dp"
    android:height="40dp"
    android:viewportWidth="48"
    android:viewportHeight="48">
{chemins}
</vector>
''', "utf-8")
    print(f"écrit : {p}")


# ----- Contrôles

def lum(h):
    c = [int(h[i:i + 2], 16) / 255 for i in (1, 3, 5)]
    c = [x / 12.92 if x <= 0.04045 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


def verifier():
    erreurs, vus = [], {}
    guide = (RACINE / "GUIDE-DE-STYLE.md").read_text("utf-8")
    for cle, app in CONFIG["apps"].items():
        fond = app["fond"]
        if not re.fullmatch(r"#[0-9A-F]{6}", fond):
            erreurs.append(f"{app['nom']} : couleur « {fond} » mal écrite")
            continue
        if fond in vus:
            erreurs.append(f"{app['nom']} et {vus[fond]} ont la même couleur")
        vus[fond] = app["nom"]
        trait = "#FFFFFF" if app.get("pixels") else CONFIG["trait"]
        a, b = sorted((lum(fond), lum(trait)), reverse=True)
        if (a + 0.05) / (b + 0.05) < 4.5:
            erreurs.append(f"{app['nom']} : trait trop peu lisible sur {fond}")
        if f"| {app['nom']} | `{fond}` |" not in guide:
            erreurs.append(f"{app['nom']} : {fond} n'est pas dans le tableau du guide (§ 2)")
    # L'outil lui-même : un dessin trop petit et décentré doit devenir conforme, et le rester.
    essai = ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none" stroke="#FFFFFF">'
             '<rect x="4" y="4" width="20" height="16" rx="3"/><path d="m8 8h4a2 2 0 013 3l1 1c1 0 2 1 2 2"/>'
             '<circle cx="20" cy="18" r="4"/></svg>')
    if reglage(essai) == (1, 0, 0) or reglage(harmoniser(essai)) != (1, 0, 0):
        erreurs.append("l'outil ne met plus un dessin à la bonne taille")
    ET.fromstring(vecteur(harmoniser(essai)).split("\n", 1)[1])
    return erreurs


def main(args):
    if args == ["verifier"]:
        erreurs = verifier()
        print("\n".join(erreurs) or f"Icônes : {len(CONFIG['apps'])} couleurs vérifiées, outil en ordre.")
        return 1 if erreurs else 0
    if (len(args) == 4 and args[0] == "fabriquer") or (len(args) == 3 and args[0] == "entete"):
        try:
            fabriquer(*args[1:]) if args[0] == "fabriquer" else entete(*args[1:])
        except Refus as e:
            print(f"{args[1]} : {e}")
            return 1
        return 0
    if len(args) < 2 or args[0] not in ("mesurer", "harmoniser"):
        print(__doc__)
        return 2
    code = 0
    for nom in args[1:]:
        p = Path(nom)
        try:
            texte = p.read_text("utf-8")
            cle = re.sub(r"_\d\d$", "", p.stem)  # mardi_mcfly_07 suit la règle de mardi_mcfly
            cible = CONFIG["apps"].get(cle, {}).get("cible", CIBLE)
            r = reglage(texte, cible)
            if r == (1, 0, 0):
                print(f"{p.name} : bonne taille")
                continue
            etat = f"taille × {r[0]:.2f}" if r[0] != 1 else "à recentrer"
            if args[0] == "harmoniser":
                p.write_text(harmoniser(texte, impose=r), "utf-8")
            else:
                code = 1
            print(f"{p.name} : {etat}{', fait' if args[0] == 'harmoniser' else ''}")
        except (Refus, ET.ParseError) as e:
            print(f"{p.name} : refusé, {e}")
            code = 1
    return code


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

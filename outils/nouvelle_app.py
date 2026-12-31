#!/usr/bin/env python3
"""Fabrique une nouvelle app à partir du modèle du kit (BRANCHER-LE-KIT.md, § 13).

  python3 outils/nouvelle_app.py couleurs
      propose des couleurs d'icône encore libres, bien distinctes de celles des autres apps

  python3 outils/nouvelle_app.py creer DOSSIER --debut "Indiana " --fin "Notes" --fond "#D9A066" \\
      --signature "Sa place est dans un carnet !" --signature-en "It belongs in a notebook!" \\
      --phrase "Des notes rangées sur ton Nextcloud." --phrase-en "Notes kept on your Nextcloud."
      écrit l'app dans DOSSIER (vide, ou un dépôt tout neuf). Le nom s'écrit en deux parties : le début,
      fin et gris, avec son espace ; la fin, en gras. --min 29 : la version d'Android la plus ancienne.

  python3 outils/nouvelle_app.py inscrire --nom "Indiana Notes" --fond "#D9A066"
      ajoute la couleur au kit (outils/icones.json et guide, § 2), pour une demande de fusion du kit

Aucune bibliothèque à installer.
"""
import argparse
import colorsys
import datetime
import json
import os
import re
import shutil
import stat
import subprocess
import sys
import unicodedata
from pathlib import Path
from xml.sax.saxutils import escape

sys.dont_write_bytecode = True
RACINE = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(RACINE / "outils"))
import icones  # noqa: E402

DEPOT_DU_KIT = "https://github.com/auborddulit/kit-graphisme-app.git"
MOIS = "janvier février mars avril mai juin juillet août septembre octobre novembre décembre".split()
ANDROID = {26: "8", 27: "8.1", 28: "9", 29: "10", 30: "11", 31: "12", 32: "12L", 33: "13", 34: "14", 35: "15", 36: "16", 37: "17"}
# En dessous, deux icônes se confondent au premier coup d'œil.
ECART_MINI = 0.05


class Refus(Exception):
    pass


# ----- Couleurs

def oklab(h):
    r, v, b = [c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in (int(h[i:i + 2], 16) / 255 for i in (1, 3, 5))]
    l = (0.4122214708 * r + 0.5363325363 * v + 0.0514459929 * b) ** (1 / 3)
    m = (0.2119034982 * r + 0.6806995451 * v + 0.1073969566 * b) ** (1 / 3)
    s = (0.0883024619 * r + 0.2817188376 * v + 0.6299787005 * b) ** (1 / 3)
    return (0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
            1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
            0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s)


def ecart(a, b):
    return sum((x - y) ** 2 for x, y in zip(oklab(a), oklab(b))) ** 0.5


def voisine(fond, sauf=None):
    """L'app dont la couleur est la plus proche : (écart, nom)."""
    return min((ecart(fond, a["fond"]), a["nom"]) for a in icones.CONFIG["apps"].values() if a["nom"] != sauf)


def lisible(fond):
    a, b = sorted((icones.lum(fond), icones.lum(icones.CONFIG["trait"])), reverse=True)
    return (a + 0.05) / (b + 0.05) >= 4.5


def verifier_couleur(fond, nom):
    if not re.fullmatch(r"#[0-9A-F]{6}", fond):
        raise Refus(f"couleur mal écrite : « {fond} » (attendu : #D9A066)")
    if not lisible(fond):
        raise Refus(f"{fond} est trop sombre : le trait de l'icône ne se verrait pas")
    d, autre = voisine(fond, sauf=nom)
    if d < ECART_MINI:
        raise Refus(f"{fond} ressemble trop à celle de {autre} : voir « couleurs »")


def couleurs(combien=6):
    """Les couleurs vives les plus éloignées des autres icônes, et entre elles."""
    candidates = {"#%02X%02X%02X" % tuple(round(c * 255) for c in colorsys.hls_to_rgb(t / 72, l / 100, s / 100))
                  for t in range(72) for l in (55, 62, 70, 78) for s in (70, 85, 100)}
    candidates = sorted(c for c in candidates if lisible(c))
    choisies = []
    while len(choisies) < combien:
        choisies.append(max(candidates, key=lambda c: min([voisine(c)[0]] + [ecart(c, x) for x in choisies])))
    return choisies


def inscrire(nom, fond):
    cle = noms(nom, "")["CLE"]
    verifier_couleur(fond, nom)
    p = RACINE / "outils" / "icones.json"
    texte = p.read_text("utf-8")
    if cle in json.loads(texte)["apps"]:
        raise Refus(f"{nom} est déjà dans outils/icones.json")
    # Écrit à la main, pour garder la mise en page du fichier.
    texte = re.sub(r"\}\n  \}\n\}\s*$", "},\n    " + json.dumps(cle) + ": " + json.dumps({"nom": nom, "fond": fond}, ensure_ascii=False) + "\n  }\n}\n", texte)
    if cle not in json.loads(texte)["apps"]:
        raise Refus("outils/icones.json n'a plus la forme attendue")
    guide = RACINE / "GUIDE-DE-STYLE.md"
    lignes = guide.read_text("utf-8").split("\n")
    derniere = max(i for i, l in enumerate(lignes) if re.fullmatch(r"\| .* \| `#[0-9A-F]{6}` \|", l))
    lignes.insert(derniere + 1, f"| {nom} | `{fond}` |")
    p.write_text(texte, "utf-8")
    guide.write_text("\n".join(lignes), "utf-8")
    print(f"{nom} ({fond}) ajoutée à outils/icones.json et au guide.")


# ----- L'app

def noms(debut, fin):
    """Tout ce qui se déduit du nom : dépôt, identifiant, fichier…"""
    nom = (debut + fin).strip()
    simple = "".join(c for c in unicodedata.normalize("NFD", nom) if not unicodedata.combining(c))
    simple = simple.replace("œ", "oe").replace("Œ", "Oe").replace("æ", "ae").replace("Æ", "Ae")
    mots = re.findall(r"[A-Za-z0-9]+", simple)
    if not mots or not mots[0][0].isalpha():
        raise Refus("le nom doit commencer par une lettre")
    return {"NOM": nom, "DEPOT": "-".join(mots).lower(), "CLE": "_".join(mots).lower(),
            "PAQUET": "".join(mots).lower(), "FICHIER": "".join(m[0].upper() + m[1:] for m in mots)}


def xml(texte):
    """Un texte prêt pour strings.xml."""
    t = escape(texte).replace("\\", "\\\\").replace("'", "\\'").replace('"', '\\"')
    return "\\" + t if t[:1] in "@?" else t


def valeurs(a):
    v = noms(a.debut, a.fin)
    for champ in ("debut", "fin", "signature", "signature_en", "phrase", "phrase_en"):
        texte = getattr(a, champ)
        if "@@" in texte or "\n" in texte or not texte.strip():
            if not (champ == "debut" and not texte):
                raise Refus(f"« {champ} » doit tenir sur une ligne")
        v[champ.upper()] = texte.strip()
        v[champ.upper() + "_XML"] = xml(texte)
    if a.min not in ANDROID or a.min < 26:
        raise Refus("--min va de 26 (Android 8) à 37 (Android 17)")
    jour = datetime.date.today()
    v.update(NOM_XML=xml(v["NOM"]), NOM_YAML=json.dumps(v["NOM"], ensure_ascii=False), FOND=a.fond, MIN=str(a.min),
             ANDROID=f"Android {ANDROID[a.min]}", MOIS=f"{MOIS[jour.month - 1]} {jour.year}", AUJOURDHUI=jour.strftime("%d/%m/%Y"))
    return v


def remplir(texte, v):
    return re.sub(r"@@(\w+)@@", lambda m: v[m.group(1)], texte)


def icone_svg(dessin, fond):
    """docs/icon.svg : l'icône telle qu'on la voit sur le téléphone, pour le README."""
    agr = icones.AGRANDISSEMENT
    traces = "\n".join(f'    <path d="{icones.ecrire(t)}"/>' for t in icones.formes(dessin))
    decal = icones.nb(54 - 24 * agr - 18)
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="192" height="192" viewBox="0 0 72 72">
  <rect width="72" height="72" rx="17" fill="{fond}"/>
  <g transform="translate({decal} {decal}) scale({icones.nb(agr)})" fill="none" stroke="{icones.CONFIG["trait"]}" stroke-width="{icones.nb(icones.TRAIT_DP / agr)}" stroke-linecap="round" stroke-linejoin="round">
{traces}
  </g>
</svg>
'''


def creer(a):
    v = valeurs(a)
    verifier_couleur(a.fond, v["NOM"])
    cible = Path(a.dossier).resolve()
    # Un dépôt tout neuf peut avoir son .git, et ce que GitHub y met à la création.
    deja = [p.name for p in cible.iterdir() if p.name not in (".git", "README.md", "LICENSE", ".gitignore")] if cible.exists() else []
    if deja:
        raise Refus(f"{cible} n'est pas vide ({', '.join(sorted(deja)[:5])})")

    modele = RACINE / "modele"
    for source in sorted(p for p in modele.rglob("*") if p.is_file()):
        sortie = cible / remplir(str(source.relative_to(modele)), v)
        sortie.parent.mkdir(parents=True, exist_ok=True)
        sortie.write_text(remplir(source.read_text("utf-8"), v), "utf-8")
    # L'outil de fabrication est celui que le kit vérifie à chaque changement.
    outils = RACINE / "essais" / "agp9"
    for nom in ("gradlew", "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties"):
        (cible / nom).parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(outils / nom, cible / nom)
    (cible / "gradlew").chmod((cible / "gradlew").stat().st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)

    dessin = cible / "branding" / "arcticons" / f"{v['CLE']}.svg"
    res = cible / "app" / "src" / "main" / "res"
    icones.CONFIG["apps"].setdefault(v["CLE"], {"nom": v["NOM"], "fond": a.fond})
    icones.fabriquer(v["CLE"], dessin, res)
    icones.entete(dessin, res)
    (cible / "docs").mkdir(exist_ok=True)
    (cible / "docs" / "icon.svg").write_text(icone_svg(dessin.read_text("utf-8"), a.fond), "utf-8")

    kit = cible / "kit-graphisme-app"
    if a.kit:
        os.symlink(Path(a.kit).resolve(), kit)  # pour les essais du kit
    elif (cible / ".git").exists():
        subprocess.run(["git", "-C", str(cible), "submodule", "add", "-q", DEPOT_DU_KIT, "kit-graphisme-app"], check=True)
        subprocess.run(["git", "-C", str(cible), "add", "-A"], check=True)
        # Un dépôt sans droit d'exécution sur gradlew ne se fabrique pas, même créé depuis un autre système.
        subprocess.run(["git", "-C", str(cible), "update-index", "--chmod=+x", "gradlew"], check=True)
    print(f"\n{v['NOM']} est dans {cible}")
    print(f"  dépôt : {v['DEPOT']}   identifiant : io.github.auborddulit.{v['PAQUET']}   fichier : {v['FICHIER']}.apk")
    if not kit.exists():
        print(f"  Reste à brancher le kit : git submodule add {DEPOT_DU_KIT}")
    print("  La suite est dans SUIVI.md.")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    s = p.add_subparsers(dest="commande", required=True)
    s.add_parser("couleurs")
    c = s.add_parser("creer")
    c.add_argument("dossier")
    for nom in ("--debut", "--fin", "--fond", "--signature", "--signature-en", "--phrase", "--phrase-en"):
        c.add_argument(nom, required=True)
    c.add_argument("--min", type=int, default=29)
    c.add_argument("--kit", help="un kit déjà là, au lieu du sous-module Git (essais)")
    i = s.add_parser("inscrire")
    i.add_argument("--nom", required=True)
    i.add_argument("--fond", required=True)
    a = p.parse_args()
    try:
        if a.commande == "couleurs":
            for f in couleurs():
                d, autre = voisine(f)
                print(f"{f}   la plus proche : {autre} ({d:.2f})")
        elif a.commande == "creer":
            creer(a)
        else:
            inscrire(a.nom, a.fond)
    except (Refus, icones.Refus) as e:
        print(f"Refusé : {e}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

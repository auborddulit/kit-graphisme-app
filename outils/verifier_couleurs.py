"""Vérifie les couleurs du kit (lancé par GitHub Actions à chaque envoi).

1. kit-base (fichiers XML) et kit-compose (Couleurs.kt) ont exactement les mêmes valeurs.
2. Les contrastes respectent le guide : au moins 4,5:1 pour du texte, 3:1 pour les traits discrets.

À lancer depuis la racine du dépôt : python3 outils/verifier_couleurs.py
"""
import re
import sys

RES = "kit-base/src/main/res"
KT = "kit-compose/src/main/java/io/github/auborddulit/kit/Couleurs.kt"
ACCENTS = ["grenat", "abricot", "genet", "sapin", "torrent", "gentiane"]
erreurs = []


def lire_xml(chemin):
    return {k: v.upper() for k, v in re.findall(r'name="(\w+)">#(\w{6})<', open(chemin, encoding="utf-8").read())}


def lum(h):
    c = [int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    c = [x / 12.92 if x <= 0.04045 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


def contraste(a, b):
    la, lb = sorted([lum(a), lum(b)], reverse=True)
    return (la + 0.05) / (lb + 0.05)


xml = {"clair": lire_xml(f"{RES}/values/kit_couleurs.xml"), "sombre": lire_xml(f"{RES}/values-night/kit_couleurs.xml")}
kt = open(KT, encoding="utf-8").read()

# 1. Mêmes accents dans le XML et dans Couleurs.kt
for accent in ACCENTS:
    bloc = re.search(r"Accent\.[A-Z_, .]*" + accent.upper() + r"[^\n]*->\s*\n\s*if \(sombre\) t\(([^)]*)\) else t\(([^)]*)\)", kt)
    if not bloc:
        erreurs.append(f"{accent} : introuvable dans Couleurs.kt")
        continue
    for theme, groupe in (("sombre", bloc.group(1)), ("clair", bloc.group(2))):
        kt_vals = [v[4:].upper() for v in re.findall(r"0xFF\w{6}", groupe)]
        d = xml[theme]
        xml_vals = [d.get(f"kit_{accent}"), d.get(f"kit_{accent}_doux"), d.get(f"kit_{accent}_texte_doux"), d.get(f"kit_{accent}_sur_accent")]
        if kt_vals != xml_vals:
            erreurs.append(f"{accent} ({theme}) : Couleurs.kt {kt_vals} ≠ XML {xml_vals}")

# Mêmes couleurs de base
noms = {"fond": "kit_fond", "carte": "kit_carte", "texte": "kit_texte", "texteSecondaire": "kit_texte_secondaire",
        "texteAttenue": "kit_texte_attenue", "separateur": "kit_separateur", "erreur": "kit_erreur"}
parties = kt.split("} else {")
for theme, partie in (("sombre", parties[-2]), ("clair", parties[-1])):
    for nom_kt, nom_xml in noms.items():
        m = re.search(nom_kt + r" = Color\(0xFF(\w{6})\)", partie)
        if not m or m.group(1).upper() != xml[theme].get(nom_xml):
            erreurs.append(f"{nom_kt} ({theme}) : Couleurs.kt {m.group(1) if m else '?'} ≠ XML {xml[theme].get(nom_xml)}")

# 2. Contrastes
for theme, d in xml.items():
    paires = [("kit_texte", "kit_fond", 4.5), ("kit_texte", "kit_carte", 4.5),
              ("kit_texte_secondaire", "kit_fond", 4.5), ("kit_texte_secondaire", "kit_carte", 4.5),
              ("kit_texte_attenue", "kit_carte", 3.0), ("kit_erreur", "kit_fond", 4.5), ("kit_erreur", "kit_carte", 4.5)]
    for a in ACCENTS:
        paires += [(f"kit_{a}", "kit_fond", 4.5), (f"kit_{a}", "kit_carte", 4.5),
                   (f"kit_{a}_sur_accent", f"kit_{a}", 4.5), (f"kit_{a}_texte_doux", f"kit_{a}_doux", 4.5),
                   # Carte teintée (§ 5) : le texte et le texte secondaire se lisent sur le fond doux.
                   ("kit_texte", f"kit_{a}_doux", 4.5), ("kit_texte_secondaire", f"kit_{a}_doux", 4.5)]
    for x, y, mini in paires:
        r = contraste(d[x], d[y])
        if r < mini:
            erreurs.append(f"{theme} : {x} sur {y} = {r:.2f}:1, il faut au moins {mini}:1")

# Bandeau du bas : couleurs inversées, et l'accent de l'autre thème pour l'action.
for theme, partie, autre in (("sombre", parties[-2], "clair"), ("clair", parties[-1], "sombre")):
    fond, texte = (re.search(nom + r" = Color\(0xFF(\w{6})\)", partie) for nom in ("fondInverse", "texteInverse"))
    if not fond or not texte:
        erreurs.append(f"{theme} : couleurs inversées introuvables dans Couleurs.kt")
        continue
    for nom, valeur in [("texteInverse", texte.group(1))] + [(f"kit_{a} ({autre})", xml[autre][f"kit_{a}"]) for a in ACCENTS]:
        r = contraste(valeur, fond.group(1))
        if r < 4.5:
            erreurs.append(f"{theme} : {nom} sur fondInverse = {r:.2f}:1, il faut au moins 4.5:1")

if erreurs:
    print("Couleurs : problèmes trouvés")
    for e in erreurs:
        print(" -", e)
    sys.exit(1)
print("Couleurs : XML et Compose identiques, contrastes conformes.")

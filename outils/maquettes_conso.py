"""Maquettes Conso 4G avec le kit : widget (2 variantes), réglage du widget, accueil, réglages.

À lancer depuis la racine du dépôt : python3 outils/maquettes_conso.py (écrit dans maquettes-brutes/).
"""
import subprocess
from maquettes import Screen, t, W, H, OUT, THEMES, ACCENTS

EXTRA = {
    "refresh": '<path d="M19.5 12a7.5 7.5 0 1 1-2.2-5.3"/><path d="M19.5 4.5v4h-4"/>',
    "signal": '<path d="M4 19v-3M9 19v-6M14 19v-9M19 19V6"/>',
    "bell": '<path d="M6 16V11a6 6 0 0 1 12 0v5l1.5 2h-15z"/><path d="M10 20.5a2 2 0 0 0 4 0"/>',
}


def icon2(s, name, x, y, color, size=24, sw=1.8):
    k = size / 24
    s.add(f'<g transform="translate({x},{y}) scale({k})" fill="none" stroke="{color}" stroke-width="{sw / k}" '
          f'stroke-linecap="round" stroke-linejoin="round">{EXTRA[name]}</g>')


def couleurs_lignes(th, variante):
    a = ACCENTS[th]
    return (a[0], a[3]) if variante == "A" else (a[0], a[0])


def ligne_widget(s, x, y, w, nom, valeur, extra, frac, temps, col, etendu, info, extra_neg=False):
    c = s.c
    s.add(t(x, y + 16, nom, 14, c.text, 500))
    bx, bw = x + 84, w - 84 - 128
    s.rect(bx, y + 6, bw, 12, 6, c.line)
    s.rect(bx, y + 6, max(12, bw * frac), 12, 6, col)
    tx = bx + bw * temps
    s.rect(tx - 1, y + 2, 2, 20, 1, c.text)
    s.add(t(x + w - 44, y + 17, valeur, 13, c.text, 500, "end"))
    s.add(t(x + w, y + 17, extra, 13, c.danger if extra_neg else col, 500, "end"))
    if etendu:
        s.add(t(bx, y + 40, info, 12, c.muted))


def widget(s, x, y, variante, etendu, fond="opaque"):
    c = s.c
    h = 132 if etendu else 92
    fill = {"opaque": c.card, "semi": c.card + "80", "transparent": "none"}[fond]
    s.rect(x, y, 380, h, 24, fill)
    c1, c2 = couleurs_lignes(s.th, variante)
    pas = 58 if etendu else 34
    ligne_widget(s, x + 18, y + 18, 344, "Bouygues", "73,8/150 Go", "+67", 0.49, 0.52, c1, etendu,
                 "Renouv. le 2 janv. (J-16) · màj 10:00")
    ligne_widget(s, x + 18, y + 18 + pas, 344, "RED", "118/130 Go", "−4", 0.91, 0.52, c2, etendu,
                 "Renouv. le 2 janv. (J-16) · màj 10:00", extra_neg=True)


def ecran_widgets(th, variante):
    s = Screen(th); c = s.c
    s.rect(0, 0, W, H, 0, c.wall)
    s.add(f'<circle cx="360" cy="180" r="160" fill="{c.wall2}"/><circle cx="40" cy="760" r="190" fill="{c.wall2}"/>')
    s.statusbar()
    s.add(t(206, 128, "10:00", 64, c.text, 300, "middle"))
    s.add(t(206, 158, "jeudi 17 décembre", 15, c.text, 400, "middle"))
    s.add(t(28, 236, "Widget 4 × 1", 12, c.muted, 500))
    widget(s, 16, 246, variante, False)
    s.add(t(28, 382, "Widget agrandi", 12, c.muted, 500))
    widget(s, 16, 392, variante, True)
    s.add(t(28, 568, "Fond semi-transparent", 12, c.muted, 500))
    widget(s, 16, 578, variante, False, "semi")
    s.navpill()
    return s


def reglage_widget(th):
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("Widget Conso 4G")
    s.add('<clipPath id="f"><rect x="16" y="108" width="380" height="150" rx="20"/></clipPath>')
    s.rect(16, 108, 380, 150, 20, c.wall)
    s.add(f'<g clip-path="url(#f)"><circle cx="350" cy="130" r="80" fill="{c.wall2}"/></g>')
    s.rect(16, 108, 380, 150, 20, "none")
    # aperçu réduit
    s.add('<g transform="translate(36,141) scale(0.895)">')
    widget(s, 0, 0, "A", False)
    s.add('</g>')
    s.add(t(206, 278, "Aperçu", 12, c.muted, 400, "middle"))
    y = 300
    s.section(y, "Contenu")
    s.rect(16, y + 12, 380, 224, 16, c.card)
    s.add(t(32, y + 40, "Chiffres", 16, c.text, 500))
    s.segmented(32, y + 52, 348, ["Utilisé", "Restant", "%"], 0)
    s.sep(y + 108)
    s.row(y + 109, 56, "Deuxième nombre", value="Marge")
    s.sep(y + 165)
    s.row(y + 166, 56, "Temps écoulé", value="Repère")
    y = 546
    s.section(y, "Apparence")
    s.rect(16, y + 12, 380, 256, 16, c.card)
    s.add(t(32, y + 40, "Fond", 16, c.text, 500))
    s.segmented(32, y + 52, 348, ["Opaque", "Semi-transparent", "Transparent"], 0)
    s.add(t(32, y + 128, "Bouygues", 16, c.text, 500))
    s.swatches(32, y + 158, 1, perso=True)
    s.add(t(32, y + 206, "RED", 16, c.text, 500))
    s.swatches(32, y + 236, 4, perso=True)
    s.primary("Ajouter le widget", 832)
    s.navpill()
    return s


def accueil(th):
    s = Screen(th); c = s.c
    s.statusbar()
    icon2(s, "signal", 20, 58, c.text, 40, 1.2)
    s.wordmark(70, 88, "Conso ", "4G")
    s.rect(296, 56, 44, 44, 22, c.card); icon2(s, "refresh", 306, 66, c.text)
    s.rect(348, 56, 44, 44, 22, c.card); s.icon("gear", 358, 66, c.text)
    c1, c2 = couleurs_lignes(th, "A")
    y = 124
    for nom, compte, val, reste, marge, frac, col, neg in (
            ("Bouygues Telecom", "Connecté · ligne 06 12 34 56 78", "73,8 Go", "sur 150 Go", "+67 Go", 0.49, c1, False),
            ("RED by SFR", "Connecté · ligne 07 98 76 54 32", "118 Go", "sur 130 Go", "−4 Go", 0.91, c2, True)):
        s.rect(16, y, 380, 196, 16, c.card)
        s.add(t(32, y + 34, nom, 17, c.text, 500))
        s.add(t(32, y + 54, compte, 13, c.muted))
        s.add(t(32, y + 100, val, 30, c.text, 500))
        s.add(t(32 + len(val) * 17 + 8, y + 100, reste, 14, c.muted))
        s.rect(32, y + 116, 348, 14, 7, c.line)
        s.rect(32, y + 116, 348 * frac, 14, 7, col)
        s.rect(32 + 348 * 0.52 - 1, y + 111, 2, 24, 1, c.text)
        s.add(t(32, y + 158, "Marge prévue au renouvellement", 13, c.muted))
        s.add(t(380, y + 158, marge, 14, c.danger if neg else col, 500, "end"))
        s.add(t(32, y + 180, "Renouvellement le 2 janvier (J-16)", 13, c.muted))
        y += 212
    s.add(t(206, y + 8, "Mis à jour à 10:00", 12, c.muted, 400, "middle"))
    # encadré : pas encore de widget
    y += 32
    s.rect(16, y, 380, 112, 16, c.soft)
    s.add(t(32, y + 32, "Pas encore de widget sur ton écran d'accueil", 14, c.softText, 500))
    s.add(t(32, y + 52, "Ajoute-le pour voir ta conso d'un coup d'œil.", 13, c.softText))
    s.rect(32, y + 66, 150, 34, 17, c.accent)
    s.add(t(107, y + 88, "Ajouter le widget", 13, c.on, 500, "middle"))
    s.navpill()
    return s


def reglages(th):
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("Réglages")
    y = 116
    s.section(y, "Lignes")
    s.rect(16, y + 12, 380, 112, 16, c.card)
    s.row(y + 12, 56, "Bouygues Telecom", "Connecté", value="Gérer")
    s.sep(y + 68)
    s.row(y + 68, 56, "RED by SFR", "Connecté", value="Gérer")
    y = 256
    s.section(y, "Alertes")
    s.rect(16, y + 12, 380, 180, 16, c.card)
    for i, (ti, so) in enumerate((("80 % et 95 % du forfait", "Une notification au plus par mois"),
                                  ("Conso plus rapide que le mois", "5 points d'écart ou plus"),
                                  ("Reconnexion nécessaire", None))):
        yy = y + 12 + i * 60
        if i: s.sep(yy)
        s.add(t(32, yy + (26 if so else 35), ti, 16, c.text))
        if so: s.add(t(32, yy + 46, so, 13, c.muted))
        s.switch(328, yy + 14, i != 1)
    y = 462
    s.section(y, "Actualisation")
    s.rect(16, y + 12, 380, 56, 16, c.card)
    s.row(y + 12, 56, "Automatique", value="Toutes les heures")
    y = 548
    s.section(y, "Apparence")
    s.rect(16, y + 12, 380, 234, 16, c.card)
    s.add(t(32, y + 44, "Thème", 16, c.text, 500))
    s.segmented(32, y + 56, 348, ["Système", "Clair", "Sombre"], 0)
    s.add(t(32, y + 118, "« Système » suit le mode clair ou sombre du téléphone.", 12.5, c.muted))
    s.add(t(32, y + 150, "Couleur d'accent", 16, c.text, 500))
    s.swatches(32, y + 182, 0)
    s.add(t(32, y + 232, "Système · la couleur de ton fond d'écran", 12.5, c.muted))
    y = 814
    s.section(y, "L'appli")
    s.rect(16, y + 12, 380, 112, 16, c.card)
    s.row(y + 12, 56, "Diagnostic")
    s.navpill()
    return s


ECRANS = [("conso-01-widget-A", lambda th: ecran_widgets(th, "A")), ("conso-02-widget-B", lambda th: ecran_widgets(th, "B")),
          ("conso-03-reglage-widget", reglage_widget), ("conso-04-accueil", accueil), ("conso-05-reglages", reglages)]
for name, fn in ECRANS:
    svgs = []
    for th in THEMES:
        p = f"{OUT}/{name}-{th}.svg"; open(p, "w").write(fn(th).svg()); svgs.append(p)
    pl = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{2 * W + 48}" height="{H + 32}"><rect width="100%" height="100%" fill="#D9DEDD"/>'
          f'<image x="16" y="16" width="{W}" height="{H}" href="{svgs[0]}"/><image x="{W + 32}" y="16" width="{W}" height="{H}" href="{svgs[1]}"/></svg>')
    pp = f"{OUT}/{name}-planche.svg"; open(pp, "w").write(pl)
    subprocess.run(["rsvg-convert", "-o", f"{OUT}/{name}-planche.png", pp], check=True)
print("ok")

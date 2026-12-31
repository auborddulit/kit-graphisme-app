"""Maquettes 412x915 des écrans types du kit (piste « Tchou épuré »), en clair et en sombre.

À lancer depuis la racine du dépôt : python3 outils/maquettes.py
Besoin de rsvg-convert, et des polices Roboto et Outfit installées.
"""
import os, subprocess
from xml.sax.saxutils import escape

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "maquettes-brutes")
os.makedirs(OUT, exist_ok=True)
W, H = 412, 915
SANS = "Roboto, sans-serif"

THEMES = {
    "clair": dict(bg="#FFFFFF", card="#F3F3F3", text="#14181A", muted="#566064", faded="#8A9397", line="#DFE3E1",
                  accent="#027493", on="#FFFFFF", soft="#DDF1F9", softText="#00566E", seg="#FFFFFF",
                  wall="#C9D3D1", wall2="#AEBBB8", danger="#B3261E"),
    "sombre": dict(bg="#000000", card="#161616", text="#ECEFEE", muted="#A3ADB0", faded="#6F7A7E", line="#2A3134",
                   accent="#77D2F5", on="#001924", soft="#11303B", softText="#A9E5FE", seg="#000000",
                   wall="#1E2A2C", wall2="#2B3B3D", danger="#F2B8B5"),
}
ACCENTS = {"clair": ["#9C144A", "#B25200", "#806704", "#09633D", "#027493", "#4A38C8"],
           "sombre": ["#F58CA6", "#FFA571", "#F8D14F", "#75D5A0", "#77D2F5", "#9BA1FB"]}
# Fond doux et texte doux de chaque accent : mêmes valeurs que kit_couleurs.xml.
DOUX = {
    "clair": {"grenat": ("#FFE6EA", "#8F2448"),
              "abricot": ("#FEE8DB", "#813900"),
              "genet": ("#F3EDDA", "#604C01"),
              "sapin": ("#E2F1E8", "#185A3A"),
              "torrent": ("#DDF1F9", "#00566E"),
              "gentiane": ("#E9EBFF", "#463CB1")},
    "sombre": {"grenat": ("#402028", "#FBAFBF"),
               "abricot": ("#3F2313", "#FFC6A7"),
               "genet": ("#342A09", "#FFE79C"),
               "sapin": ("#123322", "#A5E6BF"),
               "torrent": ("#11303B", "#A9E5FE"),
               "gentiane": ("#262844", "#B5BBFB")},
}


def t(x, y, s, size=15, color=None, weight=400, anchor="start", family=SANS, italic=False):
    st = ' font-style="italic"' if italic else ""
    return (f'<text x="{x}" y="{y}" font-family="{family}" font-size="{size}" font-weight="{weight}" '
            f'fill="{color}" text-anchor="{anchor}"{st}>{escape(s)}</text>')


class Screen:
    def __init__(self, th):
        self.c = THEMES[th]; self.th = th; self.parts = []

    def add(self, s): self.parts.append(s)

    def rect(self, x, y, w, h, r=0, fill=None, stroke=None, sw=1):
        st = f' stroke="{stroke}" stroke-width="{sw}"' if stroke else ""
        self.add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{r}" fill="{fill or "none"}"{st}/>')

    def statusbar(self):
        c = self.c
        self.add(t(24, 30, "10:00", 14, c.text, 500))
        # réseau, batterie
        self.add(f'<path d="M340 28 l10 -10 v10 z" fill="{c.text}"/>')
        self.rect(358, 19, 20, 10, 2, None, c.text, 1.5); self.rect(360, 21, 13, 6, 1, c.text)
        self.rect(379, 22, 2, 4, 0, c.text)

    def navpill(self):
        self.rect(W / 2 - 54, H - 14, 108, 4, 2, self.c.text)

    # --- icônes au trait (24 px) ---
    def icon(self, name, x, y, color, size=24, sw=1.8):
        s = size / 24
        g = f'<g transform="translate({x},{y}) scale({s})" fill="none" stroke="{color}" stroke-width="{sw / s if s else sw}" stroke-linecap="round" stroke-linejoin="round">'
        p = {
            "gear": '<circle cx="12" cy="12" r="3.2"/><path d="M12 2.8v2.4M12 18.8v2.4M2.8 12h2.4M18.8 12h2.4M5.5 5.5l1.7 1.7M16.8 16.8l1.7 1.7M5.5 18.5l1.7-1.7M16.8 7.2l1.7-1.7"/><circle cx="12" cy="12" r="6.6"/>',
            "back": '<path d="M19 12H5M11 6l-6 6 6 6"/>',
            "chev": '<path d="M9 6l6 6-6 6"/>',
            "plus": '<path d="M12 5v14M5 12h14"/>',
            "home": '<path d="M4 11l8-7 8 7v9H4z"/><path d="M10 20v-6h4v6"/>',
            "tag": '<path d="M3 12V4h8l10 10-8 8z"/><circle cx="7.5" cy="8.5" r="1.3"/>',
            "book": '<path d="M5 4h11a3 3 0 0 1 3 3v13H8a3 3 0 0 1-3-3z"/><path d="M5 17a3 3 0 0 1 3-3h11"/>',
            "cart": '<path d="M3 4h2l2.5 11h10L20 7H7"/><circle cx="9" cy="19" r="1.3"/><circle cx="17" cy="19" r="1.3"/>',
            "search": '<circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/>',
            "clock": '<circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/>',
            "heart": '<path d="M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z"/>',
            "check": '<path d="M5 12.5l4.5 4.5L19 7.5"/>',
            "palette": '<path d="M12 3a9 9 0 1 0 0 18c1.2 0 1.8-.9 1.4-2-.5-1.2.3-2.4 1.6-2.4H18a3 3 0 0 0 3-3A9 9 0 0 0 12 3z"/><circle cx="7.5" cy="11" r="1"/><circle cx="10" cy="7" r="1"/><circle cx="14.5" cy="7" r="1"/>',
            "pen": '<path d="M4 20h4L19 9l-4-4L4 16z"/>',
            "trash": '<path d="M4 7h16M9 7V4.5h6V7M6.5 7l1 12.5h9L17.5 7M10 11v5M14 11v5"/>',
            "share": '<path d="M12 15V4M8 8l4-4 4 4M5 13v6.5h14V13"/>',
            "star": '<path d="M12 4l2.4 5 5.4.7-4 3.8 1 5.5-4.8-2.7-4.8 2.7 1-5.5-4-3.8 5.4-.7z"/>',
            "down": '<path d="M6 9l6 6 6-6"/>',
            "up": '<path d="M6 15l6-6 6 6"/>',
            "sandwich": '<path d="M3.5 9.5C3.5 6 7 4 12 4s8.5 2 8.5 5.5v1H3.5z"/><path d="M3 13.5c2 1.3 3.5-1 5.5 0s3.5-1 5.5 0 3.5-1 5.5 0"/><path d="M3.5 17h17v1.5a1.5 1.5 0 0 1-1.5 1.5H5a1.5 1.5 0 0 1-1.5-1.5z"/>',
        }[name]
        self.add(g + p + "</g>")

    def wordmark(self, x, y, light, bold, size=25):
        c = self.c
        self.add(f'<text x="{x}" y="{y}" font-family="Outfit" font-size="{size}" letter-spacing="-0.2" xml:space="preserve">'
                 f'<tspan font-weight="300" fill="{c.muted}">{escape(light)}</tspan>'
                 f'<tspan font-weight="700" fill="{c.accent}">{escape(bold)}</tspan></text>')

    def home_header(self, light, bold, icon):
        c = self.c
        self.icon(icon, 20, 58, c.text, 40, 1.2)
        self.wordmark(70, 88, light, bold)
        self.rect(348, 56, 44, 44, 22, c.card)
        self.icon("gear", 358, 66, c.text)

    def sub_header(self, title):
        c = self.c
        self.icon("back", 20, 64, c.text)
        self.add(t(60, 83, title, 21, c.text, 500))

    def section(self, y, label):
        self.add(t(26, y, label, 13, self.c.muted, 500))

    def segmented(self, x, y, w, options, sel, h=40):
        c = self.c
        self.rect(x, y, w, h, 12, c.seg, c.line)
        n = len(options); sw = (w - 8) / n
        for i, o in enumerate(options):
            ox = x + 4 + i * sw
            if i == sel:
                self.rect(ox, y + 4, sw - 2, h - 8, 9, c.accent)
            self.add(t(ox + sw / 2 - 1, y + h / 2 + 5, o, 14 if len(o) < 12 else 13, c.on if i == sel else c.muted, 500 if i == sel else 400, "middle"))

    def switch(self, x, y, on=True):
        c = self.c
        if on:
            self.rect(x, y, 52, 32, 16, c.accent); self.add(f'<circle cx="{x + 36}" cy="{y + 16}" r="12" fill="{c.on}"/>')
        else:
            self.rect(x, y, 52, 32, 16, c.bg, c.faded, 2); self.add(f'<circle cx="{x + 16}" cy="{y + 16}" r="8" fill="{c.faded}"/>')

    def swatches(self, x, y, sel=0, perso=False):
        c = self.c
        # Système
        cx = x + 18
        self.add(f'<circle cx="{cx}" cy="{y}" r="16" fill="none" stroke="{c.faded}" stroke-width="1.5"/>')
        self.icon("palette", cx - 9, y - 9, c.muted, 18, 1.6)
        if sel == 0:
            self.add(f'<circle cx="{cx}" cy="{y}" r="21" fill="none" stroke="{c.text}" stroke-width="2"/>')
        for i, col in enumerate(ACCENTS[self.th]):
            cx = x + 18 + (i + 1) * (42 if perso else 46)
            self.add(f'<circle cx="{cx}" cy="{y}" r="16" fill="{col}"/>')
            if sel == i + 1:
                self.add(f'<circle cx="{cx}" cy="{y}" r="21" fill="none" stroke="{c.text}" stroke-width="2"/>')
        if perso:
            cx = x + 18 + 7 * 42
            self.add(f'<circle cx="{cx}" cy="{y}" r="16" fill="none" stroke="{c.faded}" stroke-width="1.5" stroke-dasharray="3 3"/>')
            self.icon("pen", cx - 8, y - 8, c.muted, 16, 1.6)

    def row(self, y, h, title, sub=None, value=None, chevron=True, x=16, w=380, color=None):
        c = self.c
        ty = y + (h / 2 + 5 if not sub else h / 2 - 4)
        self.add(t(x + 16, ty, title, 16, color or c.text, 400))
        if sub:
            self.add(t(x + 16, ty + 20, sub, 13, c.muted))
        if value:
            self.add(t(x + w - (44 if chevron else 16), y + h / 2 + 5, value, 14, c.muted, 400, "end"))
        if chevron:
            self.icon("chev", x + w - 36, y + h / 2 - 12, c.faded)

    def sep(self, y, x=32, w=348):
        self.rect(x, y, w, 1, 0, self.c.line)

    def fab(self, label, x2, y):
        c = self.c
        w = 34 + len(label) * 9 + 22
        self.rect(x2 - w, y, w, 56, 18, c.accent)
        self.icon("plus", x2 - w + 18, y + 16, c.on)
        self.add(t(x2 - w + 48, y + 33, label, 15, c.on, 500))

    def primary(self, label, y):
        c = self.c
        self.rect(16, y, 380, 56, 16, c.accent)
        self.add(t(206, y + 33, label, 16, c.on, 500, "middle"))

    def pill(self, x, y, label):
        c = self.c
        w = len(label) * 7 + 20
        self.rect(x, y, w, 24, 12, c.soft)
        self.add(t(x + w / 2, y + 16.5, label, 12, c.softText, 500, "middle"))
        return w

    def svg(self):
        return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">'
                f'<rect width="{W}" height="{H}" fill="{self.c.bg}"/>' + "".join(self.parts) + "</svg>")


class C(dict):
    __getattr__ = dict.__getitem__


for k in THEMES: THEMES[k] = C(THEMES[k])


def accueil(th):
    s = Screen(th); c = s.c
    s.statusbar(); s.home_header("Sudo ", "Sandwich", "sandwich")
    # recherche
    s.rect(16, 120, 380, 48, 24, c.card); s.icon("search", 32, 132, c.muted)
    s.add(t(66, 149, "Chercher une recette", 15, c.muted))
    s.section(202, "Favoris")
    recettes = [("Tarte aux poireaux", "45 min", "Plat"), ("Soupe de potiron", "30 min", "Entrée"),
                ("Gratin dauphinois", "1 h 15", "Plat")]
    y = 216
    for n, d, cat in recettes:
        s.rect(16, y, 380, 88, 16, c.card)
        s.rect(30, y + 14, 60, 60, 12, c.soft); s.icon("sandwich", 46, y + 30, c.softText, 28, 1.4)
        s.add(t(106, y + 38, n, 16, c.text, 500))
        s.icon("clock", 106, y + 50, c.muted, 16, 1.6)
        s.add(t(128, y + 63, d, 13, c.muted))
        s.pill(186 + len(d) * 2, y + 47, cat)
        s.icon("heart", 352, y + 32, c.accent)
        y += 100
    s.section(y + 22, "Vus récemment")
    s.rect(16, y + 36, 380, 88, 16, c.card)
    s.rect(30, y + 50, 60, 60, 12, c.soft); s.icon("sandwich", 46, y + 66, c.softText, 28, 1.4)
    s.add(t(106, y + 74, "Croque-monsieur", 16, c.text, 500))
    s.icon("clock", 106, y + 86, c.muted, 16, 1.6); s.add(t(128, y + 99, "20 min", 13, c.muted))
    # bouton flottant
    s.fab("Recette", 396, 724)
    # barre d'onglets
    s.rect(0, 800, W, 115, 0, c.bg); s.rect(0, 800, W, 1, 0, c.line)
    tabs = [("home", "Accueil"), ("tag", "Mots-clés"), ("book", "Recettes"), ("cart", "Courses")]
    for i, (ic, lab) in enumerate(tabs):
        cx = 51.5 + i * 103
        if i == 0:
            s.rect(cx - 32, 812, 64, 32, 16, c.soft)
        s.icon(ic, cx - 12, 816, c.softText if i == 0 else c.muted)
        s.add(t(cx, 864, lab, 12, c.text if i == 0 else c.muted, 500 if i == 0 else 400, "middle"))
    s.navpill()
    return s


def compte(s, y, serveur, utilisateur):
    """Section « Compte » des réglages : le serveur et le nom d'utilisateur, puis « Se déconnecter »."""
    c = s.c
    s.section(y, "Compte")
    s.rect(16, y + 12, 380, 125, 16, c.card)
    s.row(y + 12, 68, "Serveur Nextcloud", f"{serveur} · connecté en tant que {utilisateur}", chevron=False)
    s.sep(y + 80)
    s.row(y + 81, 56, "Se déconnecter")


def apparence(s, y):
    c = s.c
    s.section(y, "Apparence")
    s.rect(16, y + 12, 380, 234, 16, c.card)
    s.add(t(32, y + 44, "Thème", 16, c.text, 500))
    s.segmented(32, y + 56, 348, ["Système", "Clair", "Sombre"], 0)
    s.add(t(32, y + 118, "« Système » suit le mode clair ou sombre du téléphone.", 12.5, c.muted))
    s.add(t(32, y + 150, "Couleur d'accent", 16, c.text, 500))
    s.swatches(32, y + 182, 0)
    s.add(t(32, y + 232, "Système · la couleur de ton fond d'écran", 12.5, c.muted))


def langue(s, y):
    c = s.c
    s.section(y, "Langue")
    s.rect(16, y + 12, 380, 64, 16, c.card)
    s.segmented(32, y + 24, 348, ["Système", "Français", "English"], 0)


def l_appli(s, y):
    s.section(y, "L'appli")
    s.rect(16, y + 12, 380, 56, 16, s.c.card)
    s.row(y + 12, 56, "À propos")


def reglages(th):
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("Réglages")
    compte(s, 128, "cuisine.exemple.fr", "camille")
    y = 297
    s.section(y, "Recettes")
    s.rect(16, y + 12, 380, 84, 16, c.card)
    s.add(t(32, y + 44, "Garder l'écran allumé", 16, c.text))
    s.add(t(32, y + 64, "Sur la fiche d'une recette,", 13, c.muted))
    s.add(t(32, y + 81, "pendant que tu cuisines.", 13, c.muted))
    s.switch(328, y + 38, True)
    apparence(s, 413); langue(s, 679); l_appli(s, 775)
    s.add(t(206, 872, "Sudo Sandwich 0.4.2 · MIT", 12, c.muted, 400, "middle"))
    s.navpill()
    return s


def apropos(th):
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("À propos")
    s.icon("sandwich", 174, 116, c.text, 64, 1.2)
    s.add(f'<text x="206" y="222" font-family="Outfit" font-size="28" text-anchor="middle" xml:space="preserve">'
          f'<tspan font-weight="300" fill="{c.muted}">Sudo </tspan><tspan font-weight="700" fill="{c.accent}">Sandwich</tspan></text>')
    s.add(t(206, 248, "Sudo, fais-moi un sandwich.", 15, c.muted, 400, "middle", italic=True))
    y = 276
    s.rect(16, y, 380, 112, 16, c.card)
    s.row(y, 56, "Version", value="0.4.2", chevron=False)
    s.sep(y + 56)
    s.row(y + 56, 56, "Quoi de neuf")
    y = 414
    s.section(y, "Ce que l'appli envoie sur Internet")
    s.rect(16, y + 12, 380, 152, 16, c.card)
    s.add(t(32, y + 42, "Ton serveur Nextcloud", 16, c.text))
    s.add(t(32, y + 62, "cuisine.exemple.fr · pour lire et enregistrer", 13, c.muted))
    s.add(t(32, y + 79, "tes recettes et ta liste de courses.", 13, c.muted))
    s.sep(y + 94)
    s.add(t(32, y + 120, "Un site de recettes", 16, c.text))
    s.add(t(32, y + 140, "Seulement quand tu importes une recette d'un lien.", 13, c.muted))
    y = 604
    s.rect(16, y, 380, 224, 16, c.card)
    s.row(y, 56, "Licence", value="MIT")
    s.sep(y + 56)
    s.row(y + 56, 56, "Code source", value="GitHub")
    s.sep(y + 112)
    s.row(y + 112, 56, "Auteur", value="auborddulit", chevron=False)
    s.sep(y + 168)
    s.row(y + 168, 56, "Bibliothèques", value="23")
    s.add(t(206, 862, "D'après Nextcloud Cookbook, de Lukas Neugebauer", 12, c.muted, 400, "middle"))
    s.navpill()
    return s


def widget(th):
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("Widget de cuve")
    # aperçu sur faux fond d'écran
    s.add('<clipPath id="fond"><rect x="16" y="116" width="380" height="196" rx="20"/></clipPath>')
    s.rect(16, 116, 380, 196, 20, c.wall)
    s.add(f'<g clip-path="url(#fond)"><circle cx="330" cy="150" r="70" fill="{c.wall2}"/><circle cx="60" cy="300" r="60" fill="{c.wall2}"/></g>')
    s.rect(56, 150, 300, 128, 22, c.card)
    s.add(t(76, 180, "Cuve 2 · Fermentation", 14, c.muted, 500))
    s.add(t(76, 228, "19,4 °C", 40, c.text, 500))
    s.add(t(76, 256, "Consigne 20 °C · il y a 3 min", 13, c.muted))
    s.rect(318, 168, 20, 92, 10, c.soft); s.rect(318, 204, 20, 56, 10, c.accent)
    s.add(t(206, 334, "Aperçu", 12, c.muted, 400, "middle"))
    y = 378
    s.section(y, "Contenu")
    s.rect(16, y + 12, 380, 120, 16, c.card)
    s.row(y + 12, 56, "Cuve affichée", value="Cuve 2")
    s.sep(y + 68)
    s.add(t(32, y + 108, "Afficher la consigne", 16, c.text))
    s.switch(328, y + 86, True)
    y = 534
    s.section(y, "Apparence")
    s.rect(16, y + 12, 380, 196, 16, c.card)
    s.add(t(32, y + 44, "Fond", 16, c.text, 500))
    s.segmented(32, y + 56, 348, ["Opaque", "Semi-transparent", "Transparent"], 0)
    s.add(t(32, y + 134, "Couleurs", 16, c.text, 500))
    s.swatches(32, y + 168, 0, perso=True)
    s.primary("Ajouter le widget", 760)
    s.navpill()
    return s


# Notes fictives : titre, deux lignes de texte, catégorie, accent de la catégorie (ou aucun).
NOTES = [
    ("Liste de courses", ["Poireaux, crème, comté,", "pâte brisée, œufs"], "Maison", "torrent"),
    ("Réunion du lundi", ["Budget 2027, planning", "des congés d'été"], "Travail", "gentiane"),
    ("Livres à lire", ["La Horde du Contrevent,", "Les Furtifs"], "Lecture", "grenat"),
    ("Recette du pain", ["500 g de farine, 350 g", "d'eau, 10 g de sel"], "Cuisine", "abricot"),
    ("Idées cadeaux", ["Un puzzle pour Mamie,", "un cerf-volant pour Léo"], "Famille", "genet"),
    ("Potager de mars", ["Semer les radis, tailler", "les framboisiers"], "Jardin", "sapin"),
    ("À ne pas oublier", ["Rappeler le garagiste", "avant vendredi"], None, None),
    ("Brouillon", ["Une phrase entendue", "ce matin à la radio…"], None, None),
]


def entete_notes(s):
    c = s.c
    s.statusbar(); s.home_header("Indiana ", "Notes", "pen")
    s.rect(16, 120, 380, 48, 24, c.card); s.icon("search", 32, 132, c.muted)
    s.add(t(66, 149, "Chercher une note", 15, c.muted))


def tuiles(th):
    """Cartes teintées : chaque tuile prend le fond doux de l'accent de sa catégorie."""
    s = Screen(th); c = s.c
    entete_notes(s)
    for i, (titre, lignes_, cat, acc) in enumerate(NOTES):
        x = 16 + (i % 2) * 196; y = 184 + (i // 2) * 152
        doux, texte = DOUX[th][acc] if acc else (c.card, None)
        s.rect(x, y, 184, 140, 16, doux)
        s.add(t(x + 14, y + 32, titre, 16, c.text, 500))
        for j, l in enumerate(lignes_):
            s.add(t(x + 14, y + 56 + j * 18, l, 13, c.muted))
        if cat:
            s.add(t(x + 14, y + 120, cat, 12.5, texte, 500))
    s.fab("Note", 396, 812); s.navpill()
    return s


def lignes(th):
    """Pastille dans l'accent d'une catégorie, sur des cartes grises."""
    s = Screen(th); c = s.c
    entete_notes(s)
    y = 184
    for titre, lignes_, cat, acc in NOTES[:7]:
        s.rect(16, y, 380, 76, 16, c.card)
        s.add(t(32, y + 32, titre, 16, c.text, 500))
        s.add(t(32, y + 54, " ".join(lignes_), 13, c.muted))
        if cat:
            doux, texte = DOUX[th][acc]
            w = len(cat) * 7 + 20
            s.rect(380 - w, y + 14, w, 24, 12, doux)
            s.add(t(380 - w / 2, y + 30.5, cat, 12, texte, 500, "middle"))
        y += 84
    s.fab("Note", 396, 812); s.navpill()
    return s


def haut_connexion(s):
    c = s.c
    s.statusbar()
    s.icon("pen", 174, 104, c.text, 64, 1.2)
    s.add(f'<text x="206" y="214" font-family="Outfit" font-size="28" text-anchor="middle" xml:space="preserve">'
          f'<tspan font-weight="300" fill="{c.muted}">Indiana </tspan><tspan font-weight="700" fill="{c.accent}">Notes</tspan></text>')
    s.add(t(206, 240, "Sa place est dans un carnet !", 15, c.muted, 400, "middle", italic=True))


def centre(s, y, lignes_, size=16, color=None, pas=22, weight=400):
    for i, l in enumerate(lignes_):
        s.add(t(206, y + i * pas, l, size, color or s.c.text, weight, "middle"))


def connexion_adresse(th, erreur=False):
    """Première ouverture : l'adresse du serveur. Avec `erreur`, le message en rouge sous le champ."""
    s = Screen(th); c = s.c
    haut_connexion(s)
    centre(s, 300, ["Indiana Notes range tes notes sur ton", "serveur Nextcloud. Indique son adresse", "pour commencer."])
    s.add(t(26, 394, "Adresse du serveur", 13, c.muted, 500))
    y = 478
    if erreur:
        s.rect(16, 406, 380, 56, 16, c.card, c.danger, 1.5)
        s.add(t(32, 440, "https://cloud.exemple.og", 16, c.text))
        s.add(t(26, 486, "Aucun serveur trouvé à cette adresse.", 13, c.danger, 500))
        s.add(t(26, 504, "Vérifie l'adresse et ton réseau.", 13, c.danger, 500))
        y = 524
    else:
        s.rect(16, 406, 380, 56, 16, c.card)
        s.add(t(32, 440, "https://cloud.exemple.org", 16, c.faded))
    s.primary("Se connecter", y)
    centre(s, y + 84, ["La page de connexion de ton serveur s'ouvrira dans", "le navigateur. Ton mot de passe n'est pas gardé par l'app."], 13, c.muted, 18)
    s.navpill()
    return s


def connexion_erreur(th):
    return connexion_adresse(th, erreur=True)


def connexion_attente(th):
    """Pendant que la page du serveur est ouverte dans le navigateur."""
    s = Screen(th); c = s.c
    haut_connexion(s)
    s.add(f'<circle cx="206" cy="318" r="18" fill="none" stroke="{c.line}" stroke-width="4"/>')
    s.add(f'<path d="M206 300 a18 18 0 0 1 18 18" fill="none" stroke="{c.accent}" stroke-width="4" stroke-linecap="round"/>')
    centre(s, 378, ["Termine la connexion sur la page de ton", "serveur, dans le navigateur, puis reviens ici."])
    centre(s, 432, ["cloud.exemple.org"], 13, c.muted)
    s.rect(16, 466, 380, 52, 16, None, c.line, 1)
    s.add(t(206, 497, "Rouvrir la page", 15, c.text, 500, "middle"))
    s.add(t(206, 558, "Annuler", 15, c.accent, 500, "middle"))
    s.navpill()
    return s


def reconnexion(th):
    """Le serveur refuse le mot de passe d'application : une carte en haut de l'accueil, rien n'est effacé."""
    s = Screen(th); c = s.c
    entete_notes(s)
    s.rect(16, 184, 380, 128, 16, c.card)
    s.add(t(32, 216, "Ton serveur refuse la connexion", 16, c.text, 500))
    s.add(t(32, 238, "Tes notes restent modifiables · synchronisé il y a 2 h", 13, c.muted))
    s.rect(32, 254, 150, 40, 20, c.seg)
    s.add(t(107, 279, "Se reconnecter", 14, c.accent, 500, "middle"))
    for i, (titre, lignes_, cat, acc) in enumerate(NOTES[:4]):
        x = 16 + (i % 2) * 196; y = 328 + (i // 2) * 152
        doux, texte = DOUX[th][acc]
        s.rect(x, y, 184, 140, 16, doux)
        s.add(t(x + 14, y + 32, titre, 16, c.text, 500))
        for j, l in enumerate(lignes_):
            s.add(t(x + 14, y + 56 + j * 18, l, 13, c.muted))
        s.add(t(x + 14, y + 120, cat, 12.5, texte, 500))
    s.fab("Écrire", 396, 812); s.navpill()
    return s


def reglages_compte(th):
    """La section « Compte », en tête des réglages d'une app connectée à un Nextcloud."""
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("Réglages")
    compte(s, 128, "cloud.exemple.org", "camille")
    apparence(s, 297); langue(s, 575); l_appli(s, 683)
    s.add(t(206, 790, "Indiana Notes 1.0.0 · GPL-3.0", 12, c.muted, 400, "middle"))
    s.navpill()
    return s


def deconnexion(th):
    """La boîte « Se déconnecter ? » : ce qui est effacé, ce qui reste, et ce qui serait perdu."""
    s = reglages_compte(th); c = s.c
    s.add(f'<rect width="{W}" height="{H}" fill="#000000" opacity="{0.45 if th == "clair" else 0.6}"/>')
    s.rect(32, 316, 348, 248, 28, c.card)
    s.add(t(56, 362, "Se déconnecter ?", 21, c.text, 500))
    s.add(t(56, 396, "Tes notes seront effacées de ce téléphone.", 14.5, c.muted))
    s.add(t(56, 417, "Elles restent sur ton serveur Nextcloud.", 14.5, c.muted))
    s.add(t(56, 449, "Attention : 3 changements n'ont pas", 14.5, c.danger, 500))
    s.add(t(56, 470, "encore été envoyés et seront perdus.", 14.5, c.danger, 500))
    s.add(t(232, 530, "Annuler", 15, c.accent, 500, "end"))
    s.add(t(356, 530, "Se déconnecter", 15, c.danger, 500, "end"))
    return s


def blason(s, y, leger, gras, signature, icone="pen"):
    c = s.c
    s.icon(icone, 174, y, c.text, 64, 1.2)
    s.add(f'<text x="206" y="{y + 100}" font-family="Outfit" font-size="28" text-anchor="middle" xml:space="preserve">'
          f'<tspan font-weight="300" fill="{c.muted}">{escape(leger)}</tspan><tspan font-weight="700" fill="{c.accent}">{escape(gras)}</tspan></text>')
    s.add(t(206, y + 126, signature, 15, c.muted, 400, "middle", italic=True))


def a_propos_commun(th):
    """À propos, fourni par le kit : l'app ne donne que ses textes."""
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("À propos")
    blason(s, 108, "Indiana ", "Notes", "Sa place est dans un carnet !")
    s.rect(16, 264, 380, 113, 16, c.card)
    s.row(264, 56, "Version", value="0.1.14", chevron=False); s.sep(320); s.row(321, 56, "Quoi de neuf")
    s.section(406, "Ce que l'appli envoie sur Internet")
    s.rect(16, 418, 380, 76, 16, c.card)
    s.row(418, 76, "Ton serveur Nextcloud", "cloud.exemple.org · pour lire et ranger tes notes.", chevron=False)
    s.add(t(26, 514, "Rien d'autre ne sort de ton téléphone.", 12.5, c.muted))
    s.rect(16, 534, 380, 227, 16, c.card)
    for i, (n, v, ch) in enumerate([("Licence", "GPL-3.0", True), ("Code source", "GitHub", True), ("Auteur", "auborddulit", False), ("Bibliothèques", "8", False)]):
        if i: s.sep(534 + i * 57 - 1)
        s.row(534 + i * 57, 56, n, value=v if n != "Bibliothèques" else None, chevron=ch)
    s.add(t(352, 738, "8", 14, c.muted, 400, "end")); s.icon("down", 360, 721, c.faded)
    s.section(792, "Merci à")
    s.rect(16, 804, 380, 60, 16, c.card)
    s.row(804, 60, "Nextcloud Notes", "L'app d'origine, GPL-3.0")
    s.navpill()
    return s


def a_propos_variante(th):
    """Les parties facultatives : l'encadré, et les bibliothèques dépliées."""
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("À propos")
    blason(s, 108, "Mairie ", "Poppins", "Ta commune, sans prise de tête.", "home")
    s.rect(16, 260, 380, 88, 16, c.soft)
    s.add(t(32, 290, "Une appli non officielle", 16, c.softText, 500))
    s.add(t(32, 312, "Elle n'est faite ni par ta mairie ni par l'État. En cas", 13, c.softText))
    s.add(t(32, 330, "de danger, suis les consignes officielles.", 13, c.softText))
    s.rect(16, 364, 380, 488, 16, c.card)
    y = 364
    for n, v in (("Licence", "AGPL-3.0"), ("Code source", "GitHub")):
        s.row(y, 56, n, value=v); s.sep(y + 56); y += 57
    s.row(y, 56, "Auteur", value="auborddulit", chevron=False); s.sep(y + 56); y += 57
    s.row(y, 56, "Bibliothèques", chevron=False); s.add(t(352, y + 33, "5", 14, c.muted, 400, "end")); s.icon("up", 360, y + 16, c.faded); y += 57
    for n, l in (("Jetpack Compose, AndroidX", "Apache 2.0"), ("Kotlin, coroutines", "Apache 2.0"), ("jsoup", "MIT"), ("Kit graphisme", "MIT"), ("Outfit (police)", "SIL OFL 1.1")):
        s.add(t(32, y + 22, n, 14.5, c.text)); s.add(t(32, y + 40, l, 12.5, c.muted)); y += 50
    s.navpill()
    return s


def quoi_de_neuf(th):
    """Quoi de neuf : le journal CHANGELOG.md, dans la langue de l'app."""
    s = Screen(th); c = s.c
    s.statusbar(); s.sub_header("Quoi de neuf")
    y = 128
    for titre, lignes_ in (("0.3 · janvier 2027", [["Les notes s'ouvrent plus vite."], ["Un appui long sur une note ouvre", "ses actions."]]),
                           ("0.2 · décembre 2026", [["Nouvelle connexion à ton serveur, avec", "des messages plus précis."], ["Tu peux revenir à tes notes si la", "reconnexion échoue."], ["Nouvelle icône, sur fond sable."]]),
                           ("0.1 · décembre 2026", [["Première version : tes notes rangées", "sur ton serveur Nextcloud."], ["Un éditeur de texte riche, sans", "symboles."], ["Tout marche hors ligne."]])):
        h = 24 + sum(len(l) * 21 + 10 for l in lignes_) - 2
        s.section(y, titre); s.rect(16, y + 12, 380, h, 16, c.card)
        yy = y + 12 + 31
        for l in lignes_:
            s.add(t(32, yy, "•", 15, c.muted))
            for m in l: s.add(t(48, yy, m, 15, c.text)); yy += 21
            yy += 10
        y += h + 40
    s.navpill()
    return s


# Les accents pleins (kit-base), pour les points et la pastille choisie d'une catégorie.
PLEIN = {
    "clair": {"grenat": "#9C144A", "abricot": "#B25200", "genet": "#806704", "sapin": "#09633D", "torrent": "#027493", "gentiane": "#4A38C8"},
    "sombre": {"grenat": "#F58CA6", "abricot": "#FFA571", "genet": "#F8D14F", "sapin": "#75D5A0", "torrent": "#77D2F5", "gentiane": "#9BA1FB"},
}
FILTRES = (("Toutes", None, 76), ("Favoris", None, 81), ("Maison", "torrent", 98), ("Travail", "gentiane", 96), ("Lecture", "grenat", 98),
           ("Cuisine", "abricot", 100), ("Famille", "genet", 98), ("Jardin", "sapin", 93))


def filtres(s, y=184, choisi="Toutes", liste=FILTRES):
    """La rangée de filtres, qui défile de côté. La pastille choisie prend la couleur de sa catégorie, sinon l'accent de l'app."""
    c = s.c; x = 16
    for n, acc, l in liste:
        plein = PLEIN[s.th][acc] if acc else c.accent
        s.rect(x, y, l, 40, 20, plein if n == choisi else c.card)
        if acc and n != choisi: s.add(f'<circle cx="{x + 21}" cy="{y + 20}" r="5" fill="{plein}"/>')
        tx = x + l / 2 if n == choisi else x + (34 if acc else 16)
        s.add(t(tx, y + 25, n, 14, c.on if n == choisi else c.text, 500, "middle" if n == choisi else "start")); x += l + 8


def filtre_categorie(th):
    """Une catégorie choisie : la pastille prend sa couleur."""
    s = Screen(th)
    entete_notes(s)
    s.section(200, "« Toutes » : l'accent de l'app"); filtres(s, 214)
    s.section(290, "Une catégorie : sa couleur")
    for i, n in enumerate(("Maison", "Travail", "Lecture", "Cuisine", "Famille", "Jardin")):
        k = next(j for j, f in enumerate(FILTRES) if f[0] == n)
        filtres(s, 304 + i * 56, n, FILTRES[:2] + FILTRES[k:] + FILTRES[2:k])
    s.section(664, "Une catégorie sans couleur : l'accent de l'app")
    filtres(s, 678, "Divers", FILTRES[:2] + (("Divers", None, 76),) + FILTRES[2:])
    s.navpill()
    return s


def liste_notes(s, notes):
    filtres(s)
    for i, (titre, lignes_, cat, acc) in enumerate(notes):
        x = 16 + (i % 2) * 196; y = 240 + (i // 2) * 152
        doux, texte = DOUX[s.th][acc] if acc else (s.c.card, None)
        s.rect(x, y, 184, 140, 16, doux); s.add(t(x + 14, y + 32, titre, 16, s.c.text, 500))
        for j, l in enumerate(lignes_): s.add(t(x + 14, y + 56 + j * 18, l, 13, s.c.muted))
        if cat: s.add(t(x + 14, y + 120, cat, 12.5, texte, 500))


def bandeau(th):
    """Le bandeau du bas : couleurs inversées, action dans l'accent de l'autre thème."""
    s = Screen(th); c = s.c
    entete_notes(s); liste_notes(s, NOTES[1:7])
    fond, texte, action = ("#1E1E1E", "#FFFFFF", THEMES["sombre"]["accent"]) if th == "clair" else ("#F3F3F3", "#14181A", THEMES["clair"]["accent"])
    s.fab("Écrire", 396, 748)
    s.rect(16, 820, 380, 56, 14, fond)
    s.add(t(32, 853, "Note supprimée", 15, texte)); s.add(t(380, 853, "Annuler", 15, action, 500, "end"))
    s.navpill()
    return s


def panneau(th):
    """Le panneau qui monte du bas : les actions d'un élément, « Supprimer » en dernier et en rouge."""
    s = Screen(th); c = s.c
    entete_notes(s); liste_notes(s, NOTES[:8])
    s.add(f'<rect width="{W}" height="{H}" fill="#000000" opacity="{0.45 if th == "clair" else 0.6}"/>')
    haut = 490; s.rect(0, haut, W, H - haut + 30, 24, c.bg if th == "clair" else c.card)
    s.rect(190, haut + 12, 32, 4, 2, c.faded)
    s.add(t(24, haut + 50, "Liste de courses", 18, c.text, 500)); s.add(t(24, haut + 72, "Maison · modifiée hier", 13, c.muted))
    for i, (ic, n) in enumerate((("pen", "Modifier"), ("star", "Mettre en favori"), ("tag", "Changer de catégorie"), ("share", "Partager"), ("trash", "Supprimer"))):
        y = haut + 92 + i * 60; col = c.danger if n == "Supprimer" else c.text
        if i: s.sep(y, 24, 364)
        s.icon(ic, 24, y + 18, col if n == "Supprimer" else c.muted); s.add(t(64, y + 35, n, 16, col))
    s.navpill()
    return s


def ecran_vide(th):
    """Rien à montrer : dire pourquoi, et quoi faire."""
    s = Screen(th); c = s.c
    entete_notes(s)
    s.rect(158, 360, 96, 96, 48, c.soft); s.icon("pen", 184, 386, c.softText, 44, 1.4)
    s.add(t(206, 496, "Aucune note pour l'instant", 18, c.text, 500, "middle"))
    centre(s, 524, ["Tes notes s'afficheront ici, sur ton téléphone", "et sur ton serveur."], 14.5, c.muted, 21)
    s.fab("Écrire", 396, 812); s.navpill()
    return s


def main():
    SCREENS = [("01-accueil", accueil), ("02-reglages", reglages), ("03-a-propos", apropos), ("04-reglage-widget", widget),
               ("05-tuiles-teintees", tuiles), ("06-lignes-pastilles", lignes),
               ("07-connexion-adresse", connexion_adresse), ("08-connexion-attente", connexion_attente),
               ("09-connexion-erreur", connexion_erreur), ("10-reconnexion", reconnexion),
               ("11-reglages-compte", reglages_compte), ("12-deconnexion", deconnexion),
               ("14-a-propos", a_propos_commun), ("15-a-propos-variante", a_propos_variante), ("16-quoi-de-neuf", quoi_de_neuf),
               ("17-bandeau", bandeau), ("18-panneau", panneau), ("19-ecran-vide", ecran_vide), ("20-filtres", filtre_categorie)]
    for name, fn in SCREENS:
        svgs = []
        for th in THEMES:
            sv = fn(th).svg()
            p = f"{OUT}/{name}-{th}.svg"
            open(p, "w").write(sv); svgs.append(p)
        # planche : clair et sombre côte à côte
        planche = (f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" width="{2 * W + 48}" height="{H + 32}">'
                   f'<rect width="100%" height="100%" fill="#D9DEDD"/>'
                   f'<image x="16" y="16" width="{W}" height="{H}" href="{svgs[0]}"/>'
                   f'<image x="{W + 32}" y="16" width="{W}" height="{H}" href="{svgs[1]}"/></svg>')
        pp = f"{OUT}/{name}-planche.svg"; open(pp, "w").write(planche)
        subprocess.run(["rsvg-convert", "-o", f"{OUT}/{name}-planche.png", pp], check=True)
    print("ok")


if __name__ == "__main__":
    main()

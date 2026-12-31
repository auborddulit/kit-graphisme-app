# Suivi de @@NOM@@

À lire en premier à chaque nouvelle session, et à tenir à jour.

## Où on en est

- [x] L'app de départ, faite avec la commande « nouvelle app » du kit : accueil vide, réglages, « À propos ».
- [ ] **Icône** : le dessin de `branding/arcticons/@@CLE@@.svg` est provisoire (une pousse). Le remplacer par celui de l'app, puis refaire l'icône (`BRANCHER-LE-KIT.md` du kit, § 10).
- [ ] **Clé de signature** : le propriétaire en crée une, propre à cette app, et en garde une copie. Deux secrets dans GitHub (*Settings → Secrets and variables → Actions*) : `KEYSTORE_BASE64` et `KEYSTORE_PASSWORD`. Sans eux, rien n'est publié.
- [ ] **Empreinte de la clé** : après la première publication, la noter dans `fabrication.yml`.
- [ ] **Couleur de l'icône** (@@FOND@@) : fusionner son ajout dans le kit.
- [ ] **Pack Trait d'Union** : ajouter l'app dans son `sources.json`, une fois le vrai dessin fait.
- [ ] Première fonction : à décider.

## Décisions

- @@AUJOURDHUI@@ : nom, signature et couleur choisis par le propriétaire.

## Questions en attente

- Que fait l'app en premier ?

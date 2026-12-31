#!/usr/bin/env bash
# Vérifie la commande « nouvelle app » (lancé par GitHub Actions) : elle fabrique une app au nom exprès
# compliqué, lance ses essais et fabrique son APK. Rien n'est gardé.
set -euo pipefail
cd "$(dirname "$0")/.."
kit=$PWD
app=$(mktemp -d)/app
fond=$(python3 outils/nouvelle_app.py couleurs | awk 'NR==1 {print $1}')

python3 outils/nouvelle_app.py creer "$app" --debut "L'Étoile " --fin 'à "Moi" & Co' --fond "$fond" \
  --signature "C'est l'heure d'y aller : « en route » !" --signature-en "It's \"time\" & more <now>" \
  --phrase "Une app d'essai." --phrase-en "A test app." --kit "$kit"
if grep -rnI "@@" "$app" --exclude-dir=kit-graphisme-app; then echo "::error::Une case du modèle n'est pas remplie"; exit 1; fi

# Ce que la commande doit refuser.
refuser() { if python3 outils/nouvelle_app.py "$@" 2> /tmp/refus.txt; then echo "::error::Aurait dû être refusé : $*"; exit 1; fi; cat /tmp/refus.txt; }
suite=(--signature s --signature-en s --phrase p --phrase-en p)
refuser creer "$app" --debut "" --fin Essai --fond "$fond" "${suite[@]}"               # dossier déjà rempli
refuser creer /tmp/autre-app --debut "" --fin Essai --fond "#D9A067" "${suite[@]}"     # couleur d'Indiana Notes
refuser creer /tmp/autre-app --debut "" --fin Essai --fond "#202020" "${suite[@]}"     # trait invisible
refuser inscrire --nom "Indiana Notes" --fond "#D9A066"                                # déjà là

# L'ajout au kit laisse le kit en ordre.
copie=$(mktemp -d); cp -r outils modele GUIDE-DE-STYLE.md "$copie"
python3 "$copie/outils/nouvelle_app.py" inscrire --nom "L'Étoile d'essai" --fond "$fond"
(cd "$copie" && python3 outils/icones.py verifier)

cd "$app"
./gradlew --no-daemon :app:testDebugUnitTest :app:assembleRelease
outils=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)
"$outils/aapt2" dump badging app/build/outputs/apk/release/app-release.apk | grep -E "^(package|application-label|uses-permission|sdkVersion|targetSdk)" | tee /tmp/badge.txt
grep -qF "application-label:'L'Étoile à \\\"Moi\\\" & Co'" /tmp/badge.txt || { echo "::error::Nom de l'app mal écrit"; exit 1; }
if grep -q "application-label-de" /tmp/badge.txt; then echo "::error::L'app ne doit contenir que le français et l'anglais"; exit 1; fi
if grep -q "android.permission.INTERNET" /tmp/badge.txt; then echo "::error::L'app de départ ne doit pas avoir accès à Internet"; exit 1; fi

# Sans kit.composeBom, le kit se compilerait avec une autre version de Compose que l'app : refusé.
sed -i '/^kit.composeBom=/d' gradle.properties
if ./gradlew --no-daemon -q :app:assembleRelease > /tmp/sortie.txt 2>&1; then echo "::error::Deux versions de Compose différentes sont passées"; exit 1; fi
grep -F "Écris kit.composeBom=" /tmp/sortie.txt || { cat /tmp/sortie.txt; echo "::error::Le message attendu manque"; exit 1; }
echo "Nouvelle app : fabriquée et essayée."

#!/usr/bin/env bash
# Vérifie gradle/commun/app.gradle sur la petite app essais/agp8 (lancé par GitHub Actions) :
# version, app d'essai, journal copié, signature avec la clé donnée, traductions manquantes refusées.
set -euo pipefail
cd "$(dirname "$0")/.."
app=essais/agp8/app
apk=$app/build/outputs/apk/release/app-release.apk
outils=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)
fabriquer() { ./gradlew --no-daemon -q -p essais/agp8 :app:assembleRelease; }
badge() { "$outils/aapt2" dump badging "$apk" | awk 'NR==1'; }
certificat() { "$outils/apksigner" verify --print-certs "$apk" | sed -n 's/.*certificate SHA-256 digest: //p' | awk 'NR==1'; }
attendre() { if [[ "$2" == *"$3"* ]]; then echo "ok : $1"; else echo "::error::$1 : « $3 » attendu, lu « $2 »"; exit 1; fi; }
export GITHUB_RUN_NUMBER=42

echo "--- Sans clé : une app d'essai, à côté de la vraie"
fabriquer
attendre "identifiant d'essai" "$(badge)" "name='io.github.auborddulit.essai8.dev'"
attendre "version d'essai" "$(badge)" "versionName='1.0.42-dev'"
attendre "versionCode avec son décalage" "$(badge)" "versionCode='142'"
attendre "journal dans l'APK" "$(unzip -p "$apk" assets/CHANGELOG.md)" "App d'essai du kit."
essai=$(certificat)

echo "--- Avec une clé : la vraie app"
cle=$(mktemp -d)/cle.jks
keytool -genkeypair -keystore "$cle" -storetype PKCS12 -storepass jetable -alias jetable -keyalg RSA -validity 2 -dname "CN=Jetable" 2> /dev/null
export KEYSTORE_FILE="$cle" KEYSTORE_PASSWORD=jetable KEY_ALIAS=jetable
fabriquer
attendre "identifiant" "$(badge)" "name='io.github.auborddulit.essai8'"
attendre "version" "$(badge)" "versionName='1.0.42'"
voulu=$(keytool -list -v -keystore "$cle" -storepass jetable 2> /dev/null | sed -n 's/.*SHA256: *\([0-9A-F:]*\).*/\1/p' | tr -d ':' | tr 'A-F' 'a-f' | awk 'NR==1')
attendre "signature avec la clé donnée" "$(certificat)" "$voulu"
if [ "$(certificat)" = "$essai" ]; then echo "::error::Signé avec la clé d'essai"; exit 1; fi

echo "--- Une clé annoncée mais absente : la fabrication s'arrête"
if KEYSTORE_FILE=/nulle/part.jks fabriquer > /tmp/sortie.txt 2>&1; then echo "::error::La fabrication aurait dû s'arrêter"; exit 1; fi
attendre "message" "$(cat /tmp/sortie.txt)" "KEYSTORE_FILE"

echo "--- Un texte sans sa traduction : la fabrication s'arrête"
sed -i 's|</resources>|    <string name="oubli">Forgotten</string>\n</resources>|' $app/src/main/res/values/textes.xml
if fabriquer > /tmp/sortie.txt 2>&1; then echo "::error::La traduction manquante est passée"; exit 1; fi
attendre "message" "$(cat /tmp/sortie.txt)" "MissingTranslation"
git checkout -q -- $app/src/main/res/values/textes.xml

echo "--- Une version de Compose différente de celle du kit : la fabrication s'arrête"
fichier=$(ls $app/build.gradle*)
printf '\ndependencies { implementation(platform("androidx.compose:compose-bom:2025.06.00")) }\n' >> "$fichier"
if fabriquer > /tmp/sortie.txt 2>&1; then echo "::error::La différence de version est passée"; exit 1; fi
attendre "message" "$(cat /tmp/sortie.txt)" "kit.composeBom=2025.06.00"
git checkout -q -- "$fichier"
echo "Fabrication commune : tout est conforme."

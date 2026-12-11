# ```bash
#!/usr/bin/env bash
set -euo pipefail

# 1. Se placer à la racine du projet
cd "$(dirname "$0")"

echo "=== RECOMPILATION APJ ==="

# 2. Définir les chemins
LIB="build-file/lib"
JAR="$LIB/apj-core.jar"
SOURCE="decompiled/apj-core/affichage/PageRecherche.java"
OUT="out"

# 3. Vérifier les fichiers nécessaires
if [ ! -f "$JAR" ]; then
    echo "ERREUR : apj-core.jar introuvable."
    exit 1
fi

if [ ! -f "$SOURCE" ]; then
    echo "ERREUR : PageRecherche.java introuvable."
    exit 1
fi

# 4. Utiliser Java 8
export JAVA_HOME=$(/usr/libexec/java_home -v 8)
export PATH="$JAVA_HOME/bin:$PATH"

echo "Java utilisé :"
java -version

# 5. Préparer le dossier de compilation
rm -rf "$OUT"
mkdir -p "$OUT"

# 6. Compiler PageRecherche.java
echo "Compilation de PageRecherche.java..."

javac --release 8 -encoding UTF-8 \
    -cp "$LIB/*:build-file/socobis_war/WEB-INF/lib/*" \
    -d "$OUT" "$SOURCE"

echo "Compilation réussie."

# 7. Mettre à jour le JAR
echo "Mise à jour de apj-core.jar..."

jar uf "$JAR" -C "$OUT" affichage/PageRecherche.class

# 8. Vérifier la classe
echo "Vérification..."

javap -classpath "$JAR" affichage.PageRecherche | grep "makeTableauRecap"

echo "================================"
echo "RECOMPILATION TERMINEE AVEC SUCCES"
echo "================================"
# ```
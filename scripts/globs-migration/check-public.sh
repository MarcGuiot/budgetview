#!/usr/bin/env bash
# Jauge de la migration vers le Globs public (lot 1 de l'étude de migration).
#
# Compile, dans un répertoire de travail, les sources de BudgetView contre org.globsframework:globs
# (Maven Central) au lieu de la copie interne, et résume les erreurs restantes. Rien n'est modifié
# dans les sources : elles sont copiées, puis les packages du cœur sont renommés comme le fera la
# bascule (org.globsframework.{model,metamodel,streams,utils} -> org.globsframework.core.…,
# utils.directory -> core.directory).
#
# Les parties de Globs sans équivalent public sont compilées avec BudgetView, car elles resteront
# dans le dépôt et doivent elles aussi compiler contre le cœur public : globs-support, globs-gui (gui), globs-legacy
# (json, remote, sqlstreams) et, en attendant le lot 5, le package xml resté dans globs/.
#
# Usage : scripts/globs-migration/check-public.sh [--tests] [--record] [--version X.Y.Z]
#   --tests    ajoute les sources de test (BudgetView et tests de la copie interne)
#   --record   ajoute une ligne à scripts/globs-migration/history.tsv
#   --version  version publique (défaut : propriété globs.public.version du pom racine)
#
# Prérequis : `mvn install -DskipTests` déjà passé (les classpaths des modules sont lus dans ~/.m2).
# Sortie : target/globs-migration/ (javac.log, summary.txt).

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
WORK="$ROOT/target/globs-migration"
WITH_TESTS=0
RECORD=0
VERSION=""

while [ $# -gt 0 ]; do
  case "$1" in
    --tests) WITH_TESTS=1 ;;
    --record) RECORD=1 ;;
    --version) VERSION="$2"; shift ;;
    -h|--help) sed -n '2,21p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
    *) echo "Option inconnue : $1" >&2; exit 2 ;;
  esac
  shift
done

if [ -z "$VERSION" ]; then
  VERSION="$(sed -n 's:.*<globs.public.version>\(.*\)</globs.public.version>.*:\1:p' "$ROOT/pom.xml")"
fi

# Commit mesuré, suffixé de « -dirty » si l'arbre a des modifications (hors history.tsv, que --record
# modifie lui-même).
revision() {
  local rev dirty
  rev="$(git -C "$ROOT" rev-parse --short HEAD)"
  dirty="$(git -C "$ROOT" status --porcelain --untracked-files=no -- . ':!scripts/globs-migration/history.tsv')"
  [ -n "$dirty" ] && rev="$rev-dirty"
  echo "$rev"
}

MODULES=(budgetview/bv_shared budgetview/bv_analytics budgetview/bv_server budgetview/bv_desktop)
# Modules Globs gardés dans BudgetView (lot 2), et packages du cœur interne sans équivalent public.
KEPT_MODULES=(globs-support globs-gui globs-legacy)
KEPT_CORE_PACKAGES=(xml)

rm -rf "$WORK"
mkdir -p "$WORK/src" "$WORK/classes" "$WORK/lib" "$WORK/cp"

echo "Globs public $VERSION"
mvn -q dependency:copy -Dartifact="org.globsframework:globs:$VERSION" -DoutputDirectory="$WORK/lib" \
  -Dmdep.stripVersion=false >/dev/null

# --- Classpath : dépendances des modules, sans la copie interne ni les modules BudgetView eux-mêmes.
SCOPE=compile
[ "$WITH_TESTS" = 1 ] && SCOPE=test
for m in "${MODULES[@]}"; do
  (cd "$ROOT/$m" && mvn -q dependency:build-classpath -Dmdep.includeScope="$SCOPE" \
     -Dmdep.outputFile="$WORK/cp/$(basename "$m").cp" >/dev/null)
done
CLASSPATH_ENTRIES="$(cat "$WORK"/cp/*.cp | tr ':' '\n' | sort -u \
  | grep -v '/com/budgetview/' \
  | grep -v '/org/globsframework/globs/' || true)"
CP="$(printf '%s\n' "$WORK"/lib/*.jar $CLASSPATH_ENTRIES | paste -sd: -)"

# --- Sources
copy_tree() { # $1 = répertoire source java, $2 = étiquette
  [ -d "$1" ] || return 0
  mkdir -p "$WORK/src/$2"
  cp -r "$1/." "$WORK/src/$2/"
}

for m in "${KEPT_MODULES[@]}"; do
  copy_tree "$ROOT/$m/src/main/java" "$m"
done
for p in "${KEPT_CORE_PACKAGES[@]}"; do
  copy_tree "$ROOT/globs/src/main/java/org/globsframework/$p" "globs-xml/org/globsframework/$p"
done
for m in "${MODULES[@]}"; do
  copy_tree "$ROOT/$m/src/main/java" "$(basename "$m")"
done
if [ "$WITH_TESTS" = 1 ]; then
  copy_tree "$ROOT/globs/src/test/java" "globs-tests"
  for m in "${KEPT_MODULES[@]}"; do
    copy_tree "$ROOT/$m/src/test/java" "$m-tests"
  done
  for m in "${MODULES[@]}"; do
    copy_tree "$ROOT/$m/src/test/java" "$(basename "$m")-tests"
  done
fi

# Classes gardées (kept-classes.txt) : leur source est compilée avec BudgetView, sous leur nom d'origine.
KEPT_LIST="$ROOT/scripts/globs-migration/kept-classes.txt"
KEPT_SOURCES=()
while read -r fqn; do
  fqn="${fqn%%#*}"; fqn="$(echo "$fqn" | tr -d '[:space:]')"
  [ -n "$fqn" ] || continue
  rel="$(echo "$fqn" | tr . /).java"
  mkdir -p "$WORK/src/globs-kept/$(dirname "$rel")"
  cp "$ROOT/globs/src/main/java/$rel" "$WORK/src/globs-kept/$rel"
  KEPT_SOURCES+=("$WORK/src/globs-kept/$rel")
done < "$KEPT_LIST"

# Renommage des packages du cœur, comme à la bascule. Les packages conservés (gui, sqlstreams, xml…)
# et les classes gardées gardent leur nom.
unzip -Z1 "$WORK"/lib/globs-*.jar | grep -E '\.class$' | grep -v '\$' | sed 's/\.class$//; s|/|.|g' \
  | sort > "$WORK/public-classes.txt"
python3 -I "$ROOT/scripts/globs-migration/rename_packages.py" "$WORK/src" "$KEPT_LIST" "$WORK/public-classes.txt" \
  "${KEPT_SOURCES[@]}"

# Classes du cœur interne, sous leur nom après renommage des packages, comparées au jar public :
#  - même nom complet                 -> rien à faire ;
#  - absente, mais un seul homonyme   -> classe déménagée (relocations.tsv), imports réécrits ;
#  - absente sans homonyme unique     -> écart d'API réel (missing-classes.txt).
# Les annotations sont exclues des déménagements : leurs homonymes publics ne sont pas des annotations
# Java (ex. annotations.Key -> model.Key).
(cd "$ROOT/globs/src/main/java" && find org/globsframework/{model,metamodel,streams,utils} -name '*.java') \
  | sed 's/\.java$//; s|/|.|g' \
  | sed -E 's/^org\.globsframework\.utils\.directory/org.globsframework.core.directory/; t; s/^org\.globsframework\./org.globsframework.core./' \
  | sort > "$WORK/internal-classes.txt"
: > "$WORK/relocations.tsv"
: > "$WORK/missing-classes.txt"
grep -vE '^\s*(#|$)' "$KEPT_LIST" | sed 's/[[:space:]]*#.*//' \
  | sed -E 's/^org\.globsframework\.utils\.directory/org.globsframework.core.directory/; t; s/^org\.globsframework\./org.globsframework.core./' \
  | sort > "$WORK/kept-classes.txt"
comm -23 "$WORK/internal-classes.txt" "$WORK/public-classes.txt" | comm -23 - "$WORK/kept-classes.txt" | while read -r fqn; do
  simple="${fqn##*.}"
  matches="$(grep -E "\.${simple}\$" "$WORK/public-classes.txt" || true)"
  if [ -n "$matches" ] && [ "$(printf '%s\n' "$matches" | wc -l)" = 1 ] \
     && [[ "$fqn" != *.metamodel.annotations.* ]]; then
    printf '%s\t%s\n' "$fqn" "$matches" >> "$WORK/relocations.tsv"
  else
    echo "$fqn" >> "$WORK/missing-classes.txt"
  fi
done

# Réécriture des déménagements : nom complet partout, et import explicite ajouté derrière chaque
# import « .* » de l'ancien package.
find "$WORK/src" -name '*.java' -print0 | RELOCATIONS="$WORK/relocations.tsv" xargs -0 perl -pi -e '
  BEGIN {
    open(my $fh, "<", $ENV{RELOCATIONS}) or die $!;
    while (<$fh>) { chomp; my ($o, $n) = split /\t/; push @r, [$o, $n]; }
  }
  for my $p (@r) {
    my ($o, $n) = @$p;
    (my $pkg = $o) =~ s/\.[^.]+$//;
    s/\b\Q$o\E\b/$n/g;
    s/^(import\s+\Q$pkg\E\.\*;)/$1 import $n;/;
  }
'
find "$WORK/src" -name '*.java' > "$WORK/sources.txt"

# --- Compilation
echo "Compilation de $(wc -l < "$WORK/sources.txt") fichiers…"
set +e
javac --release 21 -encoding UTF-8 -nowarn -proc:none -Xmaxerrs 1000000 -Xlint:none \
  -cp "$CP" -d "$WORK/classes" @"$WORK/sources.txt" > "$WORK/javac.log" 2>&1
set -e

# --- Résumé
set +o pipefail
ERRORS="$(grep -cE '^/.*\.java:[0-9]+: error:' "$WORK/javac.log" || true)"
{
  echo "Globs public $VERSION — $(revision) — $(date '+%Y-%m-%d %H:%M')"
  echo "Erreurs de compilation : $ERRORS"
  echo
  echo "== Par partie"
  grep -oE "^$WORK/src/[^/]+" "$WORK/javac.log" | sed "s|$WORK/src/||" | sort | uniq -c | sort -rn
  echo
  echo "== Fichiers en erreur par partie"
  grep -oE "^$WORK/src/[^:]+\.java" "$WORK/javac.log" | sort -u | sed -E "s|$WORK/src/([^/]+)/.*|\1|" \
    | sort | uniq -c | sort -rn
  echo
  echo "== Par type d'erreur"
  grep -E '\.java:[0-9]+: error:' "$WORK/javac.log" | sed -E 's/.*error: //' \
    | sed -E "s/'[^']*'/'…'/g; s/[A-Za-z_][A-Za-z0-9_.$]*\([^)]*\)/…()/g" \
    | sort | uniq -c | sort -rn | head -25
  echo
  echo "== Symboles introuvables (40 premiers)"
  grep -E '^\s+symbol:' "$WORK/javac.log" | sed -E 's/^\s+symbol:\s+//' | sort | uniq -c | sort -rn | head -40
  echo
  echo "== Packages introuvables"
  grep -oE 'package [a-z][A-Za-z0-9_.]* does not exist' "$WORK/javac.log" | sort | uniq -c | sort -rn | head -40
  echo
  echo "== Classes du cœur interne : $(wc -l < "$WORK/internal-classes.txt"), dont $(wc -l < "$WORK/relocations.tsv") déménagées (relocations.tsv), $(wc -l < "$WORK/kept-classes.txt") gardées (kept-classes.txt) et $(wc -l < "$WORK/missing-classes.txt") sans équivalent (missing-classes.txt)"
} > "$WORK/summary.txt"

cat "$WORK/summary.txt"

if [ "$RECORD" = 1 ]; then
  HISTORY="$ROOT/scripts/globs-migration/history.tsv"
  [ -f "$HISTORY" ] || printf 'date\tcommit\tglobs\ttests\terreurs\n' > "$HISTORY"
  printf '%s\t%s\t%s\t%s\t%s\n' "$(date '+%Y-%m-%d')" "$(revision)" \
    "$VERSION" "$WITH_TESTS" "$ERRORS" >> "$HISTORY"
  echo "Ligne ajoutée à $HISTORY"
fi

# budgetview
It is a app to manage personnal finance.

The code behind https://budgetview.fr

It use a a private old version of globsFramework (https://github.com/MarcGuiot/globsframework)

mvn -Pgen-version clean install -DskipTests=true
Le livrable est dans budgetview/bv_desktop/target/dist (budgetview.jar + lib/ + config.jar).

generate an exe ; under windows do 
jpackage --input budgetview/bv_desktop/target/dist --main-jar budgetview.jar --name budgetview --app-version 6.0 --win-menu  --win-dir-chooser

Pour linux :
jpackage --input budgetview/bv_desktop/target/dist --dest version --main-jar budgetview.jar --name budgetview --app-version 6.0 --type rpm

## Développement

Il faut un **JDK 21** : le réacteur est compilé en `--release 21`, et `jpackage` est fourni par le JDK.
uispec4j, dont dépendent les tests d'IHM, sous-classe `sun.awt.SunToolkit` : le jar installé dans
`~/.m2` ne marche qu'avec le JDK qui l'a construit. Après un changement de JDK, le réinstaller,
puis refaire un `clean install`. Sous Linux, uispec4j s'appuie sur `sun.awt.X11.XToolkit` (d'où le
`--add-opens java.desktop/sun.awt.X11` des poms) ; il faut un serveur X (`DISPLAY`) et la police Arial
(paquet des polices Microsoft, par exemple `media-fonts/corefonts`), sans laquelle trois tests de
globs-gui échouent.

```sh
# Une fois : installer uispec4j dans ~/.m2. Il est hors du réacteur racine, mais
# même -DskipTests résout les dépendances de test de globs et bv_desktop.
# Les modules d'exemple addressbook/calculator échouent : sans importance.
mvn -f uispec4j/pom.xml install -DskipTests

# Build complet
mvn clean install -DskipTests

# Une fois, et après tout changement du modèle : comptes de démo
# (src/main/resources/demo/demo-{fr,en}.snapshot, non versionnés).
# Sans eux, le bouton « Compte de démo » et les tests du mode démo échouent.
mvn -Pgen-demo install -pl budgetview/bv_desktop -DskipTests

# Tests
mvn test -pl globs,globs-gui,globs-legacy
mvn test -pl budgetview/bv_desktop                    # suite complète, une JVM par classe
mvn test -pl budgetview/bv_desktop -Dtest=LoginTest   # une classe
```

`./run-dev.sh` lance l'application de dev (`--build` pour reconstruire le jar avant) avec ses propres
données (`~/.budgetview-dev`, ou `BV_DEV_DATA`) et `-DSINGLE_INSTANCE_DISABLED=true`, pour qu'elle
cohabite avec une version installée sans toucher à ses données.

Notes pour les agents de code et les nouveaux développeurs (modules, pièges du build et des tests,
conventions) : [AGENTS.md](AGENTS.md).

Tests désactivés : JUnit 3, donc la méthode est renommée `disabled_test…`, avec un commentaire
qui donne la raison.

### Migration vers le Globs public

La copie interne de Globs est répartie en quatre modules :

| Module | Artefact | Contenu | Après la bascule |
| --- | --- | --- | --- |
| `globs/` | `com.budgetview:globs-internal` | cœur (model, metamodel, streams, utils) et, provisoirement, `xml` | remplacé par `org.globsframework:globs` |
| `globs-support/` | `com.budgetview:globs-support` | remplaçants des API absentes du Globs public (`org.globsframework.support`) | gardé |
| `globs-gui/` | `com.budgetview:globs-gui` | couche Swing : gui, splits, views | gardé, porté sur le cœur public |
| `globs-legacy/` | `com.budgetview:globs-legacy` | sqlstreams, json, remote | gardé tant que bv_server n'est pas porté |

Les packages Java n'ont pas changé. `globs-internal` est nommé ainsi pour ne pas entrer en collision avec
`org.globsframework:globs` de Maven Central, la cible de la migration (version : propriété
`globs.public.version` du pom racine).

```sh
# Après un `mvn install -DskipTests` : compile une copie des sources contre le Globs public
# (packages renommés comme à la bascule) et résume les erreurs dans target/globs-migration/summary.txt
scripts/globs-migration/check-public.sh            # sources principales
scripts/globs-migration/check-public.sh --tests    # + sources de test
scripts/globs-migration/check-public.sh --record   # + une ligne dans scripts/globs-migration/history.tsv
```

Le nombre d'erreurs est un plancher : javac ne signale pas tout tant que des symboles manquent. Les classes
du cœur interne que BudgetView garde (par exemple `GlobList`) sont listées dans
`scripts/globs-migration/kept-classes.txt` : la jauge les compile avec BudgetView sous leur nom d'origine ;
elles passeront dans `globs-support` à la bascule.

## Licence

BudgetView est distribué sous la [licence Apache 2.0](LICENSE).
Copyright 2008-2019 Marc Guiot et Régis Medina (BudgetView SARL) — voir [NOTICE](NOTICE).

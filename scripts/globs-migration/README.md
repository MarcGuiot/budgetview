# Migration vers le Globs public

BudgetView utilise maintenant `org.globsframework:globs` (Globs public) à la place de sa copie interne.
La copie interne a été supprimée ; ce qui n'a pas d'équivalent public est dans `globs-support`
(paquet `org.globsframework.support` pour les ponts) et `globs-gui`.

## État

- Dépendances : versions `org.globsframework:globs` 5.17.0 et `org.globsframework:globs-ui`
  5.17.0 (qui apporte globs-sql 5.5.0). Le dépôt, les changesets et les index en mémoire ont quitté le
  cœur de Globs pour globs-ui, sous `org.globsframework.ui` (`org.globsframework.core.model.GlobRepository`
  devient `org.globsframework.ui.model.GlobRepository`, etc.) ; globs-support en dépend. La version de
  globs est répétée dans chaque `pom.xml` de module, les modules n'héritant pas du pom racine.
- Index : le cœur n'en a plus. Un index se déclare par l'annotation `DbIndex` de globs-sql, puis l'objet
  `Index` (`org.globsframework.sql.index`) se retrouve après `build()` :
  `builder.addAnnotation(DbIndex.unique("SERIES_INDEX", SERIES, MONTH))` puis
  `SERIES_INDEX = (MultiFieldUniqueIndex) DbIndex.findIndex(TYPE, "SERIES_INDEX")`.
- Le package xml propre à BudgetView s'appelle `org.globsframework.support.xml` (il portait le même nom
  que celui de globs-ui).
- Hors build, non portés : `bv_server`, `bv_analytics`, `globs-legacy` (sqlstreams, remote).
- Tests : globs-support (4), globs-gui (550) et bv_desktop (1 034) identiques à la référence d'avant
  la bascule, classe par classe.

## Changements faits dans le Globs public (versions 5.17.0)

1. Le dépôt, les changesets et les index en mémoire sortent de globs vers globs-ui, avec le code qui
   en dépend dans globs-xml, globs-gson et globs-sql ; `Field.normalize` est supprimé.
2. Les déclarations d'index sortent du cœur vers globs-sql (annotation `DbIndex`).
3. `DefaultGlobRepository.create` (globs-ui) : une clé supprimée puis recréée dans le même changeset
   gardait les valeurs non fournies de l'ancien Glob ; elles sont remises à null (changement annoncé).
4. `FieldValueNormalizer` (globs-ui) : arrondi selon `DoublePrecision` à la création et à la mise à jour.

## Ponts de `globs-support` (différences de comportement compensées)

| Pont | Compense |
|---|---|
| `GlobModels`, `Links.first`, `FieldLinks` | les liens ne sont publiés que par un modèle complété ; un champ n'est plus un lien |
| `GlobModels.publishLinks` | types qui ne sont dans aucun modèle |
| `GlobConstants`, `GlobRepositories.reset` | plus de constantes de type ; `reset` ne les remet plus |
| `FieldValuesChangeSetVisitor` | visiteurs de changeset : clé lisible par `get`, champs null présents à la création, valeurs précédentes des seuls champs modifiés |
| `GlobKeys` | `toString` d'un Glob ou d'une clé en JSON |
| `LinkMatchers`, `GlobRepositories.updateAll` | méthodes absentes du public |
| `SerializedInputOutputFactory`, `SerializedByteArrayOutput`, `LegacySerialization*` | format binaire historique (petit-boutiste) des données BudgetView |
| `JavaStrings`, `SerializedDates` | anciennes chaînes et dates sérialisées |

Pièges du public à connaître : `GlobBuilder.get()` vide le builder ; `MapOfMaps.get` renvoie une map
vide non modifiable (utiliser `getModifiable`) ; `Glob.equals` compare les clés.

## Scripts (historique)

Ces scripts ont servi à la conversion et ne sont plus nécessaires au build :

- `rename_packages.py` : renommage des packages du cœur vers `org.globsframework.core…`.
- `convert_types.py` : déclarations de types `GlobTypeLoader` vers `GlobTypeBuilderFactory`.
- `convert_visitors.py`, `convert_changeset_visitors.py` : visiteurs de champs et de changesets.
- `fix_link_args.py` (+ `link-fields.json`) : anciens champs-liens passés là où un `Link` est attendu.
- `check-public.sh` (+ `kept-classes.txt`, `history.tsv`) : jauge des erreurs de compilation contre le
  Globs public avant la bascule. Elle suppose l'ancien module `globs/` et ne s'applique plus ;
  `history.tsv` en garde la mesure, la dernière ligne marquant la bascule (0 erreur).

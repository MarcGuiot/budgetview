# Périmètre : usage local seulement

L'application fonctionne **en local seulement** : on importe des fichiers (OFX, QIF, CSV) ou on saisit à la main.
Tout ce qui passait par les serveurs d'origine est soit supprimé, soit désactivé.

Pourquoi : `register.budgetview.fr` (licences, mises à jour, mails, cloud, mobile) ne répondait plus en
novembre 2026. L'agrégateur Budgea (`budgetview.biapi.pro`), qui servait la synchro bancaire, a arrêté son
service en 2018. Le site `www.budgetview.fr` répond : les liens « Support » et « Site web » du menu Aide, qui
ouvrent simplement le navigateur, sont conservés.

**Toute nouvelle fonction qui contacte un serveur passe par l'interrupteur ci-dessous.**

## Interrupteur

`Application.isServerEnabled()`, piloté par la propriété système `budgetview.server.enabled`, fausse par défaut.
Avec `-Dbudgetview.server.enabled=true`, on retrouve le comportement d'origine de ce qui reste (la synchro
bancaire), sans garantie, puisque les serveurs sont arrêtés.

| Fonction | Où c'est coupé | Effet en local |
|---|---|---|
| Synchro bancaire, section de l'import | `ImportedFileSelectionPanel.prepareForDisplay` | section masquée, titre compris |
| Synchro bancaire, import automatique au démarrage | `AutoCloudImportView.shouldDisplay` | jamais affiché |
| Synchro bancaire, mise à jour des comptes après un import | `CloudService.updateAccounts` | aucun appel |
| Synchro bancaire, tout autre appel réseau | `CloudService.isDisabled`, en tête de chaque méthode réseau | erreur « synchro désactivée » renvoyée au rappel, ligne `[Cloud]` dans le log |
| Synchro bancaire, menu de dev | `MenuBarBuilder.createDevMenu` | « Run cloud demo » et « Show synchro error » absents |

## Synchro bancaire : désactivée, pas supprimée

Un agrégateur pourrait resservir un jour. Le code (`desktop/cloud`, les écrans `ImportCloud*`, `budgea/`,
`shared.cloud`) et le modèle (`CloudDesktopUser`, `CloudProviderConnection`, champs `PROVIDER_*` de
`RealAccount`) restent en place. Une reprise demanderait aussi un serveur : le client envoyait les identifiants
bancaires directement à Budgea (`BudgeaAPI`), mais obtenait son jeton, ses connexions et ses relevés par
`register.budgetview.fr` (`CloudAPI`), donc par `bv_server`.

## Supprimé

- L'accès mobile (envoi des données vers l'application Android).
- Le stockage des données sur le serveur (propriété `budgetview.server.url`).
- Les envois au support : avis, logs, fichier importé anonymisé, demande d'évaluation, statistiques d'usage,
  envoi par mail du relevé des threads (menu de dev), avec `ServerMailingService`.
- Le bandeau « nouvelle version ».
- **Toute la licence** : statut, activation, écran et classes des extensions (`AddOn`, `AddOnService` : toutes
  les fonctions sont disponibles), téléchargement du jar et de la configuration des banques (qui chargeait des
  classes depuis le dossier `configs/` des données). La configuration des banques vient toujours de celle
  intégrée au programme. `User.CONNECTED` reste faux.
- L'enregistrement local et la version téléchargée (`localRegister`, `setDownloadedVersion`…), vestiges de la
  licence. Les transactions Prevayler `Register` et `SetDownloadedVersion` restent, avec leur lecture : un
  ancien journal peut en contenir. Seuls leurs constructeurs publics et ce qui les émettait sont partis.

Le téléchargement automatique du jar aurait pu exécuter le code d'un tiers si le domaine `budgetview.fr`
changeait de mains : il n'existe plus.

`bv_server` (hors build) garde son propre code de licence ; ses tests de licence (`license/functests`)
dépendaient des checkers supprimés du client et ne compilent plus.

## Tests

- `LocalModeTest` vérifie que le menu Aide ne propose plus les anciens envois au support.
- Les tests fonctionnels vident l'URL de serveur (`LicenseConstants.LICENSE_URL_PROPERTY`) : même avec
  l'interrupteur actif, ils ne sortent pas sur le réseau.

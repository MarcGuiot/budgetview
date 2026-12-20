package org.globsframework.support;

import org.globsframework.core.model.Glob;
import org.globsframework.core.model.ReadOnlyGlobRepository;

/**
 * Remplace Glob.exists(), absent du Globs public : un Glob supprimé n'y est pas marqué. Un Glob « existe »
 * tant qu'il est l'instance que le repository tient sous sa clé. Même réponse que l'ancien exists() : le
 * repository de la copie interne réutilise l'objet d'un Glob supprimé puis recréé dans le même changeset.
 */
public class GlobExistence {

  public static boolean exists(Glob glob, ReadOnlyGlobRepository repository) {
    return glob != null && repository.find(glob.getKey()) == glob;
  }

  private GlobExistence() {
  }
}

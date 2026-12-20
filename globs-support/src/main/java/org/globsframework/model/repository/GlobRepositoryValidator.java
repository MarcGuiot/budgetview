package org.globsframework.model.repository;

import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;

/**
 * Signale les liens qui pointent vers un Glob absent. Dans le Globs public, les liens sont portés par le modèle.
 */
public class GlobRepositoryValidator {
  public static void run(GlobRepository repository, GlobModel model) {
    for (Glob glob : repository.getAll()) {
      for (Link link : model.getLinkModel().getLinks(glob.getType())) {
        Key targetKey = glob.getTargetKey(link);
        if ((targetKey != null) && !repository.contains(targetKey)) {
          System.out.println("Link " + glob.getKey() + "." + link.getName() + " refers to an object " + targetKey + " that does not exist");
        }
      }
    }
  }
}

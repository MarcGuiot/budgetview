package org.globsframework.model.repository;

import org.globsframework.core.model.repository.*;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.utils.exceptions.InvalidReference;

public class GlobRepositoryValidator {
  public static void run(GlobRepository repository) {
    for (Glob glob : repository.getAll()) {
      for (Link link : glob.getType().getOutboundLinks()) {

        GlobType targetType = link.getTargetType();

        Key targetKey = glob.getTargetKey(link);

        if ((targetKey != null) && !repository.contains(targetKey)) {
          System.out.println("Link " + glob.getKey() + "." + link.getName() + " refers to an object " + targetKey + " that does not exist");
        }
      }
    }
  }
}

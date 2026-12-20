package org.globsframework.support;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.FieldValue;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Opérations de l'ancien GlobRepository interne absentes du Globs public. */
public class GlobRepositories {

  /** Ancien repository.updateAll(type, matcher, values...) : met à jour, dans un seul changeset, les Globs retenus. */
  public static void updateAll(GlobRepository repository, GlobType type, Predicate<Glob> matcher, FieldValue... values) {
    List<Glob> globs = new ArrayList<>(repository.getAll(type, matcher));
    if (globs.isEmpty()) {
      return;
    }
    repository.startChangeSet();
    try {
      for (Glob glob : globs) {
        repository.update(glob, values);
      }
    }
    finally {
      repository.completeChangeSet();
    }
  }

  private GlobRepositories() {
  }
}

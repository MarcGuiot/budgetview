package org.globsframework.support;

import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.GlobModelBuilder;
import org.globsframework.core.metamodel.GlobType;

/**
 * Construit un modèle complet : GlobModelBuilder.get() appelle complete(), qui publie les liens des types
 * (un « new DefaultGlobModel(...) » seul n'a pas de modèle de liens), puis enregistre ces liens dans FieldLinks.
 */
public class GlobModels {

  public static GlobModel create(GlobType... types) {
    return register(GlobModelBuilder.create(types).get());
  }

  public static GlobModel create(GlobModel inner, GlobType... types) {
    return register(GlobModelBuilder.create(inner, types).get());
  }

  private static GlobModel register(GlobModel model) {
    FieldLinks.register(model);
    return model;
  }

  private GlobModels() {
  }
}

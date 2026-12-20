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

  /**
   * Pour un type qui n'appartient à aucun modèle : dans l'ancienne copie interne, les liens étaient portés par le
   * type ; dans le Globs public, seul un modèle complété les publie. On complète donc un modèle de ce seul type.
   */
  public static void publishLinks(GlobType type) {
    create(type);
  }

  private static GlobModel register(GlobModel model) {
    FieldLinks.register(model);
    return model;
  }

  private GlobModels() {
  }
}

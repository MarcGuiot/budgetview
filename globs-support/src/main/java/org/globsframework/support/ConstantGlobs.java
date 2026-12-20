package org.globsframework.support;

import org.globsframework.metamodel.GlobType;
import org.globsframework.model.FieldValue;
import org.globsframework.model.Glob;
import org.globsframework.model.impl.ReadOnlyGlob;

/**
 * Construit le Glob d'une constante (GlobConstantContainer.getGlob). Le Globs public n'a pas de ReadOnlyGlob :
 * à la bascule, seule cette méthode change (un Glob construit par le type).
 */
public class ConstantGlobs {

  public static Glob create(GlobType type, FieldValue... values) {
    return new ReadOnlyGlob(type, values);
  }

  private ConstantGlobs() {
  }
}

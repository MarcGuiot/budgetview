package org.globsframework.support;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.FieldValue;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.MutableGlob;

/**
 * Construit le Glob d'une constante (GlobConstantContainer.getGlob). Le Globs public n'a pas de ReadOnlyGlob :
 * c'est un Glob ordinaire, que personne ne modifie.
 */
public class ConstantGlobs {

  public static Glob create(GlobType type, FieldValue... values) {
    MutableGlob glob = type.instantiate();
    for (FieldValue value : values) {
      glob.setValue(value.getField(), value.getValue());
    }
    return glob;
  }

  private ConstantGlobs() {
  }
}

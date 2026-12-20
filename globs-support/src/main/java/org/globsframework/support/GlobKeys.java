package org.globsframework.support;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.Key;

/**
 * Texte d'une clé, « type[champ=valeur, ...] », comme l'ancien Key.toString et l'ancien Glob.toString. Dans le
 * Globs public, un Glob est sa propre clé (glob.getKey() == glob) et son toString est un JSON de tous ses champs.
 */
public class GlobKeys {

  public static String toString(Key key) {
    if (key == null) {
      return "null";
    }
    StringBuilder builder = new StringBuilder(key.getGlobType().getName()).append("[");
    Field[] keyFields = key.getGlobType().getKeyFields();
    for (int i = 0; i < keyFields.length; i++) {
      if (i > 0) {
        builder.append(", ");
      }
      builder.append(keyFields[i].getName()).append("=").append(key.getValue(keyFields[i]));
    }
    return builder.append("]").toString();
  }

  public static String toString(Glob glob) {
    return glob == null ? "null" : toString(glob.getKey());
  }

  private GlobKeys() {
  }
}

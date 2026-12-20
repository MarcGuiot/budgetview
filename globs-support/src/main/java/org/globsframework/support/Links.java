package org.globsframework.support;

import org.globsframework.core.metamodel.links.Link;

/**
 * Aide aux déclarations de liens. Chaque modèle (DefaultGlobModel) qui contient un type rejoue son LinkRegister
 * et doit publier ses propres liens : un lien n'est connu que du modèle qui l'a publié. Le champ statique X_LINK
 * garde le premier publié ; les liens n'ayant pas d'equals, c'est à lui que se réfère le code.
 */
public class Links {
  public static <T extends Link> T first(T current, T published) {
    return current != null ? current : published;
  }

  private Links() {
  }
}

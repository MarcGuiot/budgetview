package org.globsframework.support;

import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.model.utils.GlobConstantContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Globs constants des types déclarés par une enum GlobConstantContainer. L'ancien GlobTypeLoader les relevait
 * et GlobModel.getConstants() les rendait ; le Globs public n'a ni l'un ni l'autre : chaque enum enregistre ses
 * valeurs ici une fois son type construit.
 */
public class GlobConstants {
  private static final Map<GlobType, GlobConstantContainer[]> CONSTANTS = new ConcurrentHashMap<>();

  public static void register(GlobType type, GlobConstantContainer[] values) {
    CONSTANTS.put(type, values);
  }

  /** Les constantes des types du modèle (ancien GlobModel.getConstants()). */
  public static GlobList get(GlobModel model) {
    List<Glob> globs = new ArrayList<>();
    for (GlobType type : model.getAll()) {
      GlobConstantContainer[] values = CONSTANTS.get(type);
      if (values != null) {
        for (GlobConstantContainer value : values) {
          globs.add(value.getGlob());
        }
      }
    }
    return new GlobList(globs);
  }

  /** Les constantes de ces types (pour les types sans constantes : rien). */
  public static GlobList get(GlobType... types) {
    GlobList globs = new GlobList();
    for (GlobType type : types) {
      GlobConstantContainer[] values = CONSTANTS.get(type);
      if (values != null) {
        for (GlobConstantContainer value : values) {
          globs.add(value.getGlob());
        }
      }
    }
    return globs;
  }

  /** Les Globs de ces constantes (ancien GlobRepositoryBuilder.add(GlobConstantContainer...)). */
  public static GlobList globs(GlobConstantContainer... values) {
    GlobList globs = new GlobList();
    for (GlobConstantContainer value : values) {
      globs.add(value.getGlob());
    }
    return globs;
  }

  private GlobConstants() {
  }
}

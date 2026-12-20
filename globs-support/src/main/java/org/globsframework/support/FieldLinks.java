package org.globsframework.support;

import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.links.DirectSingleLink;
import org.globsframework.core.metamodel.links.Link;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Retrouve le lien porté par un champ. Dans l'ancienne copie interne de Globs, un LinkField était à la fois le
 * champ et le lien ; dans le Globs public, le champ est un IntegerField et le lien un DirectLink publié par le
 * modèle. Les modèles s'enregistrent ici à leur construction.
 */
public class FieldLinks {
  private static final Map<Field, DirectSingleLink> LINKS = new ConcurrentHashMap<>();
  private static final Map<GlobType, Link[]> OUTBOUND = new ConcurrentHashMap<>();
  private static final Map<GlobType, Link[]> INBOUND = new ConcurrentHashMap<>();

  public static void register(GlobModel model) {
    for (GlobType type : model.getAll()) {
      Link[] links = model.getLinkModel().getLinks(type);
      OUTBOUND.putIfAbsent(type, links);
      INBOUND.putIfAbsent(type, model.getLinkModel().getInboundLinks(type));
      for (Link link : links) {
        if (link instanceof DirectSingleLink single) {
          LINKS.putIfAbsent(single.getSourceField(), single);
        }
      }
    }
  }

  /** Liens partant de ce type (vide si aucun modèle enregistré ne le contient). */
  public static Link[] getOutboundLinks(GlobType type) {
    return OUTBOUND.getOrDefault(type, new Link[0]);
  }

  /** Liens arrivant sur ce type (vide si aucun modèle enregistré ne le contient). */
  public static Link[] getInboundLinks(GlobType type) {
    return INBOUND.getOrDefault(type, new Link[0]);
  }

  /** Le lien dont ce champ est l'unique champ source, ou null. */
  public static DirectSingleLink find(Field field) {
    return LINKS.get(field);
  }

  private FieldLinks() {
  }
}

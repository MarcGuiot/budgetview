package org.globsframework.support;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.links.FieldMappingFunction;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.links.DirectSingleLink;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.utils.GlobMatchers;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

/**
 * GlobMatchers.linkedTo avec une clé pour cible, comme dans l'ancienne copie interne de Globs : le linkedTo public
 * ne prend qu'un Glob. Utile quand la cible n'est plus dans le repository (triggers de suppression).
 */
public class LinkMatchers {

  public static Predicate<Glob> linkedTo(Key target, Link link) {
    if (target == null) {
      return GlobMatchers.NONE;
    }
    return link.apply(new FieldMappingFunction() {
      Predicate<Glob> matcher = GlobMatchers.ALL;

      public void process(Field sourceField, Field targetField) {
        matcher = GlobMatchers.and(matcher, GlobMatchers.fieldEqualsObject(sourceField, target.getValue(targetField)));
      }
    }).matcher;
  }

  /** Globs liés à l'une des clés (ancien linkedTo(Collection<Key>, LinkField)). */
  public static Predicate<Glob> linkedTo(Collection<Key> targetKeys, DirectLink directLink) {
    DirectSingleLink link = (DirectSingleLink)directLink;
    if (targetKeys.isEmpty()) {
      return GlobMatchers.NONE;
    }
    Set<Object> values = new HashSet<>();
    for (Key key : targetKeys) {
      values.add(key.getValue(link.getTargetField()));
    }
    Field sourceField = link.getSourceField();
    return glob -> values.contains(glob.getValue(sourceField));
  }

  /** Globs dont le lien n'aboutit à aucun Glob (ancien GlobMatchers.linkTargetIsNull). */
  public static Predicate<Glob> linkTargetIsNull(Link link, GlobRepository repository) {
    return glob -> repository.findLinkTarget(glob, link) == null;
  }

  private LinkMatchers() {
  }
}

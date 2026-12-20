package org.globsframework.model.utils;

import java.util.function.Predicate;
import org.globsframework.metamodel.Field;
import org.globsframework.model.Glob;
import org.globsframework.model.GlobRepository;

public class GlobFieldMatcher implements Predicate<Glob> {
  private Field field;
  private Object value;

  public GlobFieldMatcher(Field field, Object value) {
    this.field = field;
    this.value = value;
  }

  public boolean test(Glob item) {
    if (item == null) {
      return false;
    }
    Object actualValue = item.getValue(field);
    if (actualValue == null) {
      return value == actualValue;
    }
    return actualValue.equals(value);
  }
}

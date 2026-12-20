package org.globsframework.model.utils;

import org.globsframework.core.model.utils.*;
import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;

public class GlobKeyMatcher implements Predicate<Glob> {
  private Key key;

  public GlobKeyMatcher(Key key) {
    this.key = key;
  }

  public boolean test(Glob item) {
    return (item != null) && item.getKey().equals(key);
  }
}

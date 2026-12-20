package org.globsframework.gui.components;

import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;

public interface GlobRepeat {

  void setFilter(Predicate<Glob> matcher);

  boolean isEmpty();

  int size();

  GlobList getCurrentGlobs();

  void addListener(GlobRepeatListener listener);

  void removeListener(GlobRepeatListener listener);

  void clear();

  void refresh();
}

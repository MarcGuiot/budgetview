package org.globsframework.model.format;

import org.globsframework.core.model.format.*;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.utils.EmptyGlobStringifier;

import java.util.Comparator;

public interface GlobStringifier {
  String toString(Glob glob, GlobRepository repository);

  Comparator<Glob> getComparator(GlobRepository repository);
}

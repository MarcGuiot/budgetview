package org.globsframework.model.utils;

import org.globsframework.core.model.utils.*;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;

public interface GlobListMatcher {
  boolean matches(GlobList list, GlobRepository repository);
}

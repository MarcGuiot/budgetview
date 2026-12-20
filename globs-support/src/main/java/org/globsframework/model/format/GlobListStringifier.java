package org.globsframework.model.format;

import org.globsframework.core.model.format.*;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;

public interface GlobListStringifier {
  String toString(GlobList list, GlobRepository repository);
}

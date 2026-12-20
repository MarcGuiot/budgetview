package org.globsframework.gui;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;

public interface GlobSelection {

  GlobType[] getRelevantTypes();

  boolean isRelevantForType(GlobType type);

  GlobList getAll(GlobType type);

  Glob findFirst(GlobType type);
}

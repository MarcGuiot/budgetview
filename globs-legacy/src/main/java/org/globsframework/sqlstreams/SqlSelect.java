package org.globsframework.sqlstreams;

import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.streams.GlobStream;
import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.globsframework.core.utils.exceptions.TooManyItems;

public interface SqlSelect {
  GlobStream getStream();

  GlobList getList();

  Glob getUnique() throws ItemNotFound, TooManyItems;

  void close();
}

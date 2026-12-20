package org.globsframework.sqlstreams.accessors;

import org.globsframework.core.streams.accessors.LongAccessor;

public class LongSqlAccessor extends SqlAccessor implements LongAccessor {

  public Long getLong() {
    return getSqlStream().getLong(getIndex());
  }

  public long getValue() {
    return getLong();
  }

  public Object getObjectValue() {
    return getLong();
  }
}

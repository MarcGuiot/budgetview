package org.globsframework.sqlstreams.accessors;

import org.globsframework.core.streams.accessors.IntegerAccessor;

public class IntegerSqlAccessor extends SqlAccessor implements IntegerAccessor {

  public Integer getInteger() {
    return getSqlStream().getInteger(getIndex());
  }

  public int getValue() {
    return getInteger();
  }

  public Object getObjectValue() {
    return getInteger();
  }
}

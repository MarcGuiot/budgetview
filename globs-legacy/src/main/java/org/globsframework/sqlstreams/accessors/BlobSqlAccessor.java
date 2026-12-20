package org.globsframework.sqlstreams.accessors;

import org.globsframework.core.streams.accessors.BytesAccessor;

public class BlobSqlAccessor extends SqlAccessor implements BytesAccessor {
  public Object getObjectValue() {
    return getValue();
  }

  public byte[] getValue() {
    return getSqlStream().getBytes(getIndex());
  }
}

package org.globsframework.sqlstreams;

import org.globsframework.core.model.FieldValues;

public interface SqlCreateRequest extends SqlRequest {
  FieldValues getLastGeneratedIds();
}

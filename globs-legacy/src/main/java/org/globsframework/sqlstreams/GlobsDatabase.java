package org.globsframework.sqlstreams;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.GlobType;

public interface GlobsDatabase {

  SqlConnection connect();

  String getTableName(GlobType globType);

  String getColumnName(Field field);
}

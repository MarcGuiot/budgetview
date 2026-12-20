package org.globsframework.sqlstreams.utils;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.sqlstreams.SqlCreateBuilder;
import org.globsframework.sqlstreams.SqlConnection;
import org.globsframework.sqlstreams.SqlRequest;
import org.globsframework.core.streams.accessors.Accessor;
import org.globsframework.sqlstreams.exceptions.GlobsSqlException;

import java.util.*;

public class MultiCreateBuilder {
  private Map<GlobType, SqlCreateBuilder> createBuilders;

  public MultiCreateBuilder(SqlConnection sqlConnection, Collection<GlobType> globTypes) {
    createBuilders = new HashMap<GlobType, SqlCreateBuilder>(globTypes.size());
    for (GlobType globType : globTypes) {
      createBuilders.put(globType, sqlConnection.startCreate(globType));
    }
  }

  // Sans cette variante, un Accessor passait par setValue(Field, Object) et était pris pour la valeur elle-même.
  public MultiCreateBuilder setValue(Field field, Accessor accessor) {
    createBuilders.get(field.getGlobType()).setValue(field, accessor);
    return this;
  }

  public MultiCreateBuilder setValue(Field field, Object value) {
    createBuilders.get(field.getGlobType()).setValue(field, value);
    return this;
  }

  public SqlRequest getRequest() {
    return new MultiSqlRequest(createBuilders);
  }

  public void run() throws GlobsSqlException {
    getRequest().execute();
  }

  static private class MultiSqlRequest implements SqlRequest {
    private Collection<SqlRequest> sqlRequests;

    public MultiSqlRequest(Map<GlobType, SqlCreateBuilder> createBuilders) {
      sqlRequests = new ArrayList<SqlRequest>(createBuilders.size());
      for (SqlCreateBuilder builder : createBuilders.values()) {
        sqlRequests.add(builder.getRequest());
      }
    }

    public int execute() throws GlobsSqlException {
      int result = 0;
      for (SqlRequest sqlRequest : sqlRequests) {
        result += sqlRequest.execute();
      }
      return result;
    }

    public void close() {
      for (SqlRequest request : sqlRequests) {
        request.close();
      }
    }
  }
}

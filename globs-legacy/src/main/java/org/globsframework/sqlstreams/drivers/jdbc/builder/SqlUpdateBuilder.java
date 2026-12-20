package org.globsframework.sqlstreams.drivers.jdbc.builder;

import org.globsframework.streams.accessors.utils.*;
import org.globsframework.streams.accessors.*;
import org.globsframework.core.streams.accessors.utils.ValueDateTimeAccessor;
import java.time.ZonedDateTime;
import java.time.LocalDate;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.sqlstreams.GlobsDatabase;
import org.globsframework.sqlstreams.SqlRequest;
import org.globsframework.sqlstreams.constraints.Constraint;
import org.globsframework.sqlstreams.drivers.jdbc.impl.BlobUpdater;
import org.globsframework.sqlstreams.drivers.jdbc.request.JdbcUpdateRequest;
import org.globsframework.sqlstreams.exceptions.GlobsSqlException;
import org.globsframework.core.streams.accessors.*;
import org.globsframework.core.streams.accessors.utils.*;
import org.globsframework.core.utils.exceptions.InvalidState;

import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

public class SqlUpdateBuilder implements org.globsframework.sqlstreams.SqlUpdateBuilder {
  private Map<Field, Accessor> accessors = new HashMap<Field, Accessor>();
  private Connection connection;
  private GlobType globType;
  private GlobsDatabase db;
  private Constraint constraint;
  private BlobUpdater blobUpdater;

  public SqlUpdateBuilder(Connection connection, GlobType globType, GlobsDatabase db,
                          Constraint constraint, BlobUpdater blobUpdater) {
    this.blobUpdater = blobUpdater;
    this.connection = connection;
    this.globType = globType;
    this.db = db;
    this.constraint = constraint;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder setAll(GlobAccessor accessor) {
    for (Field field : globType.getFields()) {
      accessors.put(field, new GlobFieldAccessor(field, accessor));
    }
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder setValue(Field field, final Object value) {
    field.safeVisit(new FieldVisitor() {
      public void visitInteger(IntegerField field) throws Exception {
        set(field, (Integer)value);
      }

      public void visitLong(LongField field) throws Exception {
        set(field, (Long)value);
      }

      public void visitDouble(DoubleField field) throws Exception {
        set(field, (Double)value);
      }

      public void visitString(StringField field) throws Exception {
        set(field, (String)value);
      }

      public void visitDate(DateField field) throws Exception {
        set(field, (LocalDate)value);
      }

      public void visitBoolean(BooleanField field) throws Exception {
        set(field, (Boolean)value);
      }

      public void visitDateTime(DateTimeField field) throws Exception {
        set(field, (ZonedDateTime)value);
      }

      public void visitBytes(BytesField field) throws Exception {
        set(field, (byte[])value);
      }

      public void visitLink(LinkField field) throws Exception {
        set(field, (Integer)value);
      }
    });
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder setValue(Field field, Accessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(IntegerField field, IntegerAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(IntegerField field, Integer value) {
    return set(field, new ValueIntegerAccessor(value));
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(LongField field, LongAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(LongField field, Long value) {
    return set(field, new ValueLongAccessor(value));
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(DoubleField field, DoubleAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(DoubleField field, Double value) {
    return set(field, new ValueDoubleAccessor(value));
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(DateField field, DateAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(DateField field, LocalDate value) {
    return set(field, new ValueDateAccessor(value));
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(DateTimeField field, ZonedDateTime value) {
    return set(field, new ValueDateTimeAccessor(value));
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(DateTimeField field, DateTimeAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(StringField field, StringAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(StringField field, String value) {
    return set(field, new ValueStringAccessor(value));
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(BooleanField field, BooleanAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(BooleanField field, Boolean value) {
    return set(field, new ValueBooleanAccessor(value));
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(BytesField field, byte[] value) {
    return set(field, new ValueBytesAccessor(value));
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(BytesField field, BytesAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(LinkField field, IntegerAccessor accessor) {
    accessors.put(field, accessor);
    return this;
  }

  public org.globsframework.sqlstreams.SqlUpdateBuilder set(LinkField field, Integer value) {
    return set(field, new ValueIntegerAccessor(value));
  }

  public SqlRequest getRequest() throws InvalidState {
    try {
      return new JdbcUpdateRequest(globType, constraint, accessors, connection, db, blobUpdater);
    }
    finally {
      accessors.clear();
    }
  }

  public int run() throws GlobsSqlException {
    return getRequest().execute();
  }
}

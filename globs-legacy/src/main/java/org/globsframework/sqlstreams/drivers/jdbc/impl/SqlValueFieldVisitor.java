package org.globsframework.sqlstreams.drivers.jdbc.impl;

import java.time.ZonedDateTime;
import java.time.LocalDate;
import org.globsframework.core.metamodel.fields.*;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.Date;

public class SqlValueFieldVisitor implements FieldVisitor {
  private PreparedStatement preparedStatement;
  private BlobUpdater blobUpdater;
  private Object value;
  private int index;

  public SqlValueFieldVisitor(PreparedStatement preparedStatement, BlobUpdater blobUpdater) {
    this.preparedStatement = preparedStatement;
    this.blobUpdater = blobUpdater;
  }

  public void setValue(Object value, int index) {
    this.value = value;
    this.index = index;
  }

  public void visitInteger(IntegerField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.INTEGER);
    }
    else {
      preparedStatement.setInt(index, (Integer)value);
    }
  }

  public void visitLink(LinkField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.INTEGER);
    }
    else {
      preparedStatement.setInt(index, (Integer)value);
    }
  }

  public void visitLong(LongField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.BIGINT);
    }
    else {
      preparedStatement.setLong(index, (Long)value);
    }
  }

  public void visitDouble(DoubleField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.DOUBLE);
    }
    else {
      preparedStatement.setDouble(index, (Double)value);
    }
  }

  public void visitString(StringField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.VARCHAR);
    }
    else {
      preparedStatement.setString(index, (String)value);
    }
  }

  public void visitDate(DateField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.DATE);
    }
    else {
      preparedStatement.setDate(index, java.sql.Date.valueOf((LocalDate)value));
    }
  }

  public void visitBoolean(BooleanField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.BOOLEAN);
    }
    else {
      preparedStatement.setBoolean(index, (Boolean)value);
    }
  }

  public void visitDateTime(DateTimeField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.TIMESTAMP);
    }
    else {
      preparedStatement.setTimestamp(index, Timestamp.from(((ZonedDateTime)value).toInstant()));
    }
  }

  public void visitBytes(BytesField field) throws Exception {
    if (value == null) {
      preparedStatement.setNull(index, Types.BLOB);
    }
    else {
      blobUpdater.setBlob(preparedStatement, index, ((byte[])value));
    }
  }
}

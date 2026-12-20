package org.globsframework.sqlstreams.accessors;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.globsframework.core.streams.accessors.DateTimeAccessor;


public class TimestampSqlAccessor extends SqlAccessor implements DateTimeAccessor {

  public ZonedDateTime getDateTime() {
    java.sql.Timestamp timestamp = getSqlStream().getTimeStamp(getIndex());
    return timestamp == null ? null : timestamp.toInstant().atZone(ZoneId.systemDefault());
  }

  public Object getObjectValue() {
    return getDateTime();
  }
}

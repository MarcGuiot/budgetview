package org.globsframework.sqlstreams.accessors;

import org.globsframework.utils.Dates;
import java.time.LocalDate;
import org.globsframework.core.streams.accessors.DateAccessor;

import java.util.Date;

public class DateSqlAccessor extends SqlAccessor implements DateAccessor {

  public LocalDate getDate() {
    return Dates.toLocalDate(getSqlStream().getDate(getIndex()));
  }

  public Object getObjectValue() {
    return getDate();
  }
}

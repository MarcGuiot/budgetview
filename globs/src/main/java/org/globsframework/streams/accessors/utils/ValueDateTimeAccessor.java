package org.globsframework.streams.accessors.utils;

import org.globsframework.streams.accessors.DateTimeAccessor;

import java.time.ZonedDateTime;

public class ValueDateTimeAccessor implements DateTimeAccessor {
  private ZonedDateTime value;

  public ValueDateTimeAccessor() {
  }

  public ValueDateTimeAccessor(ZonedDateTime value) {
    this.value = value;
  }

  public void setValue(ZonedDateTime value) {
    this.value = value;
  }

  public ZonedDateTime getDateTime() {
    return value;
  }

  public Object getObjectValue() {
    return value;
  }
}

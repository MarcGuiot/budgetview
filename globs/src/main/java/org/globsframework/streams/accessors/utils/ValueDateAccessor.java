package org.globsframework.streams.accessors.utils;

import org.globsframework.streams.accessors.DateAccessor;

import java.time.LocalDate;

public class ValueDateAccessor implements DateAccessor {
  private LocalDate value;

  public ValueDateAccessor() {
  }

  public ValueDateAccessor(LocalDate value) {
    this.value = value;
  }

  public void setValue(LocalDate value) {
    this.value = value;
  }

  public LocalDate getDate() {
    return value;
  }

  public Object getObjectValue() {
    return value;
  }
}

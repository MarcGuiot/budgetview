package org.globsframework.model;

import java.time.LocalDate;
import org.globsframework.metamodel.Field;
import org.globsframework.metamodel.GlobType;
import org.globsframework.metamodel.fields.BooleanField;
import org.globsframework.metamodel.fields.DateField;
import org.globsframework.metamodel.fields.DoubleField;
import org.globsframework.metamodel.fields.IntegerField;
import org.globsframework.model.impl.FourFieldKey;
import org.globsframework.model.impl.ThreeFieldKey;
import org.globsframework.model.impl.TwoFieldKey;
import org.globsframework.utils.exceptions.ItemNotFound;

import java.util.Date;

public abstract class Key implements FieldValues {
  public abstract GlobType getGlobType();


  public Boolean get(BooleanField field, boolean defaultIfNull) {
    Boolean value = get(field);
    if (value == null) {
      return defaultIfNull;
    }
    return value;
  }

  public LocalDate get(DateField field, LocalDate valueIfNull) throws ItemNotFound {
    LocalDate value = get(field);
    if (value == null) {
      return valueIfNull;
    }
    return value;
  }

  public Double get(DoubleField field, double valueIfNull) throws ItemNotFound {
    Double value = get(field);
    if (value == null) {
      return valueIfNull;
    }
    return value;
  }

  public int get(IntegerField field, int valueIfNull) throws ItemNotFound {
    Integer value = get(field);
    return value == null ? valueIfNull : value;
  }

  protected final void checkIsKeyField(Field field) {
    if (!contains(field)) {
      throw new ItemNotFound("'" + field.getName() + "' is not a key of type " + getGlobType().getName());
    }
  }
}

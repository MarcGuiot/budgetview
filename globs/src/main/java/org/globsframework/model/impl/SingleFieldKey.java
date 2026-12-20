package org.globsframework.model.impl;

import java.time.ZonedDateTime;
import java.time.LocalDate;
import org.globsframework.metamodel.Field;
import org.globsframework.metamodel.GlobType;
import org.globsframework.metamodel.fields.*;
import org.globsframework.model.FieldValue;
import org.globsframework.model.FieldValues;
import org.globsframework.model.Key;
import org.globsframework.utils.Utils;
import org.globsframework.utils.exceptions.InvalidParameter;
import org.globsframework.utils.exceptions.ItemNotFound;
import org.globsframework.utils.exceptions.MissingInfo;

import java.util.Arrays;
import java.util.Date;

public class SingleFieldKey extends Key {

  private Object value;
  private Field keyField;
  private int hashCode = 0;

  public SingleFieldKey(Field field, Object value) throws MissingInfo {
    checkValue(field, value);
    this.keyField = field;
    this.keyField.checkValue(value);
    this.value = value;
  }

  static void checkValue(Field field, Object value) throws MissingInfo {
    if (value == null) {
      throw new MissingInfo("Field '" + field.getName() +
                            "' missing (should not be NULL) for identifying a Glob of type: " + field.getGlobType().getName());
    }
  }

  public SingleFieldKey(GlobType type, Object value) throws InvalidParameter {
    this(getKeyField(type), value);
  }

  private static Field getKeyField(GlobType type) throws InvalidParameter {
    Field[] keyFields = type.getKeyFields();
    if (keyFields.length != 1) {
      throw new InvalidParameter("Cannot use a single field key for type " + type + " - " +
                                 "key fields=" + Arrays.toString(keyFields));
    }
    return keyFields[0];
  }

  public GlobType getGlobType() {
    return keyField.getGlobType();
  }

  public void apply(FieldValues.Functor functor) throws Exception {
    functor.process(keyField, value);
  }

  public boolean contains(Field field) {
    return keyField.equals(field);
  }

  public void safeApply(FieldValues.Functor functor) {
    try {
      functor.process(keyField, value);
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public int size() {
    return 1;
  }

  public byte[] get(BytesField field) {
    checkIsKeyField(field);
    return (byte[])value;
  }

  public Boolean get(BooleanField field) {
    checkIsKeyField(field);
    return (Boolean)value;
  }

  public boolean isTrue(BooleanField field) {
    return Boolean.TRUE.equals(get(field));
  }

  public LocalDate get(DateField field) {
    checkIsKeyField(field);
    return (LocalDate)value;
  }

  public Double get(DoubleField field) {
    checkIsKeyField(field);
    return (Double)value;
  }

  public Object getValue(Field field) {
    checkIsKeyField(field);
    return value;
  }

  public Integer get(IntegerField field) {
    checkIsKeyField(field);
    return (Integer)value;
  }

  public Integer get(LinkField field) {
    return get((IntegerField)field);
  }

  public Long get(LongField field) {
    checkIsKeyField(field);
    return (Long)value;
  }

  public String get(StringField field) {
    checkIsKeyField(field);
    return (String)value;
  }

  public ZonedDateTime get(DateTimeField field) {
    checkIsKeyField(field);
    return (ZonedDateTime)value;
  }

  // optimized - do not use generated code
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null) {
      return false;
    }
    if (o.getClass().equals(SingleFieldKey.class)) {
      SingleFieldKey otherSingleFieldKey = (SingleFieldKey)o;
      return otherSingleFieldKey.keyField.equals(keyField) &&
             Utils.equal(otherSingleFieldKey.value, value);
    }

    if (!Key.class.isAssignableFrom(o.getClass())) {
      return false;
    }
    Key otherKey = (Key)o;
    return keyField.getGlobType().equals(otherKey.getGlobType())
           && Utils.equal(value, otherKey.getValue(keyField));
  }

  // optimized - do not use generated code
  // Même formule que CompositeKey et les clés à 2, 3 ou 4 champs (changée pour elles en 2015,
  // 24c8bf275) : equals() accepte toute Key de même contenu, le hashCode doit donc concorder.
  public int hashCode() {
    if (hashCode == 0) {
      int result = 31 * getGlobType().hashCode() + (value != null ? value.hashCode() : 0);
      hashCode = (result == 0) ? 23 : result;
    }
    return hashCode;
  }

  public FieldValue[] toArray() {
    return new FieldValue[]{
      new FieldValue(keyField, value),
    };
  }

  public String toString() {
    return getGlobType().getName() + "[" + keyField.getName() + "=" + value + "]";
  }
}

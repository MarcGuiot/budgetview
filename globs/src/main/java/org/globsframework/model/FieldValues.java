package org.globsframework.model;

import java.time.ZonedDateTime;
import java.time.LocalDate;
import org.globsframework.metamodel.Field;
import org.globsframework.metamodel.fields.*;
import org.globsframework.utils.exceptions.ItemNotFound;

import java.util.Date;

public interface FieldValues {

  Object getValue(Field field) throws ItemNotFound;

  Double get(DoubleField field) throws ItemNotFound;

  Double get(DoubleField field, double valueIfNull) throws ItemNotFound;

  LocalDate get(DateField field) throws ItemNotFound;

  LocalDate get(DateField field, LocalDate valueIfNull) throws ItemNotFound;

  ZonedDateTime get(DateTimeField field) throws ItemNotFound;

  Integer get(IntegerField field) throws ItemNotFound;

  int get(IntegerField field, int valueIfNull) throws ItemNotFound;

  Integer get(LinkField field) throws ItemNotFound;

  String get(StringField field) throws ItemNotFound;

  Boolean get(BooleanField field) throws ItemNotFound;

  Boolean get(BooleanField field, boolean defaultIfNull);

  boolean isTrue(BooleanField field) throws ItemNotFound;

  Long get(LongField field) throws ItemNotFound;

  byte[] get(BytesField field) throws ItemNotFound;

  boolean contains(Field field);

  int size();

  void apply(Functor functor) throws Exception;

  void safeApply(Functor functor);

  FieldValue[] toArray();

  interface Functor {
    void process(Field field, Object value) throws Exception;
  }

  FieldValues EMPTY = new FieldValues() {
    public boolean contains(Field field) {
      return false;
    }

    public int size() {
      return 0;
    }

    public void apply(Functor functor) throws Exception {
    }

    public void safeApply(Functor functor) {
    }

    public Double get(DoubleField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public Double get(DoubleField field, double valueIfNull) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public LocalDate get(DateField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public LocalDate get(DateField field, LocalDate valueIfNull) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public ZonedDateTime get(DateTimeField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public Integer get(IntegerField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public int get(IntegerField field, int valueIfNull) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public Integer get(LinkField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public String get(StringField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public Boolean get(BooleanField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public Boolean get(BooleanField field, boolean defaultIfNull) {
      throw new ItemNotFound(field.getName());
    }

    public boolean isTrue(BooleanField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public Object getValue(Field field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public Long get(LongField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public byte[] get(BytesField field) throws ItemNotFound {
      throw new ItemNotFound(field.getName());
    }

    public FieldValue[] toArray() {
      return new FieldValue[0];
    }
  };
}

package org.globsframework.metamodel;

import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.MultiFieldNotUniqueIndex;
import org.globsframework.sql.index.MultiFieldUniqueIndex;
import org.globsframework.sql.index.NotUniqueIndex;
import org.globsframework.sql.index.UniqueIndex;

public class DummyObjectIndex {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static DoubleField VALUE;
  public static IntegerField VALUE_1;
  public static IntegerField VALUE_2;
  public static DateField DATE;

  public static StringField NAME;

  public static StringField UNIQUE_NAME;

  public static MultiFieldNotUniqueIndex VALUES_INDEX;
  public static MultiFieldUniqueIndex VALUES_AND_NAME_INDEX;
  public static UniqueIndex UNIQUE_NAME_INDEX;
  public static NotUniqueIndex DATE_INDEX;


  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dummyObjectIndex");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    VALUE = builder.declareDoubleField("value");
    VALUE_1 = builder.declareIntegerField("value1");
    VALUE_2 = builder.declareIntegerField("value2");
    DATE = builder.declareDateField("date");
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    UNIQUE_NAME = builder.declareStringField("uniqueName");
    builder.addAnnotation(DbIndex.notUnique("VALUES_INDEX", VALUE_1, VALUE_2));
    builder.addAnnotation(DbIndex.unique("VALUES_AND_NAME_INDEX", VALUE_1, VALUE_2, NAME));
    builder.addAnnotation(DbIndex.unique("UNIQUE_NAME_INDEX", UNIQUE_NAME));
    builder.addAnnotation(DbIndex.notUnique("DATE_INDEX", DATE));
    TYPE = builder.build();
    VALUES_INDEX = (MultiFieldNotUniqueIndex) DbIndex.findIndex(TYPE, "VALUES_INDEX");
    VALUES_AND_NAME_INDEX = (MultiFieldUniqueIndex) DbIndex.findIndex(TYPE, "VALUES_AND_NAME_INDEX");
    UNIQUE_NAME_INDEX = (UniqueIndex) DbIndex.findIndex(TYPE, "UNIQUE_NAME_INDEX");
    DATE_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "DATE_INDEX");

  }
}
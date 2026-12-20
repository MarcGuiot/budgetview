package org.globsframework.metamodel;

import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.annotations.*;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.metamodel.annotations.AutoIncrement;

public class DummyObjectWithDefaultValues {
  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  @DefaultInteger(7)
  public static IntegerField INTEGER;

  @DefaultLong(5l)
  public static LongField LONG;

  @DefaultDouble(3.14159265)
  public static DoubleField DOUBLE;

  @DefaultBoolean(true)
  public static BooleanField BOOLEAN;

  @DefaultDate()
  public static DateField DATE;

  @DefaultDate()
  public static DateTimeField TIMESTAMP;

  @Target(DummyObject.class)
  @DefaultInteger(1)
  public static LinkField LINK;

  @DefaultString("Hello")
  public static StringField STRING;

  static {
    GlobTypeLoader.init(DummyObjectWithDefaultValues.class);
  }
}

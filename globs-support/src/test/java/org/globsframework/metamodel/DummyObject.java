package org.globsframework.metamodel;

import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.index.NotUniqueIndex;
import org.globsframework.core.metamodel.index.UniqueIndex;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.metamodel.annotations.AutoIncrement;

public class DummyObject {

  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  @NamingField
  public static StringField NAME;

  public static DoubleField VALUE;
  public static IntegerField COUNTER;
  public static BooleanField PRESENT;
  public static DateField DATE;
  public static DateTimeField TIMESTAMP;
  public static BytesField PASSWORD;

  @Target(DummyObject.class)
  public static LinkField LINK;

  @Target(DummyObject2.class)
  public static LinkField LINK2;

  public static NotUniqueIndex DATE_INDEX;

  static {
    GlobTypeLoader loader = GlobTypeLoader.init(DummyObject.class);
    loader.defineNonUniqueIndex(DATE_INDEX, DATE);
  }
}
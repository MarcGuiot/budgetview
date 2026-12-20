package org.globsframework.metamodel;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.annotations.DefaultLong;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.DefaultString;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.*;

public class DummyObjectWithDefaultValues {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField INTEGER;

  public static LongField LONG;

  public static DoubleField DOUBLE;

  public static BooleanField BOOLEAN;

  public static DateField DATE;

  public static DateTimeField TIMESTAMP;

  public static IntegerField LINK;
  public static DirectLink LINK_LINK;

  public static StringField STRING;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dummyObjectWithDefaultValues");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    INTEGER = builder.declareIntegerField("integer", DefaultInteger.create(7));
    LONG = builder.declareLongField("long", DefaultLong.create(5L));
    DOUBLE = builder.declareDoubleField("double", DefaultDouble.create(3.14159265));
    BOOLEAN = builder.declareBooleanField("boolean", DefaultBoolean.create(true));
    DATE = builder.declareDateField("date"); // @DefaultDate (aujourd'hui) : pas d'équivalent dans le Globs public
    TIMESTAMP = builder.declareDateTimeField("timestamp");
    LINK = builder.declareIntegerField("link", DefaultInteger.create(1));
    STRING = builder.declareStringField("string", DefaultString.create("Hello"));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        LINK_LINK = Links.first(LINK_LINK, linkModel.getDirectLinkBuilder(null, "link", false).add(LINK, DummyObject.ID).publish());
    });
    TYPE = builder.build();
  }
}

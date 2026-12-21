package org.globsframework.metamodel;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.NotUniqueIndex;
import org.globsframework.sql.index.UniqueIndex;

public class DummyObject {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static DoubleField VALUE;
  public static IntegerField COUNTER;
  public static BooleanField PRESENT;
  public static DateField DATE;
  public static DateTimeField TIMESTAMP;
  public static BytesField PASSWORD;

  public static IntegerField LINK;
  public static DirectLink LINK_LINK;

  public static IntegerField LINK2;
  public static DirectLink LINK2_LINK;

  public static NotUniqueIndex DATE_INDEX;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dummyObject");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    VALUE = builder.declareDoubleField("value");
    COUNTER = builder.declareIntegerField("counter");
    PRESENT = builder.declareBooleanField("present");
    DATE = builder.declareDateField("date");
    TIMESTAMP = builder.declareDateTimeField("timestamp");
    PASSWORD = builder.declareBytesField("password");
    LINK = builder.declareIntegerField("link");
    LINK2 = builder.declareIntegerField("link2");
    builder.addAnnotation(DbIndex.notUnique("DATE_INDEX", DATE));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        LINK_LINK = Links.first(LINK_LINK, linkModel.getDirectLinkBuilder(null, "link", false).add(LINK, DummyObject.ID).publish());
        LINK2_LINK = Links.first(LINK2_LINK, linkModel.getDirectLinkBuilder(null, "link2", false).add(LINK2, DummyObject2.ID).publish());
    });
    TYPE = builder.build();
    DATE_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "DATE_INDEX");
  }
}
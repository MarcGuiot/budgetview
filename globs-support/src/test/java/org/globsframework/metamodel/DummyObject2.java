package org.globsframework.metamodel;

import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.metamodel.fields.DoubleField;

public class DummyObject2 {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField LABEL;

  public static DoubleField VALUE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dummyObject2");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LABEL = builder.declareStringField("label");
    VALUE = builder.declareDoubleField("value", DoublePrecision.create(4));
    TYPE = builder.build();
  }
}

package org.globsframework.metamodel;

import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;

public class DummyObjectWithCompositeKey {

  public static GlobType TYPE;

  public static IntegerField ID1;
  public static IntegerField ID2;

  public static StringField NAME;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dummyObjectWithCompositeKey");
    ID1 = builder.declareIntegerField("id1", KeyField.ZERO);
    ID2 = builder.declareIntegerField("id2", KeyField.ONE);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    TYPE = builder.build();
  }
}

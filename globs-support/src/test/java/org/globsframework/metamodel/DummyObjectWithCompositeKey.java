package org.globsframework.metamodel;

import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class DummyObjectWithCompositeKey {

  public static GlobType TYPE;

  @Key
  public static IntegerField ID1;
  @Key
  public static IntegerField ID2;

  @NamingField
  public static StringField NAME;

  static {
    GlobTypeLoader.init(DummyObjectWithCompositeKey.class);
  }
}

package org.globsframework.metamodel;

import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class DummyObjectWithStringKey {
  public static GlobType TYPE;

  @Key
  public static StringField ID;

  static {
    GlobTypeLoader.init(DummyObjectWithStringKey.class);
  }
}

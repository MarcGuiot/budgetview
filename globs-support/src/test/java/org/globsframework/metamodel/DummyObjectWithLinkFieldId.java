package org.globsframework.metamodel;

import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.LinkField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class DummyObjectWithLinkFieldId {
  public static GlobType TYPE;

  @Key
  @Target(DummyObject.class)
  public static LinkField LINK;

  static {
    GlobTypeLoader.init(DummyObjectWithLinkFieldId.class);
  }
}

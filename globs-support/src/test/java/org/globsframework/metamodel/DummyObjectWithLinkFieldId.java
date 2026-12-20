package org.globsframework.metamodel;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.*; import org.globsframework.core.metamodel.links.Link; import org.globsframework.core.metamodel.fields.Field;

public class DummyObjectWithLinkFieldId {
  public static GlobType TYPE;

  public static IntegerField LINK;
  public static DirectLink LINK_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dummyObjectWithLinkFieldId");
    LINK = builder.declareIntegerField("link", KeyField.ZERO);
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        LINK_LINK = Links.first(LINK_LINK, linkModel.getDirectLinkBuilder(null, "link", false).add(LINK, DummyObject.ID).publish());
    });
    TYPE = builder.build();
  }
}

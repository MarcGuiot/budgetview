package org.globsframework.metamodel;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;

public class DummyObjectWithLinks {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField TARGET_ID_1;
  public static IntegerField TARGET_ID_2;

  public static IntegerField PARENT_ID;
  public static IntegerField SIBLING_ID;

  public static DirectLink COMPOSITE_LINK;

  // Était @ContainmentLink : le Globs public n'a pas d'annotation de lien.
  public static DirectLink PARENT_LINK;

  public static DirectLink SIBLING_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dummyObjectWithLinks");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TARGET_ID_1 = builder.declareIntegerField("targetId1");
    TARGET_ID_2 = builder.declareIntegerField("targetId2");
    PARENT_ID = builder.declareIntegerField("parentId");
    SIBLING_ID = builder.declareIntegerField("siblingId");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
      COMPOSITE_LINK = COMPOSITE_LINK != null ? COMPOSITE_LINK :
                       linkModel.getDirectLinkBuilder(null, "compositeLink")
                         .add(TARGET_ID_1, DummyObjectWithCompositeKey.ID1)
                         .add(TARGET_ID_2, DummyObjectWithCompositeKey.ID2)
                         .publish();
      PARENT_LINK = PARENT_LINK != null ? PARENT_LINK :
                    linkModel.getDirectLinkBuilder(null, "parentLink").add(PARENT_ID, DummyObject.ID).publish();
      SIBLING_LINK = SIBLING_LINK != null ? SIBLING_LINK :
                     linkModel.getDirectLinkBuilder(null, "siblingLink").add(SIBLING_ID, DummyObjectWithLinks.ID).publish();
    });
    TYPE = builder.build();
  }
}

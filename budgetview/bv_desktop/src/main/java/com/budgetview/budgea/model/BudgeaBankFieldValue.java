package com.budgetview.budgea.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;

public class BudgeaBankFieldValue {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField FIELD;
  public static DirectLink FIELD_LINK;

  public static StringField LABEL;

  public static StringField VALUE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("budgeaBankFieldValue");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    FIELD = builder.declareIntegerField("field");
    LABEL = builder.declareStringField("label", NamingField.UNIQUE_GLOB);
    VALUE = builder.declareStringField("value");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        FIELD_LINK = Links.first(FIELD_LINK, linkModel.getDirectLinkBuilder(null, "field", false).add(FIELD, BudgeaBankField.ID).publish());
    });
    TYPE = builder.build();
  }
}
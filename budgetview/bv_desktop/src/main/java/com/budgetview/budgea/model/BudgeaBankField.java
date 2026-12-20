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
import org.globsframework.core.model.Glob;

public class BudgeaBankField {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField BANK;
  public static DirectLink BANK_LINK;

  public static StringField REGEX;

  public static StringField NAME;

  public static StringField LABEL;

  public static IntegerField FIELD_TYPE;
  public static DirectLink FIELD_TYPE_LINK;

  public static IntegerField SEQUENCE_INDEX;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("budgeaBankField");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    BANK = builder.declareIntegerField("bank");
    REGEX = builder.declareStringField("regex");
    NAME = builder.declareStringField("name");
    LABEL = builder.declareStringField("label", NamingField.UNIQUE_GLOB);
    FIELD_TYPE = builder.declareIntegerField("type");
    SEQUENCE_INDEX = builder.declareIntegerField("sequenceIndex");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BANK_LINK = Links.first(BANK_LINK, linkModel.getDirectLinkBuilder(null, "bank", false).add(BANK, BudgeaBank.ID).publish());
        FIELD_TYPE_LINK = Links.first(FIELD_TYPE_LINK, linkModel.getDirectLinkBuilder(null, "type", false).add(FIELD_TYPE, BudgeaBankFieldType.ID).publish());
    });
    TYPE = builder.build();
  }

  public static BudgeaBankFieldType getFieldType(Glob field) {
    return BudgeaBankFieldType.get(field.get(FIELD_TYPE));
  }
}
package com.budgetview.budgea.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;

public class BudgeaConnectionValue {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField CONNECTION;
  public static DirectLink CONNECTION_LINK;

  public static IntegerField FIELD;
  public static DirectLink FIELD_LINK;

  public static StringField VALUE;

  public static IntegerField SEQUENCE_INDEX;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("budgeaConnectionValue");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    CONNECTION = builder.declareIntegerField("connection");
    FIELD = builder.declareIntegerField("field");
    VALUE = builder.declareStringField("value");
    SEQUENCE_INDEX = builder.declareIntegerField("sequenceIndex");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        CONNECTION_LINK = Links.first(CONNECTION_LINK, linkModel.getDirectLinkBuilder(null, "connection", false).add(CONNECTION, BudgeaConnection.BANK).publish());
        FIELD_LINK = Links.first(FIELD_LINK, linkModel.getDirectLinkBuilder(null, "field", false).add(FIELD, BudgeaBankField.ID).publish());
    });
    TYPE = builder.build();
  }
}
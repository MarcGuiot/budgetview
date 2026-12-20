package com.budgetview.budgea.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;

public class BudgeaConnection {

  public static GlobType TYPE;

  public static IntegerField BANK;
  public static DirectLink BANK_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("budgeaConnection");
    BANK = builder.declareIntegerField("bank", KeyField.ZERO);
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BANK_LINK = Links.first(BANK_LINK, linkModel.getDirectLinkBuilder(null, "bank", false).add(BANK, BudgeaBank.ID).publish());
    });
    TYPE = builder.build();
  }
}
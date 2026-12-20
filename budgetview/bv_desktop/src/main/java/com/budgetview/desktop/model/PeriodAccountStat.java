package com.budgetview.desktop.model;

import org.globsframework.support.GlobModels;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.model.Account;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class PeriodAccountStat {
  public static GlobType TYPE;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static BooleanField OK;

  public static IntegerField UNCATEGORIZED_COUNT;

  public static IntegerField SEQUENCE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("periodAccountStat");
    ACCOUNT = builder.declareIntegerField("account", KeyField.ZERO);
    OK = builder.declareBooleanField("ok", DefaultBoolean.create(true));
    UNCATEGORIZED_COUNT = builder.declareIntegerField("uncategorizedCount", DefaultInteger.create(0));
    SEQUENCE = builder.declareIntegerField("sequence");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
    });
    TYPE = builder.build();
    GlobModels.publishLinks(TYPE);
  }
}

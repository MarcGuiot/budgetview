package com.budgetview.desktop.model;

import org.globsframework.support.GlobModels;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.model.Account;
import com.budgetview.model.Month;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class AccountStat {
  public static GlobType TYPE;

  public static IntegerField MONTH;
  public static DirectLink MONTH_LINK;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField MIN_ACCOUNT;
  public static DirectLink MIN_ACCOUNT_LINK;

  public static DoubleField BEGIN_POSITION;

  public static DoubleField MIN_POSITION;

  public static DoubleField FUTURE_MIN_POSITION;

  public static DoubleField END_POSITION;

  public static IntegerField ACCOUNT_COUNT;

  public static DoubleField SUMMARY_POSITION_AT_MIN;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("accountStat");
    MONTH = builder.declareIntegerField("month", KeyField.ZERO);
    ACCOUNT = builder.declareIntegerField("account", KeyField.ONE);
    MIN_ACCOUNT = builder.declareIntegerField("minAccount");
    BEGIN_POSITION = builder.declareDoubleField("beginPosition");
    MIN_POSITION = builder.declareDoubleField("minPosition");
    FUTURE_MIN_POSITION = builder.declareDoubleField("futureMinPosition");
    END_POSITION = builder.declareDoubleField("endPosition");
    ACCOUNT_COUNT = builder.declareIntegerField("accountCount", DefaultInteger.create(0));
    SUMMARY_POSITION_AT_MIN = builder.declareDoubleField("summaryPositionAtMin");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", false).add(MONTH, Month.ID).publish());
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
        MIN_ACCOUNT_LINK = Links.first(MIN_ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "minAccount", false).add(MIN_ACCOUNT, Account.ID).publish());
    });
    TYPE = builder.build();
    GlobModels.publishLinks(TYPE);
  }
}

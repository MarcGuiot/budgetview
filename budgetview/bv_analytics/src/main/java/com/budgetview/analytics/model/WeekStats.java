package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class WeekStats {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField NEW_USERS;

  public static IntegerField ACTIVATION_COUNT;

  public static DoubleField ACTIVATION_RATIO;

  public static IntegerField RETENTION_COUNT;

  public static DoubleField RETENTION_RATIO;

  public static IntegerField REVENUE_COUNT;

  public static DoubleField REVENUE_RATIO;

  public static IntegerField NEW_PURCHASES;
  public static IntegerField TOTAL_PAID_ACTIVE_USERS;
  public static IntegerField TOTAL_ACTIVE_USERS;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("weekStats");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NEW_USERS = builder.declareIntegerField("newUsers", DefaultInteger.create(0));
    ACTIVATION_COUNT = builder.declareIntegerField("activationCount", DefaultInteger.create(0));
    ACTIVATION_RATIO = builder.declareDoubleField("activationRatio");
    RETENTION_COUNT = builder.declareIntegerField("retentionCount", DefaultInteger.create(0));
    RETENTION_RATIO = builder.declareDoubleField("retentionRatio");
    REVENUE_COUNT = builder.declareIntegerField("revenueCount", DefaultInteger.create(0));
    REVENUE_RATIO = builder.declareDoubleField("revenueRatio");
    NEW_PURCHASES = builder.declareIntegerField("newPurchases", DefaultInteger.create(0));
    TOTAL_PAID_ACTIVE_USERS = builder.declareIntegerField("totalPaidActiveUsers");
    TOTAL_ACTIVE_USERS = builder.declareIntegerField("totalActiveUsers");
    TYPE = builder.build();
  }
}

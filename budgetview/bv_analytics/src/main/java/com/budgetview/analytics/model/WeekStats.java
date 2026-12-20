package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class WeekStats {

  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  @DefaultInteger(0)
  public static IntegerField NEW_USERS;

  @DefaultInteger(0)
  public static IntegerField ACTIVATION_COUNT;

  public static DoubleField ACTIVATION_RATIO;

  @DefaultInteger(0)
  public static IntegerField RETENTION_COUNT;

  public static DoubleField RETENTION_RATIO;

  @DefaultInteger(0)
  public static IntegerField REVENUE_COUNT;

  public static DoubleField REVENUE_RATIO;

  @DefaultInteger(0)
  public static IntegerField NEW_PURCHASES;
  public static IntegerField TOTAL_PAID_ACTIVE_USERS;
  public static IntegerField TOTAL_ACTIVE_USERS;

  static {
    GlobTypeLoader.init(WeekStats.class);
  }
}

package com.budgetview.desktop.model;

import com.budgetview.model.Account;
import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LinkField;

public class PeriodAccountStat {
  public static GlobType TYPE;

  @Key
  @Target(Account.class)
  public static LinkField ACCOUNT;

  @DefaultBoolean(true)
  public static BooleanField OK;

  @DefaultInteger(0)
  public static IntegerField UNCATEGORIZED_COUNT;

  public static IntegerField SEQUENCE;

  static {
    TypeLoader.init(PeriodAccountStat.class, "periodAccountStat");
  }
}

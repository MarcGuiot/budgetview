package com.budgetview.desktop.model;

import org.globsframework.support.GlobModels;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DoubleField;

public class PeriodBudgetAreaStat {
  public static GlobType TYPE;

  public static IntegerField BUDGET_AREA;
  public static DirectLink BUDGET_AREA_LINK;

  public static DoubleField AMOUNT;

  public static DoubleField PLANNED_AMOUNT;

  public static DoubleField PAST_REMAINING;

  public static DoubleField FUTURE_REMAINING;

  public static DoubleField PAST_OVERRUN;

  public static DoubleField FUTURE_OVERRUN;

  public static DoubleField ABS_SUM_AMOUNT;

  public static BooleanField ACTIVE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("periodBudgetAreaStat");
    BUDGET_AREA = builder.declareIntegerField("budgetArea", KeyField.ZERO);
    AMOUNT = builder.declareDoubleField("amount", DefaultDouble.create(0.0));
    PLANNED_AMOUNT = builder.declareDoubleField("plannedAmount");
    PAST_REMAINING = builder.declareDoubleField("pastRemaining", DefaultDouble.create(0.0));
    FUTURE_REMAINING = builder.declareDoubleField("futureRemaining", DefaultDouble.create(0.0));
    PAST_OVERRUN = builder.declareDoubleField("pastOverrun", DefaultDouble.create(0.0));
    FUTURE_OVERRUN = builder.declareDoubleField("futureOverrun", DefaultDouble.create(0.0));
    ABS_SUM_AMOUNT = builder.declareDoubleField("absSumAmount", DefaultDouble.create(0.0));
    ACTIVE = builder.declareBooleanField("active", DefaultBoolean.create(true));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BUDGET_AREA_LINK = Links.first(BUDGET_AREA_LINK, linkModel.getDirectLinkBuilder(null, "budgetArea", false).add(BUDGET_AREA, BudgetArea.ID).publish());
    });
    TYPE = builder.build();
    GlobModels.publishLinks(TYPE);
  }
}

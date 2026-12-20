package com.budgetview.desktop.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.model.Account;
import com.budgetview.model.Month;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.exceptions.UnexpectedApplicationState;

public class SavingsBudgetStat {
  public static GlobType TYPE;

  public static IntegerField MONTH;
  public static DirectLink MONTH_LINK;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static DoubleField BEGIN_OF_MONTH_POSITION;

  public static DoubleField END_OF_MONTH_POSITION;

  public static DoubleField BALANCE;

  public static DoubleField LAST_KNOWN_ACCOUNT_POSITION;

  public static IntegerField LAST_KNOWN_POSITION_DAY;

  public static DoubleField SAVINGS_IN;

  public static DoubleField SAVINGS_IN_REMAINING;

  public static DoubleField SAVINGS_IN_OVERRUN;

  public static DoubleField SAVINGS_IN_PLANNED;

  public static DoubleField SAVINGS_OUT;

  public static DoubleField SAVINGS_OUT_REMAINING;

  public static DoubleField SAVINGS_OUT_OVERRUN;

  public static DoubleField SAVINGS_OUT_PLANNED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("savingsBudgetStat");
    MONTH = builder.declareIntegerField("month", KeyField.ZERO);
    ACCOUNT = builder.declareIntegerField("account", KeyField.ONE);
    BEGIN_OF_MONTH_POSITION = builder.declareDoubleField("beginOfMonthPosition", DefaultDouble.create(0.0));
    END_OF_MONTH_POSITION = builder.declareDoubleField("endOfMonthPosition", DefaultDouble.create(0.0));
    BALANCE = builder.declareDoubleField("balance", DefaultDouble.create(0.0));
    LAST_KNOWN_ACCOUNT_POSITION = builder.declareDoubleField("lastKnownAccountPosition");
    LAST_KNOWN_POSITION_DAY = builder.declareIntegerField("lastKnownPositionDay");
    SAVINGS_IN = builder.declareDoubleField("savingsIn", DefaultDouble.create(0.0));
    SAVINGS_IN_REMAINING = builder.declareDoubleField("savingsInRemaining", DefaultDouble.create(0.0));
    SAVINGS_IN_OVERRUN = builder.declareDoubleField("savingsInOverrun", DefaultDouble.create(0.0));
    SAVINGS_IN_PLANNED = builder.declareDoubleField("savingsInPlanned", DefaultDouble.create(0.0));
    SAVINGS_OUT = builder.declareDoubleField("savingsOut", DefaultDouble.create(0.0));
    SAVINGS_OUT_REMAINING = builder.declareDoubleField("savingsOutRemaining", DefaultDouble.create(0.0));
    SAVINGS_OUT_OVERRUN = builder.declareDoubleField("savingsOutOverrun", DefaultDouble.create(0.0));
    SAVINGS_OUT_PLANNED = builder.declareDoubleField("savingsOutPlanned", DefaultDouble.create(0.0));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", false).add(MONTH, Month.ID).publish());
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
    });
    TYPE = builder.build();
  }

  public static DoubleField getObserved(BudgetArea budgetArea) {
    switch (budgetArea) {
      case TRANSFER:
        return SAVINGS_IN;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getPlanned(BudgetArea budgetArea) {
    switch (budgetArea) {
      case TRANSFER:
        return SAVINGS_IN_PLANNED;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getRemaining(BudgetArea budgetArea) {
    switch (budgetArea) {
      case TRANSFER:
        return SAVINGS_IN_REMAINING;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getOverrun(BudgetArea budgetArea) {
    switch (budgetArea) {
      case TRANSFER:
        return SAVINGS_IN_OVERRUN;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static Glob findSummary(int monthId, GlobRepository repository) {
    return repository.find(KeyBuilder.create(MONTH, monthId,
                                                               ACCOUNT, Account.SAVINGS_SUMMARY_ACCOUNT_ID));
  }

  public static Glob find(int monthId, int savingsAccountId, GlobRepository repository) {
    return repository.find(KeyBuilder.create(MONTH, monthId,
                                                               ACCOUNT, savingsAccountId));
  }
}
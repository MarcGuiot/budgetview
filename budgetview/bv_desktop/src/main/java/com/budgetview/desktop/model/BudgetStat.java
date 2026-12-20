package com.budgetview.desktop.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.model.Month;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.utils.exceptions.UnexpectedApplicationState;

public class BudgetStat {
  public static GlobType TYPE;

  public static IntegerField MONTH;
  public static DirectLink MONTH_LINK;

  public static DoubleField MONTH_BALANCE;

  public static DoubleField INCOME;

  public static DoubleField INCOME_POSITIVE_REMAINING;

  public static DoubleField INCOME_NEGATIVE_REMAINING;

  public static DoubleField INCOME_PLANNED;

  public static DoubleField INCOME_SUMMARY;

  public static DoubleField INCOME_POSITIVE_OVERRUN;

  public static DoubleField INCOME_NEGATIVE_OVERRUN;

  public static DoubleField EXPENSE;

  public static DoubleField EXPENSE_REMAINING;

  public static DoubleField EXPENSE_OVERRUN;

  public static DoubleField EXPENSE_PLANNED;

  public static DoubleField EXPENSE_SUMMARY;

  public static DoubleField RECURRING;

  public static DoubleField RECURRING_POSITIVE_REMAINING;

  public static DoubleField RECURRING_NEGATIVE_REMAINING;

  public static DoubleField RECURRING_PLANNED;

  public static DoubleField RECURRING_SUMMARY;

  public static DoubleField RECURRING_POSITIVE_OVERRUN;

  public static DoubleField RECURRING_NEGATIVE_OVERRUN;

  public static DoubleField VARIABLE;

  public static DoubleField VARIABLE_POSITIVE_REMAINING;

  public static DoubleField VARIABLE_NEGATIVE_REMAINING;

  public static DoubleField VARIABLE_PLANNED;

  public static DoubleField VARIABLE_SUMMARY;

  public static DoubleField VARIABLE_POSITIVE_OVERRUN;

  public static DoubleField VARIABLE_NEGATIVE_OVERRUN;

  public static DoubleField EXTRAS;

  public static DoubleField EXTRAS_POSITIVE_REMAINING;

  public static DoubleField EXTRAS_NEGATIVE_REMAINING;

  public static DoubleField EXTRAS_PLANNED;

  public static DoubleField EXTRAS_SUMMARY;

  public static DoubleField EXTRAS_POSITIVE_OVERRUN;

  public static DoubleField EXTRAS_NEGATIVE_OVERRUN;

  public static DoubleField OTHER;

  public static DoubleField OTHER_POSITIVE_REMAINING;

  public static DoubleField OTHER_NEGATIVE_REMAINING;

  public static DoubleField OTHER_PLANNED;

  public static DoubleField OTHER_SUMMARY;

  public static DoubleField OTHER_POSITIVE_OVERRUN;

  public static DoubleField OTHER_NEGATIVE_OVERRUN;

  public static DoubleField SAVINGS;

  public static DoubleField SAVINGS_POSITIVE_REMAINING;

  public static DoubleField SAVINGS_NEGATIVE_REMAINING;

  public static DoubleField SAVINGS_PLANNED;

  public static DoubleField SAVINGS_SUMMARY;

  public static DoubleField SAVINGS_POSITIVE_OVERRUN;

  public static DoubleField SAVINGS_NEGATIVE_OVERRUN;

  public static DoubleField SAVINGS_IN;

  public static DoubleField SAVINGS_IN_POSITIVE_REMAINING;

  public static DoubleField SAVINGS_IN_NEGATIVE_REMAINING;

  public static DoubleField SAVINGS_IN_PLANNED;

  public static DoubleField SAVINGS_IN_SUMMARY;

  public static DoubleField SAVINGS_IN_POSITIVE_OVERRUN;

  public static DoubleField SAVINGS_IN_NEGATIVE_OVERRUN;

  public static DoubleField SAVINGS_OUT_POSITIVE_REMAINING;

  public static DoubleField SAVINGS_OUT_NEGATIVE_REMAINING;

  public static DoubleField SAVINGS_OUT_PLANNED;

  public static DoubleField SAVINGS_OUT_SUMMARY;

  public static DoubleField SAVINGS_OUT_POSITIVE_OVERRUN;

  public static DoubleField SAVINGS_OUT_NEGATIVE_OVERRUN;

  public static DoubleField UNCATEGORIZED;

  public static DoubleField UNCATEGORIZED_ABS;

  public static DoubleField[] EXPENSE_FIELDS;
  public static DoubleField[] EXPENSE_REMAINING_FIELDS;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("budgetStat");
    MONTH = builder.declareIntegerField("month", KeyField.ZERO);
    MONTH_BALANCE = builder.declareDoubleField("monthBalance", DefaultDouble.create(0.0));
    INCOME = builder.declareDoubleField("income", DefaultDouble.create(0.0));
    INCOME_POSITIVE_REMAINING = builder.declareDoubleField("incomePositiveRemaining", DefaultDouble.create(0.0));
    INCOME_NEGATIVE_REMAINING = builder.declareDoubleField("incomeNegativeRemaining", DefaultDouble.create(0.0));
    INCOME_PLANNED = builder.declareDoubleField("incomePlanned", DefaultDouble.create(0.0));
    INCOME_SUMMARY = builder.declareDoubleField("incomeSummary", DefaultDouble.create(0.0));
    INCOME_POSITIVE_OVERRUN = builder.declareDoubleField("incomePositiveOverrun", DefaultDouble.create(0.0));
    INCOME_NEGATIVE_OVERRUN = builder.declareDoubleField("incomeNegativeOverrun", DefaultDouble.create(0.0));
    EXPENSE = builder.declareDoubleField("expense", DefaultDouble.create(0.0));
    EXPENSE_REMAINING = builder.declareDoubleField("expenseRemaining", DefaultDouble.create(0.0));
    EXPENSE_OVERRUN = builder.declareDoubleField("expenseOverrun", DefaultDouble.create(0.0));
    EXPENSE_PLANNED = builder.declareDoubleField("expensePlanned", DefaultDouble.create(0.0));
    EXPENSE_SUMMARY = builder.declareDoubleField("expenseSummary", DefaultDouble.create(0.0));
    RECURRING = builder.declareDoubleField("recurring", DefaultDouble.create(0.0));
    RECURRING_POSITIVE_REMAINING = builder.declareDoubleField("recurringPositiveRemaining", DefaultDouble.create(0.0));
    RECURRING_NEGATIVE_REMAINING = builder.declareDoubleField("recurringNegativeRemaining", DefaultDouble.create(0.0));
    RECURRING_PLANNED = builder.declareDoubleField("recurringPlanned", DefaultDouble.create(0.0));
    RECURRING_SUMMARY = builder.declareDoubleField("recurringSummary", DefaultDouble.create(0.0));
    RECURRING_POSITIVE_OVERRUN = builder.declareDoubleField("recurringPositiveOverrun", DefaultDouble.create(0.0));
    RECURRING_NEGATIVE_OVERRUN = builder.declareDoubleField("recurringNegativeOverrun", DefaultDouble.create(0.0));
    VARIABLE = builder.declareDoubleField("variable", DefaultDouble.create(0.0));
    VARIABLE_POSITIVE_REMAINING = builder.declareDoubleField("variablePositiveRemaining", DefaultDouble.create(0.0));
    VARIABLE_NEGATIVE_REMAINING = builder.declareDoubleField("variableNegativeRemaining", DefaultDouble.create(0.0));
    VARIABLE_PLANNED = builder.declareDoubleField("variablePlanned", DefaultDouble.create(0.0));
    VARIABLE_SUMMARY = builder.declareDoubleField("variableSummary", DefaultDouble.create(0.0));
    VARIABLE_POSITIVE_OVERRUN = builder.declareDoubleField("variablePositiveOverrun", DefaultDouble.create(0.0));
    VARIABLE_NEGATIVE_OVERRUN = builder.declareDoubleField("variableNegativeOverrun", DefaultDouble.create(0.0));
    EXTRAS = builder.declareDoubleField("extras", DefaultDouble.create(0.0));
    EXTRAS_POSITIVE_REMAINING = builder.declareDoubleField("extrasPositiveRemaining", DefaultDouble.create(0.0));
    EXTRAS_NEGATIVE_REMAINING = builder.declareDoubleField("extrasNegativeRemaining", DefaultDouble.create(0.0));
    EXTRAS_PLANNED = builder.declareDoubleField("extrasPlanned", DefaultDouble.create(0.0));
    EXTRAS_SUMMARY = builder.declareDoubleField("extrasSummary", DefaultDouble.create(0.0));
    EXTRAS_POSITIVE_OVERRUN = builder.declareDoubleField("extrasPositiveOverrun", DefaultDouble.create(0.0));
    EXTRAS_NEGATIVE_OVERRUN = builder.declareDoubleField("extrasNegativeOverrun", DefaultDouble.create(0.0));
    OTHER = builder.declareDoubleField("other", DefaultDouble.create(0.0));
    OTHER_POSITIVE_REMAINING = builder.declareDoubleField("otherPositiveRemaining", DefaultDouble.create(0.0));
    OTHER_NEGATIVE_REMAINING = builder.declareDoubleField("otherNegativeRemaining", DefaultDouble.create(0.0));
    OTHER_PLANNED = builder.declareDoubleField("otherPlanned", DefaultDouble.create(0.0));
    OTHER_SUMMARY = builder.declareDoubleField("otherSummary", DefaultDouble.create(0.0));
    OTHER_POSITIVE_OVERRUN = builder.declareDoubleField("otherPositiveOverrun", DefaultDouble.create(0.0));
    OTHER_NEGATIVE_OVERRUN = builder.declareDoubleField("otherNegativeOverrun", DefaultDouble.create(0.0));
    SAVINGS = builder.declareDoubleField("savings", DefaultDouble.create(0.0));
    SAVINGS_POSITIVE_REMAINING = builder.declareDoubleField("savingsPositiveRemaining", DefaultDouble.create(0.0));
    SAVINGS_NEGATIVE_REMAINING = builder.declareDoubleField("savingsNegativeRemaining", DefaultDouble.create(0.0));
    SAVINGS_PLANNED = builder.declareDoubleField("savingsPlanned", DefaultDouble.create(0.0));
    SAVINGS_SUMMARY = builder.declareDoubleField("savingsSummary", DefaultDouble.create(0.0));
    SAVINGS_POSITIVE_OVERRUN = builder.declareDoubleField("savingsPositiveOverrun", DefaultDouble.create(0.0));
    SAVINGS_NEGATIVE_OVERRUN = builder.declareDoubleField("savingsNegativeOverrun", DefaultDouble.create(0.0));
    SAVINGS_IN = builder.declareDoubleField("savingsIn", DefaultDouble.create(0.0));
    SAVINGS_IN_POSITIVE_REMAINING = builder.declareDoubleField("savingsInPositiveRemaining", DefaultDouble.create(0.0));
    SAVINGS_IN_NEGATIVE_REMAINING = builder.declareDoubleField("savingsInNegativeRemaining", DefaultDouble.create(0.0));
    SAVINGS_IN_PLANNED = builder.declareDoubleField("savingsInPlanned", DefaultDouble.create(0.0));
    SAVINGS_IN_SUMMARY = builder.declareDoubleField("savingsInSummary", DefaultDouble.create(0.0));
    SAVINGS_IN_POSITIVE_OVERRUN = builder.declareDoubleField("savingsInPositiveOverrun", DefaultDouble.create(0.0));
    SAVINGS_IN_NEGATIVE_OVERRUN = builder.declareDoubleField("savingsInNegativeOverrun", DefaultDouble.create(0.0));
    SAVINGS_OUT_POSITIVE_REMAINING = builder.declareDoubleField("savingsOutPositiveRemaining", DefaultDouble.create(0.0));
    SAVINGS_OUT_NEGATIVE_REMAINING = builder.declareDoubleField("savingsOutNegativeRemaining", DefaultDouble.create(0.0));
    SAVINGS_OUT_PLANNED = builder.declareDoubleField("savingsOutPlanned", DefaultDouble.create(0.0));
    SAVINGS_OUT_SUMMARY = builder.declareDoubleField("savingsOutSummary", DefaultDouble.create(0.0));
    SAVINGS_OUT_POSITIVE_OVERRUN = builder.declareDoubleField("savingsOutPositiveOverrun", DefaultDouble.create(0.0));
    SAVINGS_OUT_NEGATIVE_OVERRUN = builder.declareDoubleField("savingsOutNegativeOverrun", DefaultDouble.create(0.0));
    UNCATEGORIZED = builder.declareDoubleField("uncategorized", DefaultDouble.create(0.0));
    UNCATEGORIZED_ABS = builder.declareDoubleField("uncategorizedAbs", DefaultDouble.create(0.0));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", false).add(MONTH, Month.ID).publish());
    });
    TYPE = builder.build();
    EXPENSE_FIELDS = new DoubleField[]{VARIABLE, RECURRING, EXTRAS};
    EXPENSE_REMAINING_FIELDS = new DoubleField[]{VARIABLE_NEGATIVE_REMAINING, VARIABLE_POSITIVE_REMAINING,
                                                 RECURRING_NEGATIVE_REMAINING, RECURRING_POSITIVE_REMAINING,
                                                 EXTRAS_NEGATIVE_REMAINING, EXTRAS_POSITIVE_REMAINING};
  }

  public static DoubleField getPositiveRemaining(BudgetArea budgetArea) {
    switch (budgetArea) {
      case VARIABLE:
        return VARIABLE_POSITIVE_REMAINING;
      case INCOME:
        return INCOME_POSITIVE_REMAINING;
      case TRANSFER:
        return SAVINGS_POSITIVE_REMAINING;
      case RECURRING:
        return RECURRING_POSITIVE_REMAINING;
      case EXTRAS:
        return EXTRAS_POSITIVE_REMAINING;
      case OTHER:
        return OTHER_POSITIVE_REMAINING;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getNegativeRemaining(BudgetArea budgetArea) {
    switch (budgetArea) {
      case VARIABLE:
        return VARIABLE_NEGATIVE_REMAINING;
      case INCOME:
        return INCOME_NEGATIVE_REMAINING;
      case TRANSFER:
        return SAVINGS_NEGATIVE_REMAINING;
      case RECURRING:
        return RECURRING_NEGATIVE_REMAINING;
      case EXTRAS:
        return EXTRAS_NEGATIVE_REMAINING;
      case OTHER:
        return OTHER_NEGATIVE_REMAINING;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getObserved(BudgetArea budgetArea) {
    switch (budgetArea) {
      case VARIABLE:
        return VARIABLE;
      case INCOME:
        return INCOME;
      case TRANSFER:
        return SAVINGS;
      case RECURRING:
        return RECURRING;
      case EXTRAS:
        return EXTRAS;
      case OTHER:
        return OTHER;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getPlanned(BudgetArea budgetArea) {
    switch (budgetArea) {
      case VARIABLE:
        return VARIABLE_PLANNED;
      case INCOME:
        return INCOME_PLANNED;
      case TRANSFER:
        return SAVINGS_PLANNED;
      case RECURRING:
        return RECURRING_PLANNED;
      case EXTRAS:
        return EXTRAS_PLANNED;
      case OTHER:
        return OTHER_PLANNED;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getSummary(BudgetArea budgetArea) {
    switch (budgetArea) {
      case VARIABLE:
        return VARIABLE_SUMMARY;
      case INCOME:
        return INCOME_SUMMARY;
      case TRANSFER:
        return SAVINGS_SUMMARY;
      case RECURRING:
        return RECURRING_SUMMARY;
      case EXTRAS:
        return EXTRAS_SUMMARY;
      case OTHER:
        return OTHER_SUMMARY;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getPositiveOverrun(BudgetArea budgetArea) {
    switch (budgetArea) {
      case VARIABLE:
        return VARIABLE_POSITIVE_OVERRUN;
      case INCOME:
        return INCOME_POSITIVE_OVERRUN;
      case TRANSFER:
        return SAVINGS_POSITIVE_OVERRUN;
      case RECURRING:
        return RECURRING_POSITIVE_OVERRUN;
      case EXTRAS:
        return EXTRAS_POSITIVE_OVERRUN;
      case OTHER:
        return OTHER_POSITIVE_OVERRUN;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }

  public static DoubleField getNegativeOverrun(BudgetArea budgetArea) {
    switch (budgetArea) {
      case VARIABLE:
        return VARIABLE_NEGATIVE_OVERRUN;
      case INCOME:
        return INCOME_NEGATIVE_OVERRUN;
      case TRANSFER:
        return SAVINGS_NEGATIVE_OVERRUN;
      case RECURRING:
        return RECURRING_NEGATIVE_OVERRUN;
      case EXTRAS:
        return EXTRAS_NEGATIVE_OVERRUN;
      case OTHER:
        return OTHER_NEGATIVE_OVERRUN;
    }
    throw new UnexpectedApplicationState(budgetArea.getName() + " not managed");
  }
}
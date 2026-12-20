package com.budgetview.desktop.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import java.util.function.Predicate;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.model.Series;
import com.budgetview.model.SeriesGroup;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.exceptions.InvalidParameter;

import java.util.Set;

import static org.globsframework.core.model.FieldValue.value;

public class PeriodSeriesStat {
  public static GlobType TYPE;

  public static IntegerField TARGET;

  public static IntegerField TARGET_TYPE;
  public static DirectLink TARGET_TYPE_LINK;

  public static IntegerField BUDGET_AREA;
  public static DirectLink BUDGET_AREA_LINK;

  public static DoubleField AMOUNT;

  public static DoubleField PLANNED_AMOUNT;

  public static DoubleField PAST_REMAINING;

  public static DoubleField FUTURE_REMAINING;

  public static DoubleField PAST_OVERRUN;

  public static DoubleField FUTURE_OVERRUN;

  public static DoubleField ABS_SUM_AMOUNT;

  public static DoubleField PREVIOUS_SUMMARY_AMOUNT;

  public static DoubleField NEW_SUMMARY_AMOUNT;

  public static IntegerField PREVIOUS_SUMMARY_MONTH;
  public static IntegerField NEW_SUMMARY_MONTH;

  public static BooleanField ACTIVE;

  public static BooleanField VISIBLE;

  public static BooleanField TO_SET;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("periodSeriesStat");
    TARGET = builder.declareIntegerField("target", KeyField.ZERO);
    TARGET_TYPE = builder.declareIntegerField("targetType", KeyField.ONE);
    BUDGET_AREA = builder.declareIntegerField("budgetArea");
    AMOUNT = builder.declareDoubleField("amount", DefaultDouble.create(0.0));
    PLANNED_AMOUNT = builder.declareDoubleField("plannedAmount");
    PAST_REMAINING = builder.declareDoubleField("pastRemaining", DefaultDouble.create(0.0));
    FUTURE_REMAINING = builder.declareDoubleField("futureRemaining", DefaultDouble.create(0.0));
    PAST_OVERRUN = builder.declareDoubleField("pastOverrun", DefaultDouble.create(0.0));
    FUTURE_OVERRUN = builder.declareDoubleField("futureOverrun", DefaultDouble.create(0.0));
    ABS_SUM_AMOUNT = builder.declareDoubleField("absSumAmount", DefaultDouble.create(0.0));
    PREVIOUS_SUMMARY_AMOUNT = builder.declareDoubleField("previousSummaryAmount", DefaultDouble.create(0.0));
    NEW_SUMMARY_AMOUNT = builder.declareDoubleField("newSummaryAmount", DefaultDouble.create(0.0));
    PREVIOUS_SUMMARY_MONTH = builder.declareIntegerField("previousSummaryMonth");
    NEW_SUMMARY_MONTH = builder.declareIntegerField("newSummaryMonth");
    ACTIVE = builder.declareBooleanField("active", DefaultBoolean.create(false));
    VISIBLE = builder.declareBooleanField("visible", DefaultBoolean.create(true));
    TO_SET = builder.declareBooleanField("toSet", DefaultBoolean.create(false));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        TARGET_TYPE_LINK = Links.first(TARGET_TYPE_LINK, linkModel.getDirectLinkBuilder(null, "targetType", false).add(TARGET_TYPE, SeriesType.ID).publish());
        BUDGET_AREA_LINK = Links.first(BUDGET_AREA_LINK, linkModel.getDirectLinkBuilder(null, "budgetArea", false).add(BUDGET_AREA, BudgetArea.ID).publish());
    });
    TYPE = builder.build();
  }

  public static boolean isForSeries(Glob periodSeriesStat) {
    return SeriesType.SERIES.equals(getSeriesType(periodSeriesStat));
  }

  public static boolean isForGroup(Glob periodSeriesStat) {
    return SeriesType.SERIES_GROUP.equals(getSeriesType(periodSeriesStat));
  }

  public static Glob findTarget(Glob periodStat, GlobRepository repository) {
    if (periodStat == null) {
      return null;
    }
    SeriesType statType = getSeriesType(periodStat);
    return repository.find(KeyBuilder.create(statType.getTargetType(), periodStat.get(TARGET)));
  }

  public static BudgetArea getBudgetArea(Glob periodStat, GlobRepository repository) {
    Glob target = findTarget(periodStat, repository);
    if (target == null) {
      return null;
    }
    switch (getSeriesType(periodStat)) {
      case SERIES:
        return Series.getBudgetArea(target);
      case SERIES_GROUP:
        return SeriesGroup.getBudgetArea(target);
    }
    throw new InvalidParameter("Unexpected type for " + periodStat);
  }

  public static String getName(Glob periodStat, GlobRepository repository) {
    Glob target = findTarget(periodStat, repository);
    if (target == null) {
      return null;
    }
    switch (getSeriesType(periodStat)) {
      case SERIES:
        return target.get(Series.NAME);
      case SERIES_GROUP:
        return target.get(SeriesGroup.NAME);
    }
    throw new InvalidParameter("Unexpected type for " + periodStat);
  }

  public static Glob findOrCreateForSeries(Integer seriesId, GlobRepository repository) {
    return findOrCreate(seriesId, SeriesType.SERIES, repository);
  }

  public static Glob findOrCreate(Integer targetId, SeriesType type, GlobRepository repository) {
    Glob existing = findUnique(targetId, type, repository);
    if (existing != null) {
      return existing;
    }
    return repository.create(TYPE,
                             value(TARGET, targetId),
                             value(TARGET_TYPE, type.getId()));
  }

  public static Glob findUnique(Integer targetId, SeriesType targetType, GlobRepository repository) {
    if (targetId == null) {
      return null;
    }
    return repository.find(KeyBuilder.create(TARGET, targetId,
                                                               TARGET_TYPE, targetType.getId()));
  }

  public static Glob findParentStat(Glob periodSeriesStat, GlobRepository repository) {
    if (!isForSeries(periodSeriesStat)) {
      return null;
    }
    Glob series = findTarget(periodSeriesStat, repository);
    return findUnique(series.get(Series.GROUP), SeriesType.SERIES_GROUP, repository);
  }

  public static SeriesType getSeriesType(Glob periodSeriesStat) {
    return SeriesType.get(periodSeriesStat.get(TARGET_TYPE));
  }

  public static boolean isSeriesInGroup(Glob periodStat, GlobRepository repository) {
    Glob target = findTarget(periodStat, repository);
    if (target == null) {
      return false;
    }
    switch (getSeriesType(periodStat)) {
      case SERIES:
        return target.get(Series.GROUP) != null;
      case SERIES_GROUP:
        return false;
    }
    throw new InvalidParameter("Unexpected type for " + periodStat);
  }


  public static Predicate<Glob> statsForAccounts(final Set<Integer> accountIds, final GlobRepository repository) {
    return new Predicate<Glob>() {
      public boolean test(Glob periodStat) {
        Glob target = findTarget(periodStat, repository);
        if (target == null) {
          return false;
        }
        switch (getSeriesType(periodStat)) {
          case SERIES:
            return Series.isSeriesForAccounts(target, accountIds, repository);
          case SERIES_GROUP:
            return Series.isSeriesInGroupForAccount(target, accountIds, repository);
        }
        throw new InvalidParameter("Unexpected type for " + periodStat);
      }

      public String toString() {
        return "accounts:" + accountIds;
      }
    };
  }
}

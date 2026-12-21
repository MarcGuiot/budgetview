package com.budgetview.desktop.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import java.util.function.Predicate;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.model.Account;
import com.budgetview.model.Month;
import com.budgetview.model.Series;
import com.budgetview.model.SeriesGroup;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.NotUniqueIndex;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.core.utils.Utils;
import org.globsframework.core.utils.exceptions.InvalidParameter;
import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.globsframework.core.utils.exceptions.UnexpectedValue;

import java.util.HashSet;
import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.*;
import static org.globsframework.core.utils.Utils.equal;

public class SeriesStat {
  public static GlobType TYPE;

  public static IntegerField TARGET;

  public static IntegerField TARGET_TYPE;
  public static DirectLink TARGET_TYPE_LINK;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField MONTH;
  public static DirectLink MONTH_LINK;

  public static DoubleField ACTUAL_AMOUNT;

  public static DoubleField PLANNED_AMOUNT;

  public static DoubleField REMAINING_AMOUNT;

  public static DoubleField OVERRUN_AMOUNT;

  public static DoubleField SUMMARY_AMOUNT;

  public static BooleanField ACTIVE;

  public static NotUniqueIndex MONTH_INDEX;
  public static NotUniqueIndex SERIES_INDEX;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("seriesStat");
    TARGET = builder.declareIntegerField("target", KeyField.ZERO);
    TARGET_TYPE = builder.declareIntegerField("targetType", KeyField.ONE);
    ACCOUNT = builder.declareIntegerField("account", KeyField.TWO);
    MONTH = builder.declareIntegerField("month", KeyField.THREE);
    ACTUAL_AMOUNT = builder.declareDoubleField("actualAmount", DefaultDouble.create(0.0));
    PLANNED_AMOUNT = builder.declareDoubleField("plannedAmount", DefaultDouble.create(0.0));
    REMAINING_AMOUNT = builder.declareDoubleField("remainingAmount", DefaultDouble.create(0.0));
    OVERRUN_AMOUNT = builder.declareDoubleField("overrunAmount", DefaultDouble.create(0.0));
    SUMMARY_AMOUNT = builder.declareDoubleField("summaryAmount");
    ACTIVE = builder.declareBooleanField("active");
    builder.addAnnotation(DbIndex.notUnique("MONTH_INDEX", MONTH));
    builder.addAnnotation(DbIndex.notUnique("SERIES_INDEX", TARGET));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        TARGET_TYPE_LINK = Links.first(TARGET_TYPE_LINK, linkModel.getDirectLinkBuilder(null, "targetType", false).add(TARGET_TYPE, SeriesType.ID).publish());
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", false).add(MONTH, Month.ID).publish());
    });
    TYPE = builder.build();
    MONTH_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "MONTH_INDEX");
    SERIES_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "SERIES_INDEX");
  }

  public static BudgetArea getBudgetArea(org.globsframework.core.model.Key seriesStatKey, GlobRepository repository) {
    Integer targetType = seriesStatKey.get(TARGET_TYPE);
    if (SeriesType.SERIES.getId().equals(targetType)) {
      Glob series = repository.get(KeyBuilder.create(Series.TYPE, seriesStatKey.get(TARGET)));
      return BudgetArea.get(series.get(Series.BUDGET_AREA));
    }
    if (SeriesType.SERIES_GROUP.getId().equals(targetType)) {
      Glob series = repository.get(KeyBuilder.create(SeriesGroup.TYPE, seriesStatKey.get(TARGET)));
      return BudgetArea.get(series.get(SeriesGroup.BUDGET_AREA));
    }
    throw new UnexpectedValue("Unexpected seriesStat type " + targetType + " for: " + seriesStatKey);
  }

  public static org.globsframework.core.model.Key createKeyForSeries(Integer accountId, Integer seriesId, Integer monthId) {
    return KeyBuilder.create(ACCOUNT, accountId,
                                               TARGET, seriesId,
                                               TARGET_TYPE, SeriesType.SERIES.getId(),
                                               MONTH, monthId);
  }

  public static org.globsframework.core.model.Key createKeyForSeries(Integer seriesId, Integer monthId) {
    return KeyBuilder.create(ACCOUNT, Account.ALL_SUMMARY_ACCOUNT_ID,
                                               TARGET, seriesId,
                                               TARGET_TYPE, SeriesType.SERIES.getId(),
                                               MONTH, monthId);
  }

  public static Glob findOrCreateForSeries(Integer seriesId, Integer monthId, GlobRepository repository) {
    org.globsframework.core.model.Key key = createKeyForSeries(seriesId, monthId);
    Glob stat = repository.find(key);
    return stat != null ? stat : repository.create(key);
  }

  public static boolean isForSeries(FieldValues seriesStat) {
    return SeriesType.SERIES.getId().equals(seriesStat.get(TARGET_TYPE));
  }

  public static boolean isSummaryForSeries(FieldValues seriesStat) {
    return isSummary(seriesStat) && isForSeries(seriesStat);
  }

  public static boolean isForGroup(FieldValues seriesStat) {
    return SeriesType.SERIES_GROUP.getId().equals(seriesStat.get(TARGET_TYPE));
  }

  public static boolean isSummaryForGroup(FieldValues seriesStat) {
    return isSummary(seriesStat) && isForGroup(seriesStat);
  }

  public static org.globsframework.core.model.Key keyForGroupSummary(Integer groupId, Integer monthId) {
    return KeyBuilder.create(ACCOUNT, Account.ALL_SUMMARY_ACCOUNT_ID,
                                               TARGET, groupId,
                                               TARGET_TYPE, SeriesType.SERIES_GROUP.getId(),
                                               MONTH, monthId);
  }

  public static Glob findSeries(FieldValues seriesStatValues, GlobRepository repository) {
    if (!isForSeries(seriesStatValues)) {
      throw new InvalidParameter("Unexpected type for: " + seriesStatValues);
    }
    return repository.find(KeyBuilder.create(Series.TYPE, seriesStatValues.get(TARGET)));
  }

  public static Glob getSeries(FieldValues seriesStatValues, GlobRepository repository) throws ItemNotFound {
    Glob series = findSeries(seriesStatValues, repository);
    if (series == null) {
      throw new ItemNotFound("No series found for SeriesStat: " + SeriesType.get(seriesStatValues.get(TARGET_TYPE)).name() + ":" + seriesStatValues.get(TARGET));
    }
    return series;
  }

  public static Glob findSummaryForSeries(Integer seriesId, Integer monthId, GlobRepository repository) {
    return repository.find(KeyBuilder.create(ACCOUNT, Account.ALL_SUMMARY_ACCOUNT_ID,
                                                               TARGET, seriesId,
                                                               TARGET_TYPE, SeriesType.SERIES.getId(),
                                                               MONTH, monthId));
  }

  public static Predicate<Glob> isSummary() {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        return seriesStat != null && isSummary(seriesStat);
      }
    };
  }

  public static Predicate<Glob> isForAccount(final int accountId) {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        return seriesStat != null && equal(accountId, seriesStat.get(SeriesStat.ACCOUNT));
      }
    };
  }

  public static Predicate<Glob> isSeriesForAccount(final int accountId) {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        return seriesStat != null && equal(accountId, seriesStat.get(SeriesStat.ACCOUNT)) && isForSeries(seriesStat);
      }
    };
  }

  public static Predicate<Glob> isSummaryForSeries() {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        return seriesStat != null && isSummary(seriesStat) && isForSeries(seriesStat);
      }
    };
  }

  public static Predicate<Glob> isSummaryForGroup() {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        return seriesStat != null && isSummary(seriesStat) && isForGroup(seriesStat);
      }
    };
  }

  public static Predicate<Glob> isSeriesInGroup(final Integer groupId, final GlobRepository repository) {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        if ((seriesStat == null) || !isForSeries(seriesStat)) {
          return false;
        }
        Glob series = repository.find(KeyBuilder.create(Series.TYPE, seriesStat.get(SeriesStat.TARGET)));
        return series != null && Utils.equal(groupId, series.get(Series.GROUP));
      }
    };
  }

  public static Predicate<Glob> isRoot(final GlobRepository repository) {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        if (seriesStat == null || !isSummary(seriesStat)) {
          return false;
        }
        if (isForGroup(seriesStat)) {
          return true;
        }
        Glob series = repository.find(KeyBuilder.create(Series.TYPE, seriesStat.get(TARGET)));
        return series != null && series.get(Series.GROUP) == null;
      }
    };
  }

  public static boolean isSummary(FieldValues seriesStat) {
    return equal(Account.ALL_SUMMARY_ACCOUNT_ID, seriesStat.get(SeriesStat.ACCOUNT));
  }

  public static GlobList getAllSummarySeriesForMonth(Integer monthId, GlobRepository repository) {
    return GlobList.of(repository.findByIndex(SeriesStat.MONTH_INDEX, monthId))
      .filter(GlobMatchers.and(fieldEquals(SeriesStat.ACCOUNT, Account.ALL_SUMMARY_ACCOUNT_ID),
                               fieldEquals(SeriesStat.TARGET_TYPE, SeriesType.SERIES.getId())),
              repository);
  }

  public static Predicate<Glob> linkedToSeries(final org.globsframework.core.model.Key seriesKey) {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        return (seriesStat != null) &&
               equal(seriesStat.get(SeriesStat.TARGET_TYPE), SeriesType.SERIES.getId()) &&
               equal(seriesStat.get(SeriesStat.TARGET), seriesKey.get(Series.ID));
      }
    };
  }

  public static Predicate<Glob> summariesLinkedToSeries(final org.globsframework.core.model.Key seriesKey) {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        return (seriesStat != null) &&
               isSummary(seriesStat) &&
               equal(seriesStat.get(SeriesStat.TARGET_TYPE), SeriesType.SERIES.getId()) &&
               equal(seriesStat.get(SeriesStat.TARGET), seriesKey.get(Series.ID));
      }
    };
  }

  public static GlobList getAllSummariesForSeries(Integer[] selectedMonths, GlobRepository sourceRepository) {
    return GlobList.of(sourceRepository.getAll(SeriesStat.TYPE,
                                   and(fieldEquals(SeriesStat.ACCOUNT, Account.ALL_SUMMARY_ACCOUNT_ID),
                                       fieldEquals(SeriesStat.TARGET_TYPE, SeriesType.SERIES.getId()),
                                       fieldIn(SeriesStat.MONTH, selectedMonths))));
  }


  public static GlobList getAllSummaryMonthsForSeries(Glob series, GlobRepository repository) {
    return getAllSummaryMonths(series.get(Series.ID), SeriesType.SERIES, repository);
  }

  public static GlobList getAllSummaryMonths(Integer targetId, SeriesType type, GlobRepository repository) {
    return GlobList.of(repository.findByIndex(SeriesStat.SERIES_INDEX, targetId))
      .filterSelf(and(fieldEquals(SeriesStat.ACCOUNT, Account.ALL_SUMMARY_ACCOUNT_ID),
                      fieldEquals(SeriesStat.TARGET_TYPE, type.getId())),
                  repository);
  }

  public static Predicate<Glob> isSummaryForBudgetArea(final BudgetArea budgetArea, final GlobRepository repository) {
    return new Predicate<Glob>() {
      public boolean test(Glob seriesStat) {
        if (seriesStat == null || !isSummary(seriesStat)) {
          return false;
        }
        if (isForSeries(seriesStat)) {
          Glob series = repository.find(KeyBuilder.create(Series.TYPE, seriesStat.get(TARGET)));
          return series != null && Utils.equal(series.get(Series.BUDGET_AREA), budgetArea.getId());
        }
        if (isForGroup(seriesStat)) {
          Glob group = repository.find(KeyBuilder.create(SeriesGroup.TYPE, seriesStat.get(TARGET)));
          return group != null && Utils.equal(group.get(SeriesGroup.BUDGET_AREA), budgetArea.getId());
        }
        throw new InvalidParameter("Unexpected value: " + seriesStat.get(TARGET_TYPE));
      }
    };
  }

  public static GlobList getTargets(GlobList seriesStatList, GlobRepository repository) {
    Set<Glob> result = new HashSet<Glob>();
    for (Glob seriesStat : seriesStatList) {
      result.add(getTarget(seriesStat, repository));
    }
    return new GlobList(result);
  }

  private static Glob getTarget(Glob seriesStat, GlobRepository repository) {
    Integer targetType = seriesStat.get(TARGET_TYPE);
    if (SeriesType.SERIES.getId().equals(targetType)) {
      return repository.get(KeyBuilder.create(Series.TYPE, seriesStat.get(TARGET)));
    }
    if (SeriesType.SERIES_GROUP.getId().equals(targetType)) {
      return repository.get(KeyBuilder.create(SeriesGroup.TYPE, seriesStat.get(TARGET)));
    }
    throw new UnexpectedValue("Unexpected seriesStat type " + targetType + " for: " + seriesStat);
  }

  public static SeriesType getTargetType(Glob seriesStat) {
    return SeriesType.get(seriesStat.get(TARGET_TYPE));
  }

  public static void deleteAllForSeries(Glob series, GlobRepository repository) {
    repository.deleteGlobs(
      GlobList.of(repository.findByIndex(SeriesStat.SERIES_INDEX, series.get(Series.ID)))
        .filterSelf(fieldEquals(SeriesStat.TARGET_TYPE, SeriesType.SERIES.getId()), repository));
  }

  public static void deleteAllForSeriesAndMonth(Integer seriesId, Integer monthId, GlobRepository repository) {
    repository.deleteGlobs(
      GlobList.of(repository.findByIndex(SeriesStat.SERIES_INDEX, seriesId))
        .filterSelf(and(fieldEquals(SeriesStat.TARGET_TYPE, SeriesType.SERIES.getId()),
                        fieldEquals(SeriesStat.MONTH, monthId)), repository));
  }
}

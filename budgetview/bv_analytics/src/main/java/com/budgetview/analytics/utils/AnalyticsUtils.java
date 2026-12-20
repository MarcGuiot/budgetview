package com.budgetview.analytics.utils;

import org.globsframework.utils.Dates;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.joda.time.DateTime;

import java.util.Date;

import static org.globsframework.core.model.FieldValue.value;

public class AnalyticsUtils {

  public static Glob getWeekStat(Date date, GlobType type, IntegerField idField, DateField lastDayField, GlobRepository repository) {
    return getWeekStat(new DateTime(date.getTime()), type, idField, lastDayField, repository);
  }

  public static Glob getWeekStat(DateTime date, GlobType type, IntegerField idField, DateField lastDayField, GlobRepository repository) {
    int weekId = Weeks.getWeekId(date);
    Glob week = repository.find(KeyBuilder.create(type, weekId));
    if (week == null) {
      Date lastDay = Days.getLastDayOfWeek(date);
      week = repository.create(type,
                               value(idField, weekId),
                               value(lastDayField, Dates.toLocalDate(lastDay)));
    }
    return week;
  }

  public static double round2(double value) {
    double result = value * 1000;
    result = Math.round(result);
    return result / 10;
  }

  public static double ratio(int nominator, int denominator) {
    return round2((double)nominator / (double)denominator);
  }
}

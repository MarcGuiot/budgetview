package com.budgetview.analytics.model;

import org.globsframework.utils.Dates;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

import java.util.Date;

public class LogPeriod {

  public static org.globsframework.core.model.Key KEY;

  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  public static DateField FIRST_DATE;
  public static DateField LAST_DATE;

  static {
    GlobTypeLoader.init(LogPeriod.class);
    KEY = KeyBuilder.create(LogPeriod.TYPE, 1);
  }

  public static Date getFirstDate(GlobRepository repository) {
    Glob item = repository.find(KEY);
    if (item == null) return new Date();
    return Dates.toDate(item.get(LogPeriod.FIRST_DATE));
  }

  public static Date getLastDate(GlobRepository repository) {
    Glob item = repository.find(KEY);
    if (item == null) return new Date();
    return Dates.toDate(item.get(LogPeriod.LAST_DATE));
  }
}

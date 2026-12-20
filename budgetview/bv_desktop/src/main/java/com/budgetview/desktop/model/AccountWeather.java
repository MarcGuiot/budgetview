package com.budgetview.desktop.model;

import com.budgetview.model.Account;
import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LinkField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

public class AccountWeather {
  public static GlobType TYPE;

  @Key
  @Target(Account.class)
  public static LinkField ACCOUNT;

  @Target(WeatherType.class)
  public static LinkField WEATHER;

  public static IntegerField LAST_FORECAST_MONTH;

  @DefaultDouble(0)
  public static DoubleField FUTURE_MIN;

  static {
    TypeLoader.init(AccountWeather.class, "accountWeather");
  }

  public static boolean isForMainAccount(Glob accountWeather, GlobRepository repository) {
    return Account.isMain(repository.findLinkTarget(accountWeather, ACCOUNT));
  }
}

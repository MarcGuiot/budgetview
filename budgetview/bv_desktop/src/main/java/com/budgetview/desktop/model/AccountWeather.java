package com.budgetview.desktop.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.model.Account;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

public class AccountWeather {
  public static GlobType TYPE;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField WEATHER;
  public static DirectLink WEATHER_LINK;

  public static IntegerField LAST_FORECAST_MONTH;

  public static DoubleField FUTURE_MIN;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("accountWeather");
    ACCOUNT = builder.declareIntegerField("account", KeyField.ZERO);
    WEATHER = builder.declareIntegerField("weather");
    LAST_FORECAST_MONTH = builder.declareIntegerField("lastForecastMonth");
    FUTURE_MIN = builder.declareDoubleField("futureMin", DefaultDouble.create(0));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
        WEATHER_LINK = Links.first(WEATHER_LINK, linkModel.getDirectLinkBuilder(null, "weather", false).add(WEATHER, WeatherType.ID).publish());
    });
    TYPE = builder.build();
  }

  public static boolean isForMainAccount(Glob accountWeather, GlobRepository repository) {
    return Account.isMain(repository.findLinkTarget(accountWeather, ACCOUNT_LINK));
  }
}

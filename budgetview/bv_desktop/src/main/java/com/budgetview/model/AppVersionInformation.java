package com.budgetview.model;

import org.globsframework.core.model.KeyBuilder;
import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LongField;
import org.globsframework.core.metamodel.fields.StringField;

public class AppVersionInformation {

  public static final Integer SINGLETON_ID = 0;
  public static org.globsframework.core.model.Key KEY;

  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  public static StringField LATEST_AVALAIBLE_SOFTWARE_VERSION;
  public static LongField LATEST_AVALAIBLE_JAR_VERSION;
  public static LongField LATEST_BANK_CONFIG_SOFTWARE_VERSION;

  static {
    TypeLoader.init(AppVersionInformation.class, "appVersionInformation");
    KEY = KeyBuilder.create(TYPE, SINGLETON_ID);
  }
}
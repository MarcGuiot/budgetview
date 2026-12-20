package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LongField;
import org.globsframework.core.metamodel.fields.StringField;

public class AppVersionInformation {

  public static final Integer SINGLETON_ID = 0;
  public static org.globsframework.core.model.Key KEY;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField LATEST_AVALAIBLE_SOFTWARE_VERSION;
  public static LongField LATEST_AVALAIBLE_JAR_VERSION;
  public static LongField LATEST_BANK_CONFIG_SOFTWARE_VERSION;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("appVersionInformation");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LATEST_AVALAIBLE_SOFTWARE_VERSION = builder.declareStringField("latestAvalaibleSoftwareVersion");
    LATEST_AVALAIBLE_JAR_VERSION = builder.declareLongField("latestAvalaibleJarVersion");
    LATEST_BANK_CONFIG_SOFTWARE_VERSION = builder.declareLongField("latestBankConfigSoftwareVersion");
    TYPE = builder.build();
    KEY = KeyBuilder.create(TYPE, SINGLETON_ID);
  }
}
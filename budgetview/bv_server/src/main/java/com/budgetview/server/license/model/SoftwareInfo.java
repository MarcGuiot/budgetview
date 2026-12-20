package com.budgetview.server.license.model;

import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LongField;
import org.globsframework.core.metamodel.fields.StringField;

public class SoftwareInfo {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static LongField LATEST_JAR_VERSION;

  public static LongField LATEST_CONFIG_VERSION;

  public static StringField MAIL;

  public static IntegerField GROUP_ID;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("softwareInfo");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    LATEST_JAR_VERSION = builder.declareLongField("latestJarVersion");
    LATEST_CONFIG_VERSION = builder.declareLongField("latestConfigVersion");
    MAIL = builder.declareStringField("mail");
    GROUP_ID = builder.declareIntegerField("groupId");
    TYPE = builder.build();
  }

}
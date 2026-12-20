package com.budgetview.server.license.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LongField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.metamodel.annotations.AutoIncrement;

public class SoftwareInfo {
  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  public static LongField LATEST_JAR_VERSION;

  public static LongField LATEST_CONFIG_VERSION;

  public static StringField MAIL;

  public static IntegerField GROUP_ID;

  static {
    GlobTypeLoader.init(SoftwareInfo.class);
  }

}
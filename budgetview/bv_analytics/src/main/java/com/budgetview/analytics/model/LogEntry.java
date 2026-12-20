package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class LogEntry {
  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  @Required
  public static DateField DATE;

  @Target(LogEntryType.class) @Required
  public static LinkField ENTRY_TYPE;

  public static StringField REPO_ID;
  public static StringField EMAIL;
  public static StringField IP;
  public static IntegerField JAR_VERSION;

  @Target(User.class)
  public static LinkField USER;

  static {
    GlobTypeLoader.init(LogEntry.class);
  }

}

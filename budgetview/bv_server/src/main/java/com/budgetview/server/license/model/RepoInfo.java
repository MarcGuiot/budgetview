package com.budgetview.server.license.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.metamodel.annotations.AutoIncrement;

public class RepoInfo {
  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  public static StringField REPO_ID;

  public static DateTimeField LAST_ACCESS_DATE;

  public static LongField COUNT;

  public static LongField JAR_VERSION;

  @Target(License.class)
  public static LinkField LICENSE_ID;

  static {
    GlobTypeLoader.init(RepoInfo.class);
  }

}
package com.budgetview.server.cloud.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.metamodel.annotations.AutoIncrement;

public class CloudEmailValidation {
  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  public static StringField CODE;

  public static StringField EMAIL;

  @Target(CloudUser.class)
  public static LinkField USER;

  public static DateTimeField CREATION_DATE;

  public static DateTimeField EXPIRATION_DATE;

  @DefaultBoolean(false)
  public static BooleanField VALIDATED;

  static {
    GlobTypeLoader.init(CloudEmailValidation.class, "cloudEmailValidation");
  }
}

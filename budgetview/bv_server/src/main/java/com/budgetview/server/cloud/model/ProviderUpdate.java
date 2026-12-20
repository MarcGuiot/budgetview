package com.budgetview.server.cloud.model;

import com.budgetview.shared.model.Provider;
import org.globsframework.metamodel.GlobType;
import org.globsframework.metamodel.annotations.Key;
import org.globsframework.metamodel.annotations.Target;
import org.globsframework.metamodel.fields.*;
import org.globsframework.metamodel.utils.GlobTypeLoader;
import org.globsframework.metamodel.annotations.AutoIncrement;

public class ProviderUpdate {
  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  @Target(CloudUser.class)
  public static LinkField USER;

  public static TimeStampField DATE;

  @Target(Provider.class)
  public static LinkField PROVIDER;

  public static IntegerField PROVIDER_CONNECTION;

  public static BytesField DATA;

  static {
    GlobTypeLoader.init(ProviderUpdate.class, "providerUpdate");
  }
}

package com.budgetview.server.cloud.model;

import com.budgetview.shared.model.Provider;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.metamodel.annotations.AutoIncrement;

public class ProviderUpdate {
  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  @Target(CloudUser.class)
  public static LinkField USER;

  public static DateTimeField DATE;

  @Target(Provider.class)
  public static LinkField PROVIDER;

  public static IntegerField PROVIDER_CONNECTION;

  public static BytesField DATA;

  static {
    GlobTypeLoader.init(ProviderUpdate.class, "providerUpdate");
  }
}

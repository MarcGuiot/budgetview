package com.budgetview.server.cloud.model;

import com.budgetview.shared.model.Provider;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LinkField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.metamodel.annotations.AutoIncrement;

public class ProviderConnection {
  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  @Target(CloudUser.class)
  public static LinkField USER;

  @Target(Provider.class)
  public static IntegerField PROVIDER;

  public static IntegerField PROVIDER_CONNECTION;

  public static BooleanField INITIALIZED;

  public static BooleanField PASSWORD_ERROR;

  public static BooleanField ACTION_NEEDED;

  static {
    GlobTypeLoader.init(ProviderConnection.class, "providerConnection");
  }
}

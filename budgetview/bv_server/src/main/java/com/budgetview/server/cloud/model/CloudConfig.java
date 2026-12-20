package com.budgetview.server.cloud.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.fields.BytesField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class CloudConfig {
  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  public static BytesField SAMPLE;

  static {
    GlobTypeLoader.init(CloudConfig.class, "cloudConfig");
  }
}

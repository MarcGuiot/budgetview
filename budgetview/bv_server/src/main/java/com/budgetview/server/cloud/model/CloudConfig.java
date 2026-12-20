package com.budgetview.server.cloud.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BytesField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class CloudConfig {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static BytesField SAMPLE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("cloudConfig");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    SAMPLE = builder.declareBytesField("sample");
    TYPE = builder.build();
  }
}

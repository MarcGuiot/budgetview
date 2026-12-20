package com.budgetview.server.license.model;

import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;

public class MailError {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField MAIL;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("mailError");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    MAIL = builder.declareStringField("mail");
    TYPE = builder.build();
  }

}
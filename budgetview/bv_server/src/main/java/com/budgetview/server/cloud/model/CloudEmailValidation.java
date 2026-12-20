package com.budgetview.server.cloud.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;

public class CloudEmailValidation {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField CODE;

  public static StringField EMAIL;

  public static IntegerField USER;
  public static DirectLink USER_LINK;

  public static DateTimeField CREATION_DATE;

  public static DateTimeField EXPIRATION_DATE;

  public static BooleanField VALIDATED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("cloudEmailValidation");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    CODE = builder.declareStringField("code");
    EMAIL = builder.declareStringField("email");
    USER = builder.declareIntegerField("user");
    CREATION_DATE = builder.declareDateTimeField("creationDate");
    EXPIRATION_DATE = builder.declareDateTimeField("expirationDate");
    VALIDATED = builder.declareBooleanField("validated", DefaultBoolean.create(false));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        USER_LINK = Links.first(USER_LINK, linkModel.getDirectLinkBuilder(null, "user", false).add(USER, CloudUser.ID).publish());
    });
    TYPE = builder.build();
  }
}

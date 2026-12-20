package com.budgetview.server.cloud.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.model.Provider;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class ProviderConnection {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField USER;
  public static DirectLink USER_LINK;

  public static IntegerField PROVIDER;

  public static IntegerField PROVIDER_CONNECTION;

  public static BooleanField INITIALIZED;

  public static BooleanField PASSWORD_ERROR;

  public static BooleanField ACTION_NEEDED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("providerConnection");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    USER = builder.declareIntegerField("user");
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_CONNECTION = builder.declareIntegerField("providerConnection");
    INITIALIZED = builder.declareBooleanField("initialized");
    PASSWORD_ERROR = builder.declareBooleanField("passwordError");
    ACTION_NEEDED = builder.declareBooleanField("actionNeeded");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        USER_LINK = Links.first(USER_LINK, linkModel.getDirectLinkBuilder(null, "user", false).add(USER, CloudUser.ID).publish());
    });
    TYPE = builder.build();
  }
}

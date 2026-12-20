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
import org.globsframework.core.metamodel.fields.*;

public class ProviderUpdate {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField USER;
  public static DirectLink USER_LINK;

  public static DateTimeField DATE;

  public static IntegerField PROVIDER;
  public static DirectLink PROVIDER_LINK;

  public static IntegerField PROVIDER_CONNECTION;

  public static BytesField DATA;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("providerUpdate");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    USER = builder.declareIntegerField("user");
    DATE = builder.declareDateTimeField("date");
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_CONNECTION = builder.declareIntegerField("providerConnection");
    DATA = builder.declareBytesField("data");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        USER_LINK = Links.first(USER_LINK, linkModel.getDirectLinkBuilder(null, "user", false).add(USER, CloudUser.ID).publish());
        PROVIDER_LINK = Links.first(PROVIDER_LINK, linkModel.getDirectLinkBuilder(null, "provider", false).add(PROVIDER, Provider.ID).publish());
    });
    TYPE = builder.build();
  }
}

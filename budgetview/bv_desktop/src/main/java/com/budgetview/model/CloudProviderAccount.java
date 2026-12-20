package com.budgetview.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;

public class CloudProviderAccount {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField CONNECTION;
  public static DirectLink CONNECTION_LINK;

  public static IntegerField PROVIDER_CONNECTION_ID;

  public static IntegerField PROVIDER_ACCOUNT_ID;

  public static StringField NAME;

  public static StringField NUMBER;

  public static BooleanField ENABLED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("cloudProviderAccount");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    CONNECTION = builder.declareIntegerField("connection");
    PROVIDER_CONNECTION_ID = builder.declareIntegerField("providerConnectionId");
    PROVIDER_ACCOUNT_ID = builder.declareIntegerField("providerAccountId");
    NAME = builder.declareStringField("name");
    NUMBER = builder.declareStringField("number");
    ENABLED = builder.declareBooleanField("enabled");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        CONNECTION_LINK = Links.first(CONNECTION_LINK, linkModel.getDirectLinkBuilder(null, "connection", false).add(CONNECTION, CloudProviderConnection.ID).publish());
    });
    TYPE = builder.build();
  }
}

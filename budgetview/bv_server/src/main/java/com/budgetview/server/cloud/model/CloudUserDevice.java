package com.budgetview.server.cloud.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;

public class CloudUserDevice {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField USER;
  public static DirectLink USER_LINK;

  public static StringField TOKEN;

  public static DateField LAST_SEEN;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("cloudUserDevice");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    USER = builder.declareIntegerField("user");
    TOKEN = builder.declareStringField("token");
    LAST_SEEN = builder.declareDateField("lastSeen");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        USER_LINK = Links.first(USER_LINK, linkModel.getDirectLinkBuilder(null, "user", false).add(USER, CloudUser.ID).publish());
    });
    TYPE = builder.build();
  }
}

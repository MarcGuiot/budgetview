package com.budgetview.analytics.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;

public class LogEntry {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static DateField DATE;

  public static IntegerField ENTRY_TYPE;
  public static DirectLink ENTRY_TYPE_LINK;

  public static StringField REPO_ID;
  public static StringField EMAIL;
  public static StringField IP;
  public static IntegerField JAR_VERSION;

  public static IntegerField USER;
  public static DirectLink USER_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("logEntry");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    DATE = builder.declareDateField("date", Required.UNIQUE_GLOB);
    ENTRY_TYPE = builder.declareIntegerField("entryType", Required.UNIQUE_GLOB);
    REPO_ID = builder.declareStringField("repoId");
    EMAIL = builder.declareStringField("email");
    IP = builder.declareStringField("ip");
    JAR_VERSION = builder.declareIntegerField("jarVersion");
    USER = builder.declareIntegerField("user");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ENTRY_TYPE_LINK = Links.first(ENTRY_TYPE_LINK, linkModel.getDirectLinkBuilder(null, "entryType", true).add(ENTRY_TYPE, LogEntryType.ID).publish());
        USER_LINK = Links.first(USER_LINK, linkModel.getDirectLinkBuilder(null, "user", false).add(USER, User.ID).publish());
    });
    TYPE = builder.build();
  }

}

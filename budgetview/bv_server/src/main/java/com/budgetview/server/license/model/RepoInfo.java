package com.budgetview.server.license.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;

public class RepoInfo {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField REPO_ID;

  public static DateTimeField LAST_ACCESS_DATE;

  public static LongField COUNT;

  public static LongField JAR_VERSION;

  public static IntegerField LICENSE_ID;
  public static DirectLink LICENSE_ID_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("repoInfo");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    REPO_ID = builder.declareStringField("repoId");
    LAST_ACCESS_DATE = builder.declareDateTimeField("lastAccessDate");
    COUNT = builder.declareLongField("count");
    JAR_VERSION = builder.declareLongField("jarVersion");
    LICENSE_ID = builder.declareIntegerField("licenseId");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        LICENSE_ID_LINK = Links.first(LICENSE_ID_LINK, linkModel.getDirectLinkBuilder(null, "licenseId", false).add(LICENSE_ID, License.ID).publish());
    });
    TYPE = builder.build();
  }

}
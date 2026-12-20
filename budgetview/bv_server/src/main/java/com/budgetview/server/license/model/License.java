package com.budgetview.server.license.model;

import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.DefaultLong;
import org.globsframework.core.metamodel.fields.*;

public class License {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField MAIL;

  public static StringField ACTIVATION_CODE;

  public static StringField LAST_ACTIVATION_CODE;

  public static LongField ACCESS_COUNT;

  public static DateField LAST_ACCESS_DATE;

  public static StringField REPO_ID;

  public static BytesField SIGNATURE;

  public static DateField DATE_KILLED_1;  // plus recent

  public static StringField KILLED_REPO_ID;

  public static DateField DATE_KILLED_2;

  public static DateField DATE_KILLED_3;

  public static DateField DATE_KILLED_4; // plus vieux

  public static LongField KILLED_COUNT;

  public static StringField TRANSACTION_ID;

  public static IntegerField GROUP_ID;

  public static LongField TIME_STAMP;

  public static LongField JAR_VERSION;

  public static DateField CLOUD_LICENSE_EXPIRATION_DATE;


  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("license");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    MAIL = builder.declareStringField("mail");
    ACTIVATION_CODE = builder.declareStringField("activationCode");
    LAST_ACTIVATION_CODE = builder.declareStringField("lastActivationCode");
    ACCESS_COUNT = builder.declareLongField("accessCount");
    LAST_ACCESS_DATE = builder.declareDateField("lastAccessDate");
    REPO_ID = builder.declareStringField("repoId");
    SIGNATURE = builder.declareBytesField("signature");
    DATE_KILLED_1 = builder.declareDateField("dateKilled1");
    KILLED_REPO_ID = builder.declareStringField("killedRepoId");
    DATE_KILLED_2 = builder.declareDateField("dateKilled2");
    DATE_KILLED_3 = builder.declareDateField("dateKilled3");
    DATE_KILLED_4 = builder.declareDateField("dateKilled4");
    KILLED_COUNT = builder.declareLongField("killedCount", DefaultLong.create(0L));
    TRANSACTION_ID = builder.declareStringField("transactionId");
    GROUP_ID = builder.declareIntegerField("groupId");
    TIME_STAMP = builder.declareLongField("timeStamp");
    JAR_VERSION = builder.declareLongField("jarVersion");
    CLOUD_LICENSE_EXPIRATION_DATE = builder.declareDateField("cloudLicenseExpirationDate");
    TYPE = builder.build();
  }

}

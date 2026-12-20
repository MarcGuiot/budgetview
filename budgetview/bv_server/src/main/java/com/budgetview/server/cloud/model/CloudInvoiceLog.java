package com.budgetview.server.cloud.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;
import org.globsframework.core.metamodel.annotations.AutoIncrement;

public class CloudInvoiceLog {
  public static GlobType TYPE;

  @Key
  @AutoIncrement
  public static IntegerField ID;

  @Target(CloudUser.class)
  public static LinkField USER;

  public static StringField EMAIL;

  public static DateField DATE;

  public static DoubleField AMOUNT;

  public static StringField RECEIPT_NUMBER;

  public static BooleanField EMAIL_SENT;

  static {
    GlobTypeLoader.init(CloudInvoiceLog.class, "cloudInvoiceLog");
  }
}

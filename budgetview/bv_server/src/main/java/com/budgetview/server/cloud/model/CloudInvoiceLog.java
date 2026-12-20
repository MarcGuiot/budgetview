package com.budgetview.server.cloud.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;

public class CloudInvoiceLog {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField USER;
  public static DirectLink USER_LINK;

  public static StringField EMAIL;

  public static DateField DATE;

  public static DoubleField AMOUNT;

  public static StringField RECEIPT_NUMBER;

  public static BooleanField EMAIL_SENT;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("cloudInvoiceLog");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    USER = builder.declareIntegerField("user");
    EMAIL = builder.declareStringField("email");
    DATE = builder.declareDateField("date");
    AMOUNT = builder.declareDoubleField("amount");
    RECEIPT_NUMBER = builder.declareStringField("receiptNumber");
    EMAIL_SENT = builder.declareBooleanField("emailSent");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        USER_LINK = Links.first(USER_LINK, linkModel.getDirectLinkBuilder(null, "user", false).add(USER, CloudUser.ID).publish());
    });
    TYPE = builder.build();
  }
}

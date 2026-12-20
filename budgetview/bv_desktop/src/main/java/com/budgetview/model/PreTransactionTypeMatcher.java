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

public class PreTransactionTypeMatcher {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static BooleanField FOR_OFX;

  public static StringField QIF_M;

  public static StringField QIF_P;

  public static StringField OFX_MEMO;

  public static StringField OFX_NAME;

  public static StringField OFX_CHECK_NUM;

  public static StringField LABEL;

  public static StringField ORIGINAL_LABEL;

  public static StringField BANK_TYPE;

  public static StringField GROUP_FOR_DATE;

  public static StringField DATE_FORMAT;

  public static IntegerField TRANSACTION_TYPE;
  public static DirectLink TRANSACTION_TYPE_LINK;

  public static IntegerField BANK_FORMAT;
  public static DirectLink BANK_FORMAT_LINK;


  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("transactionMatcher");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    FOR_OFX = builder.declareBooleanField("forOfx");
    QIF_M = builder.declareStringField("qifM");
    QIF_P = builder.declareStringField("qifP");
    OFX_MEMO = builder.declareStringField("ofxMemo");
    OFX_NAME = builder.declareStringField("ofxName");
    OFX_CHECK_NUM = builder.declareStringField("ofxCheckNum");
    LABEL = builder.declareStringField("label");
    ORIGINAL_LABEL = builder.declareStringField("originalLabel");
    BANK_TYPE = builder.declareStringField("bankType");
    GROUP_FOR_DATE = builder.declareStringField("groupForDate");
    DATE_FORMAT = builder.declareStringField("dateFormat");
    TRANSACTION_TYPE = builder.declareIntegerField("transactionType");
    BANK_FORMAT = builder.declareIntegerField("bankFormat");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        TRANSACTION_TYPE_LINK = Links.first(TRANSACTION_TYPE_LINK, linkModel.getDirectLinkBuilder(null, "transactionType", false).add(TRANSACTION_TYPE, TransactionType.ID).publish());
        BANK_FORMAT_LINK = Links.first(BANK_FORMAT_LINK, linkModel.getDirectLinkBuilder(null, "bankFormat", false).add(BANK_FORMAT, BankFormat.ID).publish());
    });
    TYPE = builder.build();
  }
}

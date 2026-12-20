package com.budgetview.model;

import org.globsframework.support.GlobModels;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.model.Provider;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.Glob;

public class ImportedTransaction {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField DATE;

  public static StringField BANK_DATE;

  public static DoubleField AMOUNT;

  public static StringField NOTE;

  public static StringField SIMPLE_LABEL;

  public static StringField OFX_CHECK_NUM;

  public static StringField OFX_NAME;

  public static StringField OFX_MEMO;

  public static StringField QIF_M;

  public static StringField QIF_P;

  public static StringField BANK_TRANSACTION_TYPE;  // N for qif, TRNTYPE for ofx.

  public static BooleanField IS_CARD;

  public static IntegerField IMPORT_TYPE;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField SERIES;
  public static DirectLink SERIES_LINK;

  public static BooleanField SPLIT;

  public static IntegerField SPLIT_SOURCE;
  public static DirectLink SPLIT_SOURCE_LINK;

  public static IntegerField PROVIDER;
  public static DirectLink PROVIDER_LINK;

  public static IntegerField PROVIDER_ACCOUNT_ID;

  public static IntegerField PROVIDER_CONNECTION_ID;

  public static IntegerField PROVIDER_TRANSACTION_ID;

  public static BooleanField DELETED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("importedTransaction");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    DATE = builder.declareStringField("date");
    BANK_DATE = builder.declareStringField("bankDate");
    AMOUNT = builder.declareDoubleField("amount");
    NOTE = builder.declareStringField("note");
    SIMPLE_LABEL = builder.declareStringField("simpleLabel");
    OFX_CHECK_NUM = builder.declareStringField("ofxCheckNum");
    OFX_NAME = builder.declareStringField("ofxName");
    OFX_MEMO = builder.declareStringField("ofxMemo");
    QIF_M = builder.declareStringField("qifM");
    QIF_P = builder.declareStringField("qifP");
    BANK_TRANSACTION_TYPE = builder.declareStringField("bankTransactionType");
    IS_CARD = builder.declareBooleanField("isCard");
    IMPORT_TYPE = builder.declareIntegerField("importType");
    ACCOUNT = builder.declareIntegerField("account");
    SERIES = builder.declareIntegerField("series");
    SPLIT = builder.declareBooleanField("split");
    SPLIT_SOURCE = builder.declareIntegerField("splitSource");
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_ACCOUNT_ID = builder.declareIntegerField("providerAccountId");
    PROVIDER_CONNECTION_ID = builder.declareIntegerField("providerConnectionId");
    PROVIDER_TRANSACTION_ID = builder.declareIntegerField("providerTransactionId");
    DELETED = builder.declareBooleanField("deleted");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, RealAccount.ID).publish());
        SERIES_LINK = Links.first(SERIES_LINK, linkModel.getDirectLinkBuilder(null, "series", false).add(SERIES, ImportedSeries.ID).publish());
        SPLIT_SOURCE_LINK = Links.first(SPLIT_SOURCE_LINK, linkModel.getDirectLinkBuilder(null, "splitSource", false).add(SPLIT_SOURCE, ImportedTransaction.ID).publish());
        PROVIDER_LINK = Links.first(PROVIDER_LINK, linkModel.getDirectLinkBuilder(null, "provider", false).add(PROVIDER, Provider.ID).publish());
    });
    TYPE = builder.build();
    GlobModels.publishLinks(TYPE);
  }

  public static ImportType getImportType(Glob transaction) {
    return ImportType.get(transaction.get(IMPORT_TYPE));
  }
}
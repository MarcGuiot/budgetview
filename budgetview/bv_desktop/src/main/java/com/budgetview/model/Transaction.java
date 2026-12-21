package com.budgetview.model;
import org.globsframework.ui.model.*;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import org.globsframework.support.JavaStrings;
import java.util.function.Predicate;
import com.budgetview.shared.model.Provider;
import com.budgetview.shared.utils.AmountFormat;
import com.budgetview.shared.utils.GlobSerializer;
import com.budgetview.utils.TransactionComparator;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.MultiFieldNotUniqueIndex;
import org.globsframework.sql.index.NotUniqueIndex;
import org.globsframework.core.model.*;
import org.globsframework.model.format.GlobDump;
import org.globsframework.core.utils.Utils;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.util.Arrays;

import static org.globsframework.core.model.FieldValue.value;

public class Transaction {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField LABEL;

  public static IntegerField POSITION_MONTH; // yyyymm format
  public static DirectLink POSITION_MONTH_LINK;
  public static IntegerField POSITION_DAY; // Starts at 1

  public static DoubleField AMOUNT;

  public static IntegerField MONTH; // yyyymm format
  public static DirectLink MONTH_LINK;
  public static IntegerField DAY; // Starts at 1

  public static IntegerField BUDGET_MONTH; // yyyymm format
  public static DirectLink BUDGET_MONTH_LINK;
  public static IntegerField BUDGET_DAY; // Starts at 1

  public static IntegerField BANK_MONTH; // yyyymm format
  public static DirectLink BANK_MONTH_LINK;
  public static IntegerField BANK_DAY; // Starts at 1

  public static DoubleField SUMMARY_POSITION;

  public static DoubleField ACCOUNT_POSITION;

  public static StringField ORIGINAL_LABEL;

  public static StringField NOTE;

  public static StringField OFX_CHECK_NUM;

  public static StringField OFX_NAME;

  public static StringField OFX_MEMO;

  public static StringField QIF_M;

  public static StringField QIF_P;

  public static StringField BANK_TRANSACTION_TYPE;  //QIF : N et ofx : TRNTYPE

  public static IntegerField IMPORT_TYPE;

  public static StringField LABEL_FOR_CATEGORISATION;

  public static IntegerField TRANSACTION_TYPE;
  public static DirectLink TRANSACTION_TYPE_LINK;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField ORIGINAL_ACCOUNT;
  public static DirectLink ORIGINAL_ACCOUNT_LINK;

  // si == null => pas une operation importée.
  public static IntegerField IMPORT;
  public static DirectLink IMPORT_LINK;

  public static BooleanField SPLIT;

  public static IntegerField SPLIT_SOURCE;
  public static DirectLink SPLIT_SOURCE_LINK;

  public static IntegerField DAY_BEFORE_SHIFT;

  public static IntegerField SERIES;
  public static DirectLink SERIES_LINK;

  public static IntegerField SUB_SERIES;
  public static DirectLink SUB_SERIES_LINK;

  public static BooleanField PLANNED;

  public static BooleanField MIRROR;

  /**
   * @deprecated
   **/
  public static BooleanField CREATED_BY_SERIES;

  public static IntegerField NOT_IMPORTED_TRANSACTION;
  public static DirectLink NOT_IMPORTED_TRANSACTION_LINK;

  public static BooleanField RECONCILIATION_ANNOTATION_SET;

  public static BooleanField TO_RECONCILE;

  public static NotUniqueIndex LABEL_FOR_CATEGORISATION_INDEX;

  public static MultiFieldNotUniqueIndex SERIES_INDEX;

  public static NotUniqueIndex POSITION_MONTH_INDEX;

  public static IntegerField PROVIDER;
  public static DirectLink PROVIDER_LINK;

  public static IntegerField PROVIDER_CONNECTION_ID;

  public static IntegerField PROVIDER_ACCOUNT_ID;

  public static IntegerField PROVIDER_TRANSACTION_ID;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("transaction");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LABEL = builder.declareStringField("label", NamingField.UNIQUE_GLOB);
    POSITION_MONTH = builder.declareIntegerField("positionMonth", Required.UNIQUE_GLOB);
    POSITION_DAY = builder.declareIntegerField("positionDay", Required.UNIQUE_GLOB);
    AMOUNT = builder.declareDoubleField("amount", Required.UNIQUE_GLOB);
    MONTH = builder.declareIntegerField("month", Required.UNIQUE_GLOB);
    DAY = builder.declareIntegerField("day", Required.UNIQUE_GLOB);
    BUDGET_MONTH = builder.declareIntegerField("budgetMonth", Required.UNIQUE_GLOB);
    BUDGET_DAY = builder.declareIntegerField("budgetDay", Required.UNIQUE_GLOB);
    BANK_MONTH = builder.declareIntegerField("bankMonth", Required.UNIQUE_GLOB);
    BANK_DAY = builder.declareIntegerField("bankDay", Required.UNIQUE_GLOB);
    SUMMARY_POSITION = builder.declareDoubleField("summaryPosition", DoublePrecision.create(4));
    ACCOUNT_POSITION = builder.declareDoubleField("accountPosition", DoublePrecision.create(4));
    ORIGINAL_LABEL = builder.declareStringField("originalLabel");
    NOTE = builder.declareStringField("note");
    OFX_CHECK_NUM = builder.declareStringField("ofxCheckNum");
    OFX_NAME = builder.declareStringField("ofxName");
    OFX_MEMO = builder.declareStringField("ofxMemo");
    QIF_M = builder.declareStringField("qifM");
    QIF_P = builder.declareStringField("qifP");
    BANK_TRANSACTION_TYPE = builder.declareStringField("bankTransactionType");
    IMPORT_TYPE = builder.declareIntegerField("importType");
    LABEL_FOR_CATEGORISATION = builder.declareStringField("labelForCategorisation");
    TRANSACTION_TYPE = builder.declareIntegerField("transactionType", Required.UNIQUE_GLOB);
    ACCOUNT = builder.declareIntegerField("account");
    ORIGINAL_ACCOUNT = builder.declareIntegerField("originalAccount");
    IMPORT = builder.declareIntegerField("import");
    SPLIT = builder.declareBooleanField("split");
    SPLIT_SOURCE = builder.declareIntegerField("splitSource");
    DAY_BEFORE_SHIFT = builder.declareIntegerField("dayBeforeShift");
    SERIES = builder.declareIntegerField("series", DefaultInteger.create(1), Required.UNIQUE_GLOB);
    SUB_SERIES = builder.declareIntegerField("subSeries");
    PLANNED = builder.declareBooleanField("planned", DefaultBoolean.create(false));
    MIRROR = builder.declareBooleanField("mirror", DefaultBoolean.create(false));
    CREATED_BY_SERIES = builder.declareBooleanField("createdBySeries", DefaultBoolean.create(false));
    NOT_IMPORTED_TRANSACTION = builder.declareIntegerField("notImportedTransaction");
    RECONCILIATION_ANNOTATION_SET = builder.declareBooleanField("reconciliationAnnotationSet");
    TO_RECONCILE = builder.declareBooleanField("toReconcile");
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_CONNECTION_ID = builder.declareIntegerField("providerConnectionId");
    PROVIDER_ACCOUNT_ID = builder.declareIntegerField("providerAccountId");
    PROVIDER_TRANSACTION_ID = builder.declareIntegerField("providerTransactionId");
    builder.addAnnotation(DbIndex.notUnique("LABEL_FOR_CATEGORISATION_INDEX", LABEL_FOR_CATEGORISATION));
    builder.addAnnotation(DbIndex.notUnique("SERIES_INDEX", SERIES, POSITION_MONTH));
    builder.addAnnotation(DbIndex.notUnique("POSITION_MONTH_INDEX", POSITION_MONTH));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        POSITION_MONTH_LINK = Links.first(POSITION_MONTH_LINK, linkModel.getDirectLinkBuilder(null, "positionMonth", true).add(POSITION_MONTH, Month.ID).publish());
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", true).add(MONTH, Month.ID).publish());
        BUDGET_MONTH_LINK = Links.first(BUDGET_MONTH_LINK, linkModel.getDirectLinkBuilder(null, "budgetMonth", true).add(BUDGET_MONTH, Month.ID).publish());
        BANK_MONTH_LINK = Links.first(BANK_MONTH_LINK, linkModel.getDirectLinkBuilder(null, "bankMonth", true).add(BANK_MONTH, Month.ID).publish());
        TRANSACTION_TYPE_LINK = Links.first(TRANSACTION_TYPE_LINK, linkModel.getDirectLinkBuilder(null, "transactionType", true).add(TRANSACTION_TYPE, TransactionType.ID).publish());
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
        ORIGINAL_ACCOUNT_LINK = Links.first(ORIGINAL_ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "originalAccount", false).add(ORIGINAL_ACCOUNT, Account.ID).publish());
        IMPORT_LINK = Links.first(IMPORT_LINK, linkModel.getDirectLinkBuilder(null, "import", false).add(IMPORT, TransactionImport.ID).publish());
        SPLIT_SOURCE_LINK = Links.first(SPLIT_SOURCE_LINK, linkModel.getDirectLinkBuilder(null, "splitSource", false).add(SPLIT_SOURCE, Transaction.ID).publish());
        SERIES_LINK = Links.first(SERIES_LINK, linkModel.getDirectLinkBuilder(null, "series", true).add(SERIES, Series.ID).publish());
        SUB_SERIES_LINK = Links.first(SUB_SERIES_LINK, linkModel.getDirectLinkBuilder(null, "subSeries", false).add(SUB_SERIES, SubSeries.ID).publish());
        NOT_IMPORTED_TRANSACTION_LINK = Links.first(NOT_IMPORTED_TRANSACTION_LINK, linkModel.getDirectLinkBuilder(null, "notImportedTransaction", false).add(NOT_IMPORTED_TRANSACTION, Transaction.ID).publish());
        PROVIDER_LINK = Links.first(PROVIDER_LINK, linkModel.getDirectLinkBuilder(null, "provider", false).add(PROVIDER, Provider.ID).publish());
    });
    TYPE = builder.build();
    LABEL_FOR_CATEGORISATION_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "LABEL_FOR_CATEGORISATION_INDEX");
    SERIES_INDEX = (MultiFieldNotUniqueIndex) DbIndex.findIndex(TYPE, "SERIES_INDEX");
    POSITION_MONTH_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "POSITION_MONTH_INDEX");
  }

  public static Glob[] getAllSortedByPositionDate(GlobRepository repository, final Predicate<Glob> filter,
                                                  TransactionComparator comparator) {
    Glob[] transactions = new Glob[0];
    int total = 0;
    GlobList orderedMonth = GlobList.of(repository.getAll(Month.TYPE)).sort(Month.ID);
    int pendingMonthCount = orderedMonth.size();
    for (Glob month : orderedMonth) {
      GlobList globs = GlobList.of(repository.findByIndex(POSITION_MONTH_INDEX, month.get(Month.ID)))
        .filterSelf(filter, repository);
      if (total + globs.size() > transactions.length) {
        transactions = Arrays.copyOf(transactions, total + globs.size() * pendingMonthCount);
      }
      for (Glob glob : globs) {
        transactions[total++] = glob;
      }
      pendingMonthCount--;
    }
    if (total != transactions.length) {
      transactions = Arrays.copyOf(transactions, total);
    }
    Arrays.sort(transactions, 0, total, comparator);
    return transactions;
  }

  public static int fullDate(Glob transaction) {
    return transaction.get(MONTH) * 100 + transaction.get(DAY);
  }

  public static int fullPositionDate(Glob transaction) {
    return transaction.get(POSITION_MONTH) * 100 + transaction.get(POSITION_DAY);
  }

  public static int fullBankDate(Glob transaction) {
    return transaction.get(BANK_MONTH) * 100 + transaction.get(BANK_DAY);
  }

  public static boolean isSplitTransaction(Glob transaction) {
    return isSplitPart(transaction) || isSplitSource(transaction);
  }

  public static boolean isSplitPart(Glob transaction) {
    return transaction.get(SPLIT_SOURCE) != null;
  }

  public static boolean isSplitSource(Glob transaction) {
    return transaction.isTrue(SPLIT);
  }

  public static double subtract(double initialValue, double amount) {
    return Math.rint(Math.signum(initialValue) * (Math.abs(initialValue) - Math.abs(amount)) * 100.0) / 100.0;
  }

  public static boolean isPlanned(Glob transaction) {
    return transaction.isTrue(Transaction.PLANNED);
  }

  public static String anonymise(String labelOrNote) {
    String[] strings = labelOrNote.split(" ");
    StringBuilder builder = new StringBuilder();
    for (String string : strings) {
      int i = string.length() - 1;
      boolean noDigits = true;
      while (i >= 0) {
        char c = string.charAt(i);
        if (c >= '0' && c <= '9') {
          noDigits = false;
          break;
        }
        i--;
      }
      if (noDigits) {
        builder.append(" ").append(string);
      }
    }
    return builder.toString().replaceAll("  *", " ").trim();
  }

  public static String anonymise(String note, String label, Integer transactionType) {
    String labelOrNote;
    if (TransactionType.getId(TransactionType.CHECK).equals(transactionType)
        || TransactionType.getId(TransactionType.WITHDRAWAL).equals(transactionType)
        || TransactionType.getId(TransactionType.DEPOSIT).equals(transactionType)) {
      labelOrNote = note;
    }
    else {
      labelOrNote = label;
    }
    if (labelOrNote == null || labelOrNote.length() == 0) {
      return null;
    }
    return anonymise(labelOrNote);
  }

  public static boolean isMirrorTransaction(FieldValues values) {
    return values.isTrue(MIRROR);
  }

  public static boolean isManuallyCreated(Glob transaction) {
    return transaction != null && transaction.get(Transaction.TO_RECONCILE) != null;
  }

  public static String getLabel(boolean planned, Glob series) {
    if (planned) {
      return Series.getPlannedTransactionLabel(series.get(Series.ID), series);
    }
    else {
      return series.get(Series.NAME).toUpperCase();
    }
  }

  public static boolean isUncategorized(Glob transaction) {
    return (transaction != null) && Utils.equal(Series.UNCATEGORIZED_SERIES_ID, transaction.get(SERIES));
  }

  public static boolean isCategorized(Glob transaction) {
    return (transaction != null) && !Utils.equal(Series.UNCATEGORIZED_SERIES_ID, transaction.get(SERIES));
  }

  public static boolean isToReconcile(Glob transaction) {
    return transaction.isTrue(TO_RECONCILE);
  }

  public static boolean isOpenCloseAccount(FieldValues transaction) {
    Integer type = transaction.get(TRANSACTION_TYPE);
    return type != null && (type.equals(TransactionType.OPEN_ACCOUNT_EVENT.getId()) ||
                            type.equals(TransactionType.CLOSE_ACCOUNT_EVENT.getId()));
  }

  public static void uncategorize(GlobList transactions, GlobRepository repository) {
    try {
      repository.startChangeSet();
      for (Glob transaction : transactions) {
        uncategorize(transaction, repository);
      }
    }
    finally {
      repository.completeChangeSet();
    }
  }

  public static void uncategorize(Glob transaction, GlobRepository repository) {
    repository.update(transaction.getKey(),
                      value(SERIES, Series.UNCATEGORIZED_SERIES_ID),
                      value(SUB_SERIES, null));
  }

  public static GlobList getAllForSeries(Integer seriesId, GlobRepository repository) {
    return GlobList.of(repository.findByIndex(SERIES_INDEX, SERIES, seriesId).getGlobs());
  }

  public static GlobList getAllForSeriesAndMonth(Integer seriesId, Integer monthId, GlobRepository repository) {
    return GlobList.of(repository.findByIndex(SERIES_INDEX, SERIES, seriesId)
      .findByIndex(POSITION_MONTH, monthId).getGlobs());
  }

  public static ImportType getImportType(Glob transaction) {
    return ImportType.get(transaction.get(IMPORT_TYPE));
  }

  public static String toString(Glob transaction) {
    return GlobDump.init(transaction)
      .add(LABEL)
      .add(ID)
      .add("amount", AmountFormat.toString(transaction.get(AMOUNT)))
      .add("date", Month.toCompactString(transaction.get(MONTH), transaction.get(DAY)))
      .add("bankDate", Month.toCompactString(transaction.get(BANK_MONTH), transaction.get(BANK_DAY)))
      .toString();
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 14;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeUtf8String(fieldValues.get(Transaction.ORIGINAL_LABEL));
      output.writeUtf8String(fieldValues.get(Transaction.LABEL));
      output.writeUtf8String(fieldValues.get(Transaction.LABEL_FOR_CATEGORISATION));
      output.writeUtf8String(fieldValues.get(Transaction.BANK_TRANSACTION_TYPE));
      output.writeUtf8String(fieldValues.get(Transaction.NOTE));
      output.writeInteger(fieldValues.get(Transaction.MONTH));
      output.writeInteger(fieldValues.get(Transaction.DAY));
      output.writeInteger(fieldValues.get(Transaction.BUDGET_MONTH));
      output.writeInteger(fieldValues.get(Transaction.BUDGET_DAY));
      output.writeInteger(fieldValues.get(Transaction.BANK_MONTH));
      output.writeInteger(fieldValues.get(Transaction.BANK_DAY));
      output.writeInteger(fieldValues.get(Transaction.POSITION_MONTH));
      output.writeInteger(fieldValues.get(Transaction.POSITION_DAY));
      output.writeDouble(fieldValues.get(Transaction.AMOUNT));
      output.writeDouble(fieldValues.get(Transaction.SUMMARY_POSITION));
      output.writeDouble(fieldValues.get(Transaction.ACCOUNT_POSITION));
      output.writeInteger(fieldValues.get(Transaction.ACCOUNT));
      output.writeInteger(fieldValues.get(Transaction.ORIGINAL_ACCOUNT));
      output.writeInteger(fieldValues.get(Transaction.TRANSACTION_TYPE));
      output.writeBoolean(fieldValues.get(Transaction.SPLIT));
      output.writeInteger(fieldValues.get(Transaction.SPLIT_SOURCE));
      output.writeInteger(fieldValues.get(Transaction.DAY_BEFORE_SHIFT));
      output.writeInteger(fieldValues.get(Transaction.SERIES));
      output.writeInteger(fieldValues.get(Transaction.SUB_SERIES));
      output.writeBoolean(fieldValues.get(Transaction.PLANNED));
      output.writeBoolean(fieldValues.get(Transaction.MIRROR));
      output.writeBoolean(fieldValues.get(Transaction.CREATED_BY_SERIES));
      output.writeInteger(fieldValues.get(Transaction.NOT_IMPORTED_TRANSACTION));
      output.writeUtf8String(fieldValues.get(Transaction.OFX_CHECK_NUM));
      output.writeUtf8String(fieldValues.get(Transaction.OFX_MEMO));
      output.writeUtf8String(fieldValues.get(Transaction.OFX_NAME));
      output.writeUtf8String(fieldValues.get(Transaction.QIF_M));
      output.writeUtf8String(fieldValues.get(Transaction.QIF_P));
      output.writeInteger(fieldValues.get(Transaction.IMPORT_TYPE));
      output.writeInteger(fieldValues.get(Transaction.IMPORT));
      output.writeBoolean(fieldValues.get(Transaction.RECONCILIATION_ANNOTATION_SET));
      output.writeBoolean(fieldValues.get(Transaction.TO_RECONCILE));
      output.writeInteger(fieldValues.get(Transaction.PROVIDER));
      output.writeInteger(fieldValues.get(Transaction.PROVIDER_CONNECTION_ID));
      output.writeInteger(fieldValues.get(Transaction.PROVIDER_ACCOUNT_ID));
      output.writeInteger(fieldValues.get(Transaction.PROVIDER_TRANSACTION_ID));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 14) {
        deserializeDataV14(fieldSetter, data);
      }
      else if (version == 13) {
        deserializeDataV13(fieldSetter, data);
      }
      else if (version == 12) {
        deserializeDataV12(fieldSetter, data);
      }
      else if (version == 11) {
        deserializeDataV11(fieldSetter, data);
      }
      else if (version == 10) {
        deserializeDataV10(fieldSetter, data);
      }
      else if (version == 9) {
        deserializeDataV9(fieldSetter, data);
      }
      else if (version == 8) {
        deserializeDataV8(fieldSetter, data);
      }
      else if (version == 7) {
        deserializeDataV7(fieldSetter, data);
      }
      else if (version == 6) {
        deserializeDataV6(fieldSetter, data);
      }
      else if (version == 5) {
        deserializeDataV5(fieldSetter, data);
      }
      else if (version == 4) {
        deserializeDataV4(fieldSetter, data);
      }
      else if (version == 3) {
        deserializeDataV3(fieldSetter, data);
      }
      else if (version == 2) {
        deserializeDataV2(fieldSetter, data);
      }
      else if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV14(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      fieldSetter.set(Transaction.MONTH, input.readInteger());
      fieldSetter.set(Transaction.DAY, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_DAY, input.readInteger());
      fieldSetter.set(Transaction.BANK_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BANK_DAY, input.readInteger());
      fieldSetter.set(Transaction.POSITION_MONTH, input.readInteger());
      fieldSetter.set(Transaction.POSITION_DAY, input.readInteger());
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT, input.readInteger());
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, input.readInteger());
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.SUB_SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE, input.readInteger());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, input.readBoolean());
      fieldSetter.set(Transaction.TO_RECONCILE, input.readBoolean());
      fieldSetter.set(Transaction.PROVIDER, input.readInteger());
      fieldSetter.set(Transaction.PROVIDER_CONNECTION_ID, input.readInteger());
      fieldSetter.set(Transaction.PROVIDER_ACCOUNT_ID, input.readInteger());
      fieldSetter.set(Transaction.PROVIDER_TRANSACTION_ID, input.readInteger());
    }

    private void deserializeDataV13(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      fieldSetter.set(Transaction.MONTH, input.readInteger());
      fieldSetter.set(Transaction.DAY, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_DAY, input.readInteger());
      fieldSetter.set(Transaction.BANK_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BANK_DAY, input.readInteger());
      fieldSetter.set(Transaction.POSITION_MONTH, input.readInteger());
      fieldSetter.set(Transaction.POSITION_DAY, input.readInteger());
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT, input.readInteger());
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, input.readInteger());
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.SUB_SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE, input.readInteger());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, input.readBoolean());
      fieldSetter.set(Transaction.TO_RECONCILE, input.readBoolean());
      fieldSetter.set(Transaction.PROVIDER, input.readInteger());
      fieldSetter.set(Transaction.PROVIDER_ACCOUNT_ID, input.readInteger());
      fieldSetter.set(Transaction.PROVIDER_TRANSACTION_ID, input.readInteger());
    }

    private void deserializeDataV12(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      fieldSetter.set(Transaction.MONTH, input.readInteger());
      fieldSetter.set(Transaction.DAY, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_DAY, input.readInteger());
      fieldSetter.set(Transaction.BANK_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BANK_DAY, input.readInteger());
      fieldSetter.set(Transaction.POSITION_MONTH, input.readInteger());
      fieldSetter.set(Transaction.POSITION_DAY, input.readInteger());
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT, input.readInteger());
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, input.readInteger());
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.SUB_SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE, input.readInteger());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, input.readBoolean());
      fieldSetter.set(Transaction.TO_RECONCILE, input.readBoolean());
    }

    private void deserializeDataV11(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      fieldSetter.set(Transaction.MONTH, input.readInteger());
      fieldSetter.set(Transaction.DAY, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_DAY, input.readInteger());
      fieldSetter.set(Transaction.BANK_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BANK_DAY, input.readInteger());
      fieldSetter.set(Transaction.POSITION_MONTH, input.readInteger());
      fieldSetter.set(Transaction.POSITION_DAY, input.readInteger());
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT, input.readInteger());
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, input.readInteger());
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.SUB_SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE,
                      Boolean.TRUE.equals(input.readBoolean()) ? ImportType.OFX.getId() : ImportType.QIF.getId());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, input.readBoolean());
      fieldSetter.set(Transaction.TO_RECONCILE, input.readBoolean());
    }

    private void deserializeDataV10(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      fieldSetter.set(Transaction.MONTH, input.readInteger());
      fieldSetter.set(Transaction.DAY, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_DAY, input.readInteger());
      fieldSetter.set(Transaction.BANK_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BANK_DAY, input.readInteger());
      fieldSetter.set(Transaction.POSITION_MONTH, input.readInteger());
      fieldSetter.set(Transaction.POSITION_DAY, input.readInteger());
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.SUB_SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE,
                      Boolean.TRUE.equals(input.readBoolean()) ? ImportType.OFX.getId() : ImportType.QIF.getId());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, input.readBoolean());
      fieldSetter.set(Transaction.TO_RECONCILE, input.readBoolean());
    }

    private void deserializeDataV9(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      fieldSetter.set(Transaction.MONTH, input.readInteger());
      fieldSetter.set(Transaction.DAY, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_DAY, input.readInteger());
      fieldSetter.set(Transaction.BANK_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BANK_DAY, input.readInteger());
      fieldSetter.set(Transaction.POSITION_MONTH, input.readInteger());
      fieldSetter.set(Transaction.POSITION_DAY, input.readInteger());
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.SUB_SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE,
                      Boolean.TRUE.equals(input.readBoolean()) ? ImportType.OFX.getId() : ImportType.QIF.getId());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, input.readBoolean());
    }

    private void deserializeDataV8(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      fieldSetter.set(Transaction.MONTH, input.readInteger());
      fieldSetter.set(Transaction.DAY, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BUDGET_DAY, input.readInteger());
      fieldSetter.set(Transaction.BANK_MONTH, input.readInteger());
      fieldSetter.set(Transaction.BANK_DAY, input.readInteger());
      fieldSetter.set(Transaction.POSITION_MONTH, input.readInteger());
      fieldSetter.set(Transaction.POSITION_DAY, input.readInteger());
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.SUB_SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE,
                      Boolean.TRUE.equals(input.readBoolean()) ? ImportType.OFX.getId() : ImportType.QIF.getId());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, false);
    }

    private void deserializeDataV7(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      Integer userMonth = input.readInteger();
      Integer userDay = input.readInteger();
      fieldSetter.set(Transaction.BUDGET_MONTH, userMonth);
      fieldSetter.set(Transaction.BUDGET_DAY, userDay);
      fieldSetter.set(Transaction.MONTH, userMonth);
      fieldSetter.set(Transaction.DAY, userDay);
      Integer bankMonth = input.readInteger();
      Integer bankDay = input.readInteger();
      fieldSetter.set(Transaction.POSITION_MONTH, bankMonth);
      fieldSetter.set(Transaction.POSITION_DAY, bankDay);
      fieldSetter.set(Transaction.BANK_MONTH, bankMonth);
      fieldSetter.set(Transaction.BANK_DAY, bankDay);
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.SUB_SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE,
                      Boolean.TRUE.equals(input.readBoolean()) ? ImportType.OFX.getId() : ImportType.QIF.getId());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, false);
    }

    private void deserializeDataV6(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      Integer userMonth = input.readInteger();
      Integer userDay = input.readInteger();
      fieldSetter.set(Transaction.BUDGET_MONTH, userMonth);
      fieldSetter.set(Transaction.BUDGET_DAY, userDay);
      fieldSetter.set(Transaction.MONTH, userMonth);
      fieldSetter.set(Transaction.DAY, userDay);
      Integer bankMonth = input.readInteger();
      Integer bankDay = input.readInteger();
      fieldSetter.set(Transaction.POSITION_MONTH, bankMonth);
      fieldSetter.set(Transaction.POSITION_DAY, bankDay);
      fieldSetter.set(Transaction.BANK_MONTH, bankMonth);
      fieldSetter.set(Transaction.BANK_DAY, bankDay);
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      input.readInteger(); // Transaction.CATEGORY
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.DAY_BEFORE_SHIFT, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE,
                      Boolean.TRUE.equals(input.readBoolean()) ? ImportType.OFX.getId() : ImportType.QIF.getId());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, false);
    }

    private void deserializeDataV5(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      Integer userMonth = input.readInteger();
      Integer userDay = input.readInteger();
      fieldSetter.set(Transaction.BUDGET_MONTH, userMonth);
      fieldSetter.set(Transaction.BUDGET_DAY, userDay);
      fieldSetter.set(Transaction.MONTH, userMonth);
      fieldSetter.set(Transaction.DAY, userDay);
      Integer bankMonth = input.readInteger();
      Integer bankDay = input.readInteger();
      fieldSetter.set(Transaction.POSITION_MONTH, bankMonth);
      fieldSetter.set(Transaction.POSITION_DAY, bankDay);
      fieldSetter.set(Transaction.BANK_MONTH, bankMonth);
      fieldSetter.set(Transaction.BANK_DAY, bankDay);
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      input.readInteger(); // Transaction.CATEGORY
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.OFX_CHECK_NUM, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_MEMO, input.readUtf8String());
      fieldSetter.set(Transaction.OFX_NAME, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_M, input.readUtf8String());
      fieldSetter.set(Transaction.QIF_P, input.readUtf8String());
      fieldSetter.set(Transaction.IMPORT_TYPE,
                      Boolean.TRUE.equals(input.readBoolean()) ? ImportType.OFX.getId() : ImportType.QIF.getId());
      fieldSetter.set(Transaction.IMPORT, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, false);
    }

    private void deserializeDataV4(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      Integer userMonth = input.readInteger();
      Integer userDay = input.readInteger();
      fieldSetter.set(Transaction.BUDGET_MONTH, userMonth);
      fieldSetter.set(Transaction.BUDGET_DAY, userDay);
      fieldSetter.set(Transaction.MONTH, userMonth);
      fieldSetter.set(Transaction.DAY, userDay);
      Integer bankMonth = input.readInteger();
      Integer bankDay = input.readInteger();
      fieldSetter.set(Transaction.POSITION_MONTH, bankMonth);
      fieldSetter.set(Transaction.POSITION_DAY, bankDay);
      fieldSetter.set(Transaction.BANK_MONTH, bankMonth);
      fieldSetter.set(Transaction.BANK_DAY, bankDay);
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      input.readInteger(); // Transaction.CATEGORY
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.NOT_IMPORTED_TRANSACTION, input.readInteger());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, false);
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      Integer userMonth = input.readInteger();
      Integer userDay = input.readInteger();
      fieldSetter.set(Transaction.BUDGET_MONTH, userMonth);
      fieldSetter.set(Transaction.BUDGET_DAY, userDay);
      fieldSetter.set(Transaction.MONTH, userMonth);
      fieldSetter.set(Transaction.DAY, userDay);
      Integer bankMonth = input.readInteger();
      Integer bankDay = input.readInteger();
      fieldSetter.set(Transaction.POSITION_MONTH, bankMonth);
      fieldSetter.set(Transaction.POSITION_DAY, bankDay);
      fieldSetter.set(Transaction.BANK_MONTH, bankMonth);
      fieldSetter.set(Transaction.BANK_DAY, bankDay);
      fieldSetter.set(Transaction.AMOUNT, input.readDouble());
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      fieldSetter.set(Transaction.TRANSACTION_TYPE, input.readInteger());
      input.readInteger(); // Transaction.CATEGORY
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.MIRROR, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, input.readBoolean());
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, false);
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL, input.readUtf8String());
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, input.readUtf8String());
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, input.readUtf8String());
      fieldSetter.set(Transaction.NOTE, input.readUtf8String());
      Integer userMonth = input.readInteger();
      Integer userDay = input.readInteger();
      fieldSetter.set(Transaction.BUDGET_MONTH, userMonth);
      fieldSetter.set(Transaction.BUDGET_DAY, userDay);
      fieldSetter.set(Transaction.MONTH, userMonth);
      fieldSetter.set(Transaction.DAY, userDay);
      Integer bankMonth = input.readInteger();
      Integer bankDay = input.readInteger();
      fieldSetter.set(Transaction.POSITION_MONTH, bankMonth);
      fieldSetter.set(Transaction.POSITION_DAY, bankDay);
      fieldSetter.set(Transaction.BANK_MONTH, bankMonth);
      fieldSetter.set(Transaction.BANK_DAY, bankDay);
      Double amount = input.readDouble();
      fieldSetter.set(Transaction.AMOUNT, amount);
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      Integer transactionType = input.readInteger();
      if (transactionType == TransactionType.PLANNED.getId()) {
        if (amount > 0) {
          fieldSetter.set(Transaction.TRANSACTION_TYPE, TransactionType.VIREMENT.getId());
        }
        else {
          fieldSetter.set(Transaction.TRANSACTION_TYPE, TransactionType.PRELEVEMENT.getId());
        }
      }
      else {
        fieldSetter.set(Transaction.TRANSACTION_TYPE, transactionType);
      }
      input.readInteger(); // Transaction.CATEGORY
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, false);
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, false);
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Transaction.ORIGINAL_LABEL, JavaStrings.read(input));
      fieldSetter.set(Transaction.LABEL, JavaStrings.read(input));
      fieldSetter.set(Transaction.LABEL_FOR_CATEGORISATION, JavaStrings.read(input));
      fieldSetter.set(Transaction.BANK_TRANSACTION_TYPE, JavaStrings.read(input));
      fieldSetter.set(Transaction.NOTE, JavaStrings.read(input));
      Integer userMonth = input.readInteger();
      Integer userDay = input.readInteger();
      fieldSetter.set(Transaction.BUDGET_MONTH, userMonth);
      fieldSetter.set(Transaction.BUDGET_DAY, userDay);
      fieldSetter.set(Transaction.MONTH, userMonth);
      fieldSetter.set(Transaction.DAY, userDay);
      Integer bankMonth = input.readInteger();
      Integer bankDay = input.readInteger();
      fieldSetter.set(Transaction.POSITION_MONTH, bankMonth);
      fieldSetter.set(Transaction.POSITION_DAY, bankDay);
      fieldSetter.set(Transaction.BANK_MONTH, bankMonth);
      fieldSetter.set(Transaction.BANK_DAY, bankDay);
      Double amount = input.readDouble();
      fieldSetter.set(Transaction.AMOUNT, amount);
      fieldSetter.set(Transaction.SUMMARY_POSITION, input.readDouble());
      fieldSetter.set(Transaction.ACCOUNT_POSITION, input.readDouble());
      Integer accountId = input.readInteger();
      fieldSetter.set(Transaction.ACCOUNT, accountId);
      fieldSetter.set(Transaction.ORIGINAL_ACCOUNT, accountId);
      Integer transactionType = input.readInteger();
      if (transactionType == TransactionType.PLANNED.getId()) {
        if (amount > 0) {
          fieldSetter.set(Transaction.TRANSACTION_TYPE, TransactionType.VIREMENT.getId());
        }
        else {
          fieldSetter.set(Transaction.TRANSACTION_TYPE, TransactionType.PRELEVEMENT.getId());
        }
      }
      else {
        fieldSetter.set(Transaction.TRANSACTION_TYPE, transactionType);
      }
      input.readInteger(); // Transaction.CATEGORY
      fieldSetter.set(Transaction.SPLIT, input.readBoolean());
      fieldSetter.set(Transaction.SPLIT_SOURCE, input.readInteger());
      fieldSetter.set(Transaction.SERIES, input.readInteger());
      fieldSetter.set(Transaction.PLANNED, input.readBoolean());
      fieldSetter.set(Transaction.CREATED_BY_SERIES, false);
      fieldSetter.set(Transaction.RECONCILIATION_ANNOTATION_SET, false);
    }
  }
}

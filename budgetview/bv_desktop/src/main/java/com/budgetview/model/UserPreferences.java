package com.budgetview.model;

import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.SerializedDates;
import org.globsframework.support.JavaStrings;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.shared.utils.GlobSerializer;
import com.budgetview.utils.RandomStrings;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class UserPreferences {

  public static final Integer SINGLETON_ID = 0;
  public static org.globsframework.core.model.Key KEY;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField LAST_IMPORT_DIRECTORY;

  public static StringField LAST_BACKUP_RESTORE_DIRECTORY;

  public static IntegerField FUTURE_MONTH_COUNT;

  public static BooleanField REGISTERED_USER;

  public static IntegerField CATEGORIZATION_FILTERING_MODE;

  public static IntegerField SERIES_ORDER_INCOME;
  public static DirectLink SERIES_ORDER_INCOME_LINK;

  public static IntegerField SERIES_ORDER_SAVINGS;
  public static DirectLink SERIES_ORDER_SAVINGS_LINK;

  public static IntegerField SERIES_ORDER_RECURRING;
  public static DirectLink SERIES_ORDER_RECURRING_LINK;

  public static IntegerField SERIES_ORDER_VARIABLE;
  public static DirectLink SERIES_ORDER_VARIABLE_LINK;

  public static IntegerField SERIES_ORDER_EXTRA;
  public static DirectLink SERIES_ORDER_EXTRA_LINK;

  public static IntegerField PERIOD_COUNT_FOR_PLANNED;

  public static IntegerField MONTH_FOR_PLANNED;

  public static BooleanField MULTIPLE_PLANNED;

  public static BooleanField SHOW_BUDGET_AREA_DESCRIPTIONS;

  public static BooleanField SHOW_RECONCILIATION;

  public static IntegerField EXIT_COUNT;

  public static BooleanField EVALUATION_SHOWN;

  public static BooleanField RECONCILIATION_FILTERING_TIP_SHOWN;

  public static IntegerField TRANSACTION_POS1;
  public static IntegerField TRANSACTION_POS2;
  public static IntegerField TRANSACTION_POS3;
  public static IntegerField TRANSACTION_POS4;
  public static IntegerField TRANSACTION_POS5;
  public static IntegerField TRANSACTION_POS6;
  public static IntegerField TRANSACTION_POS7;
  public static IntegerField TRANSACTION_POS8;
  public static IntegerField TRANSACTION_POS9;

  public static IntegerField COLOR_THEME;
  public static DirectLink COLOR_THEME_LINK;

  public static IntegerField NUMERIC_DATE_TYPE;
  public static DirectLink NUMERIC_DATE_TYPE_LINK;

  public static IntegerField TEXT_DATE_TYPE;
  public static DirectLink TEXT_DATE_TYPE_LINK;

  public static StringField MAIL_FOR_MOBILE;
  public static StringField PASSWORD_FOR_MOBILE;

  public static BooleanField SHOW_TRANSACTION_GRAPH;

  public static BooleanField SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY;

  public static BooleanField SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY;

  /**
   * @deprecated
   */
  public static IntegerField ANALYSIS_VIEW_TYPE;
  public static DirectLink ANALYSIS_VIEW_TYPE_LINK;

  public static DoubleField RAINY_WEATHER_THRESHOLD;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("userPreferences");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LAST_IMPORT_DIRECTORY = builder.declareStringField("lastImportDirectory");
    LAST_BACKUP_RESTORE_DIRECTORY = builder.declareStringField("lastBackupRestoreDirectory");
    FUTURE_MONTH_COUNT = builder.declareIntegerField("futureMonthCount", DefaultInteger.create(12));
    REGISTERED_USER = builder.declareBooleanField("registeredUser", DefaultBoolean.create(false));
    CATEGORIZATION_FILTERING_MODE = builder.declareIntegerField("categorizationFilteringMode", DefaultInteger.create(1));
    SERIES_ORDER_INCOME = builder.declareIntegerField("seriesOrderIncome");
    SERIES_ORDER_SAVINGS = builder.declareIntegerField("seriesOrderSavings");
    SERIES_ORDER_RECURRING = builder.declareIntegerField("seriesOrderRecurring");
    SERIES_ORDER_VARIABLE = builder.declareIntegerField("seriesOrderVariable");
    SERIES_ORDER_EXTRA = builder.declareIntegerField("seriesOrderExtra");
    PERIOD_COUNT_FOR_PLANNED = builder.declareIntegerField("periodCountForPlanned", DefaultInteger.create(10));
    MONTH_FOR_PLANNED = builder.declareIntegerField("monthForPlanned", DefaultInteger.create(3));
    MULTIPLE_PLANNED = builder.declareBooleanField("multiplePlanned", DefaultBoolean.create(true));
    SHOW_BUDGET_AREA_DESCRIPTIONS = builder.declareBooleanField("showBudgetAreaDescriptions", DefaultBoolean.create(true));
    SHOW_RECONCILIATION = builder.declareBooleanField("showReconciliation", DefaultBoolean.create(false));
    EXIT_COUNT = builder.declareIntegerField("exitCount", DefaultInteger.create(0));
    EVALUATION_SHOWN = builder.declareBooleanField("evaluationShown", DefaultBoolean.create(false));
    RECONCILIATION_FILTERING_TIP_SHOWN = builder.declareBooleanField("reconciliationFilteringTipShown", DefaultBoolean.create(false));
    TRANSACTION_POS1 = builder.declareIntegerField("transactionPos1");
    TRANSACTION_POS2 = builder.declareIntegerField("transactionPos2");
    TRANSACTION_POS3 = builder.declareIntegerField("transactionPos3");
    TRANSACTION_POS4 = builder.declareIntegerField("transactionPos4");
    TRANSACTION_POS5 = builder.declareIntegerField("transactionPos5");
    TRANSACTION_POS6 = builder.declareIntegerField("transactionPos6");
    TRANSACTION_POS7 = builder.declareIntegerField("transactionPos7");
    TRANSACTION_POS8 = builder.declareIntegerField("transactionPos8");
    TRANSACTION_POS9 = builder.declareIntegerField("transactionPos9");
    COLOR_THEME = builder.declareIntegerField("colorTheme", DefaultInteger.create(1));
    NUMERIC_DATE_TYPE = builder.declareIntegerField("numericDateType");
    TEXT_DATE_TYPE = builder.declareIntegerField("textDateType");
    MAIL_FOR_MOBILE = builder.declareStringField("mailForMobile");
    PASSWORD_FOR_MOBILE = builder.declareStringField("passwordForMobile");
    SHOW_TRANSACTION_GRAPH = builder.declareBooleanField("showTransactionGraph", DefaultBoolean.create(false));
    SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY = builder.declareBooleanField("showMainAccountListInSummary", DefaultBoolean.create(true));
    SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY = builder.declareBooleanField("showSavingsAccountListInSummary", DefaultBoolean.create(true));
    ANALYSIS_VIEW_TYPE = builder.declareIntegerField("analysisViewType", DefaultInteger.create(0));
    RAINY_WEATHER_THRESHOLD = builder.declareDoubleField("rainyWeatherThreshold", DefaultDouble.create(-100.00));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        SERIES_ORDER_INCOME_LINK = SERIES_ORDER_INCOME_LINK != null ? SERIES_ORDER_INCOME_LINK : linkModel.getDirectLinkBuilder(null, "seriesOrderIncome", false).add(SERIES_ORDER_INCOME, SeriesOrder.ID).publish();
        SERIES_ORDER_SAVINGS_LINK = SERIES_ORDER_SAVINGS_LINK != null ? SERIES_ORDER_SAVINGS_LINK : linkModel.getDirectLinkBuilder(null, "seriesOrderSavings", false).add(SERIES_ORDER_SAVINGS, SeriesOrder.ID).publish();
        SERIES_ORDER_RECURRING_LINK = SERIES_ORDER_RECURRING_LINK != null ? SERIES_ORDER_RECURRING_LINK : linkModel.getDirectLinkBuilder(null, "seriesOrderRecurring", false).add(SERIES_ORDER_RECURRING, SeriesOrder.ID).publish();
        SERIES_ORDER_VARIABLE_LINK = SERIES_ORDER_VARIABLE_LINK != null ? SERIES_ORDER_VARIABLE_LINK : linkModel.getDirectLinkBuilder(null, "seriesOrderVariable", false).add(SERIES_ORDER_VARIABLE, SeriesOrder.ID).publish();
        SERIES_ORDER_EXTRA_LINK = SERIES_ORDER_EXTRA_LINK != null ? SERIES_ORDER_EXTRA_LINK : linkModel.getDirectLinkBuilder(null, "seriesOrderExtra", false).add(SERIES_ORDER_EXTRA, SeriesOrder.ID).publish();
        COLOR_THEME_LINK = COLOR_THEME_LINK != null ? COLOR_THEME_LINK : linkModel.getDirectLinkBuilder(null, "colorTheme", false).add(COLOR_THEME, ColorTheme.ID).publish();
        NUMERIC_DATE_TYPE_LINK = NUMERIC_DATE_TYPE_LINK != null ? NUMERIC_DATE_TYPE_LINK : linkModel.getDirectLinkBuilder(null, "numericDateType", false).add(NUMERIC_DATE_TYPE, NumericDateType.ID).publish();
        TEXT_DATE_TYPE_LINK = TEXT_DATE_TYPE_LINK != null ? TEXT_DATE_TYPE_LINK : linkModel.getDirectLinkBuilder(null, "textDateType", false).add(TEXT_DATE_TYPE, TextDateType.ID).publish();
        ANALYSIS_VIEW_TYPE_LINK = ANALYSIS_VIEW_TYPE_LINK != null ? ANALYSIS_VIEW_TYPE_LINK : linkModel.getDirectLinkBuilder(null, "analysisViewType", false).add(ANALYSIS_VIEW_TYPE, AnalysisViewType.ID).publish();
    });
    TYPE = builder.build();
    KEY = KeyBuilder.create(TYPE, SINGLETON_ID);
  }

  public static Glob get(GlobRepository repository) {
    return repository.get(KEY);
  }

  public static boolean isReconciliationShown(GlobRepository repository) {
    Glob prefs = repository.find(KEY);
    return (prefs != null) && prefs.isTrue(SHOW_RECONCILIATION);
  }

  public static void initMobilePassword(GlobRepository repository, boolean force) {
    Glob prefs = repository.findOrCreate(KEY);
    if (prefs.get(PASSWORD_FOR_MOBILE) == null || force) {
      repository.update(KEY, PASSWORD_FOR_MOBILE, RandomStrings.randomAlphanumeric(6).toLowerCase());
    }
  }

  public static boolean isTrue(BooleanField field, GlobRepository repository) {
    Glob prefs = repository.find(KEY);
    return prefs != null && prefs.isTrue(field);
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 21;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeUtf8String(values.get(LAST_IMPORT_DIRECTORY));
      outputStream.writeUtf8String(values.get(LAST_BACKUP_RESTORE_DIRECTORY));
      outputStream.writeInteger(values.get(FUTURE_MONTH_COUNT));
      outputStream.writeBoolean(values.get(REGISTERED_USER));
      outputStream.writeInteger(values.get(CATEGORIZATION_FILTERING_MODE));
      outputStream.writeInteger(values.get(SERIES_ORDER_INCOME));
      outputStream.writeInteger(values.get(SERIES_ORDER_RECURRING));
      outputStream.writeInteger(values.get(SERIES_ORDER_VARIABLE));
      outputStream.writeInteger(values.get(SERIES_ORDER_SAVINGS));
      outputStream.writeInteger(values.get(SERIES_ORDER_EXTRA));
      outputStream.writeBoolean(values.get(SHOW_BUDGET_AREA_DESCRIPTIONS));
      outputStream.writeInteger(values.get(PERIOD_COUNT_FOR_PLANNED));
      outputStream.writeInteger(values.get(MONTH_FOR_PLANNED));
      outputStream.writeBoolean(values.get(MULTIPLE_PLANNED));
      outputStream.writeBoolean(values.get(SHOW_RECONCILIATION));
      outputStream.writeInteger(values.get(EXIT_COUNT));
      outputStream.writeBoolean(values.get(EVALUATION_SHOWN));
      outputStream.writeInteger(values.get(TRANSACTION_POS1));
      outputStream.writeInteger(values.get(TRANSACTION_POS2));
      outputStream.writeInteger(values.get(TRANSACTION_POS3));
      outputStream.writeInteger(values.get(TRANSACTION_POS4));
      outputStream.writeInteger(values.get(TRANSACTION_POS5));
      outputStream.writeInteger(values.get(TRANSACTION_POS6));
      outputStream.writeInteger(values.get(TRANSACTION_POS7));
      outputStream.writeInteger(values.get(TRANSACTION_POS8));
      outputStream.writeInteger(values.get(TRANSACTION_POS9));
      outputStream.writeInteger(values.get(COLOR_THEME));
      outputStream.writeInteger(values.get(NUMERIC_DATE_TYPE));
      outputStream.writeInteger(values.get(TEXT_DATE_TYPE));
      outputStream.writeBoolean(values.get(RECONCILIATION_FILTERING_TIP_SHOWN));
      outputStream.writeUtf8String(values.get(MAIL_FOR_MOBILE));
      outputStream.writeUtf8String(values.get(PASSWORD_FOR_MOBILE));
      outputStream.writeBoolean(values.get(SHOW_TRANSACTION_GRAPH));
      outputStream.writeBoolean(values.get(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY));
      outputStream.writeBoolean(values.get(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY));
      outputStream.writeInteger(values.get(ANALYSIS_VIEW_TYPE));
      outputStream.writeDouble(values.get(RAINY_WEATHER_THRESHOLD));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 21) {
        deserializeDataV21(fieldSetter, data);
      }
      else if (version == 20) {
        deserializeDataV20(fieldSetter, data);
      }
      else if (version == 19) {
        deserializeDataV19(fieldSetter, data);
      }
      else if (version == 18) {
        deserializeDataV18(fieldSetter, data);
      }
      else if (version == 17) {
        deserializeDataV17(fieldSetter, data);
      }
      else if (version == 16) {
        deserializeDataV16(fieldSetter, data);
      }
      else if (version == 15) {
        deserializeDataV15(fieldSetter, data);
      }
      else if (version == 14) {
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

    private void deserializeDataV21(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(NUMERIC_DATE_TYPE, input.readInteger());
      fieldSetter.set(TEXT_DATE_TYPE, input.readInteger());
      fieldSetter.set(RECONCILIATION_FILTERING_TIP_SHOWN, input.readBoolean());
      fieldSetter.set(MAIL_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(PASSWORD_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, input.readBoolean());
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, input.readBoolean());
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, input.readBoolean());
      fieldSetter.set(ANALYSIS_VIEW_TYPE, input.readInteger());
      fieldSetter.set(RAINY_WEATHER_THRESHOLD, input.readDouble());
    }

    private void deserializeDataV20(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(NUMERIC_DATE_TYPE, input.readInteger());
      fieldSetter.set(TEXT_DATE_TYPE, input.readInteger());
      fieldSetter.set(RECONCILIATION_FILTERING_TIP_SHOWN, input.readBoolean());
      fieldSetter.set(MAIL_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(PASSWORD_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, input.readBoolean());
      input.readBoolean(); // SHOW_PROJECT_DETAILS
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, input.readBoolean());
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, input.readBoolean());
      fieldSetter.set(ANALYSIS_VIEW_TYPE, input.readInteger());
    }

    private void deserializeDataV19(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(NUMERIC_DATE_TYPE, input.readInteger());
      fieldSetter.set(TEXT_DATE_TYPE, input.readInteger());
      fieldSetter.set(RECONCILIATION_FILTERING_TIP_SHOWN, input.readBoolean());
      fieldSetter.set(MAIL_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(PASSWORD_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, input.readBoolean());
      input.readBoolean(); // SHOW_PROJECT_DETAILS
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, input.readBoolean());
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, input.readBoolean());
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV18(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(NUMERIC_DATE_TYPE, input.readInteger());
      fieldSetter.set(TEXT_DATE_TYPE, input.readInteger());
      fieldSetter.set(RECONCILIATION_FILTERING_TIP_SHOWN, input.readBoolean());
      fieldSetter.set(MAIL_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(PASSWORD_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, input.readBoolean());
      input.readBoolean(); // SHOW_PROJECT_DETAILS
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV17(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(NUMERIC_DATE_TYPE, input.readInteger());
      fieldSetter.set(TEXT_DATE_TYPE, input.readInteger());
      fieldSetter.set(RECONCILIATION_FILTERING_TIP_SHOWN, input.readBoolean());
      fieldSetter.set(MAIL_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(PASSWORD_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, input.readBoolean());
      input.readBoolean(); // SHOW_PROJECT_DETAILS
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV16(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(NUMERIC_DATE_TYPE, input.readInteger());
      fieldSetter.set(TEXT_DATE_TYPE, input.readInteger());
      fieldSetter.set(RECONCILIATION_FILTERING_TIP_SHOWN, input.readBoolean());
      fieldSetter.set(MAIL_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(PASSWORD_FOR_MOBILE, input.readUtf8String());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV15(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(NUMERIC_DATE_TYPE, input.readInteger());
      fieldSetter.set(TEXT_DATE_TYPE, input.readInteger());
      fieldSetter.set(RECONCILIATION_FILTERING_TIP_SHOWN, input.readBoolean());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV14(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(NUMERIC_DATE_TYPE, input.readInteger());
      fieldSetter.set(TEXT_DATE_TYPE, input.readInteger());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, false);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV13(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(COLOR_THEME, input.readInteger());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV12(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, input.readInteger());
      fieldSetter.set(EVALUATION_SHOWN, input.readBoolean());
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV11(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(TRANSACTION_POS1, input.readInteger());
      fieldSetter.set(TRANSACTION_POS2, input.readInteger());
      fieldSetter.set(TRANSACTION_POS3, input.readInteger());
      fieldSetter.set(TRANSACTION_POS4, input.readInteger());
      fieldSetter.set(TRANSACTION_POS5, input.readInteger());
      fieldSetter.set(TRANSACTION_POS6, input.readInteger());
      fieldSetter.set(TRANSACTION_POS7, input.readInteger());
      fieldSetter.set(TRANSACTION_POS8, input.readInteger());
      fieldSetter.set(TRANSACTION_POS9, input.readInteger());
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV10(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(SHOW_RECONCILIATION, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV9(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MONTH_FOR_PLANNED, input.readInteger());
      fieldSetter.set(MULTIPLE_PLANNED, input.readBoolean());
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV8(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, input.readBoolean());
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, 6);
      fieldSetter.set(MONTH_FOR_PLANNED, 1);
      fieldSetter.set(MULTIPLE_PLANNED, false);
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV7(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      input.readBoolean(); // SHOW_BUDGET_VIEW_WIZARD
      input.readInteger(); // CURRENT_WIZARD_PAGE
      input.readBoolean(); // SHOW_CATEGORIZATION_HELP_MESSAGE
      input.readBoolean(); // SHOW_VARIABLE_EDITION_MESSAGE
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SERIES_ORDER_INCOME, input.readInteger());
      fieldSetter.set(SERIES_ORDER_RECURRING, input.readInteger());
      fieldSetter.set(SERIES_ORDER_VARIABLE, input.readInteger());
      fieldSetter.set(SERIES_ORDER_SAVINGS, input.readInteger());
      fieldSetter.set(SERIES_ORDER_EXTRA, input.readInteger());
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, true);
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, 6);
      fieldSetter.set(MONTH_FOR_PLANNED, 1);
      fieldSetter.set(MULTIPLE_PLANNED, false);
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV6(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      input.readBoolean(); // SHOW_BUDGET_VIEW_WIZARD
      input.readInteger(); // CURRENT_WIZARD_PAGE
      input.readBoolean(); // SHOW_CATEGORIZATION_HELP_MESSAGE
      input.readBoolean(); // SHOW_VARIABLE_EDITION_MESSAGE
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, true);
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, 6);
      fieldSetter.set(MONTH_FOR_PLANNED, 1);
      fieldSetter.set(MULTIPLE_PLANNED, false);
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV5(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      input.readBoolean(); // SHOW_BUDGET_VIEW_WIZARD
      input.readBoolean(); // SHOW_CATEGORIZATION_HELP_MESSAGE
      input.readBoolean(); // SHOW_VARIABLE_EDITION_MESSAGE
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, true);
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, 6);
      fieldSetter.set(MONTH_FOR_PLANNED, 1);
      fieldSetter.set(MULTIPLE_PLANNED, false);
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV4(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(LAST_BACKUP_RESTORE_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      input.readBoolean(); // SHOW_BUDGET_VIEW_WIZARD
      input.readBoolean(); // SHOW_CATEGORIZATION_HELP_MESSAGE
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, true);
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, 6);
      fieldSetter.set(MONTH_FOR_PLANNED, 1);
      fieldSetter.set(MULTIPLE_PLANNED, false);
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, input.readUtf8String());
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      input.readBoolean(); // SHOW_BUDGET_VIEW_WIZARD
      input.readBoolean(); // SHOW_CATEGORIZATION_HELP_MESSAGE
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, true);
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, 6);
      fieldSetter.set(MONTH_FOR_PLANNED, 1);
      fieldSetter.set(MULTIPLE_PLANNED, false);
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, JavaStrings.read(input));
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      fieldSetter.set(CATEGORIZATION_FILTERING_MODE, input.readInteger());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, true);
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, 6);
      fieldSetter.set(MONTH_FOR_PLANNED, 1);
      fieldSetter.set(MULTIPLE_PLANNED, false);
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(LAST_IMPORT_DIRECTORY, JavaStrings.read(input));
      fieldSetter.set(FUTURE_MONTH_COUNT, input.readInteger());
      fieldSetter.set(REGISTERED_USER, input.readBoolean());
      SerializedDates.readUtilDate(input); // LAST_VALID_DAY
      fieldSetter.set(SHOW_BUDGET_AREA_DESCRIPTIONS, true);
      fieldSetter.set(PERIOD_COUNT_FOR_PLANNED, 6);
      fieldSetter.set(MONTH_FOR_PLANNED, 1);
      fieldSetter.set(MULTIPLE_PLANNED, false);
      fieldSetter.set(EXIT_COUNT, 0);
      fieldSetter.set(SHOW_TRANSACTION_GRAPH, true);
      fieldSetter.set(SHOW_MAIN_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(SHOW_SAVINGS_ACCOUNT_LIST_IN_SUMMARY, false);
      fieldSetter.set(ANALYSIS_VIEW_TYPE, AnalysisViewType.BUDGET.getId());
    }
  }
}
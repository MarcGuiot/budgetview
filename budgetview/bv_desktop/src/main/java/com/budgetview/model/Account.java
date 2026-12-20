package com.budgetview.model;

import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import org.globsframework.utils.Dates;
import org.globsframework.support.SerializedDates;
import org.globsframework.support.JavaStrings;
import java.util.function.Predicate;
import com.budgetview.desktop.accounts.utils.AccountMatchers;
import com.budgetview.desktop.accounts.utils.MonthDay;
import com.budgetview.shared.model.AccountType;
import com.budgetview.shared.model.BudgetArea;
import com.budgetview.shared.utils.GlobSerializer;
import com.budgetview.utils.Lang;
import com.budgetview.utils.PicsouUtils;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.*;
import org.globsframework.model.format.GlobDump;
import org.globsframework.core.utils.collections.Pair;
import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import static org.globsframework.core.model.FieldValue.value;

public class Account {
  public static final String SUMMARY_ACCOUNT_NUMBER = null;
  public static final int MAIN_SUMMARY_ACCOUNT_ID = -1;
  public static final int SAVINGS_SUMMARY_ACCOUNT_ID = -2;
  public static final int ALL_SUMMARY_ACCOUNT_ID = -3;
  public static final int EXTERNAL_ACCOUNT_ID = -4;
  public static final Set<Integer> SUMMARY_ACCOUNT_IDS = new HashSet<Integer>();
  public static org.globsframework.core.model.Key MAIN_SUMMARY_KEY;
  public static org.globsframework.core.model.Key SAVINGS_SUMMARY_KEY;
  public static org.globsframework.core.model.Key ALL_SUMMARY_KEY;
  public static org.globsframework.core.model.Key EXTERNAL_KEY;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NUMBER;

  public static IntegerField BANK_ENTITY;
  public static DirectLink BANK_ENTITY_LINK;

  public static StringField BANK_ENTITY_LABEL;

  public static IntegerField BANK;
  public static DirectLink BANK_LINK;

  public static IntegerField BRANCH_ID;

  public static StringField NAME;

  public static DoubleField POSITION_WITH_PENDING;

  public static DoubleField PAST_POSITION;

  public static DoubleField LAST_IMPORT_POSITION;

  public static IntegerField LAST_TRANSACTION;
  public static DirectLink LAST_TRANSACTION_LINK;

  public static DateField POSITION_DATE;

  public static DoubleField FIRST_POSITION;

  public static DoubleField CLOSE_POSITION;

  public static DateField OPEN_DATE;

  public static DateField CLOSED_DATE;

  public static IntegerField DEFERRED_DAY;
  public static DirectLink DEFERRED_DAY_LINK;

  public static IntegerField DEFERRED_DEBIT_DAY;
  public static DirectLink DEFERRED_DEBIT_DAY_LINK;

  public static IntegerField DEFERRED_MONTH_SHIFT;

  public static IntegerField DEFERRED_TARGET_ACCOUNT;
  public static DirectLink DEFERRED_TARGET_ACCOUNT_LINK;

  public static IntegerField CARD_TYPE;
  public static DirectLink CARD_TYPE_LINK;

  public static IntegerField ACCOUNT_TYPE;
  public static DirectLink ACCOUNT_TYPE_LINK;

  public static IntegerField UPDATE_MODE;
  public static DirectLink UPDATE_MODE_LINK;

  public static BooleanField IS_IMPORTED_ACCOUNT;

  public static BooleanField IS_VALIDATED;

  public static BooleanField DIRECT_SYNCHRO;

  public static IntegerField OPEN_TRANSACTION;
  public static DirectLink OPEN_TRANSACTION_LINK;

  public static IntegerField CLOSED_TRANSACTION;
  public static DirectLink CLOSED_TRANSACTION_LINK;

  public static BooleanField SHOW_CHART;

  public static IntegerField SEQUENCE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("account");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NUMBER = builder.declareStringField("number");
    BANK_ENTITY = builder.declareIntegerField("bankEntity");
    BANK_ENTITY_LABEL = builder.declareStringField("bankEntityLabel");
    BANK = builder.declareIntegerField("bank");
    BRANCH_ID = builder.declareIntegerField("branchId");
    NAME = builder.declareStringField("name");
    POSITION_WITH_PENDING = builder.declareDoubleField("positionWithPending", DoublePrecision.create(4));
    PAST_POSITION = builder.declareDoubleField("pastPosition", DoublePrecision.create(4));
    LAST_IMPORT_POSITION = builder.declareDoubleField("lastImportPosition", DoublePrecision.create(4));
    LAST_TRANSACTION = builder.declareIntegerField("lastTransaction");
    POSITION_DATE = builder.declareDateField("positionDate");
    FIRST_POSITION = builder.declareDoubleField("firstPosition", DefaultDouble.create(0.), DoublePrecision.create(4));
    CLOSE_POSITION = builder.declareDoubleField("closePosition", DefaultDouble.create(0.), DoublePrecision.create(4));
    OPEN_DATE = builder.declareDateField("openDate");
    CLOSED_DATE = builder.declareDateField("closedDate");
    DEFERRED_DAY = builder.declareIntegerField("deferredDay", DefaultInteger.create(31));
    DEFERRED_DEBIT_DAY = builder.declareIntegerField("deferredDebitDay", DefaultInteger.create(31));
    DEFERRED_MONTH_SHIFT = builder.declareIntegerField("deferredMonthShift", DefaultInteger.create(0));
    DEFERRED_TARGET_ACCOUNT = builder.declareIntegerField("deferredTargetAccount");
    CARD_TYPE = builder.declareIntegerField("cardType", DefaultInteger.create(0));
    ACCOUNT_TYPE = builder.declareIntegerField("accountType");
    UPDATE_MODE = builder.declareIntegerField("updateMode", DefaultInteger.create(2), Required.UNIQUE_GLOB);
    IS_IMPORTED_ACCOUNT = builder.declareBooleanField("isImportedAccount", Required.UNIQUE_GLOB, DefaultBoolean.create(false));
    IS_VALIDATED = builder.declareBooleanField("isValidated", Required.UNIQUE_GLOB, DefaultBoolean.create(true));
    DIRECT_SYNCHRO = builder.declareBooleanField("directSynchro", Required.UNIQUE_GLOB, DefaultBoolean.create(false));
    OPEN_TRANSACTION = builder.declareIntegerField("openTransaction");
    CLOSED_TRANSACTION = builder.declareIntegerField("closedTransaction");
    SHOW_CHART = builder.declareBooleanField("showChart", DefaultBoolean.create(false));
    SEQUENCE = builder.declareIntegerField("sequence");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BANK_ENTITY_LINK = BANK_ENTITY_LINK != null ? BANK_ENTITY_LINK : linkModel.getDirectLinkBuilder(null, "bankEntity", false).add(BANK_ENTITY, BankEntity.ID).publish();
        BANK_LINK = BANK_LINK != null ? BANK_LINK : linkModel.getDirectLinkBuilder(null, "bank", false).add(BANK, Bank.ID).publish();
        LAST_TRANSACTION_LINK = LAST_TRANSACTION_LINK != null ? LAST_TRANSACTION_LINK : linkModel.getDirectLinkBuilder(null, "lastTransaction", false).add(LAST_TRANSACTION, Transaction.ID).publish();
        DEFERRED_DAY_LINK = DEFERRED_DAY_LINK != null ? DEFERRED_DAY_LINK : linkModel.getDirectLinkBuilder(null, "deferredDay", false).add(DEFERRED_DAY, MonthDay.ID).publish();
        DEFERRED_DEBIT_DAY_LINK = DEFERRED_DEBIT_DAY_LINK != null ? DEFERRED_DEBIT_DAY_LINK : linkModel.getDirectLinkBuilder(null, "deferredDebitDay", false).add(DEFERRED_DEBIT_DAY, MonthDay.ID).publish();
        DEFERRED_TARGET_ACCOUNT_LINK = DEFERRED_TARGET_ACCOUNT_LINK != null ? DEFERRED_TARGET_ACCOUNT_LINK : linkModel.getDirectLinkBuilder(null, "deferredTargetAccount", false).add(DEFERRED_TARGET_ACCOUNT, Account.ID).publish();
        CARD_TYPE_LINK = CARD_TYPE_LINK != null ? CARD_TYPE_LINK : linkModel.getDirectLinkBuilder(null, "cardType", false).add(CARD_TYPE, AccountCardType.ID).publish();
        ACCOUNT_TYPE_LINK = ACCOUNT_TYPE_LINK != null ? ACCOUNT_TYPE_LINK : linkModel.getDirectLinkBuilder(null, "accountType", false).add(ACCOUNT_TYPE, AccountType.ID).publish();
        UPDATE_MODE_LINK = UPDATE_MODE_LINK != null ? UPDATE_MODE_LINK : linkModel.getDirectLinkBuilder(null, "updateMode", true).add(UPDATE_MODE, AccountUpdateMode.ID).publish();
        OPEN_TRANSACTION_LINK = OPEN_TRANSACTION_LINK != null ? OPEN_TRANSACTION_LINK : linkModel.getDirectLinkBuilder(null, "openTransaction", false).add(OPEN_TRANSACTION, Transaction.ID).publish();
        CLOSED_TRANSACTION_LINK = CLOSED_TRANSACTION_LINK != null ? CLOSED_TRANSACTION_LINK : linkModel.getDirectLinkBuilder(null, "closedTransaction", false).add(CLOSED_TRANSACTION, Transaction.ID).publish();
    });
    TYPE = builder.build();
    MAIN_SUMMARY_KEY = KeyBuilder.create(TYPE, MAIN_SUMMARY_ACCOUNT_ID);
    SAVINGS_SUMMARY_KEY = KeyBuilder.create(TYPE, SAVINGS_SUMMARY_ACCOUNT_ID);
    ALL_SUMMARY_KEY = KeyBuilder.create(TYPE, ALL_SUMMARY_ACCOUNT_ID);
    EXTERNAL_KEY = KeyBuilder.create(TYPE, EXTERNAL_ACCOUNT_ID);
    SUMMARY_ACCOUNT_IDS.add(MAIN_SUMMARY_ACCOUNT_ID);
    SUMMARY_ACCOUNT_IDS.add(SAVINGS_SUMMARY_ACCOUNT_ID);
    SUMMARY_ACCOUNT_IDS.add(ALL_SUMMARY_ACCOUNT_ID);
    SUMMARY_ACCOUNT_IDS.add(EXTERNAL_ACCOUNT_ID);
  }

  public static void createSummary(GlobRepository repository) {
    repository.create(TYPE,
                      value(ID, MAIN_SUMMARY_ACCOUNT_ID),
                      value(NUMBER, SUMMARY_ACCOUNT_NUMBER),
                      value(ACCOUNT_TYPE, AccountType.MAIN.getId()),
                      value(IS_IMPORTED_ACCOUNT, true));
    repository.create(TYPE,
                      value(ID, SAVINGS_SUMMARY_ACCOUNT_ID),
                      value(ACCOUNT_TYPE, AccountType.SAVINGS.getId()),
                      value(NUMBER, SUMMARY_ACCOUNT_NUMBER));
    repository.create(TYPE,
                      value(ID, ALL_SUMMARY_ACCOUNT_ID),
                      value(NUMBER, SUMMARY_ACCOUNT_NUMBER));

    repository.create(TYPE, value(ID, EXTERNAL_ACCOUNT_ID),
                      value(IS_IMPORTED_ACCOUNT, Boolean.FALSE));
  }

  public static Glob getBank(Glob account, GlobRepository repository) {
    Glob bank = findBank(account, repository);
    if (bank == null) {
      throw new ItemNotFound("Account with no bank : " + account);
    }
    return bank;
  }

  public static Glob findBank(Glob account, GlobRepository repository) {
    Glob bank;
    if (account.get(Account.BANK) == null) { // l'upgrade n'est pas encore passé
      Glob bankEntity = repository.findLinkTarget(account, Account.BANK_ENTITY);
      bank = repository.findLinkTarget(bankEntity, BankEntity.BANK);
    }
    else {
      bank = repository.findLinkTarget(account, Account.BANK);
    }
    return bank;
  }

  public static boolean isMain(Integer accountId, GlobRepository repository) {
    Glob account = repository.find(KeyBuilder.create(Account.TYPE, accountId));
    return isMain(account);
  }

  public static boolean isMain(FieldValues account) {
    if (account == null) {
      return false;
    }
    if (account.get(ID).equals(MAIN_SUMMARY_ACCOUNT_ID)) {
      return true;
    }
    return AccountType.MAIN.getId().equals(account.get(ACCOUNT_TYPE));
  }

  public static boolean isUserOrSummaryMain(Glob account) {
    if (account == null) {
      return false;
    }
    Integer accountId = account.get(ID);
    if (accountId.equals(MAIN_SUMMARY_ACCOUNT_ID)) {
      return true;
    }
    return accountId > 0 &&
           AccountType.MAIN.getId().equals(account.get(Account.ACCOUNT_TYPE));
  }

  public static boolean isSavings(Integer accountId, GlobRepository repository) {
    Glob account = repository.find(KeyBuilder.create(Account.TYPE, accountId));
    return isSavings(account);
  }

  public static boolean isSavings(FieldValues account) {
    return account != null && AccountType.SAVINGS.getId().equals(account.get(ACCOUNT_TYPE));
  }

  public static boolean shouldCreateMirrorTransaction(Glob fromAccount, Glob toAccount) {
    return onlyOneIsImported(fromAccount, toAccount);
  }

  public static boolean areNoneImported(Glob fromAccount, Glob toAccount) {
    if (fromAccount == null && toAccount == null) {
      return false;
    }
    if (fromAccount != null && toAccount == null) {
      return !fromAccount.isTrue(Account.IS_IMPORTED_ACCOUNT);
    }
    if (fromAccount == null) {
      return !toAccount.isTrue(Account.IS_IMPORTED_ACCOUNT);
    }
    return !toAccount.isTrue(Account.IS_IMPORTED_ACCOUNT) && !fromAccount.isTrue(Account.IS_IMPORTED_ACCOUNT);
  }

  public static boolean isUserCreatedAccount(Glob account) {
    return (account != null) && !SUMMARY_ACCOUNT_IDS.contains(account.get(Account.ID));
  }

  public static boolean isUserCreatedMainAccount(Glob account) {
    return (account != null) &&
           Account.isMain(account) &&
           !ALL_SUMMARY_KEY.equals(account.getKey()) &&
           !MAIN_SUMMARY_KEY.equals(account.getKey()) &&
           !EXTERNAL_KEY.equals(account.getKey());
  }

  public static boolean isUserCreatedAccount(int accountId) {
    return !SUMMARY_ACCOUNT_IDS.contains(accountId);
  }

  public static boolean isUserCreatedAccountOrAll(Glob account) {
    return account != null && (ALL_SUMMARY_ACCOUNT_ID == account.get(Account.ID) || isUserCreatedAccount(account));
  }

  public static boolean isUserCreatedSavingsAccount(Glob account) {
    return (account != null) &&
           Account.isSavings(account) &&
           !ALL_SUMMARY_KEY.equals(account.getKey()) &&
           !SAVINGS_SUMMARY_KEY.equals(account.getKey()) &&
           !EXTERNAL_KEY.equals(account.getKey());
  }

  public static double getMultiplierForInOrOutputOfTheAccount(Glob series) {
    if (series.get(Series.TARGET_ACCOUNT) != null) {
      return series.get(Series.TARGET_ACCOUNT).equals(series.get(Series.FROM_ACCOUNT)) ? -1 : 1;
    }
    return 1;
  }

  public static boolean onlyOneIsImported(Glob account1, Glob account2) {
    return account1 != null && account2 != null &&
           account1.isTrue(Account.IS_IMPORTED_ACCOUNT) != account2.isTrue(Account.IS_IMPORTED_ACCOUNT);
  }

  public static String getName(String number, boolean isCard) {
    if (isCard) {
      return Lang.get("account.defaultName.card", PicsouUtils.splitCardNumber(number));
    }
    else {
      return Lang.get("account.defaultName.standard", number);
    }
  }

  public static Pair<Integer, Integer> getValidMonth(Glob series, GlobRepository repository) {
    int startMonth = 0;
    int endMonth = Integer.MAX_VALUE;
    if (series.get(Series.BUDGET_AREA).equals(BudgetArea.TRANSFER.getId())) {
      Glob fromAccount = repository.findLinkTarget(series, Series.FROM_ACCOUNT);
      Glob toAccount = repository.findLinkTarget(series, Series.TO_ACCOUNT);
      Date fromOpenDate = fromAccount != null ? Dates.toDate(fromAccount.get(OPEN_DATE)) : null;
      if (fromOpenDate != null) {
        startMonth = Month.getMonthId(fromOpenDate);
      }
      Date toOpenDate = toAccount != null ? Dates.toDate(toAccount.get(OPEN_DATE)) : null;
      if (toOpenDate != null) {
        startMonth = Math.max(startMonth, Month.getMonthId(toOpenDate));
      }
      Date fromCloseDate = fromAccount != null ? Dates.toDate(fromAccount.get(CLOSED_DATE)) : null;
      if (fromCloseDate != null) {
        endMonth = Month.getMonthId(fromCloseDate);
      }
      Date toCloseDate = toAccount != null ? Dates.toDate(toAccount.get(CLOSED_DATE)) : null;
      if (toCloseDate != null) {
        endMonth = Math.min(endMonth, Month.getMonthId(toCloseDate));
      }
    }
    return new Pair<Integer, Integer>(startMonth, endMonth);
  }

  public static Integer getDefaultMainAccountId(GlobRepository repository) {
    Glob first = GlobList.of(repository.getAll(Account.TYPE, AccountMatchers.userCreatedMainAccounts())).sort(Account.SEQUENCE).getFirst();
    return first != null ? first.get(Account.ID) : null;
  }

  public static boolean needsTargetAccount(Glob series) {
    return series != null && !BudgetArea.TRANSFER.equals(BudgetArea.get(series.get(Series.BUDGET_AREA)))
           && series.get(Series.TARGET_ACCOUNT) == null;
  }

  public static void adjustMirror(Glob series, Glob mirror, GlobRepository localRepository) {
    if (mirror == null) {
      return;
    }

    Integer target = series.get(Series.TARGET_ACCOUNT);
    Integer from = series.get(Series.TO_ACCOUNT);
    Integer to = series.get(Series.FROM_ACCOUNT);
    Integer mirrorTarget = target == from ? to : from;

    System.out.println("Account.adjustMirror(" + mirror.get(Series.ID) + ") : from:" + to + " - to:" + from + " - target:" + mirrorTarget);

    localRepository.update(mirror.getKey(),
                           value(Series.TARGET_ACCOUNT, mirrorTarget),
                           value(Series.FROM_ACCOUNT, to),
                           value(Series.TO_ACCOUNT, from));
  }

  public static boolean isNotDeferred(Glob account) {
    return !AccountCardType.DEFERRED.getId().equals(account.get(Account.CARD_TYPE));
  }

  public static void filterOutDeferred(Set<Integer> accountIds, GlobRepository repository) {
    for (Iterator<Integer> iterator = accountIds.iterator(); iterator.hasNext(); ) {
      Integer accountId = iterator.next();
      if (repository.get(KeyBuilder.newKey(Account.TYPE, accountId))
        .get(Account.CARD_TYPE).equals(AccountCardType.DEFERRED.getId())){
        iterator.remove();
      }
    }
  }

  public static AccountType getType(Glob account) {
    if (account == null) {
      return null;
    }
    Integer accountType = account.get(ACCOUNT_TYPE);
    if (accountType == null) {
      return null;
    }
    return AccountType.get(accountType);
  }

  public static String toString(Glob account) {
    return GlobDump.init(account)
      .add(NAME)
      .add(ID)
      .toString();
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 12;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeUtf8String(values.get(NUMBER));
      outputStream.writeInteger(values.get(BANK_ENTITY));
      outputStream.writeInteger(values.get(BRANCH_ID));
      outputStream.writeUtf8String(values.get(NAME));
      outputStream.writeDouble(values.get(POSITION_WITH_PENDING));
      outputStream.writeInteger(values.get(LAST_TRANSACTION));
      SerializedDates.writeDate(outputStream, values.get(POSITION_DATE));
      outputStream.writeInteger(values.get(ACCOUNT_TYPE));
      outputStream.writeInteger(values.get(UPDATE_MODE));
      outputStream.writeBoolean(values.get(IS_IMPORTED_ACCOUNT));
      SerializedDates.writeDate(outputStream, values.get(CLOSED_DATE));
      SerializedDates.writeDate(outputStream, values.get(OPEN_DATE));
      outputStream.writeDouble(values.get(FIRST_POSITION));
      outputStream.writeInteger(values.get(BANK));
      outputStream.writeUtf8String(values.get(BANK_ENTITY_LABEL));
      outputStream.writeInteger(values.get(CARD_TYPE));
      outputStream.writeBoolean(values.get(DIRECT_SYNCHRO));
      outputStream.writeDouble(values.get(LAST_IMPORT_POSITION));
      outputStream.writeDouble(values.get(CLOSE_POSITION));
      outputStream.writeInteger(values.get(OPEN_TRANSACTION));
      outputStream.writeInteger(values.get(CLOSED_TRANSACTION));
      outputStream.writeInteger(values.get(DEFERRED_DEBIT_DAY));
      outputStream.writeInteger(values.get(DEFERRED_DAY));
      outputStream.writeInteger(values.get(DEFERRED_MONTH_SHIFT));
      outputStream.writeDouble(values.get(PAST_POSITION));
      outputStream.writeInteger(values.get(DEFERRED_TARGET_ACCOUNT));
      outputStream.writeBoolean(values.get(SHOW_CHART));
      outputStream.writeInteger(values.get(SEQUENCE));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 12) {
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

    private void deserializeDataV12(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, input.readInteger());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
      fieldSetter.set(OPEN_DATE, SerializedDates.readDate(input));
      fieldSetter.set(FIRST_POSITION, input.readDouble());
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(DIRECT_SYNCHRO, input.readBoolean());
      fieldSetter.set(LAST_IMPORT_POSITION, input.readDouble());
      fieldSetter.set(CLOSE_POSITION, input.readDouble());
      fieldSetter.set(OPEN_TRANSACTION, input.readInteger());
      fieldSetter.set(CLOSED_TRANSACTION, input.readInteger());
      fieldSetter.set(DEFERRED_DEBIT_DAY, input.readInteger());
      fieldSetter.set(DEFERRED_DAY, input.readInteger());
      fieldSetter.set(DEFERRED_MONTH_SHIFT, input.readInteger());
      fieldSetter.set(PAST_POSITION, input.readDouble());
      fieldSetter.set(DEFERRED_TARGET_ACCOUNT, input.readInteger());
      fieldSetter.set(SHOW_CHART, input.readBoolean());
      fieldSetter.set(SEQUENCE, input.readInteger());
    }

    private void deserializeDataV11(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, input.readInteger());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
      fieldSetter.set(OPEN_DATE, SerializedDates.readDate(input));
      fieldSetter.set(FIRST_POSITION, input.readDouble());
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(DIRECT_SYNCHRO, input.readBoolean());
      fieldSetter.set(LAST_IMPORT_POSITION, input.readDouble());
      fieldSetter.set(CLOSE_POSITION, input.readDouble());
      fieldSetter.set(OPEN_TRANSACTION, input.readInteger());
      fieldSetter.set(CLOSED_TRANSACTION, input.readInteger());
      fieldSetter.set(DEFERRED_DEBIT_DAY, input.readInteger());
      fieldSetter.set(DEFERRED_DAY, input.readInteger());
      fieldSetter.set(DEFERRED_MONTH_SHIFT, input.readInteger());
      fieldSetter.set(PAST_POSITION, input.readDouble());
      fieldSetter.set(DEFERRED_TARGET_ACCOUNT, input.readInteger());
      fieldSetter.set(SHOW_CHART, true);
    }

    private void deserializeDataV10(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, input.readInteger());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
      fieldSetter.set(OPEN_DATE, SerializedDates.readDate(input));
      fieldSetter.set(FIRST_POSITION, input.readDouble());
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(DIRECT_SYNCHRO, input.readBoolean());
      fieldSetter.set(LAST_IMPORT_POSITION, input.readDouble());
      fieldSetter.set(CLOSE_POSITION, input.readDouble());
      fieldSetter.set(OPEN_TRANSACTION, input.readInteger());
      fieldSetter.set(CLOSED_TRANSACTION, input.readInteger());
      fieldSetter.set(DEFERRED_DEBIT_DAY, input.readInteger());
      fieldSetter.set(DEFERRED_DAY, input.readInteger());
      fieldSetter.set(DEFERRED_MONTH_SHIFT, input.readInteger());
      fieldSetter.set(PAST_POSITION, input.readDouble());
    }

    private void deserializeDataV9(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, input.readInteger());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
      fieldSetter.set(OPEN_DATE, SerializedDates.readDate(input));
      fieldSetter.set(FIRST_POSITION, input.readDouble());
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(DIRECT_SYNCHRO, input.readBoolean());
    }

    private void deserializeDataV8(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, input.readInteger());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
      fieldSetter.set(OPEN_DATE, SerializedDates.readDate(input));
      fieldSetter.set(FIRST_POSITION, input.readDouble());
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      fieldSetter.set(CARD_TYPE, input.readInteger());
    }

    private void deserializeDataV7(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      readAndUpdateCardType(fieldSetter, input);
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, input.readInteger());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
      fieldSetter.set(OPEN_DATE, SerializedDates.readDate(input));
      fieldSetter.set(FIRST_POSITION, input.readDouble());
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
    }

    private void readAndUpdateCardType(FieldSetter fieldSetter, SerializedInput input) {
      Boolean isCard = input.readBoolean();
      isCard = isCard == null ? false : isCard;
      fieldSetter.set(CARD_TYPE, isCard ?
        AccountCardType.DEFERRED.getId()
        : AccountCardType.NOT_A_CARD.getId());
    }

    private void deserializeDataV6(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      readAndUpdateCardType(fieldSetter, input);
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, input.readInteger());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
      fieldSetter.set(OPEN_DATE, SerializedDates.readDate(input));
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input)); // bug in previous serialize version : CLOSED_DATE twice
      fieldSetter.set(FIRST_POSITION, input.readDouble());
    }

    private void deserializeDataV5(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      readAndUpdateCardType(fieldSetter, input);
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, input.readInteger());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
    }

    private void deserializeDataV4(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      readAndUpdateCardType(fieldSetter, input);
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, AccountUpdateMode.AUTOMATIC.getId());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
      fieldSetter.set(CLOSED_DATE, SerializedDates.readDate(input));
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      readAndUpdateCardType(fieldSetter, input);
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(UPDATE_MODE, AccountUpdateMode.AUTOMATIC.getId());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, input.readBoolean());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      readAndUpdateCardType(fieldSetter, input);
      fieldSetter.set(ACCOUNT_TYPE, AccountType.MAIN.getId());
      fieldSetter.set(UPDATE_MODE, AccountUpdateMode.AUTOMATIC.getId());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, true);
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NUMBER, JavaStrings.read(input));
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BRANCH_ID, input.readInteger());
      fieldSetter.set(NAME, JavaStrings.read(input));
      fieldSetter.set(POSITION_WITH_PENDING, input.readDouble());
      fieldSetter.set(LAST_TRANSACTION, input.readInteger());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      readAndUpdateCardType(fieldSetter, input);
      fieldSetter.set(ACCOUNT_TYPE, AccountType.MAIN.getId());
      fieldSetter.set(UPDATE_MODE, AccountUpdateMode.AUTOMATIC.getId());
      fieldSetter.set(IS_IMPORTED_ACCOUNT, true);
    }
  }

  public static class UserSavingAccountMatcher implements Predicate<Glob> {
    public boolean test(Glob account) {
      return isUserCreatedSavingsAccount(account);
    }
  }

  public static class UserOrSummaryMainMatcher implements Predicate<Glob> {
    public boolean test(Glob account) {
      return isUserOrSummaryMain(account);
    }
  }

  public static class UserAccountMatcher implements Predicate<Glob> {
    public boolean test(Glob account) {
      return isUserCreatedAccount(account)
             && account.get(Account.ACCOUNT_TYPE).equals(AccountType.MAIN.getId());
    }
  }

}

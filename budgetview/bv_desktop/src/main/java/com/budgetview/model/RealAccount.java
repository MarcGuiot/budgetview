package com.budgetview.model;

import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import org.globsframework.utils.Dates;
import org.globsframework.support.SerializedDates;
import com.budgetview.shared.model.AccountType;
import com.budgetview.shared.model.Provider;
import com.budgetview.shared.utils.Amounts;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.utils.Utils;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.and;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

// Account-related information found in the bank files, as opposed to the Account type which is BudgetView's internal representation
public class RealAccount {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static StringField NUMBER;

  public static StringField POSITION;

  public static DateField POSITION_DATE;

  public static IntegerField BANK; // to protect if same name
  public static DirectLink BANK_LINK;

  public static IntegerField BANK_ENTITY;
  public static DirectLink BANK_ENTITY_LINK;

  public static StringField BANK_ENTITY_LABEL;

  public static IntegerField ACCOUNT_TYPE;
  public static DirectLink ACCOUNT_TYPE_LINK;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField TRANSACTION_ID;

  public static IntegerField CARD_TYPE;
  public static DirectLink CARD_TYPE_LINK;

  public static StringField FILE_NAME;

  public static StringField FILE_CONTENT;

  public static IntegerField PROVIDER;
  public static DirectLink PROVIDER_LINK;

  public static IntegerField PROVIDER_CONNECTION_ID;

  public static IntegerField PROVIDER_ACCOUNT_ID;

  public static BooleanField ENABLED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("realAccount");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name");
    NUMBER = builder.declareStringField("number");
    POSITION = builder.declareStringField("position");
    POSITION_DATE = builder.declareDateField("positionDate");
    BANK = builder.declareIntegerField("bank");
    BANK_ENTITY = builder.declareIntegerField("bankEntity");
    BANK_ENTITY_LABEL = builder.declareStringField("bankEntityLabel");
    ACCOUNT_TYPE = builder.declareIntegerField("accountType");
    ACCOUNT = builder.declareIntegerField("account");
    TRANSACTION_ID = builder.declareIntegerField("transactionId");
    CARD_TYPE = builder.declareIntegerField("cardType", DefaultInteger.create(0));
    FILE_NAME = builder.declareStringField("fileName");
    FILE_CONTENT = builder.declareStringField("fileContent");
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_CONNECTION_ID = builder.declareIntegerField("providerConnectionId");
    PROVIDER_ACCOUNT_ID = builder.declareIntegerField("providerAccountId");
    ENABLED = builder.declareBooleanField("enabled", DefaultBoolean.create(true));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BANK_LINK = BANK_LINK != null ? BANK_LINK : linkModel.getDirectLinkBuilder(null, "bank", false).add(BANK, Bank.ID).publish();
        BANK_ENTITY_LINK = BANK_ENTITY_LINK != null ? BANK_ENTITY_LINK : linkModel.getDirectLinkBuilder(null, "bankEntity", false).add(BANK_ENTITY, BankEntity.ID).publish();
        ACCOUNT_TYPE_LINK = ACCOUNT_TYPE_LINK != null ? ACCOUNT_TYPE_LINK : linkModel.getDirectLinkBuilder(null, "accountType", false).add(ACCOUNT_TYPE, AccountType.ID).publish();
        ACCOUNT_LINK = ACCOUNT_LINK != null ? ACCOUNT_LINK : linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish();
        CARD_TYPE_LINK = CARD_TYPE_LINK != null ? CARD_TYPE_LINK : linkModel.getDirectLinkBuilder(null, "cardType", false).add(CARD_TYPE, AccountCardType.ID).publish();
        PROVIDER_LINK = PROVIDER_LINK != null ? PROVIDER_LINK : linkModel.getDirectLinkBuilder(null, "provider", false).add(PROVIDER, Provider.ID).publish();
    });
    TYPE = builder.build();
  }

  public static Glob findFromProvider(Integer providerId, Integer providerConnectionId, Integer providerAccountId, GlobRepository repository) {
    GlobList accounts = GlobList.of(repository.getAll(RealAccount.TYPE,
                                          and(fieldEquals(RealAccount.PROVIDER, providerId),
                                              fieldEquals(RealAccount.PROVIDER_CONNECTION_ID, providerConnectionId),
                                              fieldEquals(RealAccount.PROVIDER_ACCOUNT_ID, providerAccountId))));
    if (accounts.isEmpty()) {
      return null;
    }
    return accounts.getFirst();
  }

  public static Glob findByAccountNumber(String number, Integer bankId, GlobRepository repository) {
    GlobList accounts = GlobList.of(repository.getAll(RealAccount.TYPE, and(fieldEquals(RealAccount.BANK, bankId),
                                                                fieldEquals(RealAccount.NUMBER, number))));
    if (accounts.isEmpty()) {
      return null;
    }
    return accounts.getFirst();
  }

  public static Glob findOrCreate(String name, String number, Integer bankId, GlobRepository repository) {
    GlobList accounts = GlobList.of(repository.getAll(RealAccount.TYPE,
                                          and(fieldEquals(RealAccount.NAME, name),
                                              fieldEquals(RealAccount.NUMBER, number),
                                              fieldEquals(RealAccount.BANK, bankId))));
    if (accounts.size() > 0) {
      return accounts.getFirst();
    }
    return repository.create(RealAccount.TYPE,
                             value(RealAccount.ID, repository.getIdGenerator().getNextId(RealAccount.ID, 1)),
                             value(RealAccount.NAME, name),
                             value(RealAccount.NUMBER, number),
                             value(RealAccount.BANK, bankId));

  }

  public static boolean areStrictlyEquivalent(Glob realAccount1, Glob realAccount2) {
    return (Strings.isNotEmpty(realAccount1.get(NAME)) || Strings.isNotEmpty(realAccount1.get(NUMBER)))
           &&
           realAccount1.get(BANK) != null &&
           Utils.equalIgnoreCase(realAccount1.get(NAME), realAccount2.get(NAME)) &&
           Utils.equalIgnoreCase(realAccount1.get(NUMBER), realAccount2.get(NUMBER)) &&
           Utils.equal(realAccount1.get(BANK), realAccount2.get(BANK)) &&
           Utils.equal(realAccount1.get(BANK_ENTITY), realAccount2.get(BANK_ENTITY)) &&
           Utils.equal(realAccount1.get(CARD_TYPE), realAccount2.get(CARD_TYPE)) &&
           !Utils.equal(realAccount1.get(ID), realAccount2.get(ID));
  }

  public static boolean areEquivalent(Glob realAccount1, Glob realAccount2) {
    return (Strings.isNotEmpty(realAccount1.get(NAME)) || Strings.isNotEmpty(realAccount1.get(NUMBER))) &&
           Utils.equalIgnoreCase(realAccount1.get(NAME), realAccount2.get(NAME)) &&
           Utils.equalIgnoreCase(realAccount1.get(NUMBER), realAccount2.get(NUMBER)) &&
           !Utils.equal(realAccount1.get(ID), realAccount2.get(ID));
  }

  public static boolean areNearEquivalent(Glob realAccount1, Glob realAccount2) {
    return Utils.equalIgnoreCase(realAccount1.get(NAME), realAccount2.get(NAME)) &&
           Utils.equalIgnoreCase(realAccount1.get(NUMBER), realAccount2.get(NUMBER)) &&
           !Utils.equal(realAccount1.get(ID), realAccount2.get(ID));
  }

  public static Glob createAccountFromImported(Glob realAccount, GlobRepository repository, boolean isImported) {
    String amount = realAccount.get(POSITION);
    Double position = amount != null ? Amounts.extractAmount(amount) : null;
    return repository.create(Account.TYPE,
                             value(Account.BANK_ENTITY, realAccount.get(BANK_ENTITY)),
                             value(Account.BANK_ENTITY_LABEL, realAccount.get(BANK_ENTITY_LABEL)),
                             value(Account.ACCOUNT_TYPE, realAccount.get(ACCOUNT_TYPE)),
                             value(Account.CARD_TYPE, realAccount.get(CARD_TYPE)),
                             value(Account.POSITION_DATE, realAccount.get(POSITION_DATE)),
                             value(Account.NUMBER, realAccount.get(NUMBER)),
                             value(Account.NAME, realAccount.get(NAME)),
                             value(Account.LAST_IMPORT_POSITION, position),
                             value(Account.IS_IMPORTED_ACCOUNT, isImported),
                             value(Account.DIRECT_SYNCHRO, true),
                             value(Account.BANK, realAccount.get(BANK)));
  }

  public static void copy(GlobRepository repository, Glob from, Glob to) {
    if (Dates.toDate(from.get(RealAccount.POSITION_DATE)).after(Dates.toDate(to.get(RealAccount.POSITION_DATE)))) {
      repository.update(to.getKey(),
                        value(RealAccount.POSITION, from.get(RealAccount.POSITION)),
                        value(RealAccount.POSITION_DATE, from.get(RealAccount.POSITION_DATE)));
    }
  }

  public static Glob deduplicate(Glob account, GlobRepository repository) {
    GlobList results = new GlobList();
    GlobList allRealAccounts = GlobList.of(repository.getAll(TYPE));
    for (Glob realAccount : allRealAccounts) {
      if (areStrictlyEquivalent(account, realAccount)) {
        results.add(realAccount);
      }
    }
    if (results.isEmpty()) {
      for (Glob glob : allRealAccounts) {
        if (areEquivalent(account, glob)) {
          results.add(glob);
        }
      }
      if (results.isEmpty()) {
        return repository.get(account.getKey());
      }
    }
    if (results.size() == 1) {
      Glob first = results.getFirst();
      repository.update(account.getKey(), ACCOUNT, first.get(ACCOUNT));
    }
    return repository.get(account.getKey());
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 5;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeUtf8String(fieldValues.get(NAME));
      output.writeUtf8String(fieldValues.get(NUMBER));
      output.writeUtf8String(fieldValues.get(POSITION));
      SerializedDates.writeDate(output, fieldValues.get(POSITION_DATE));
      output.writeInteger(fieldValues.get(BANK));
      output.writeInteger(fieldValues.get(BANK_ENTITY));
      output.writeUtf8String(fieldValues.get(BANK_ENTITY_LABEL));
      output.writeInteger(fieldValues.get(ACCOUNT_TYPE));
      output.writeInteger(fieldValues.get(ACCOUNT));
      output.writeInteger(fieldValues.get(CARD_TYPE));
      output.writeInteger(fieldValues.get(TRANSACTION_ID));
      output.writeInteger(fieldValues.get(PROVIDER));
      output.writeInteger(fieldValues.get(PROVIDER_CONNECTION_ID));
      output.writeInteger(fieldValues.get(PROVIDER_ACCOUNT_ID));
      output.writeBoolean(fieldValues.get(ENABLED));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 5) {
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

    private void deserializeDataV5(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(POSITION, input.readUtf8String());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(ACCOUNT, input.readInteger());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(TRANSACTION_ID, input.readInteger());
      fieldSetter.set(PROVIDER, input.readInteger());
      fieldSetter.set(PROVIDER_CONNECTION_ID, input.readInteger());
      fieldSetter.set(PROVIDER_ACCOUNT_ID, input.readInteger());
      fieldSetter.set(ENABLED, input.readBoolean());
    }

    private void deserializeDataV4(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(POSITION, input.readUtf8String());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      fieldSetter.set(ACCOUNT, input.readInteger());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(TRANSACTION_ID, input.readInteger());
      fieldSetter.set(PROVIDER, input.readInteger());
      fieldSetter.set(PROVIDER_ACCOUNT_ID, input.readInteger());
      fieldSetter.set(ENABLED, input.readBoolean());
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      input.readInteger(); // SYNCHRO
      fieldSetter.set(BANK, input.readInteger());
      input.readUtf8String(); // BANK_ID
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      input.readUtf8String(); // ACC_TYPE
      input.readUtf8String(); // URL
      input.readUtf8String(); // ORG
      input.readUtf8String(); // FID
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(POSITION, input.readUtf8String());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      input.readBoolean(); // SAVINGS
      fieldSetter.set(ACCOUNT, input.readInteger());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(TRANSACTION_ID, input.readInteger());
      input.readBoolean(); // FROM_SYNCHRO
      fieldSetter.set(PROVIDER, input.readInteger());
      fieldSetter.set(PROVIDER_ACCOUNT_ID, input.readInteger());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      input.readInteger(); // SYNCHRO
      fieldSetter.set(BANK, input.readInteger());
      input.readUtf8String(); // BANK_ID
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      input.readUtf8String(); // ACC_TYPE
      input.readUtf8String(); // URL
      input.readUtf8String(); // ORG
      input.readUtf8String(); // FID
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(POSITION, input.readUtf8String());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      input.readBoolean(); // SAVINGS
      fieldSetter.set(ACCOUNT, input.readInteger());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(TRANSACTION_ID, input.readInteger());
      input.readBoolean(); // FROM_SYNCHRO
      fieldSetter.set(PROVIDER, Provider.FILE_IMPORT.getId());
      fieldSetter.set(PROVIDER_ACCOUNT_ID, null);
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(BANK, input.readInteger());
      input.readUtf8String(); // BANK_ID
      fieldSetter.set(BANK_ENTITY, input.readInteger());
      fieldSetter.set(BANK_ENTITY_LABEL, input.readUtf8String());
      input.readUtf8String(); // ACC_TYPE
      input.readUtf8String(); // URL
      input.readUtf8String(); // ORG
      input.readUtf8String(); // FID
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(POSITION, input.readUtf8String());
      fieldSetter.set(POSITION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(ACCOUNT_TYPE, input.readInteger());
      input.readBoolean(); // SAVINGS
      fieldSetter.set(ACCOUNT, input.readInteger());
      fieldSetter.set(CARD_TYPE, input.readInteger());
      fieldSetter.set(TRANSACTION_ID, input.readInteger());
      input.readBoolean(); // FROM_SYNCHRO
      fieldSetter.set(PROVIDER, Provider.FILE_IMPORT.getId());
      fieldSetter.set(PROVIDER_ACCOUNT_ID, null);
    }
  }
}

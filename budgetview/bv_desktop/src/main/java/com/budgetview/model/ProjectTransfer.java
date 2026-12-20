package com.budgetview.model;

import org.globsframework.support.FieldLinks;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.shared.model.AccountType;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class ProjectTransfer {
  public static GlobType TYPE;

  public static IntegerField PROJECT_ITEM;
  public static DirectLink PROJECT_ITEM_LINK;

  public static IntegerField FROM_ACCOUNT;
  public static DirectLink FROM_ACCOUNT_LINK;

  public static IntegerField TO_ACCOUNT;
  public static DirectLink TO_ACCOUNT_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("projectTransfer");
    PROJECT_ITEM = builder.declareIntegerField("projectItem", KeyField.ZERO);
    FROM_ACCOUNT = builder.declareIntegerField("fromAccount", Required.UNIQUE_GLOB);
    TO_ACCOUNT = builder.declareIntegerField("toAccount", Required.UNIQUE_GLOB);
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROJECT_ITEM_LINK = Links.first(PROJECT_ITEM_LINK, linkModel.getDirectLinkBuilder(null, "projectItem", false).add(PROJECT_ITEM, ProjectItem.ID).publish());
        FROM_ACCOUNT_LINK = Links.first(FROM_ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "fromAccount", true).add(FROM_ACCOUNT, Account.ID).publish());
        TO_ACCOUNT_LINK = Links.first(TO_ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "toAccount", true).add(TO_ACCOUNT, Account.ID).publish());
    });
    TYPE = builder.build();
  }

  public static Glob getTransferFromItem(FieldValues itemValues, GlobRepository repository) {
    return repository.get(KeyBuilder.create(ProjectTransfer.TYPE,
                                                              itemValues.get(ProjectItem.ID)));
  }

  public static Glob getItemFromTransfer(FieldValues transferValues, GlobRepository repository) {
    return repository.get(KeyBuilder.create(ProjectItem.TYPE,
                                                              transferValues.get(PROJECT_ITEM)));
  }

  public static boolean usesMainAccounts(FieldValues transferValues, GlobRepository repository) {
    AccountType fromType = getAccountType(transferValues, repository, FROM_ACCOUNT);
    AccountType toType = getAccountType(transferValues, repository, TO_ACCOUNT);
    return (fromType == AccountType.MAIN) || (toType == AccountType.MAIN);
  }

  public static boolean isFromAccountAMainAccount(Glob transfer, GlobRepository repository) {
    return getAccountType(transfer, repository, FROM_ACCOUNT) == AccountType.MAIN;
  }

  public static boolean usesSavingsAccounts(FieldValues transferValues, GlobRepository repository) {
    AccountType fromType = getAccountType(transferValues, repository, FROM_ACCOUNT);
    AccountType toType = getAccountType(transferValues, repository, TO_ACCOUNT);
    return (fromType == AccountType.SAVINGS) || (toType == AccountType.SAVINGS);
  }

  private static AccountType getAccountType(FieldValues transferValues, GlobRepository repository, IntegerField field) {
    Integer accountId = transferValues.get(field);
    if (accountId == null) {
      return null;
    }
    return Account.getType(repository.find(KeyBuilder.create(Account.TYPE, accountId)));
  }

  public static boolean isComplete(Glob transfer) {
    return transfer.get(FROM_ACCOUNT) != null && transfer.get(TO_ACCOUNT) != null;
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 1;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeInteger(fieldValues.get(ProjectTransfer.PROJECT_ITEM));
      output.writeInteger(fieldValues.get(ProjectTransfer.FROM_ACCOUNT));
      output.writeInteger(fieldValues.get(ProjectTransfer.TO_ACCOUNT));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ProjectTransfer.PROJECT_ITEM, input.readInteger());
      fieldSetter.set(ProjectTransfer.FROM_ACCOUNT, input.readInteger());
      fieldSetter.set(ProjectTransfer.TO_ACCOUNT, input.readInteger());
    }
  }
}

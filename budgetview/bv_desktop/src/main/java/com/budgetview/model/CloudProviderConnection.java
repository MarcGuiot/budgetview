package com.budgetview.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.model.Provider;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class CloudProviderConnection {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField PROVIDER;
  public static DirectLink PROVIDER_LINK;

  public static IntegerField PROVIDER_CONNECTION_ID;

  public static IntegerField BANK;
  public static DirectLink BANK_LINK;

  public static StringField BANK_NAME;

  public static BooleanField INITIALIZED;

  public static BooleanField PASSWORD_ERROR;

  public static BooleanField ACTION_NEEDED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("cloudProviderConnection");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_CONNECTION_ID = builder.declareIntegerField("providerConnectionId");
    BANK = builder.declareIntegerField("bank");
    BANK_NAME = builder.declareStringField("bankName");
    INITIALIZED = builder.declareBooleanField("initialized", DefaultBoolean.create(false));
    PASSWORD_ERROR = builder.declareBooleanField("passwordError", DefaultBoolean.create(false));
    ACTION_NEEDED = builder.declareBooleanField("actionNeeded", DefaultBoolean.create(false));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROVIDER_LINK = Links.first(PROVIDER_LINK, linkModel.getDirectLinkBuilder(null, "provider", false).add(PROVIDER, Provider.ID).publish());
        BANK_LINK = Links.first(BANK_LINK, linkModel.getDirectLinkBuilder(null, "bank", false).add(BANK, Bank.ID).publish());
    });
    TYPE = builder.build();
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 2;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeInteger(values.get(PROVIDER));
      outputStream.writeInteger(values.get(PROVIDER_CONNECTION_ID));
      outputStream.writeInteger(values.get(BANK));
      outputStream.writeUtf8String(values.get(BANK_NAME));
      outputStream.writeBoolean(values.get(INITIALIZED));
      outputStream.writeBoolean(values.get(PASSWORD_ERROR));
      outputStream.writeBoolean(values.get(ACTION_NEEDED));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 2) {
        deserializeV2(fieldSetter, data);
      }
      else if (version == 1) {
        deserializeV1(fieldSetter, data);
      }
    }

    private void deserializeV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(PROVIDER, input.readInteger());
      fieldSetter.set(PROVIDER_CONNECTION_ID, input.readInteger());
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_NAME, input.readUtf8String());
      fieldSetter.set(INITIALIZED, input.readBoolean());
      fieldSetter.set(PASSWORD_ERROR, input.readBoolean());
      fieldSetter.set(ACTION_NEEDED, input.readBoolean());
    }

    private void deserializeV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(PROVIDER, input.readInteger());
      fieldSetter.set(PROVIDER_CONNECTION_ID, input.readInteger());
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(BANK_NAME, input.readUtf8String());
      fieldSetter.set(INITIALIZED, input.readBoolean());
      fieldSetter.set(PASSWORD_ERROR, input.readBoolean());
      fieldSetter.set(ACTION_NEEDED, false);
    }
  }
}

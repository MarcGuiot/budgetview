package com.budgetview.server.cloud.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.model.Provider;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class ProviderAccount {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField PROVIDER;
  public static DirectLink PROVIDER_LINK;

  public static IntegerField PROVIDER_CONNECTION;

  public static IntegerField PROVIDER_BANK_ID;

  public static StringField PROVIDER_BANK_NAME;

  public static StringField NAME;

  public static StringField NUMBER;

  public static DoubleField POSITION;

  public static IntegerField POSITION_MONTH;

  public static IntegerField POSITION_DAY;

  public static StringField ACCOUNT_TYPE;

  public static BooleanField DELETED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("providerAccount");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_CONNECTION = builder.declareIntegerField("providerConnection");
    PROVIDER_BANK_ID = builder.declareIntegerField("providerBankId");
    PROVIDER_BANK_NAME = builder.declareStringField("providerBankName");
    NAME = builder.declareStringField("name");
    NUMBER = builder.declareStringField("number");
    POSITION = builder.declareDoubleField("position");
    POSITION_MONTH = builder.declareIntegerField("positionMonth");
    POSITION_DAY = builder.declareIntegerField("positionDay");
    ACCOUNT_TYPE = builder.declareStringField("accountType");
    DELETED = builder.declareBooleanField("deleted");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROVIDER_LINK = Links.first(PROVIDER_LINK, linkModel.getDirectLinkBuilder(null, "provider", false).add(PROVIDER, Provider.ID).publish());
    });
    TYPE = builder.build();
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 1;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeInteger(fieldValues.get(PROVIDER));
      output.writeInteger(fieldValues.get(PROVIDER_CONNECTION));
      output.writeInteger(fieldValues.get(PROVIDER_BANK_ID));
      output.writeUtf8String(fieldValues.get(PROVIDER_BANK_NAME));
      output.writeUtf8String(fieldValues.get(NAME));
      output.writeUtf8String(fieldValues.get(NUMBER));
      output.writeDouble(fieldValues.get(POSITION));
      output.writeInteger(fieldValues.get(POSITION_MONTH));
      output.writeInteger(fieldValues.get(POSITION_DAY));
      output.writeUtf8String(fieldValues.get(ACCOUNT_TYPE));
      output.writeBoolean(fieldValues.get(DELETED));
      return serializedByteArrayOutput.toByteArray();
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(PROVIDER, input.readInteger());
      fieldSetter.set(PROVIDER_CONNECTION, input.readInteger());
      fieldSetter.set(PROVIDER_BANK_ID, input.readInteger());
      fieldSetter.set(PROVIDER_BANK_NAME, input.readUtf8String());
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(NUMBER, input.readUtf8String());
      fieldSetter.set(POSITION, input.readDouble());
      fieldSetter.set(POSITION_MONTH, input.readInteger());
      fieldSetter.set(POSITION_DAY, input.readInteger());
      fieldSetter.set(ACCOUNT_TYPE, input.readUtf8String());
      fieldSetter.set(DELETED, input.readBoolean());
    }
  }
}

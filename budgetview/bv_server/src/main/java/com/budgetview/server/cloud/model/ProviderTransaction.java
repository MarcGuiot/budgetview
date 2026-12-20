package com.budgetview.server.cloud.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.SerializedDates;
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

public class ProviderTransaction {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static StringField LABEL;

  public static StringField ORIGINAL_LABEL;

  public static DoubleField AMOUNT;

  public static DateField OPERATION_DATE;

  public static DateField BANK_DATE;

  public static IntegerField DEFAULT_SERIES_ID;

  public static StringField PROVIDER_CATEGORY_NAME;

  public static BooleanField DELETED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("providerTransaction");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    ACCOUNT = builder.declareIntegerField("account");
    LABEL = builder.declareStringField("label");
    ORIGINAL_LABEL = builder.declareStringField("originalLabel");
    AMOUNT = builder.declareDoubleField("amount");
    OPERATION_DATE = builder.declareDateField("operationDate");
    BANK_DATE = builder.declareDateField("bankDate");
    DEFAULT_SERIES_ID = builder.declareIntegerField("defaultSeriesId");
    PROVIDER_CATEGORY_NAME = builder.declareStringField("providerCategoryName");
    DELETED = builder.declareBooleanField("deleted");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, ProviderAccount.ID).publish());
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
      output.writeInteger(fieldValues.get(ACCOUNT));
      output.writeUtf8String(fieldValues.get(LABEL));
      output.writeUtf8String(fieldValues.get(ORIGINAL_LABEL));
      output.writeDouble(fieldValues.get(AMOUNT));
      SerializedDates.writeDate(output, fieldValues.get(OPERATION_DATE));
      SerializedDates.writeDate(output, fieldValues.get(BANK_DATE));
      output.writeInteger(fieldValues.get(DEFAULT_SERIES_ID));
      output.writeUtf8String(fieldValues.get(PROVIDER_CATEGORY_NAME));
      output.writeBoolean(fieldValues.get(DELETED));
      return serializedByteArrayOutput.toByteArray();
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ACCOUNT, input.readInteger());
      fieldSetter.set(LABEL, input.readUtf8String());
      fieldSetter.set(ORIGINAL_LABEL, input.readUtf8String());
      fieldSetter.set(AMOUNT, input.readDouble());
      fieldSetter.set(OPERATION_DATE, SerializedDates.readDate(input));
      fieldSetter.set(BANK_DATE, SerializedDates.readDate(input));
      fieldSetter.set(DEFAULT_SERIES_ID, input.readInteger());
      fieldSetter.set(PROVIDER_CATEGORY_NAME, input.readUtf8String());
      fieldSetter.set(DELETED, input.readBoolean());
    }
  }
}
